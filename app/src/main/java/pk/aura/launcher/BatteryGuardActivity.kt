package pk.aura.launcher

import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.os.Process
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import pk.aura.launcher.databinding.ActivityBatteryGuardBinding
import pk.aura.launcher.databinding.ItemBatteryAppBinding
import java.util.concurrent.TimeUnit

data class BatteryAppRow(
    val name: String,
    val packageName: String,
    val icon: Drawable,
    val minutesUsed: Long
)

class BatteryGuardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBatteryGuardBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBatteryGuardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }
        binding.btnGrantUsage.setOnClickListener {
            startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
        }
        binding.btnBrandBatterySettings.setOnClickListener {
            openSystemBatterySettings()
        }

        binding.rvBatteryApps.layoutManager = LinearLayoutManager(this)
        updateBrandTip()
    }

    override fun onResume() {
        super.onResume()
        updateBatteryStats()
        loadHeavyApps()
    }

    private fun updateBrandTip() {
        val m = Build.MANUFACTURER.lowercase()
        val tip = when {
            m.contains("oppo") || m.contains("realme") ->
                "Oppo/Realme tip: Battery → App quick freeze ON karein aur App Info mein 'Don't allow background activity' select karein."
            m.contains("vivo") || m.contains("iqoo") ->
                "Vivo tip: Battery → Background power consumption management mein heavy apps ko Restrict karein."
            m.contains("oneplus") ->
                "OnePlus tip: Battery → More settings → Optimize battery use → 'Auto-optimize' aur Sleep standby ON karein."
            else ->
                "Android tip: Har heavy app par 'Stop / Restrict' daba kar App Info → Battery → Restricted set karein."
        }
        binding.tvBrandTip.text = tip
    }

    private fun updateBatteryStats() {
        val intent = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val tempTenths = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val pct = if (level >= 0 && scale > 0) (level * 100 / scale) else 0
        val tempC = tempTenths / 10.0
        val statusText = when (status) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
            BatteryManager.BATTERY_STATUS_FULL -> "Full"
            else -> "Discharging"
        }
        binding.tvBatteryStats.text = "Battery: $pct%  |  Temp: ${tempC}°C  |  $statusText"
    }

    private fun hasUsageAccess(): Boolean {
        val appOps = getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                packageName
            )
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                packageName
            )
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    private fun loadHeavyApps() {
        if (!hasUsageAccess()) {
            binding.cardPermission.visibility = View.VISIBLE
            binding.rvBatteryApps.adapter = BatteryAppAdapter(emptyList()) {}
            return
        }
        binding.cardPermission.visibility = View.GONE

        val usm = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val end = System.currentTimeMillis()
        val start = end - TimeUnit.DAYS.toMillis(1)
        val stats = usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, start, end)
            .filter { it.totalTimeInForeground > 60_000L && it.packageName != packageName }
            .groupBy { it.packageName }
            .mapValues { entry -> entry.value.sumOf { it.totalTimeInForeground } }
            .entries
            .sortedByDescending { it.value }
            .take(20)

        val pm = packageManager
        val rows = stats.mapNotNull { (pkg, ms) ->
            try {
                val ai = pm.getApplicationInfo(pkg, 0)
                BatteryAppRow(
                    name = pm.getApplicationLabel(ai).toString(),
                    packageName = pkg,
                    icon = pm.getApplicationIcon(ai),
                    minutesUsed = TimeUnit.MILLISECONDS.toMinutes(ms)
                )
            } catch (_: Exception) {
                null
            }
        }

        binding.rvBatteryApps.adapter = BatteryAppAdapter(rows) { row ->
            openAppBatterySettings(row.packageName)
        }
    }

    private fun openAppBatterySettings(pkg: String) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", pkg, null)
        }
        try {
            startActivity(intent)
            Toast.makeText(
                this,
                "Yahan 'Force stop' ya Battery → 'Restricted' select karein",
                Toast.LENGTH_LONG
            ).show()
        } catch (_: Exception) {
            Toast.makeText(this, "App settings nahi khul sakin", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openSystemBatterySettings() {
        val candidates = listOf(
            Intent(Intent.ACTION_POWER_USAGE_SUMMARY),
            Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS),
            Intent(Settings.ACTION_SETTINGS)
        )
        for (i in candidates) {
            if (i.resolveActivity(packageManager) != null) {
                startActivity(i)
                return
            }
        }
    }
}

class BatteryAppAdapter(
    private val rows: List<BatteryAppRow>,
    private val onRestrictClick: (BatteryAppRow) -> Unit
) : RecyclerView.Adapter<BatteryAppAdapter.RowVH>() {

    class RowVH(val binding: ItemBatteryAppBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RowVH {
        val b = ItemBatteryAppBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return RowVH(b)
    }

    override fun onBindViewHolder(holder: RowVH, position: Int) {
        val r = rows[position]
        holder.binding.ivBatteryAppIcon.setImageDrawable(r.icon)
        holder.binding.tvBatteryAppName.text = r.name
        holder.binding.tvBatteryAppUsage.text = "Active time (24h): ${r.minutesUsed} min"
        holder.binding.btnRestrictApp.setOnClickListener { onRestrictClick(r) }
    }

    override fun getItemCount(): Int = rows.size
}

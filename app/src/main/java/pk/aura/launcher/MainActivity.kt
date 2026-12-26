package pk.aura.launcher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.drawable.GradientDrawable
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.recyclerview.widget.GridLayoutManager
import pk.aura.launcher.databinding.ActivityMainBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: AppGridAdapter
    private val clockHandler = Handler(Looper.getMainLooper())

    private var currentTheme = AuraTheme.NEON
    private var currentShape = IconShape.SQUIRCLE

    private val prefs by lazy { getSharedPreferences("aura_prefs", Context.MODE_PRIVATE) }

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
            val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
            val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL
            val pct = if (level >= 0 && scale > 0) (level * 100 / scale) else 0
            binding.tvStatusBattery.text = if (charging) "⚡ $pct%" else "🔋 $pct%"
            binding.tvGuardTitle.text = if (pct <= 25) "Low Battery ($pct%) — Guard ON" else "Battery Healthy ($pct%)"
        }
    }

    private val clockRunnable = object : Runnable {
        override fun run() {
            updateClockAndWifi()
            clockHandler.postDelayed(this, 15_000L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        hideSystemStatusBar()

        currentTheme = AuraTheme.fromId(prefs.getString("theme", AuraTheme.NEON.id))
        currentShape = IconShape.fromId(prefs.getString("shape", IconShape.SQUIRCLE.id))

        setupAppGrid()
        applyTheme()

        binding.btnOpenGuard.setOnClickListener {
            startActivity(Intent(this, BatteryGuardActivity::class.java))
        }
        binding.btnOpenTheme.setOnClickListener {
            showThemeDialog()
        }
    }

    override fun onResume() {
        super.onResume()
        hideSystemStatusBar()
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(batteryReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(batteryReceiver, filter)
        }
        updateClockAndWifi()
        clockHandler.post(clockRunnable)
    }

    override fun onPause() {
        super.onPause()
        clockHandler.removeCallbacks(clockRunnable)
        try {
            unregisterReceiver(batteryReceiver)
        } catch (_: IllegalArgumentException) {
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemStatusBar()
    }

    private fun hideSystemStatusBar() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.statusBars())
    }

    private fun setupAppGrid() {
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val pm = packageManager
        val apps = pm.queryIntentActivities(intent, 0)
            .filter { it.activityInfo.packageName != packageName }
            .map {
                AppEntry(
                    label = it.loadLabel(pm).toString(),
                    packageName = it.activityInfo.packageName,
                    icon = it.loadIcon(pm)
                )
            }
            .sortedBy { it.label.lowercase(Locale.getDefault()) }

        adapter = AppGridAdapter(apps, currentTheme, currentShape) { app ->
            val launchIntent = pm.getLaunchIntentForPackage(app.packageName)
            if (launchIntent != null) {
                startActivity(launchIntent)
            } else {
                Toast.makeText(this, "Cannot open ${app.label}", Toast.LENGTH_SHORT).show()
            }
        }
        binding.rvApps.layoutManager = GridLayoutManager(this, 4)
        binding.rvApps.adapter = adapter
    }

    private fun applyTheme() {
        val bg = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(currentTheme.bgTop, currentTheme.bgBottom)
        )
        binding.rootLayout.background = bg
        binding.tvStatusTime.setTextColor(currentTheme.accent)
        binding.tvStatusBattery.setTextColor(currentTheme.accent)

        val pill = GradientDrawable().apply {
            cornerRadius = 80f
            setColor(0x66000000)
            setStroke(3, currentTheme.iconStroke)
        }
        binding.customStatusBar.background = pill

        adapter.updateStyle(currentTheme, currentShape)
        updateClockAndWifi()
    }

    private fun updateClockAndWifi() {
        val now = Date()
        val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)
        val dateStr = SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(now)
        binding.tvStatusTime.text = "${currentTheme.statusPrefix}$timeStr"
        binding.tvBigClock.text = timeStr
        binding.tvBigDate.text = "$dateStr · ${currentTheme.title}"

        binding.tvStatusWifi.text = getWifiBadge()
    }

    private fun getWifiBadge(): String {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val net = cm.activeNetwork ?: return "Offline ○○○"
        val caps = cm.getNetworkCapabilities(net) ?: return "Offline ○○○"
        return when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> {
                @Suppress("DEPRECATION")
                val rssi = (applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager)
                    .connectionInfo.rssi
                val bars = WifiManager.calculateSignalLevel(rssi, 4)
                val dots = "●".repeat(bars.coerceIn(1, 3)) + "○".repeat(3 - bars.coerceIn(1, 3))
                "WiFi $dots"
            }
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "4G/5G ●●○"
            else -> "Net ○○○"
        }
    }

    private fun showThemeDialog() {
        val themeNames = AuraTheme.entries.map { it.title }.toTypedArray()
        val shapeNames = IconShape.entries.map { it.title }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("Unique Theme Chunein")
            .setItems(themeNames) { _, which ->
                currentTheme = AuraTheme.entries[which]
                prefs.edit().putString("theme", currentTheme.id).apply()
                applyTheme()
                AlertDialog.Builder(this)
                    .setTitle("Icon Shape Chunein")
                    .setItems(shapeNames) { _, sIdx ->
                        currentShape = IconShape.entries[sIdx]
                        prefs.edit().putString("shape", currentShape.id).apply()
                        applyTheme()
                    }
                    .show()
            }
            .show()
    }
}

package pk.aura.launcher

import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import pk.aura.launcher.databinding.ItemAppIconBinding

data class AppEntry(
    val label: String,
    val packageName: String,
    val icon: Drawable
)

class AppGridAdapter(
    private val items: List<AppEntry>,
    private var theme: AuraTheme,
    private var shape: IconShape,
    private val onAppClick: (AppEntry) -> Unit
) : RecyclerView.Adapter<AppGridAdapter.AppVH>() {

    class AppVH(val binding: ItemAppIconBinding) : RecyclerView.ViewHolder(binding.root)

    fun updateStyle(newTheme: AuraTheme, newShape: IconShape) {
        theme = newTheme
        shape = newShape
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AppVH {
        val binding = ItemAppIconBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return AppVH(binding)
    }

    override fun onBindViewHolder(holder: AppVH, position: Int) {
        val app = items[position]
        val ctx = holder.itemView.context

        // Build unique themed frame shape around every app icon
        val radiusPx = TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            shape.radiusDp,
            ctx.resources.displayMetrics
        )
        val strokePx = TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            1.4f,
            ctx.resources.displayMetrics
        ).toInt()

        val frameBg = GradientDrawable().apply {
            cornerRadius = radiusPx
            setColor(theme.iconFill)
            setStroke(strokePx, theme.iconStroke)
        }

        holder.binding.iconFrame.background = frameBg
        holder.binding.ivAppIcon.setImageDrawable(app.icon)

        // Subtle cohesive saturation polish so all icons match the chosen theme
        val cm = ColorMatrix().apply {
            setSaturation(if (theme == AuraTheme.GOLD) 0.55f else 0.88f)
        }
        holder.binding.ivAppIcon.colorFilter = ColorMatrixColorFilter(cm)

        holder.binding.tvAppName.text = app.label
        holder.itemView.setOnClickListener { onAppClick(app) }
    }

    override fun getItemCount(): Int = items.size
}

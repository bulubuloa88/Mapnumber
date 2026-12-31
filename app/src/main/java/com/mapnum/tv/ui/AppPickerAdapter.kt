package com.mapnum.tv.ui

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.mapnum.tv.databinding.ItemAppPickerBinding
import com.mapnum.tv.model.InstalledApp
import com.mapnum.tv.util.AppLauncher

class AppPickerAdapter(
    private val context: Context,
    private val onSelect: (InstalledApp) -> Unit
) : RecyclerView.Adapter<AppPickerAdapter.ViewHolder>() {

    private var apps: List<InstalledApp> = emptyList()

    fun submitList(newApps: List<InstalledApp>) {
        apps = newApps
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAppPickerBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(apps[position])
    }

    override fun getItemCount(): Int = apps.size

    inner class ViewHolder(
        private val binding: ItemAppPickerBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(app: InstalledApp) {
            binding.tvAppPickerName.text = app.appName
            binding.tvAppPickerPkg.text = app.packageName
            binding.tvAppTypeBadge.text = if (app.isTvApp) "TV" else "APP"

            val icon = AppLauncher.loadAppIcon(context, app.packageName)
            if (icon != null) {
                binding.ivAppPickerIcon.setImageDrawable(icon)
            } else {
                binding.ivAppPickerIcon.setImageResource(android.R.drawable.sym_def_app_icon)
            }

            binding.root.setOnClickListener {
                onSelect(app)
            }
        }
    }
}

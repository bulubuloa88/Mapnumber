package com.mapnum.tv.ui

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.mapnum.tv.R
import com.mapnum.tv.databinding.ItemKeyMappingBinding
import com.mapnum.tv.model.KeyMapping
import com.mapnum.tv.model.TriggerMode
import com.mapnum.tv.util.AppLauncher
import com.mapnum.tv.util.KeyNameHelper

class KeyMappingAdapter(
    private val context: Context,
    private val onClick: (KeyMapping) -> Unit
) : RecyclerView.Adapter<KeyMappingAdapter.ViewHolder>() {

    private var items: List<KeyMapping> = emptyList()

    fun submitList(newItems: List<KeyMapping>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemKeyMappingBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class ViewHolder(
        private val binding: ItemKeyMappingBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: KeyMapping) {
            binding.tvKeyBadge.text = KeyNameHelper.getShortBadge(item.keyCode, item.scanCode)
            binding.tvKeyName.text = item.keyLabel

            if (item.isAssigned) {
                binding.tvAppName.text = item.appName.ifBlank { item.packageName }
                binding.tvAppName.setTextColor(ContextCompat.getColor(context, R.color.tv_green))

                binding.tvTriggerBadge.visibility = View.VISIBLE
                binding.tvTriggerBadge.text = when (item.triggerMode) {
                    TriggerMode.SINGLE_PRESS -> context.getString(R.string.trigger_single)
                    TriggerMode.LONG_PRESS -> context.getString(R.string.trigger_long)
                }

                val icon = AppLauncher.loadAppIcon(context, item.packageName)
                if (icon != null) {
                    binding.ivAppIcon.setImageDrawable(icon)
                    binding.ivAppIcon.visibility = View.VISIBLE
                } else {
                    binding.ivAppIcon.visibility = View.GONE
                }
            } else {
                binding.tvAppName.text = context.getString(R.string.unassigned_hint)
                binding.tvAppName.setTextColor(ContextCompat.getColor(context, R.color.tv_text_secondary))
                binding.tvTriggerBadge.visibility = View.GONE
                binding.ivAppIcon.visibility = View.GONE
            }

            binding.root.setOnClickListener {
                onClick(item)
            }
        }
    }
}

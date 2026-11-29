package com.heronikostudios.socialvault

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.heronikostudios.socialvault.databinding.ItemPresetPlatformBinding

class PresetAdapter(
    private val allPresets: List<Platform>,
    private val alreadyAddedIds: Set<String>,
    private val onSelectionChanged: (Int) -> Unit
) : RecyclerView.Adapter<PresetAdapter.PresetViewHolder>() {

    private var filteredPresets: List<Platform> = allPresets
    private val selectedIds = linkedSetOf<String>()
    private var currentQuery: String = ""
    private var currentCategory: PlatformCategory? = null

    fun filter(query: String, category: PlatformCategory?) {
        currentQuery = query.trim().lowercase()
        currentCategory = category
        filteredPresets = allPresets.filter { preset ->
            val matchesCategory = category == null || preset.category == category
            val matchesQuery = currentQuery.isEmpty() ||
                preset.name.lowercase().contains(currentQuery) ||
                preset.host.lowercase().contains(currentQuery) ||
                preset.category.displayName.lowercase().contains(currentQuery)
            matchesCategory && matchesQuery
        }
        notifyDataSetChanged()
    }

    fun getSelectedPlatforms(): List<Platform> {
        return allPresets.filter { selectedIds.contains(it.id) }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PresetViewHolder {
        val binding = ItemPresetPlatformBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PresetViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PresetViewHolder, position: Int) {
        holder.bind(filteredPresets[position])
    }

    override fun getItemCount(): Int = filteredPresets.size

    inner class PresetViewHolder(
        private val binding: ItemPresetPlatformBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(preset: Platform) {
            binding.ivPresetIcon.setImageResource(preset.iconResId)
            binding.tvPresetName.text = preset.name
            binding.tvPresetSubtitle.text = "${preset.category.displayName} • ${preset.host}"

            val isAlreadyAdded = alreadyAddedIds.contains(preset.id)
            binding.cbPresetSelect.setOnCheckedChangeListener(null)

            if (isAlreadyAdded) {
                binding.tvPresetAdded.visibility = View.VISIBLE
                binding.cbPresetSelect.visibility = View.GONE
                binding.cardPreset.alpha = 0.65f
                binding.cardPreset.setOnClickListener(null)
            } else {
                binding.tvPresetAdded.visibility = View.GONE
                binding.cbPresetSelect.visibility = View.VISIBLE
                binding.cardPreset.alpha = 1.0f
                binding.cbPresetSelect.isChecked = selectedIds.contains(preset.id)

                val toggle = {
                    if (selectedIds.contains(preset.id)) {
                        selectedIds.remove(preset.id)
                    } else {
                        selectedIds.add(preset.id)
                    }
                    binding.cbPresetSelect.isChecked = selectedIds.contains(preset.id)
                    onSelectionChanged(selectedIds.size)
                }

                binding.cardPreset.setOnClickListener { toggle() }
                binding.cbPresetSelect.setOnClickListener {
                    if (binding.cbPresetSelect.isChecked) {
                        selectedIds.add(preset.id)
                    } else {
                        selectedIds.remove(preset.id)
                    }
                    onSelectionChanged(selectedIds.size)
                }
            }
        }
    }
}

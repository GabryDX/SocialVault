package com.heronikostudios.vaultbrowse

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.heronikostudios.vaultbrowse.databinding.ItemPresetPlatformBinding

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
        val trimmedQuery = query.trim()
        currentQuery = trimmedQuery
        currentCategory = category
        val newList = if (trimmedQuery.isEmpty() && category == null) {
            allPresets
        } else {
            allPresets.filter { preset ->
                val matchesCategory = category == null || preset.category == category
                val matchesQuery = trimmedQuery.isEmpty() ||
                    preset.name.contains(trimmedQuery, ignoreCase = true) ||
                    preset.host.contains(trimmedQuery, ignoreCase = true) ||
                    preset.category.displayName.contains(trimmedQuery, ignoreCase = true)
                matchesCategory && matchesQuery
            }
        }
        val diffCallback = object : DiffUtil.Callback() {
            override fun getOldListSize() = filteredPresets.size
            override fun getNewListSize() = newList.size
            override fun areItemsTheSame(oldPos: Int, newPos: Int): Boolean =
                filteredPresets[oldPos].id == newList[newPos].id
            override fun areContentsTheSame(oldPos: Int, newPos: Int): Boolean {
                val oldItem = filteredPresets[oldPos]
                val newItem = newList[newPos]
                return oldItem == newItem &&
                    (selectedIds.contains(oldItem.id) == selectedIds.contains(newItem.id))
            }
        }
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        filteredPresets = newList
        diffResult.dispatchUpdatesTo(this)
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

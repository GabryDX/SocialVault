package com.heronikostudios.vaultbrowse

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.heronikostudios.vaultbrowse.databinding.ItemTabListBinding

class TabAdapter(
    initialTabs: List<Tab>,
    private var activeTabId: String?,
    private val onTabClick: (Tab) -> Unit,
    private val onTabClose: (Tab) -> Unit
) : RecyclerView.Adapter<TabAdapter.TabViewHolder>() {

    private var tabs: List<Tab> = initialTabs.toList()

    companion object {
        private const val COLOR_ACTIVE_TAB = 0xFF38BDF8.toInt()
        private const val COLOR_INACTIVE_TAB = 0xFF334155.toInt()
    }

    fun updateTabs(newTabs: List<Tab>, newActiveTabId: String?) {
        val snapshot = newTabs.toList()
        val diffCallback = object : DiffUtil.Callback() {
            override fun getOldListSize() = tabs.size
            override fun getNewListSize() = snapshot.size
            override fun areItemsTheSame(oldPos: Int, newPos: Int) =
                tabs[oldPos].id == snapshot[newPos].id
            override fun areContentsTheSame(oldPos: Int, newPos: Int): Boolean {
                val oldTab = tabs[oldPos]
                val newTab = snapshot[newPos]
                val oldActive = oldTab.id == activeTabId
                val newActive = newTab.id == newActiveTabId
                return oldTab.title == newTab.title &&
                    oldTab.currentUrl == newTab.currentUrl &&
                    oldTab.isEphemeral == newTab.isEphemeral &&
                    oldTab.isSleeping == newTab.isSleeping &&
                    oldActive == newActive
            }
        }
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        tabs = snapshot
        activeTabId = newActiveTabId
        diffResult.dispatchUpdatesTo(this)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TabViewHolder {
        val binding = ItemTabListBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TabViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TabViewHolder, position: Int) {
        holder.bind(tabs[position])
    }

    override fun getItemCount(): Int = tabs.size

    inner class TabViewHolder(
        private val binding: ItemTabListBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(tab: Tab) {
            binding.tvTabTitle.text = tab.title.ifEmpty { tab.platform.name }
            binding.tvTabUrl.text = if (tab.isSleeping) "💤 Sleeping • ${tab.currentUrl}" else tab.currentUrl
            binding.ivTabIcon.setImageResource(tab.platform.iconResId)
            binding.tvBurnerBadge.visibility = if (tab.isEphemeral) android.view.View.VISIBLE else android.view.View.GONE

            val isActive = tab.id == activeTabId
            if (isActive) {
                val activeColor = try {
                    android.graphics.Color.parseColor(tab.platform.accentColor)
                } catch (e: Exception) {
                    COLOR_ACTIVE_TAB
                }
                binding.cardTab.strokeColor = activeColor
                binding.cardTab.strokeWidth = 3
            } else {
                binding.cardTab.strokeColor = COLOR_INACTIVE_TAB
                binding.cardTab.strokeWidth = 1
            }

            binding.cardTab.setOnClickListener {
                if (bindingAdapterPosition != RecyclerView.NO_POSITION) {
                    onTabClick(tab)
                }
            }

            binding.btnCloseTab.setOnClickListener {
                if (bindingAdapterPosition != RecyclerView.NO_POSITION) {
                    onTabClose(tab)
                }
            }
        }
    }
}

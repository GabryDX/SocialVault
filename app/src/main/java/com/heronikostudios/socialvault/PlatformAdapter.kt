package com.heronikostudios.socialvault

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.heronikostudios.socialvault.databinding.ItemPlatformGridBinding
import java.util.Collections

class PlatformAdapter(
    private var platforms: MutableList<Platform>,
    private val onPlatformClick: (Platform) -> Unit,
    private val onPlatformOptionsClick: (Platform, View) -> Unit
) : RecyclerView.Adapter<PlatformAdapter.PlatformViewHolder>() {

    fun updatePlatforms(newPlatforms: List<Platform>) {
        val diffCallback = object : DiffUtil.Callback() {
            override fun getOldListSize() = platforms.size
            override fun getNewListSize() = newPlatforms.size
            override fun areItemsTheSame(oldPos: Int, newPos: Int) =
                platforms[oldPos].id == newPlatforms[newPos].id
            override fun areContentsTheSame(oldPos: Int, newPos: Int) =
                platforms[oldPos] == newPlatforms[newPos]
        }
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        platforms = newPlatforms.toMutableList()
        diffResult.dispatchUpdatesTo(this)
    }

    fun onItemMove(fromPosition: Int, toPosition: Int) {
        if (fromPosition < toPosition) {
            for (i in fromPosition until toPosition) {
                Collections.swap(platforms, i, i + 1)
            }
        } else {
            for (i in fromPosition downTo toPosition + 1) {
                Collections.swap(platforms, i, i - 1)
            }
        }
        notifyItemMoved(fromPosition, toPosition)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlatformViewHolder {
        val binding = ItemPlatformGridBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PlatformViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PlatformViewHolder, position: Int) {
        holder.bind(platforms[position])
    }

    override fun getItemCount(): Int = platforms.size

    inner class PlatformViewHolder(
        private val binding: ItemPlatformGridBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(platform: Platform) {
            binding.tvPlatformName.text = platform.name

            binding.tvPlatformDomain.text = platform.host
            binding.ivPlatformIcon.setImageResource(platform.iconResId)

            binding.cardPlatform.setOnClickListener {
                onPlatformClick(platform)
            }

            // Options button triggers popup menu (eliminating long-press gesture conflict)
            binding.btnPlatformOptions.setOnClickListener { view ->
                onPlatformOptionsClick(platform, view)
            }
        }
    }
}

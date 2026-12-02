package com.heronikostudios.vaultbrowse

import android.text.format.DateUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.heronikostudios.vaultbrowse.databinding.ItemFavouriteBinding

class FavouriteAdapter(
    private var favourites: List<Favourite>,
    private val platformManager: PlatformManager,
    private val onFavouriteClick: (Favourite) -> Unit,
    private val onFavouriteOptionsClick: (Favourite, View) -> Unit
) : RecyclerView.Adapter<FavouriteAdapter.FavouriteViewHolder>() {

    fun updateFavourites(newFavourites: List<Favourite>) {
        val diffCallback = object : DiffUtil.Callback() {
            override fun getOldListSize() = favourites.size
            override fun getNewListSize() = newFavourites.size
            override fun areItemsTheSame(oldPos: Int, newPos: Int) =
                favourites[oldPos].id == newFavourites[newPos].id
            override fun areContentsTheSame(oldPos: Int, newPos: Int) =
                favourites[oldPos] == newFavourites[newPos]
        }
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        favourites = newFavourites
        diffResult.dispatchUpdatesTo(this)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FavouriteViewHolder {
        val binding = ItemFavouriteBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return FavouriteViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FavouriteViewHolder, position: Int) {
        holder.bind(favourites[position])
    }

    override fun getItemCount(): Int = favourites.size

    inner class FavouriteViewHolder(
        private val binding: ItemFavouriteBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(favourite: Favourite) {
            binding.tvFavTitle.text = favourite.title
            binding.tvFavUrl.text = favourite.url

            val platform = if (favourite.platformId.isNotBlank()) {
                platformManager.getPlatformById(favourite.platformId)
            } else {
                null
            } ?: platformManager.findMatchingPlatform(favourite.url)
            val iconRes = platform?.iconResId ?: R.drawable.ic_globe
            binding.ivPlatformIcon.setImageResource(iconRes)

            val timeAgo = DateUtils.getRelativeTimeSpanString(
                favourite.createdAt,
                System.currentTimeMillis(),
                DateUtils.MINUTE_IN_MILLIS,
                DateUtils.FORMAT_ABBREV_RELATIVE
            )
            val platformLabel = platform?.name ?: favourite.platformName.ifBlank { "Web" }
            binding.tvFavMeta.text = "$platformLabel • $timeAgo"

            binding.cardFavourite.setOnClickListener {
                onFavouriteClick(favourite)
            }

            binding.btnFavOptions.setOnClickListener { view ->
                onFavouriteOptionsClick(favourite, view)
            }
        }
    }
}

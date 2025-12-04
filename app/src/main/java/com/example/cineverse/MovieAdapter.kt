package com.example.cineverse

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class MovieAdapter(
    private val movies: MutableList<Movie>,
    private val onClick: (Movie) -> Unit
) : RecyclerView.Adapter<MovieAdapter.MovieViewHolder>() {

    inner class MovieViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgPoster: ImageView = itemView.findViewById(R.id.imgPoster)
        val txtTitle: TextView = itemView.findViewById(R.id.txtTitle)
        val btnFavorite: ImageView = itemView.findViewById(R.id.btnFavoritos)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_movie, parent, false)
        return MovieViewHolder(view)
    }

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        val movie = movies[position]
        val context = holder.itemView.context

        // --- TÍTULO ---
        holder.txtTitle.text = movie.title

        // --- POSTER ---
        val posterUrl = movie.posterPath?.let {
            "https://image.tmdb.org/t/p/w500$it"
        }

        Glide.with(holder.itemView)
            .load(posterUrl)
            .placeholder(R.drawable.bg_input)
            .into(holder.imgPoster)

        // --------------------------
        // ❤️ FAVORITOS
        // --------------------------

        val isFav = FavoriteManager.isFavorite(context, movie.id)

        holder.btnFavorite.setImageResource(
            if (isFav) R.drawable.ic_favorite_filled
            else R.drawable.ic_favorite_border
        )

        holder.btnFavorite.setOnClickListener {

            val nowFav = FavoriteManager.isFavorite(context, movie.id)

            if (nowFav) {
                FavoriteManager.removeFavorite(context, movie.id)
                holder.btnFavorite.setImageResource(R.drawable.ic_favorite_border)
            } else {
                FavoriteManager.saveFavorite(context, movie)
                holder.btnFavorite.setImageResource(R.drawable.ic_favorite_filled)
            }
        }

        // --- CLIQUE NO FILME ---
        holder.itemView.setOnClickListener {
            onClick(movie)
        }
    }

    override fun getItemCount(): Int = movies.size

    fun setMovies(newMovies: List<Movie>) {
        movies.clear()
        movies.addAll(newMovies)
        notifyDataSetChanged()
    }

    fun addMovies(newMovies: List<Movie>) {
        val start = movies.size
        movies.addAll(newMovies)
        notifyItemRangeInserted(start, newMovies.size)
    }
}

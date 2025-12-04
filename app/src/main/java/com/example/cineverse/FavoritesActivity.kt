package com.example.cineverse

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class FavoritesActivity : AppCompatActivity() {

    private lateinit var rvFavorites: RecyclerView
    private lateinit var txtTitle: TextView
    private lateinit var btnBack: ImageView
    private lateinit var adapter: MovieAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_favorites)

        rvFavorites = findViewById(R.id.rvFavorites)
        txtTitle = findViewById(R.id.txtFavoritesTitle)
        btnBack = findViewById(R.id.btnBack)

        txtTitle.text = "Meus Favoritos ❤️"

        rvFavorites.layoutManager = GridLayoutManager(this, 2)
        rvFavorites.setHasFixedSize(true)

        val favoriteMovies = FavoriteManager.getFavorites(this).toMutableList()

        adapter = MovieAdapter(favoriteMovies) { movie ->
            val intent = Intent(this, MovieDetailsActivity::class.java)
            intent.putExtra("movie_id", movie.id)
            startActivity(intent)
        }

        rvFavorites.adapter = adapter

        btnBack.setOnClickListener {
            finish()
        }
    }

    override fun onResume() {
        super.onResume()

        // Atualiza caso o usuário remova favoritos em outra tela
        val updatedList = FavoriteManager.getFavorites(this)
        adapter.setMovies(updatedList)
    }
}

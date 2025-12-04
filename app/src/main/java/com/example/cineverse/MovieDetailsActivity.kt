package com.example.cineverse

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class MovieDetailsActivity : AppCompatActivity() {

    private lateinit var txtTitle: TextView
    private lateinit var txtOverview: TextView
    private lateinit var txtInfo: TextView
    private lateinit var txtCast: TextView
    private lateinit var imgPoster: ImageView
    private lateinit var rvRecommendations: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_movie_details)

        imgPoster = findViewById(R.id.imgPosterDetail)
        txtTitle = findViewById(R.id.txtTitleDetail)
        txtOverview = findViewById(R.id.txtOverviewDetail)
        txtInfo = findViewById(R.id.txtInfo)
        txtCast = findViewById(R.id.txtCast)
        rvRecommendations = findViewById(R.id.rvRecommendations)

        // BOTÃO VOLTAR
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        btnBack.setOnClickListener {
            finish()  // Volta para a tela anterior
        }

        rvRecommendations.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)

        val movieId = intent.getIntExtra("movie_id", -1)

        if (movieId != -1) {
            loadMovieDetails(movieId)
            loadCredits(movieId)
            loadRecommendations(movieId)
        }
    }

    private fun loadMovieDetails(id: Int) {
        RetrofitClient.apiService.getMovieDetails(
            movieId = id,
            apiKey = TMDBApiConfig.API_KEY,
            language = "pt-BR"
        )

            .enqueue(object : retrofit2.Callback<MovieDetails> {

                override fun onResponse(
                    call: retrofit2.Call<MovieDetails>,
                    response: retrofit2.Response<MovieDetails>
                ) {
                    val movie = response.body() ?: return

                    txtTitle.text = movie.title
                    txtOverview.text = movie.overview ?: "Sem sinopse disponível."

                    val infoText =
                        "📅 Lançamento: ${movie.release_date ?: "-"}\n" +
                                "⏱ Duração: ${movie.runtime ?: 0} min\n" +
                                "🌍 País: ${movie.production_countries?.firstOrNull()?.name ?: "-"}\n" +
                                "🎭 Gêneros: ${movie.genres?.joinToString { it.name } ?: "-"}"

                    txtInfo.text = infoText

                    Glide.with(this@MovieDetailsActivity)
                        .load("https://image.tmdb.org/t/p/w500${movie.poster_path}")
                        .into(imgPoster)
                }

                override fun onFailure(call: retrofit2.Call<MovieDetails>, t: Throwable) {
                    t.printStackTrace()
                }
            })
    }

    private fun loadCredits(id: Int) {
        RetrofitClient.apiService.getCredits(id, TMDBApiConfig.API_KEY)
            .enqueue(object : retrofit2.Callback<CreditsResponse> {

                override fun onResponse(
                    call: retrofit2.Call<CreditsResponse>,
                    response: retrofit2.Response<CreditsResponse>
                ) {
                    val credits = response.body() ?: return

                    val director = credits.crew.firstOrNull { it.job == "Director" }?.name ?: "-"

                    val castList = credits.cast.take(5).joinToString("\n") {
                        "• ${it.name} (${it.character})"
                    }

                    val castText =
                        "🎬 Diretor: $director\n\n" +
                                "👥 Elenco:\n$castList"

                    txtCast.text = castText
                }

                override fun onFailure(call: retrofit2.Call<CreditsResponse>, t: Throwable) {
                    t.printStackTrace()
                }
            })
    }

    private fun loadRecommendations(id: Int) {
        RetrofitClient.apiService.getRecommendations(id, TMDBApiConfig.API_KEY)
            .enqueue(object : retrofit2.Callback<MovieResponse> {

                override fun onResponse(
                    call: retrofit2.Call<MovieResponse>,
                    response: retrofit2.Response<MovieResponse>
                ) {
                    val list = response.body()?.results ?: return

                    rvRecommendations.adapter = MovieAdapter(list.toMutableList()) { }
                }

                override fun onFailure(call: retrofit2.Call<MovieResponse>, t: Throwable) {
                    t.printStackTrace()
                }
            })
    }
}

package com.example.cineverse

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    private lateinit var rvMovies: RecyclerView
    private lateinit var adapter: MovieAdapter
    private lateinit var txtTitle: TextView
    private lateinit var btnInicio: TextView
    private lateinit var btnGenero: TextView
    private lateinit var btnPais: TextView
    private lateinit var btnFavoritos: TextView
    private lateinit var btnTop: TextView // ⭐ NOVO

    private var currentPage = 1
    private var isLoading = false
    private var isSearchMode = false
    private var currentQuery = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        rvMovies = findViewById(R.id.rvMovies)
        txtTitle = findViewById(R.id.txtTitle)
        btnInicio = findViewById(R.id.btnInicio)
        btnGenero = findViewById(R.id.btnGenero)
        btnPais = findViewById(R.id.btnPais)
        btnFavoritos = findViewById(R.id.btnFavoritos)
        btnTop = findViewById(R.id.btnTop) // ⭐ NOVO

        rvMovies.layoutManager = GridLayoutManager(this, 2)
        rvMovies.setHasFixedSize(true)

        adapter = MovieAdapter(mutableListOf()) { movie ->
            val intent = Intent(this, MovieDetailsActivity::class.java)
            intent.putExtra("movie_id", movie.id)
            startActivity(intent)
        }
        rvMovies.adapter = adapter

        setupScroll()
        setupSearch()

        // ---------------- BOTÕES DO MENU ----------------

        btnInicio.setOnClickListener {
            txtTitle.text = "Populares"
            currentPage = 1
            isSearchMode = false
            loadPopularMovies()
        }

        btnGenero.setOnClickListener { showGenrePopup() }

        btnPais.setOnClickListener { showCountryPopup() }

        btnFavoritos.setOnClickListener {
            val intent = Intent(this, FavoritesActivity::class.java)
            startActivity(intent)
        }

        btnTop.setOnClickListener {   // ⭐ NOVO BLOCO
            txtTitle.text = "Top IMDb"
            currentPage = 1
            isSearchMode = false
            loadTopRatedMovies()
        }

        loadPopularMovies()
    }

    // -------------------------- POPUP DE GÊNEROS --------------------------

    private fun showGenrePopup() {
        val dialog = BottomSheetDialog(this)
        val view = layoutInflater.inflate(R.layout.popup_genres, null)

        val acao = view.findViewById<TextView>(R.id.optionAction)
        val aventura = view.findViewById<TextView>(R.id.optionAventura)
        val suspense = view.findViewById<TextView>(R.id.optionSuspense)
        val comedia = view.findViewById<TextView>(R.id.optionComedy)
        val terror = view.findViewById<TextView>(R.id.optionTerror)

        acao.setOnClickListener {
            dialog.dismiss()
            txtTitle.text = "Ação"
            loadMoviesByGenre(28)
        }

        aventura.setOnClickListener {
            dialog.dismiss()
            txtTitle.text = "Aventura"
            loadMoviesByGenre(12)
        }

        suspense.setOnClickListener {
            dialog.dismiss()
            txtTitle.text = "Suspense"
            loadMoviesByGenre(53)
        }

        comedia.setOnClickListener {
            dialog.dismiss()
            txtTitle.text = "Comédia"
            loadMoviesByGenre(35)
        }

        terror.setOnClickListener {
            dialog.dismiss()
            txtTitle.text = "Terror"
            loadMoviesByGenre(27)
        }

        dialog.setContentView(view)
        dialog.show()
    }

    // -------------------------- POPUP DE PAÍSES --------------------------

    private fun showCountryPopup() {
        val dialog = BottomSheetDialog(this)
        val view = layoutInflater.inflate(R.layout.popup_countries, null)

        val us = view.findViewById<TextView>(R.id.optionUSA)
        val uk = view.findViewById<TextView>(R.id.optionUK)
        val br = view.findViewById<TextView>(R.id.optionBrazil)
        val fr = view.findViewById<TextView>(R.id.optionFrance)
        val jp = view.findViewById<TextView>(R.id.optionJapan)
        val ind = view.findViewById<TextView>(R.id.optionIndia)
        val world = view.findViewById<TextView>(R.id.optionWorld)

        fun load(country: String, title: String) {
            dialog.dismiss()
            txtTitle.text = title
            loadMoviesByCountry(country)
        }

        us.setOnClickListener { load("US", "Filmes dos EUA") }
        uk.setOnClickListener { load("GB", "Filmes do Reino Unido") }
        br.setOnClickListener { load("BR", "Filmes do Brasil") }
        fr.setOnClickListener { load("FR", "Filmes da França") }
        jp.setOnClickListener { load("JP", "Filmes do Japão") }
        ind.setOnClickListener { load("IN", "Filmes da Índia") }
        world.setOnClickListener { load("", "Resto do Mundo") }

        dialog.setContentView(view)
        dialog.show()
    }

    private fun loadMoviesByCountry(country: String) {
        currentPage = 1
        isSearchMode = false

        RetrofitClient.apiService.getMoviesByCountry(
            TMDBApiConfig.API_KEY,
            country,
            currentPage
        ).enqueue(object : Callback<MovieResponse> {

            override fun onResponse(call: Call<MovieResponse>, response: Response<MovieResponse>) {
                val movies = response.body()?.results ?: emptyList()
                adapter.setMovies(movies)
            }

            override fun onFailure(call: Call<MovieResponse>, t: Throwable) {
                t.printStackTrace()
            }
        })
    }

    // -------------------------- BUSCA --------------------------

    private fun setupSearch() {
        val search = findViewById<EditText>(R.id.edtSearch)

        search.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {}
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                currentQuery = s.toString().trim()
                currentPage = 1
                isSearchMode = currentQuery.isNotEmpty()

                txtTitle.text = if (isSearchMode) "Resultados" else "Populares"

                if (isSearchMode) searchMovies()
                else loadPopularMovies()
            }
        })
    }

    // -------------------------- SCROLL INFINITO --------------------------

    private fun setupScroll() {
        rvMovies.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                if (dy > 0) {
                    val layout = rvMovies.layoutManager as GridLayoutManager
                    val lastItem = layout.findLastVisibleItemPosition()
                    val total = layout.itemCount

                    if (!isLoading && lastItem >= total - 4) {
                        currentPage++
                        if (isSearchMode) searchMovies()
                        else loadPopularMovies()
                    }
                }
            }
        })
    }

    // -------------------------- POPULARES --------------------------

    private fun loadPopularMovies() {
        isLoading = true

        RetrofitClient.apiService.getPopularMovies(
            TMDBApiConfig.API_KEY,
            currentPage
        ).enqueue(object : Callback<MovieResponse> {
            override fun onResponse(call: Call<MovieResponse>, response: Response<MovieResponse>) {
                isLoading = false
                val movies = response.body()?.results ?: emptyList()

                if (currentPage == 1) adapter.setMovies(movies)
                else adapter.addMovies(movies)
            }

            override fun onFailure(call: Call<MovieResponse>, t: Throwable) {
                isLoading = false
                t.printStackTrace()
            }
        })
    }

    // -------------------------- FILTRAR POR GÊNERO --------------------------

    private fun loadMoviesByGenre(genreId: Int) {
        currentPage = 1
        isSearchMode = false

        RetrofitClient.apiService.getMoviesByGenre(
            TMDBApiConfig.API_KEY,
            genreId,
            currentPage
        ).enqueue(object : Callback<MovieResponse> {
            override fun onResponse(call: Call<MovieResponse>, response: Response<MovieResponse>) {
                val movies = response.body()?.results ?: emptyList()
                adapter.setMovies(movies)
            }

            override fun onFailure(call: Call<MovieResponse>, t: Throwable) {
                t.printStackTrace()
            }
        })
    }

    // -------------------------- TOP RATED (NOVO) --------------------------

    private fun loadTopRatedMovies() {
        isLoading = true

        RetrofitClient.apiService.getTopRatedMovies(
            TMDBApiConfig.API_KEY,
            currentPage
        ).enqueue(object : Callback<MovieResponse> {

            override fun onResponse(call: Call<MovieResponse>, response: Response<MovieResponse>) {
                isLoading = false
                val movies = response.body()?.results ?: emptyList()

                if (currentPage == 1) adapter.setMovies(movies)
                else adapter.addMovies(movies)
            }

            override fun onFailure(call: Call<MovieResponse>, t: Throwable) {
                isLoading = false
                t.printStackTrace()
            }
        })
    }

    // -------------------------- BUSCA NA API --------------------------

    private fun searchMovies() {
        if (currentQuery.isEmpty()) return

        isLoading = true

        RetrofitClient.apiService.searchMovies(
            TMDBApiConfig.API_KEY,
            currentQuery,
            currentPage
        ).enqueue(object : Callback<MovieResponse> {
            override fun onResponse(call: Call<MovieResponse>, response: Response<MovieResponse>) {
                isLoading = false
                val movies = response.body()?.results ?: emptyList()

                if (currentPage == 1) adapter.setMovies(movies)
                else adapter.addMovies(movies)
            }

            override fun onFailure(call: Call<MovieResponse>, t: Throwable) {
                isLoading = false
                t.printStackTrace()
            }
        })
    }
}

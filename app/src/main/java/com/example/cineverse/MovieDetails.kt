package com.example.cineverse

data class MovieDetails(
    val id: Int,
    val title: String,
    val overview: String?,
    val poster_path: String?,
    val backdrop_path: String?,
    val release_date: String?,
    val runtime: Int?,
    val production_countries: List<ProductionCountry>?,
    val genres: List<Genre>?
)

data class ProductionCountry(
    val iso_3166_1: String,
    val name: String
)

data class Genre(
    val id: Int,
    val name: String
)

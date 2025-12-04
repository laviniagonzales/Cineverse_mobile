package com.example.cineverse

data class CreditsResponse(
    val cast: List<Cast>,
    val crew: List<Crew>
)

data class Cast(
    val name: String,
    val character: String
)

data class Crew(
    val name: String,
    val job: String
)

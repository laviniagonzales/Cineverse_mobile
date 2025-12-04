package com.example.cineverse

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object FavoriteManager {

    private const val PREFS_NAME = "cineverse_favorites"
    private const val KEY_FAVORITES = "favorites_list"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun saveFavorite(context: Context, movie: Movie) {
        val list = getFavorites(context).toMutableList()
        if (!list.any { it.id == movie.id }) {
            list.add(movie)
            saveList(context, list)
        }
    }

    fun removeFavorite(context: Context, movieId: Int) {
        val list = getFavorites(context).toMutableList()
        list.removeAll { it.id == movieId }
        saveList(context, list)
    }

    fun isFavorite(context: Context, movieId: Int): Boolean {
        return getFavorites(context).any { it.id == movieId }
    }

    fun getFavorites(context: Context): List<Movie> {
        val prefs = getPrefs(context)
        val json = prefs.getString(KEY_FAVORITES, "[]") ?: "[]"
        val type = object : TypeToken<List<Movie>>() {}.type
        return Gson().fromJson(json, type)
    }

    private fun saveList(context: Context, list: List<Movie>) {
        val prefs = getPrefs(context)
        prefs.edit().putString(KEY_FAVORITES, Gson().toJson(list)).apply()
    }
}

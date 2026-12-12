package com.barrita.callcenters.data

import android.content.Context
import kotlinx.serialization.json.Json

class CompanyRepository(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }
    private val prefs = context.getSharedPreferences("favorites", Context.MODE_PRIVATE)

    /** Lee assets/companies.json: editá ese archivo para agregar o corregir empresas. */
    fun loadCompanies(): List<Company> =
        context.assets.open("companies.json").bufferedReader().use {
            json.decodeFromString<List<Company>>(it.readText())
        }.sortedBy { it.name.lowercase() }

    fun loadFavorites(): Set<String> = prefs.getStringSet("ids", emptySet()) ?: emptySet()

    fun saveFavorites(ids: Set<String>) {
        prefs.edit().putStringSet("ids", ids).apply()
    }
}

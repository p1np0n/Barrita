package com.barrita.callcenters.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.barrita.callcenters.data.Company
import com.barrita.callcenters.data.CompanyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class UiState(
    val companies: List<Company> = emptyList(),
    val query: String = "",
    val category: String? = null,
    /** null = todas, "publica" o "privada" */
    val type: String? = null,
    val onlyFavorites: Boolean = false,
    val favorites: Set<String> = emptySet(),
    val selected: Company? = null,
) {
    val categories: List<String>
        get() = companies.filter { type == null || it.type == type }.map { it.category }.distinct().sorted()

    val visible: List<Company>
        get() = companies.filter { c ->
            (category == null || c.category == category) &&
                (type == null || c.type == type) &&
                (!onlyFavorites || c.id in favorites) &&
                (query.isBlank() ||
                    c.name.contains(query, ignoreCase = true) ||
                    c.category.contains(query, ignoreCase = true))
        }
}

class CompaniesViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = CompanyRepository(app)
    private val _state = MutableStateFlow(
        UiState(companies = repo.loadCompanies(), favorites = repo.loadFavorites())
    )
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun setQuery(q: String) = _state.update { it.copy(query = q) }
    fun setType(t: String?) = _state.update { it.copy(type = t) }
    fun setCategory(c: String?) = _state.update { it.copy(category = if (it.category == c) null else c) }
    fun toggleOnlyFavorites() = _state.update { it.copy(onlyFavorites = !it.onlyFavorites) }
    fun select(c: Company?) = _state.update { it.copy(selected = c) }

    fun toggleFavorite(id: String) = _state.update {
        val favs = if (id in it.favorites) it.favorites - id else it.favorites + id
        repo.saveFavorites(favs)
        it.copy(favorites = favs)
    }
}

package isimm.ing12.logetdmobile.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import isimm.ing12.logetdmobile.data.model.AccommodationItem
import isimm.ing12.logetdmobile.data.model.toAccommodationItem
import isimm.ing12.logetdmobile.data.repository.ListingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Server-side query for `GET /api/v1/listings`.
 *
 * Budget values are in TND in the UI and converted to millimes by the repository.
 */
data class ListingsQuery(
    val city: String? = null,
    val district: String? = null,
    val budgetMinTnd: Int? = null,
    val budgetMaxTnd: Int? = null,
    val furnished: Boolean? = null,
    val internetIncluded: Boolean? = null,
    val page: Int = 0,
    val size: Int = 50
)

/**
 * UI state for the backend listings feed.
 */
data class ListingsUiState(
    val listings: List<AccommodationItem> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val hasLoaded: Boolean = false,
    val totalElements: Long = 0
)

/**
 * Loads public listings from the backend (`GET /api/v1/listings`).
 *
 * A new query always triggers a request; repeating the same query is a no-op
 * unless [load] is called with `force = true`.
 */
class ListingsViewModel(
    private val repository: ListingRepository = ListingRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ListingsUiState())
    val uiState: StateFlow<ListingsUiState> = _uiState.asStateFlow()

    private var lastQuery: ListingsQuery? = null

    fun load(query: ListingsQuery = ListingsQuery(), force: Boolean = false) {
        if (_uiState.value.isLoading) return
        if (!force && query == lastQuery && _uiState.value.hasLoaded) return
        lastQuery = query

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.search(
                city = query.city,
                district = query.district,
                budgetMinTnd = query.budgetMinTnd,
                budgetMaxTnd = query.budgetMaxTnd,
                furnished = query.furnished,
                internetIncluded = query.internetIncluded,
                page = query.page,
                size = query.size
            ).fold(
                onSuccess = { response ->
                    _uiState.update {
                        it.copy(
                            listings = response.content.map { dto -> dto.toAccommodationItem() },
                            isLoading = false,
                            hasLoaded = true,
                            errorMessage = null,
                            totalElements = response.totalElements
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            hasLoaded = true,
                            errorMessage = error.localizedMessage ?: "Erreur de chargement des annonces."
                        )
                    }
                }
            )
        }
    }

    fun retry(query: ListingsQuery) {
        load(query, force = true)
    }
}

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

data class ListingDetailUiState(
    val listing: AccommodationItem? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

/**
 * Loads one listing from `GET /api/v1/listings/{id}`.
 */
class ListingDetailViewModel(
    private val repository: ListingRepository = ListingRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ListingDetailUiState())
    val uiState: StateFlow<ListingDetailUiState> = _uiState.asStateFlow()

    private var loadedId: Long? = null

    fun load(id: Long, force: Boolean = false) {
        if (!force && loadedId == id && (_uiState.value.listing != null || _uiState.value.isLoading)) {
            return
        }
        loadedId = id
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getById(id).fold(
                onSuccess = { dto ->
                    _uiState.update {
                        it.copy(
                            listing = dto.toAccommodationItem(),
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.localizedMessage ?: "Annonce introuvable."
                        )
                    }
                }
            )
        }
    }
}

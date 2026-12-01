package isimm.ing12.logetdmobile.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import isimm.ing12.logetdmobile.data.dto.BookingDto
import isimm.ing12.logetdmobile.data.dto.VisitDto
import isimm.ing12.logetdmobile.data.repository.BookingRepository
import isimm.ing12.logetdmobile.data.repository.ListingRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UserRequestsUiState(
    val visits: List<VisitDto> = emptyList(),
    val bookings: List<BookingDto> = emptyList(),
    val listingTitles: Map<Long, String> = emptyMap(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

/**
 * Loads the authenticated user's visits and bookings from the backend.
 */
class UserRequestsViewModel(
    private val repository: BookingRepository = BookingRepository(),
    private val listingRepository: ListingRepository = ListingRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserRequestsUiState())
    val uiState: StateFlow<UserRequestsUiState> = _uiState.asStateFlow()

    fun load(force: Boolean = false) {
        if (_uiState.value.isLoading) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val visitsResult = async { repository.listVisits(page = 0, size = 50) }
            val bookingsResult = async { repository.listBookings(page = 0, size = 50) }
            val visits = visitsResult.await().getOrNull()?.content.orEmpty()
            val bookings = bookingsResult.await().getOrNull()?.content.orEmpty()

            val error = visitsResult.await().exceptionOrNull()?.localizedMessage
                ?: bookingsResult.await().exceptionOrNull()?.localizedMessage

            val listingIds = (visits.mapNotNull { it.listingId } + bookings.mapNotNull { it.listingId }).distinct()
            val titles = listingIds.map { id ->
                async {
                    id to (listingRepository.getById(id).getOrNull()?.title ?: "Annonce #$id")
                }
            }.awaitAll().toMap()

            _uiState.update {
                it.copy(
                    visits = visits,
                    bookings = bookings,
                    listingTitles = titles,
                    isLoading = false,
                    errorMessage = error
                )
            }
        }
    }
}

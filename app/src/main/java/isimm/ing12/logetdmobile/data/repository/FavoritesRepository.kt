package isimm.ing12.logetdmobile.data.repository

import isimm.ing12.logetdmobile.data.dto.FavoriteDto
import isimm.ing12.logetdmobile.data.remote.AccountApiService
import isimm.ing12.logetdmobile.data.remote.ApiClient
import isimm.ing12.logetdmobile.data.remote.ApiErrorParser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Backend-backed favorites repository.
 *
 * `favoriteIds` exposes the listing ids the authenticated user has favorited;
 * `favorites` exposes the full favorite records (with their listing summary).
 */
class FavoritesRepository(
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
) {
    private val api = ApiClient.createService<AccountApiService>()

    private val _favoriteIds = MutableStateFlow<List<Long>>(emptyList())
    val favoriteIds: Flow<List<Long>> = _favoriteIds.asStateFlow()

    private val _favorites = MutableStateFlow<List<FavoriteDto>>(emptyList())
    val favorites: Flow<List<FavoriteDto>> = _favorites.asStateFlow()

    init {
        scope.launch { refresh() }
    }

    suspend fun refresh() {
        try {
            val response = api.listFavorites()
            if (response.isSuccessful) {
                val body = response.body().orEmpty()
                _favorites.value = body
                _favoriteIds.value = body.map { it.listingId }.distinct()
            }
        } catch (_: Exception) {
            // Keep the last known state; auth/network errors are non-fatal here.
        }
    }

    suspend fun toggleFavorite(accommodationId: Long, isCurrentlyFavorite: Boolean) {
        if (isCurrentlyFavorite) {
            removeFavorite(accommodationId)
        } else {
            addFavorite(accommodationId)
        }
    }

    suspend fun addFavorite(accommodationId: Long) {
        try {
            val response = api.addFavorite(isimm.ing12.logetdmobile.data.dto.FavoriteIdRequest(accommodationId))
            if (response.isSuccessful) {
                val created = response.body()
                if (created != null) {
                    _favorites.value = _favorites.value + created
                } else {
                    refresh()
                }
                if (accommodationId !in _favoriteIds.value) {
                    _favoriteIds.value = _favoriteIds.value + accommodationId
                }
            }
        } catch (_: Exception) {
            // ignore; UI keeps previous state
        }
    }

    suspend fun removeFavorite(accommodationId: Long) {
        try {
            api.removeFavorite(accommodationId)
        } catch (_: Exception) {
            // ignore
        }
        _favorites.value = _favorites.value.filterNot { it.listingId == accommodationId }
        _favoriteIds.value = _favoriteIds.value.filterNot { it == accommodationId }
    }
}

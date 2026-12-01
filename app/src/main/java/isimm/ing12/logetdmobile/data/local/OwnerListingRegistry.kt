package isimm.ing12.logetdmobile.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.ownerListingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "owner_listings")

/**
 * Local registry of listing ids owned by the current user.
 *
 * The backend does not expose a "my listings" endpoint; the owner keeps track of
 * the ids returned when creating listings (mirrors the web's `ownerListingIds`).
 */
class OwnerListingRegistry(private val context: Context) {

    private val key = stringSetPreferencesKey("listing_ids")

    val listingIds: Flow<Set<Long>> = context.ownerListingsDataStore.data.map { prefs ->
        prefs[key]?.mapNotNull { it.toLongOrNull() }?.toSet() ?: emptySet()
    }

    suspend fun add(id: Long) {
        context.ownerListingsDataStore.edit { prefs ->
            val current = prefs[key] ?: emptySet()
            prefs[key] = current + id.toString()
        }
    }

    suspend fun remove(id: Long) {
        context.ownerListingsDataStore.edit { prefs ->
            val current = prefs[key] ?: emptySet()
            prefs[key] = current - id.toString()
        }
    }
}

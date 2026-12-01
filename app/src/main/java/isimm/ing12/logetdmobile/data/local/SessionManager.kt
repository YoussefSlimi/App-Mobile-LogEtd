package isimm.ing12.logetdmobile.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import isimm.ing12.logetdmobile.data.dto.LoginResponse
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_session_prefs")

/**
 * Centralized Session Manager handling user authentication persistence via Preferences DataStore.
 */
class SessionManager(private val context: Context) {

    companion object {
        private val KEY_USER_ID = longPreferencesKey("user_id")
        private val KEY_EMAIL = stringPreferencesKey("email")
        private val KEY_PHONE = stringPreferencesKey("phone")
        private val KEY_FULL_NAME = stringPreferencesKey("full_name")
        private val KEY_ROLE = stringPreferencesKey("role")
        private val KEY_ACCESS_TOKEN = stringPreferencesKey("access_token")
        private val KEY_REFRESH_TOKEN = stringPreferencesKey("refresh_token")
    }

    /**
     * Reactive Flow emitting the current user session state.
     */
    val userSession: Flow<UserSession> = context.dataStore.data.map { prefs ->
        val userId = prefs[KEY_USER_ID]
        val email = prefs[KEY_EMAIL]
        val phone = prefs[KEY_PHONE]
        val fullName = prefs[KEY_FULL_NAME]
        val role = prefs[KEY_ROLE]
        val accessToken = prefs[KEY_ACCESS_TOKEN]
        val refreshToken = prefs[KEY_REFRESH_TOKEN]

        val isLoggedIn = !role.isNullOrBlank() && !accessToken.isNullOrBlank()

        UserSession(
            userId = userId,
            email = email,
            phone = phone,
            fullName = fullName,
            role = role,
            accessToken = accessToken,
            refreshToken = refreshToken,
            isLoggedIn = isLoggedIn
        )
    }

    /**
     * Saves user session from a LoginResponse or fallback user details.
     */
    suspend fun saveSession(
        response: LoginResponse?,
        fallbackEmail: String? = null,
        fallbackRole: String? = null
    ) {
        context.dataStore.edit { prefs ->
            val user = response?.user
            val userId = user?.id
            val email = user?.email ?: fallbackEmail
            val role = user?.role ?: fallbackRole ?: "TENANT"
            val accessToken = response?.accessToken
            val refreshToken = response?.refreshToken

            userId?.let { prefs[KEY_USER_ID] = it }
            email?.let { prefs[KEY_EMAIL] = it }
            user?.phone?.let { prefs[KEY_PHONE] = it }
            user?.fullName?.let { prefs[KEY_FULL_NAME] = it }
            prefs[KEY_ROLE] = role.uppercase()
            accessToken?.let { prefs[KEY_ACCESS_TOKEN] = it }
            refreshToken?.let { prefs[KEY_REFRESH_TOKEN] = it }
        }
    }

    /**
     * Retrieves current session directly.
     */
    suspend fun getSession(): UserSession = userSession.first()

    /**
     * Returns the stored Access Token.
     */
    suspend fun getAccessToken(): String? {
        return context.dataStore.data.map { it[KEY_ACCESS_TOKEN] }.first()
    }

    /**
     * Returns current user role ("TENANT" or "OWNER").
     */
    suspend fun getRole(): String? {
        return context.dataStore.data.map { it[KEY_ROLE] }.first()
    }

    /**
     * Clears user session on logout.
     */
    suspend fun clearSession() {
        context.dataStore.edit { prefs ->
            prefs.clear()
        }
    }
}

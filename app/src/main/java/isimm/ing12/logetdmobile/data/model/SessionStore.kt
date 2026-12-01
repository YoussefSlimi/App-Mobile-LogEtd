package isimm.ing12.logetdmobile.data.model

import androidx.compose.runtime.mutableStateListOf

/**
 * In-memory temporary store for session requests (visits and bookings).
 */
object SessionStore {
    val requests = mutableStateListOf<UserRequestItem>()

    fun addRequest(request: UserRequestItem) {
        requests.add(0, request)
    }
}

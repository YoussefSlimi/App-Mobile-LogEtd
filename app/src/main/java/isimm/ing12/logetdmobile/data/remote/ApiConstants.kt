package isimm.ing12.logetdmobile.data.remote

import isimm.ing12.logetdmobile.BuildConfig

/**
 * Centralized configuration for API endpoints and network settings.
 *
 * The value comes from `BuildConfig.BACKEND_BASE_URL`, resolved in `app/build.gradle.kts`:
 * - emulator: `http://10.0.2.2:8082/` (default)
 * - physical device: set `backend.baseUrl` in `local.properties` to the PC LAN IP.
 */
object ApiConstants {
    const val BASE_URL = BuildConfig.BACKEND_BASE_URL

    /**
     * Converts a backend-relative path (e.g. `/api/v1/listings/100/photos/1`)
     * or a localhost URL (e.g. `http://localhost:8082/...`)
     * into an absolute URL targeting the configured BASE_URL host.
     */
    fun absoluteUrl(path: String?): String? {
        if (path.isNullOrBlank()) return null

        val trimmedPath = path.trim()

        // Handle backend returning localhost / 127.0.0.1 absolute URLs
        if (trimmedPath.startsWith("http://localhost") || trimmedPath.startsWith("http://127.0.0.1") ||
            trimmedPath.startsWith("https://localhost") || trimmedPath.startsWith("https://127.0.0.1")
        ) {
            val baseUri = BASE_URL.trimEnd('/')
            val relativePath = trimmedPath.substringAfter("/", "").substringAfter("/")
            val cleanPath = "/" + relativePath.substringAfter("/")
            return baseUri + cleanPath
        }

        if (trimmedPath.startsWith("http://") || trimmedPath.startsWith("https://")) {
            return trimmedPath
        }

        return BASE_URL.trimEnd('/') + "/" + trimmedPath.trimStart('/')
    }
}

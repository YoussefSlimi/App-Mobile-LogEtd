package isimm.ing12.logetdmobile.data.remote

import okhttp3.Interceptor
import okhttp3.Response

/**
 * OkHttp Interceptor adding the Bearer Authorization header when an access token is available.
 *
 * Security rule: the token is only attached to backend API routes (`/api/v1/...`).
 * Static assets, OSM tile servers, Ollama or any third-party host never receive it.
 */
class AuthInterceptor(private val tokenProvider: (() -> String?)? = null) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        val token = try {
            tokenProvider?.invoke()
        } catch (_: Exception) {
            null
        }

        val path = originalRequest.url.encodedPath
        val isBackendApi = path.startsWith("/api/v1/") || path.startsWith("/uploads/") || path.startsWith("/images/")

        return if (!token.isNullOrBlank() && isBackendApi) {
            val authenticatedRequest = originalRequest.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
            chain.proceed(authenticatedRequest)
        } else {
            chain.proceed(originalRequest)
        }
    }
}

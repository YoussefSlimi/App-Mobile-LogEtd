package isimm.ing12.logetdmobile

import isimm.ing12.logetdmobile.data.dto.ListingSearchResponseDto
import isimm.ing12.logetdmobile.data.dto.LoginResponse
import isimm.ing12.logetdmobile.data.dto.RegisterRequest
import isimm.ing12.logetdmobile.data.model.toAccommodationItem
import isimm.ing12.logetdmobile.data.remote.ApiErrorParser
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Guards the HTTP contracts verified against the Spring Boot backend.
 * These tests do not contact the network.
 */
class BackendContractTest {

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    @Test
    fun `register request uses backend field names`() {
        val payload = json.encodeToString(
            RegisterRequest(
                phone = "12345678",
                email = "etudiant@isimm.tn",
                password = "Secret123!",
                fullName = "Amine Ben Ali",
                role = "TENANT"
            )
        )

        val obj = json.parseToJsonElement(payload).jsonObject
        assertEquals("12345678", obj["phone"]!!.jsonPrimitive.content)
        assertEquals("etudiant@isimm.tn", obj["email"]!!.jsonPrimitive.content)
        assertEquals("Secret123!", obj["password"]!!.jsonPrimitive.content)
        assertEquals("Amine Ben Ali", obj["fullName"]!!.jsonPrimitive.content)
        assertEquals("TENANT", obj["role"]!!.jsonPrimitive.content)
        assertFalse(obj.containsKey("firstName"))
        assertFalse(obj.containsKey("lastName"))
    }

    @Test
    fun `login response deserializes token envelope`() {
        val body = """
            {
              "accessToken": "access-token",
              "refreshToken": "refresh-token",
              "tokenType": "Bearer",
              "expiresIn": 900,
              "user": {
                "id": 3,
                "phone": "12345678",
                "email": "etudiant@isimm.tn",
                "fullName": "Amine Ben Ali",
                "role": "TENANT",
                "status": "ACTIVE"
              }
            }
        """.trimIndent()

        val response = json.decodeFromString<LoginResponse>(body)
        assertEquals("access-token", response.accessToken)
        assertEquals(900L, response.expiresIn)
        assertEquals("Amine Ben Ali", response.user?.fullName)
        assertEquals("ACTIVE", response.user?.status)
    }

    @Test
    fun `listing search response maps real costs to TND`() {
        val body = """
            {
              "content": [{
                "id": 100,
                "title": "Studio meuble proche campus",
                "city": "Monastir",
                "district": "Sidi El Hani",
                "genderRule": "MIXED",
                "status": "PUBLISHED",
                "photoUrl": "/api/v1/listings/100/photos/1",
                "monthlyCostFromMillimes": 480000,
                "places": [{
                  "id": 72,
                  "label": "Studio complet",
                  "monthlyRentMillimes": 420000,
                  "chargesMillimes": 60000,
                  "estimationsMillimes": 0,
                  "realMonthlyCostMillimes": 480000
                }],
                "latitude": 35.786,
                "longitude": 10.812
              }],
              "page": 0,
              "size": 1,
              "totalElements": 4,
              "totalPages": 4
            }
        """.trimIndent()

        val response = json.decodeFromString<ListingSearchResponseDto>(body)
        assertEquals(4L, response.totalElements)
        assertEquals(1, response.content.size)

        val item = response.content.first().toAccommodationItem()
        assertEquals(480, item.price)
        assertEquals("Monastir - Sidi El Hani", item.location)
        assertEquals(1, item.places.size)
        assertEquals(480, item.places.first().realMonthlyCostTnd)
        assertEquals(0.0, item.rating, 0.0)
    }

    @Test
    fun `api error parser reads backend message`() {
        val body = """{"code":"INVALID_CREDENTIALS","message":"Identifiants invalides.","details":[],"timestamp":"2026-11-30T20:46:08Z"}"""
        assertEquals("Identifiants invalides.", ApiErrorParser.message(body, "fallback"))
        assertEquals("fallback", ApiErrorParser.message(null, "fallback"))
        assertEquals("fallback", ApiErrorParser.message("not json", "fallback"))
    }

    @Test
    fun `api error parser appends field issues`() {
        val body = """{"code":"VALIDATION_ERROR","message":"Requete invalide.","details":[{"field":"email","issue":"doit etre valide"}]}"""
        val message = ApiErrorParser.message(body, "fallback")
        assertNotNull(message)
        assertTrue(message.contains("Requete invalide."))
        assertTrue(message.contains("doit etre valide"))
    }
}

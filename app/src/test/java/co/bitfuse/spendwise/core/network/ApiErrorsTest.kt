package co.bitfuse.spendwise.core.network

import java.io.IOException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class ApiErrorsTest {
    private val json = Json { ignoreUnknownKeys = true }

    private fun httpError(status: Int, body: String): HttpException =
        HttpException(Response.error<Any>(status, body.toResponseBody("application/json".toMediaType())))

    @Test
    fun serverErrorBecomesApiException() {
        val error = httpError(
            409,
            """{"detail":"Category 'Food' is used by 3 transaction(s).","code":"CONFLICT","requestId":"abc123"}""",
        ).toApiException(json)

        assertEquals(409, error.httpStatus)
        assertEquals("CONFLICT", error.code)
        assertEquals("Category 'Food' is used by 3 transaction(s).", error.message) // shown in the snackbar
        assertEquals("abc123", error.requestId)
    }

    @Test
    fun validationErrorNamesTheFirstField() {
        val error = httpError(
            422,
            """{"detail":"Some fields are invalid.","code":"VALIDATION_ERROR","requestId":"r1",
               "errors":[{"field":"name","location":"body","message":"String should have at least 1 character"}]}""",
        ).toApiException(json)

        assertEquals("Some fields are invalid. name: String should have at least 1 character", error.message)
        assertEquals(mapOf("name" to "String should have at least 1 character"), error.fieldErrors)
    }

    @Test
    fun nonJsonErrorStillGivesAMessage() {
        val error = httpError(502, "<html>Bad Gateway</html>").toApiException(json)

        assertEquals("HTTP_502", error.code)
        assertTrue(error.message!!.contains("502"))
    }

    @Test
    fun noConnectionBecomesNetworkException() = runTest {
        assertThrows(NetworkException::class.java) {
            kotlinx.coroutines.runBlocking { apiCall(json) { throw IOException("timeout") } }
        }
    }

    @Test
    fun secretsAreRedactedFromLogs() {
        assertEquals(
            """{"access_token":"██","token_type":"bearer","refresh_token":"██"}""",
            RedactingHttpLogger.redact("""{"access_token":"eyJabc","token_type":"bearer","refresh_token":"kq3"}"""),
        )
        assertEquals("username=ali%40example.com&password=██", RedactingHttpLogger.redact("username=ali%40example.com&password=hunter22"))
    }
}

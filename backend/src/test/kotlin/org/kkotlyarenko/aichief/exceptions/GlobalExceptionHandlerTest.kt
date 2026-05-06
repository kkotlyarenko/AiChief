package org.kkotlyarenko.aichief.exceptions

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.http.HttpStatus

class GlobalExceptionHandlerTest {

    private val handler = GlobalExceptionHandler()

    @Test
    fun `unauthorized exception should map to 401`() {
        val response = handler.handleUnauthorized(UnauthorizedException("no access"))

        assertEquals(HttpStatus.UNAUTHORIZED, response.statusCode)
        assertEquals(ErrorResponse("UNAUTHORIZED", "no access"), response.body)
    }

    @Test
    fun `not found exception should map to 404`() {
        val response = handler.handleNotFound(NotFoundException("missing"))

        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
        assertEquals(ErrorResponse("NOT_FOUND", "missing"), response.body)
    }

    @Test
    fun `bad request exception should map to 400`() {
        val response = handler.handleBadRequest(BadRequestException("bad data"))

        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)
        assertEquals(ErrorResponse("Bad Request", "bad data"), response.body)
    }

    @Test
    fun `generic exception should map to 500`() {
        val response = handler.handleGeneric(IllegalStateException("boom"))

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.statusCode)
        assertEquals(ErrorResponse("INTERNAL_ERROR", "Something went wrong"), response.body)
    }
}
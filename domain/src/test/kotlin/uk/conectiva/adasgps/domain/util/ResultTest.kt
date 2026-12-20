package uk.conectiva.adasgps.domain.util

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ResultTest {

    @Test
    fun `success holds the value`() {
        val result: DomainResult<Int> = DomainResult.Success(42)
        assertTrue(result is DomainResult.Success)
        assertEquals(42, (result as DomainResult.Success).value)
    }

    @Test
    fun `failure holds the error`() {
        val error = RuntimeException("boom")
        val result: DomainResult<Int> = DomainResult.Failure(error)
        assertTrue(result is DomainResult.Failure)
        assertEquals(error, (result as DomainResult.Failure).error)
    }

    @Test
    fun `map transforms success value`() {
        val result: DomainResult<Int> = DomainResult.Success(2)
        val mapped: DomainResult<Int> = result.map { it * 10 }
        assertEquals(20, (mapped as DomainResult.Success).value)
    }

    @Test
    fun `map preserves failure`() {
        val error = IllegalStateException("nope")
        val result: DomainResult<Int> = DomainResult.Failure(error)
        val mapped: DomainResult<Int> = result.map { it * 10 }
        assertEquals(error, (mapped as DomainResult.Failure).error)
    }
}

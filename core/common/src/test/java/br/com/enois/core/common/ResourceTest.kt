package br.com.enois.core.common

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ResourceTest {

    @Test
    fun `Success isSuccess returns true`() {
        val resource: Resource<String> = Resource.Success("ok")
        assertTrue(resource.isSuccess)
        assertFalse(resource.isError)
        assertFalse(resource.isLoading)
    }

    @Test
    fun `Error isError returns true`() {
        val resource: Resource<String> = Resource.Error(message = "fail", status = 400)
        assertTrue(resource.isError)
        assertFalse(resource.isSuccess)
    }

    @Test
    fun `map transforms Success data`() {
        val resource: Resource<Int> = Resource.Success(42)
        val mapped = resource.map { it.toString() }
        assertEquals(Resource.Success("42"), mapped)
    }

    @Test
    fun `map preserves Error`() {
        val resource: Resource<Int> = Resource.Error(message = "fail", status = 500)
        val mapped = resource.map { it.toString() }
        assertTrue(mapped.isError)
    }

    @Test
    fun `map preserves Loading`() {
        val resource: Resource<Int> = Resource.Loading
        val mapped = resource.map { it.toString() }
        assertTrue(mapped.isLoading)
    }
}

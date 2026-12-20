package uk.conectiva.adasgps.core.common

import kotlinx.coroutines.Dispatchers
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test

class DispatchersProviderTest {

    @Test
    fun `default provider returns standard Kotlin dispatchers`() {
        val provider: DispatchersProvider = DefaultDispatchersProvider
        assertSame(Dispatchers.Default, provider.default)
        assertSame(Dispatchers.IO, provider.io)
        assertSame(Dispatchers.Main, provider.main)
        assertSame(Dispatchers.Unconfined, provider.unconfined)
    }
}

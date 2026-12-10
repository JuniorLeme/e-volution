package br.com.juniorleme.evolutionx.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeModeTest {

    @Test
    fun `cada modo recupera a si mesmo a partir da chave salva`() {
        ThemeMode.entries.forEach { mode ->
            assertEquals(mode, ThemeMode.fromStorageKey(mode.storageKey))
        }
    }

    @Test
    fun `chave ausente cai em seguir o sistema`() {
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromStorageKey(null))
    }

    @Test
    fun `chave desconhecida cai em seguir o sistema`() {
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromStorageKey("sepia"))
    }
}

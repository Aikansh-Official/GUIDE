package com.aikansh.guide.settings

import org.junit.Assert.assertEquals
import org.junit.Test

class GuideThemeModeTest {
    @Test
    fun `unknown stored theme safely falls back to white`() {
        assertEquals(GuideThemeMode.White, GuideThemeMode.fromStoredName("future_mode"))
        assertEquals(GuideThemeMode.Black, GuideThemeMode.fromStoredName("Black"))
    }
}


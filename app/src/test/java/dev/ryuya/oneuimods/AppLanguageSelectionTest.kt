package dev.ryuya.oneuimods

import org.junit.Assert.assertEquals
import org.junit.Test

class AppLanguageSelectionTest {
    private val tags = listOf("", "en", "ja", "ko", "zh-CN", "zh-TW", "ru", "pt-BR", "id", "tr", "es")

    @Test
    fun emptyLocaleListSelectsSystemLanguage() {
        assertEquals(0, AppLanguageSelection.selectedIndex(tags, ""))
    }

    @Test
    fun selectsEachSupportedLanguage() {
        for (index in 1 until tags.size) {
            assertEquals(tags[index], index, AppLanguageSelection.selectedIndex(tags, tags[index]))
        }
    }

    @Test
    fun acceptsCurrentAndLegacyIndonesianTagsWithOrWithoutRegion() {
        for (tag in listOf("id", "in", "id-ID", "in-ID")) {
            assertEquals(tag, 8, AppLanguageSelection.selectedIndex(tags, tag))
        }
    }

    @Test
    fun usesFirstLocaleAndDistinguishesRegionalChoices() {
        assertEquals(1, AppLanguageSelection.selectedIndex(tags, "en-US,ja"))
        assertEquals(4, AppLanguageSelection.selectedIndex(tags, "zh-Hans-CN"))
        assertEquals(5, AppLanguageSelection.selectedIndex(tags, "zh-Hant-TW,zh-CN"))
    }

    @Test
    fun unsupportedLocalesDoNotSelectSystemLanguage() {
        assertEquals(-1, AppLanguageSelection.selectedIndex(tags, "pt-PT"))
        assertEquals(-1, AppLanguageSelection.selectedIndex(tags, "und"))
    }
}

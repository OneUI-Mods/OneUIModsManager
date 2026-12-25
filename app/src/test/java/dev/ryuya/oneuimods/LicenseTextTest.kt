package dev.ryuya.oneuimods

import java.io.File
import org.json.JSONArray
import org.junit.Assert.*
import org.junit.Test

class LicenseTextTest {
    @Test
    fun kotlinUsesOneSharedApacheTextAndKeepsBothThirdPartyLicenses() {
        val assets = listOf(File("src/main/assets"), File("app/src/main/assets")).first { it.isDirectory }
        fun read(path: String) = File(assets, path).readText()
        val catalog = JSONArray(read("legal/libraries.json"))
        val items = (0 until catalog.length()).map { catalog.getJSONObject(it) }
        val kotlin = items.single { it.getString("id") == "org.jetbrains.kotlin:kotlin-stdlib" }
        assertEquals("2.5.0", kotlin.getString("version"))
        val apache = read("legal/APACHE-2.0.txt")
        val source = read(kotlin.getString("asset"))
        val text = licenseText(kotlin, ::read)
        assertFalse(source.contains("END OF TERMS AND CONDITIONS"))
        assertTrue(text.contains(apache))
        assertEquals(1, text.split("END OF TERMS AND CONDITIONS").size - 1)
        for (notice in listOf("Google Inc.", "Guava Authors", "Stephen Colebourne", "Boost Software License")) {
            assertTrue(text.contains(notice))
        }
        val material = items.single { it.getString("id") == "com.google.android.material:material" }
        assertEquals(apache, licenseText(material, ::read))
    }
}

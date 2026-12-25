package dev.ryuya.oneuimods

import java.io.File
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ReadyStoreTest {
    @get:Rule val directory = TemporaryFolder()
    private val digest = "d".repeat(64)
    private val asset = Release.Asset("release.apk", "https://github.com/Example/file", "sha256:$digest", 4, 234)
    private val release = Release("v3", "", "", "", "", true, asset, null, null, 3, "3")

    private fun ready(file: File) = ReadyStore.Ready(
        file, 3, "", digest, "v3", true, asset.id, asset.url!!, asset.name!!, asset.size,
    )

    @Test
    fun readingMissingOrBlockedFolderDoesNotCreateDirectories() {
        val file = File(directory.root, "updates/release.apk")
        val data = ready(file).encode()
        assertNull(ReadyStore.restore(file, data))
        assertFalse(file.parentFile.exists())
        file.parentFile.writeText("blocked")
        assertNull(ReadyStore.restore(file, data))
        assertThrows(java.io.IOException::class.java) { ReadyStore.createPartial(file.parentFile) }
        assertEquals("blocked", file.parentFile.readText())
    }

    @Test
    fun onlyDownloadCreatesFolderAndEachWorkerOwnsItsPartialFile() {
        val folder = File(directory.root, "updates")
        val first = ReadyStore.createPartial(folder)
        val next = ReadyStore.createPartial(folder)
        assertTrue(first.isFile)
        assertTrue(next.isFile)
        assertNotEquals(first, next)
    }

    @Test
    fun restoreAcceptsEmptyAbsentOrNullVersionButRejectsLegacyMetadata() {
        val file = directory.newFile().apply { writeText("test") }
        val item = ready(file)
        val data = JSONObject(item.encode())
        assertEquals(item, ReadyStore.restore(file, data.toString()))
        data.remove("version")
        assertEquals("", ReadyStore.restore(file, data.toString())!!.version)
        data.put("version", JSONObject.NULL)
        assertEquals("", ReadyStore.restore(file, data.toString())!!.version)
        data.remove("prerelease")
        assertNull(ReadyStore.restore(file, data.toString()))
        file.writeText("truncated")
        assertNull(ReadyStore.restore(file, item.encode()))
    }

    @Test
    fun onlyTheExactCurrentCandidateCanBeInstalled() {
        val item = ready(directory.newFile())
        assertTrue(item.matches(release, true))
        assertFalse(item.matches(release, false))
        assertFalse(item.matches(null, true))
        assertFalse(item.matches(release.copy(preview = false), true))
        assertFalse(item.matches(release.copy(tag = "v4"), true))
        assertFalse(item.matches(release.copy(versionCode = 4), true))
        assertFalse(item.matches(release.copy(apk = asset.copy(id = 235)), true))
        assertFalse(item.matches(release.copy(apk = asset.copy(url = "other")), true))
        assertFalse(item.matches(release.copy(apk = asset.copy(digest = "sha256:" + "a".repeat(64))), true))
        assertTrue(item.copy(prerelease = false).matches(release.copy(preview = false), false))
    }
}

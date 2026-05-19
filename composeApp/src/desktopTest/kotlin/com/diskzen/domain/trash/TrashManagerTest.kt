package com.diskzen.domain.trash

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import java.nio.file.Files
import kotlin.io.path.createTempDirectory
import kotlin.io.path.writeText

class TrashManagerTest {
    @Test
    fun `list supports old metadata without sizeBytes`() {
        val root = createTempDirectory()
        val box = root.resolve("entry-1")
        Files.createDirectory(box)
        box.resolve("payload.txt").writeText("payload")
        box.resolve("meta.json").writeText(
            """
            {
                "id": "entry-1",
                "originalPath": "/tmp/payload.txt",
                "originalName": "payload.txt",
                "deletedAtMs": 10,
                "isDir": false
            }
            """.trimIndent(),
        )

        val entry = TrashManager(root).list().single()

        assertEquals("entry-1", entry.meta.id)
        assertNull(entry.meta.sizeBytes)
    }

    @Test
    fun `moveIn persists known size without walking payload later`() {
        val sourceDir = createTempDirectory()
        val source = sourceDir.resolve("payload.txt")
        source.writeText("payload")
        val trash = TrashManager(createTempDirectory())

        trash.moveIn(source, knownSizeBytes = 123L)

        val entry = trash.list().single()
        assertEquals(123L, entry.meta.sizeBytes)
    }
}

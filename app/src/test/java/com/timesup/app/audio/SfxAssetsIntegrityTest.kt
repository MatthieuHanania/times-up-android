package com.timesup.app.audio

import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SfxAssetsIntegrityTest {

    private val expectedFiles = listOf(
        "sfx_guessed.wav",
        "sfx_passed.wav",
        "sfx_tick.wav",
        "sfx_buzzer.wav",
        "sfx_round_win.wav",
        "sfx_victory.wav",
    )

    private val expectedSampleRate = 22050
    private val expectedChannels = 1
    private val expectedBitsPerSample = 16
    private val expectedAudioFormatPcm = 1
    private val maxCombinedBytes = 250 * 1024L

    private fun resolveRawDir(): File {
        val candidates = listOf(
            File("src/main/res/raw"),
            File("app/src/main/res/raw"),
            File("../app/src/main/res/raw"),
        )
        return candidates.firstOrNull { it.isDirectory }
            ?: candidates.first()
    }

    @Test
    fun allSixSfxWavFilesExistAndMeetFormatConstraints() {
        val rawDir = resolveRawDir()
        assertTrue(
            "Expected raw resource directory to exist at ${rawDir.absolutePath}",
            rawDir.isDirectory,
        )

        var totalBytes = 0L

        expectedFiles.forEach { fileName ->
            val file = File(rawDir, fileName)
            assertTrue("Missing SFX asset: ${file.absolutePath}", file.isFile)

            val bytes = file.readBytes()
            totalBytes += bytes.size
            assertTrue("$fileName is too small to be a valid WAV (${bytes.size} bytes)", bytes.size >= 44)

            val riffHeader = bytes.decodeToString(startIndex = 0, endIndex = 4)
            val waveHeader = bytes.decodeToString(startIndex = 8, endIndex = 12)
            assertEquals("$fileName must start with RIFF", "RIFF", riffHeader)
            assertEquals("$fileName must contain WAVE at offset 8", "WAVE", waveHeader)

            val buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
            val declaredRiffSize = buffer.getInt(4).toLong() and 0xFFFFFFFFL
            assertEquals(
                "$fileName RIFF chunk size mismatch",
                bytes.size.toLong() - 8L,
                declaredRiffSize,
            )

            var offset = 12
            var foundFmt = false
            var dataSize = -1

            while (offset + 8 <= bytes.size) {
                val chunkId = bytes.decodeToString(startIndex = offset, endIndex = offset + 4)
                val chunkSize = buffer.getInt(offset + 4)
                val payloadStart = offset + 8
                assertTrue(
                    "$fileName chunk '$chunkId' has invalid negative size $chunkSize",
                    chunkSize >= 0,
                )
                assertTrue(
                    "$fileName chunk '$chunkId' extends past EOF",
                    payloadStart.toLong() + chunkSize.toLong() <= bytes.size.toLong(),
                )

                when (chunkId) {
                    "fmt " -> {
                        assertTrue("$fileName fmt chunk too small ($chunkSize)", chunkSize >= 16)
                        val audioFormat = buffer.getShort(payloadStart).toInt() and 0xFFFF
                        val channels = buffer.getShort(payloadStart + 2).toInt() and 0xFFFF
                        val sampleRate = buffer.getInt(payloadStart + 4)
                        val byteRate = buffer.getInt(payloadStart + 8)
                        val blockAlign = buffer.getShort(payloadStart + 12).toInt() and 0xFFFF
                        val bitsPerSample = buffer.getShort(payloadStart + 14).toInt() and 0xFFFF

                        assertEquals("$fileName must be PCM format", expectedAudioFormatPcm, audioFormat)
                        assertEquals("$fileName must be mono", expectedChannels, channels)
                        assertEquals("$fileName must be 22050 Hz", expectedSampleRate, sampleRate)
                        assertEquals("$fileName must be 16-bit", expectedBitsPerSample, bitsPerSample)
                        val expectedBlockAlign = expectedChannels * (expectedBitsPerSample / 8)
                        assertEquals("$fileName blockAlign mismatch", expectedBlockAlign, blockAlign)
                        assertEquals(
                            "$fileName byteRate mismatch",
                            expectedSampleRate * expectedBlockAlign,
                            byteRate,
                        )
                        foundFmt = true
                    }

                    "data" -> {
                        dataSize = chunkSize
                    }
                }

                // WAV chunks are padded to even byte boundaries.
                offset = payloadStart + chunkSize + (chunkSize % 2)
            }

            assertTrue("$fileName missing 'fmt ' chunk", foundFmt)
            assertTrue("$fileName must contain non-empty PCM data", dataSize > 0)
            assertEquals("$fileName PCM data must contain whole 16-bit samples", 0, dataSize % 2)
        }

        assertTrue(
            "Combined SFX size ($totalBytes bytes) must be strictly less than $maxCombinedBytes bytes",
            totalBytes < maxCombinedBytes,
        )
    }
}

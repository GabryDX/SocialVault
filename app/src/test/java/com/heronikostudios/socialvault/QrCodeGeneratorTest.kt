package com.heronikostudios.socialvault

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QrCodeGeneratorTest {

    @Test
    fun generateQrMatrix_shortUrl_producesSquareMatrixWithFinderPatterns() {
        val url = "https://x.com"
        val matrix = QrCodeGenerator.generateQrMatrix(url)

        assertNotNull(matrix)
        assertTrue(matrix.isNotEmpty())
        assertEquals(matrix.size, matrix[0].size)

        val size = matrix.size
        // Top-left finder pattern corners
        assertTrue(matrix[0][0])
        assertTrue(matrix[0][6])
        assertTrue(matrix[6][0])
        assertTrue(matrix[6][6])
        // Top-left finder center
        assertTrue(matrix[3][3])

        // Top-right finder pattern corners
        assertTrue(matrix[0][size - 7])
        assertTrue(matrix[0][size - 1])
        assertTrue(matrix[6][size - 7])
        assertTrue(matrix[6][size - 1])

        // Bottom-left finder pattern corners
        assertTrue(matrix[size - 7][0])
        assertTrue(matrix[size - 1][0])
        assertTrue(matrix[size - 7][6])
        assertTrue(matrix[size - 1][6])
    }

    @Test
    fun generateQrMatrix_longUrl_expandsToLargerVersion() {
        val shortUrl = "https://t.co"
        val longUrl = "https://www.youtube.com/watch?v=dQw4w9WgXcQ&feature=share&utm_source=test_tracking_parameter_cleaned"

        val shortMatrix = QrCodeGenerator.generateQrMatrix(shortUrl)
        val longMatrix = QrCodeGenerator.generateQrMatrix(longUrl)

        assertTrue(longMatrix.size >= shortMatrix.size)
        assertTrue(longMatrix.size >= 29)
    }

    @Test
    fun generateQrMatrix_timingPatterns_alternateModules() {
        val matrix = QrCodeGenerator.generateQrMatrix("https://github.com")
        val size = matrix.size

        // Horizontal timing pattern at row 6 between finder patterns
        for (col in 8 until size - 8) {
            val expected = (col % 2 == 0)
            assertEquals("Mismatch at row 6, col $col", expected, matrix[6][col])
        }

        // Vertical timing pattern at col 6 between finder patterns
        for (row in 8 until size - 8) {
            val expected = (row % 2 == 0)
            assertEquals("Mismatch at row $row, col 6", expected, matrix[row][6])
        }
    }
}

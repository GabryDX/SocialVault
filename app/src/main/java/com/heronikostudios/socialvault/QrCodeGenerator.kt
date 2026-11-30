package com.heronikostudios.socialvault

import android.graphics.Bitmap
import android.graphics.Color
import java.io.ByteArrayOutputStream

/**
 * Self-contained, zero-dependency QR Code (ISO/IEC 18004) Generator.
 * Encodes text and URLs into clean Bitmaps with Error Correction Level L.
 */
object QrCodeGenerator {

    private val EXP = IntArray(512)
    private val LOG = IntArray(256)

    init {
        var x = 1
        for (i in 0 until 255) {
            EXP[i] = x
            EXP[i + 255] = x
            LOG[x] = i
            x = x shl 1
            if (x >= 256) {
                x = x xor 0x11D
            }
        }
        LOG[0] = 0
    }

    private fun gfMul(x: Int, y: Int): Int {
        if (x == 0 || y == 0) return 0
        return EXP[LOG[x] + LOG[y]]
    }

    private data class VersionSpec(
        val version: Int,
        val totalCodewords: Int,
        val dataCodewords: Int,
        val ecCodewordsPerBlock: Int,
        val numBlocksGroup1: Int,
        val dataCodewordsBlock1: Int,
        val numBlocksGroup2: Int = 0,
        val dataCodewordsBlock2: Int = 0,
        val alignmentCoords: IntArray = intArrayOf()
    ) {
        val size: Int get() = 17 + 4 * version
        val maxDataBytes: Int get() = dataCodewords - 3 // 4-bit mode + 8-bit count + 4-bit term
    }

    // Capacity table for Error Correction Level L (Versions 1..10)
    private val VERSIONS = listOf(
        VersionSpec(1, 26, 19, 7, 1, 19, alignmentCoords = intArrayOf()),
        VersionSpec(2, 44, 34, 10, 1, 34, alignmentCoords = intArrayOf(6, 18)),
        VersionSpec(3, 70, 55, 15, 1, 55, alignmentCoords = intArrayOf(6, 22)),
        VersionSpec(4, 100, 80, 20, 1, 80, alignmentCoords = intArrayOf(6, 26)),
        VersionSpec(5, 134, 108, 26, 1, 108, alignmentCoords = intArrayOf(6, 30)),
        VersionSpec(6, 172, 136, 18, 2, 68, alignmentCoords = intArrayOf(6, 34)),
        VersionSpec(7, 196, 156, 20, 2, 78, alignmentCoords = intArrayOf(6, 22, 38)),
        VersionSpec(8, 242, 194, 24, 2, 97, alignmentCoords = intArrayOf(6, 24, 42)),
        VersionSpec(9, 292, 232, 30, 2, 116, alignmentCoords = intArrayOf(6, 26, 46)),
        VersionSpec(10, 346, 274, 18, 2, 68, 2, 69, alignmentCoords = intArrayOf(6, 28, 50))
    )

    private fun getGeneratorPoly(degree: Int): IntArray {
        var poly = intArrayOf(1)
        for (i in 0 until degree) {
            val next = IntArray(poly.size + 1)
            val factor = EXP[i]
            for (j in poly.indices) {
                next[j] = next[j] xor poly[j]
                next[j + 1] = next[j + 1] xor gfMul(poly[j], factor)
            }
            poly = next
        }
        return poly
    }

    private fun computeErrorCorrection(data: ByteArray, ecCount: Int): ByteArray {
        val gen = getGeneratorPoly(ecCount)
        val remainder = IntArray(ecCount)
        for (b in data) {
            val factor = (b.toInt() and 0xFF) xor remainder[0]
            for (i in 0 until ecCount - 1) {
                remainder[i] = remainder[i + 1] xor gfMul(gen[i + 1], factor)
            }
            remainder[ecCount - 1] = gfMul(gen[ecCount], factor)
        }
        return ByteArray(ecCount) { remainder[it].toByte() }
    }

    private class BitBuffer {
        val buffer = ByteArrayOutputStream()
        var currentByte = 0
        var bitCount = 0

        fun append(bits: Int, count: Int) {
            for (i in count - 1 downTo 0) {
                val bit = (bits shr i) and 1
                currentByte = (currentByte shl 1) or bit
                bitCount++
                if (bitCount == 8) {
                    buffer.write(currentByte)
                    currentByte = 0
                    bitCount = 0
                }
            }
        }

        fun toByteArray(): ByteArray {
            if (bitCount > 0) {
                buffer.write(currentByte shl (8 - bitCount))
            }
            return buffer.toByteArray()
        }
    }

    private fun encodeData(text: String, spec: VersionSpec): ByteArray {
        val rawBytes = text.toByteArray(Charsets.UTF_8)
        val bitBuffer = BitBuffer()

        // 1. Mode Indicator: 0100 for Byte mode
        bitBuffer.append(0b0100, 4)

        // 2. Character Count Indicator (8 bits for V1-V9, 16 bits for V10)
        val countBits = if (spec.version <= 9) 8 else 16
        bitBuffer.append(rawBytes.size, countBits)

        // 3. Payload
        for (b in rawBytes) {
            bitBuffer.append(b.toInt() and 0xFF, 8)
        }

        // 4. Terminator (up to 4 bits of 0)
        val bitsNeededForTerminator = (spec.dataCodewords * 8) - (bitBuffer.buffer.size() * 8 + bitBuffer.bitCount)
        val termCount = bitsNeededForTerminator.coerceIn(0, 4)
        bitBuffer.append(0, termCount)

        // 5. Pad to byte boundary
        if (bitBuffer.bitCount > 0) {
            bitBuffer.append(0, 8 - bitBuffer.bitCount)
        }

        val dataBytes = bitBuffer.toByteArray().toMutableList()

        // 6. Fill with alternating pad bytes (0xEC and 0x11)
        val pad = intArrayOf(0xEC, 0x11)
        var padIdx = 0
        while (dataBytes.size < spec.dataCodewords) {
            dataBytes.add(pad[padIdx % 2].toByte())
            padIdx++
        }

        // 7. Divide into blocks and compute EC
        val blocks = mutableListOf<ByteArray>()
        val ecBlocks = mutableListOf<ByteArray>()

        var offset = 0
        for (i in 0 until spec.numBlocksGroup1) {
            val slice = dataBytes.subList(offset, offset + spec.dataCodewordsBlock1).toByteArray()
            offset += spec.dataCodewordsBlock1
            blocks.add(slice)
            ecBlocks.add(computeErrorCorrection(slice, spec.ecCodewordsPerBlock))
        }
        for (i in 0 until spec.numBlocksGroup2) {
            val slice = dataBytes.subList(offset, offset + spec.dataCodewordsBlock2).toByteArray()
            offset += spec.dataCodewordsBlock2
            blocks.add(slice)
            ecBlocks.add(computeErrorCorrection(slice, spec.ecCodewordsPerBlock))
        }

        // 8. Interleave data codewords
        val result = ByteArrayOutputStream()
        val maxDataLen = maxOf(spec.dataCodewordsBlock1, spec.dataCodewordsBlock2)
        for (col in 0 until maxDataLen) {
            for (block in blocks) {
                if (col < block.size) {
                    result.write(block[col].toInt() and 0xFF)
                }
            }
        }

        // 9. Interleave EC codewords
        for (col in 0 until spec.ecCodewordsPerBlock) {
            for (ecBlock in ecBlocks) {
                result.write(ecBlock[col].toInt() and 0xFF)
            }
        }

        return result.toByteArray()
    }

    /**
     * Builds QR module matrix (true = dark, false = light).
     */
    fun generateQrMatrix(text: String): Array<BooleanArray> {
        val rawBytes = text.toByteArray(Charsets.UTF_8)
        val spec = VERSIONS.firstOrNull { it.maxDataBytes >= rawBytes.size }
            ?: VERSIONS.last() // Fall back to largest supported version

        val size = spec.size
        val matrix = Array(size) { BooleanArray(size) }
        val reserved = Array(size) { BooleanArray(size) }

        // Place Finder Patterns
        fun placeFinder(r0: Int, c0: Int) {
            for (r in 0 until 7) {
                for (c in 0 until 7) {
                    val isBorder = r == 0 || r == 6 || c == 0 || c == 6
                    val isCenter = (r in 2..4) && (c in 2..4)
                    matrix[r0 + r][c0 + c] = isBorder || isCenter
                    reserved[r0 + r][c0 + c] = true
                }
            }
            // Separator zone
            for (r in -1..7) {
                for (c in -1..7) {
                    val row = r0 + r
                    val col = c0 + c
                    if (row in 0 until size && col in 0 until size) {
                        reserved[row][col] = true
                    }
                }
            }
        }

        placeFinder(0, 0)
        placeFinder(0, size - 7)
        placeFinder(size - 7, 0)

        // Alignment Patterns
        val coords = spec.alignmentCoords
        for (r in coords) {
            for (c in coords) {
                if (reserved[r][c]) continue
                for (dr in -2..2) {
                    for (dc in -2..2) {
                        val isBorder = dr == -2 || dr == 2 || dc == -2 || dc == 2
                        val isCenter = dr == 0 && dc == 0
                        matrix[r + dr][c + dc] = isBorder || isCenter
                        reserved[r + dr][c + dc] = true
                    }
                }
            }
        }

        // Timing Patterns
        for (i in 8 until size - 8) {
            val v = (i % 2 == 0)
            if (!reserved[6][i]) {
                matrix[6][i] = v
                reserved[6][i] = true
            }
            if (!reserved[i][6]) {
                matrix[i][6] = v
                reserved[i][6] = true
            }
        }

        // Dark module
        matrix[4 * spec.version + 9][8] = true
        reserved[4 * spec.version + 9][8] = true

        // Reserve Format Info Area
        for (i in 0..8) {
            reserved[8][i] = true
            reserved[i][8] = true
        }
        for (i in 0 until 8) {
            reserved[8][size - 1 - i] = true
            reserved[size - 1 - i][8] = true
        }

        // Data encoding and placement
        val encodedBytes = encodeData(text, spec)
        var byteIdx = 0
        var bitIdx = 7

        var upward = true
        var col = size - 1
        while (col > 0) {
            if (col == 6) col-- // Skip vertical timing pattern column

            val rows = if (upward) (size - 1 downTo 0) else (0 until size)
            for (row in rows) {
                for (cOffset in 0..1) {
                    val c = col - cOffset
                    if (!reserved[row][c]) {
                        var bit = false
                        if (byteIdx < encodedBytes.size) {
                            bit = ((encodedBytes[byteIdx].toInt() shr bitIdx) and 1) == 1
                            bitIdx--
                            if (bitIdx < 0) {
                                bitIdx = 7
                                byteIdx++
                            }
                        }
                        // Mask Pattern 0: (row + col) % 2 == 0
                        val mask = ((row + c) % 2) == 0
                        matrix[row][c] = bit xor mask
                    }
                }
            }
            upward = !upward
            col -= 2
        }

        // Format information: Level L (01), Mask 0 (000) -> 0b01000 with BCH(15, 5) -> 0x77C4 xor 0x5412 = 0x23D6 (0b010001111010110)
        val formatBits = 0b010001111010110
        for (i in 0..14) {
            val bit = ((formatBits shr (14 - i)) and 1) == 1
            // Horizontal format placement around top-left
            when {
                i <= 5 -> matrix[8][i] = bit
                i == 6 -> matrix[8][7] = bit
                i == 7 -> matrix[8][8] = bit
                i == 8 -> matrix[7][8] = bit
                else -> matrix[14 - i][8] = bit
            }
            // Split placement near corners
            when {
                i < 8 -> matrix[size - 1 - i][8] = bit
                else -> matrix[8][size - 15 + i] = bit
            }
        }

        return matrix
    }

    /**
     * Generates a square Android Bitmap from text.
     */
    fun generateQrBitmap(
        text: String,
        sizePx: Int = 512,
        foregroundColor: Int = Color.BLACK,
        backgroundColor: Int = Color.WHITE
    ): Bitmap {
        val matrix = generateQrMatrix(text)
        val matrixSize = matrix.size
        val quietZone = 4
        val fullSize = matrixSize + quietZone * 2

        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val scale = sizePx.toFloat() / fullSize

        for (y in 0 until sizePx) {
            val modY = (y / scale).toInt() - quietZone
            for (x in 0 until sizePx) {
                val modX = (x / scale).toInt() - quietZone
                val isDark = if (modY in 0 until matrixSize && modX in 0 until matrixSize) {
                    matrix[modY][modX]
                } else {
                    false
                }
                bitmap.setPixel(x, y, if (isDark) foregroundColor else backgroundColor)
            }
        }
        return bitmap
    }
}

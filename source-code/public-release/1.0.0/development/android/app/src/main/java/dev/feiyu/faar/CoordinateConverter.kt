package dev.feiyu.faar

/**
 * Adapted from MobileAgent-Android CoordinateConverter.
 * Copyright (c) 2026 Yixiao Wang. Licensed under the MIT License.
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */
object CoordinateConverter {
    /** Converts a 0..999 normalized point into a valid pixel inside the supplied region. */
    fun normalizedToAbsolute(
        x: Int,
        y: Int,
        screenWidth: Int,
        screenHeight: Int
    ): Pair<Int, Int> {
        require(x in 0..999 && y in 0..999) { "Normalized coordinates must be in 0..999." }
        require(screenWidth > 0 && screenHeight > 0) { "Screen dimensions must be positive." }
        val absoluteX = ((x.toLong() * screenWidth) / 1000L).toInt().coerceIn(0, screenWidth - 1)
        val absoluteY = ((y.toLong() * screenHeight) / 1000L).toInt().coerceIn(0, screenHeight - 1)
        return absoluteX to absoluteY
    }
}

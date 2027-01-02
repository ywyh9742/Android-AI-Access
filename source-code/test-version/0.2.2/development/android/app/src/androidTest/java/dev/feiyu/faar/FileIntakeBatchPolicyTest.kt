package dev.feiyu.faar

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FileIntakeBatchPolicyTest {
    private fun rejects(block: () -> Unit): Boolean = try {
        block()
        false
    } catch (_: IllegalArgumentException) {
        true
    }

    @Test
    fun acceptsMaximumBatchWithinAggregateLimits() {
        FileIntakeReader.validateBatchBounds(
            FileIntakeReader.MAX_BATCH_FILES,
            FileIntakeReader.MAX_BATCH_BYTES.toLong(),
            FileIntakeReader.MAX_BATCH_TEXT_CHARS
        )
    }

    @Test
    fun rejectsTooManyFilesBeforeReadingAnyContent() {
        assertTrue(rejects { FileIntakeReader.validateBatchBounds(FileIntakeReader.MAX_BATCH_FILES + 1, 0L, 0) })
    }

    @Test
    fun rejectsAggregateBytesAndCharacters() {
        assertTrue(rejects { FileIntakeReader.validateBatchBounds(2, FileIntakeReader.MAX_BATCH_BYTES.toLong() + 1L, 1) })
        assertTrue(rejects { FileIntakeReader.validateBatchBounds(2, 1L, FileIntakeReader.MAX_BATCH_TEXT_CHARS + 1) })
    }

    @Test
    fun rejectsEmptyBatch() {
        assertTrue(rejects { FileIntakeReader.validateBatchBounds(0, 0L, 0) })
    }
}

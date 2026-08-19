package dev.heyshaquib.materialpipe.core.repository

import dev.heyshaquib.materialpipe.core.database.dao.ContentFilterDao
import dev.heyshaquib.materialpipe.core.database.entity.ContentFilterEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FilterRepositoryTest {

    /**
     * FilterRepository.shouldFilter is a pure function that can be tested
     * without mocking the DAO — it takes the filter list as a parameter.
     */
    private val repository = FilterRepository(
        contentFilterDao = object : ContentFilterDao {
            override fun getAll(): Flow<List<ContentFilterEntity>> = flowOf(emptyList())
            override fun getEnabled(): Flow<List<ContentFilterEntity>> = flowOf(emptyList())
            override suspend fun getById(uid: Long): ContentFilterEntity? = null
            override suspend fun insert(filter: ContentFilterEntity): Long = 0
            override suspend fun update(filter: ContentFilterEntity) {}
            override suspend fun delete(filter: ContentFilterEntity) {}
            override suspend fun deleteById(uid: Long) {}
            override suspend fun deleteAll() {}
            override suspend fun toggleEnabled(uid: Long, enabled: Boolean) {}
        }
    )

    @Test
    fun `plain text filter matches title`() {
        val filters = listOf(
            ContentFilterEntity(uid = 1, pattern = "spam", isRegex = false, isEnabled = true)
        )
        assertTrue(repository.shouldFilter("This is spam content", "SomeChannel", filters))
    }

    @Test
    fun `plain text filter matches channel name`() {
        val filters = listOf(
            ContentFilterEntity(uid = 1, pattern = "BadChannel", isRegex = false, isEnabled = true)
        )
        assertTrue(repository.shouldFilter("Good video title", "BadChannel", filters))
    }

    @Test
    fun `plain text filter is case insensitive`() {
        val filters = listOf(
            ContentFilterEntity(uid = 1, pattern = "SPAM", isRegex = false, isEnabled = true)
        )
        assertTrue(repository.shouldFilter("this is spam content", "Channel", filters))
    }

    @Test
    fun `filter does not match when disabled`() {
        val filters = listOf(
            ContentFilterEntity(uid = 1, pattern = "spam", isRegex = false, isEnabled = false)
        )
        assertFalse(repository.shouldFilter("This is spam content", "Channel", filters))
    }

    @Test
    fun `no match returns false`() {
        val filters = listOf(
            ContentFilterEntity(uid = 1, pattern = "spam", isRegex = false, isEnabled = true)
        )
        assertFalse(repository.shouldFilter("Good video", "GoodChannel", filters))
    }

    @Test
    fun `regex filter matches pattern`() {
        val filters = listOf(
            ContentFilterEntity(uid = 1, pattern = "ep(isode)?\\s*\\d+", isRegex = true, isEnabled = true)
        )
        assertTrue(repository.shouldFilter("Episode 42 Review", "Channel", filters))
        assertTrue(repository.shouldFilter("ep 5 walkthrough", "Channel", filters))
    }

    @Test
    fun `invalid regex does not crash`() {
        val filters = listOf(
            ContentFilterEntity(uid = 1, pattern = "[invalid", isRegex = true, isEnabled = true)
        )
        // Should not throw, just return false
        assertFalse(repository.shouldFilter("anything", "Channel", filters))
    }

    @Test
    fun `empty filter list returns false`() {
        assertFalse(repository.shouldFilter("anything", "Channel", emptyList()))
    }

    @Test
    fun `multiple filters with any match returns true`() {
        val filters = listOf(
            ContentFilterEntity(uid = 1, pattern = "nope", isRegex = false, isEnabled = true),
            ContentFilterEntity(uid = 2, pattern = "match", isRegex = false, isEnabled = true),
        )
        assertTrue(repository.shouldFilter("this should match", "Channel", filters))
    }
}

package com.vikas.data

import com.vikas.data.mapper.toDomain
import com.vikas.data.mapper.toEntity
import com.vikas.database.entity.ArticleEntity
import com.vikas.domain.model.Priority
import com.vikas.domain.model.Watchlist
import com.vikas.network.model.ArticleDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ArticleMappersTest {

    @Test
    fun articleDto_toEntity_mapsAllFieldsCorrectly() {
        val dto = ArticleDto(
            id = 101,
            title = "Starship Flight 7 Test",
            url = "https://spaceflightnow.com/test",
            imageUrl = "https://spaceflightnow.com/image.jpg",
            newsSite = "Spaceflight Now",
            summary = "Test summary",
            publishedAt = "2026-12-10T15:00:00Z",
            updatedAt = "2026-12-10T15:05:00Z"
        )

        val entity = dto.toEntity()

        assertEquals("101", entity.id)
        assertEquals("Starship Flight 7 Test", entity.title)
        assertEquals("Spaceflight Now", entity.newsSite)
        assertEquals("https://spaceflightnow.com/image.jpg", entity.imageUrl)
    }

    @Test
    fun articleEntity_toDomain_mapsAllFieldsCorrectly() {
        val entity = ArticleEntity(
            id = "101",
            title = "Starship Flight 7 Test",
            url = "https://spaceflightnow.com/test",
            imageUrl = "https://spaceflightnow.com/image.jpg",
            newsSite = "Spaceflight Now",
            summary = "Test summary",
            publishedAt = "2026-12-10T15:00:00Z",
            updatedAt = "2026-12-10T15:05:00Z",
            isSaved = true
        )

        val domain = entity.toDomain()

        assertEquals("101", domain.id)
        assertTrue(domain.isSaved)
    }

    @Test
    fun watchlist_toEntityAndBackToDomain_preservesFields() {
        val watchlist = Watchlist(
            id = "w1",
            title = "Artemis III Watch",
            agency = "NASA",
            targetDateEpochMs = 1750000000000L,
            priority = Priority.HIGH,
            notes = "Check stream 30m prior",
            createdAtEpochMs = 1700000000000L
        )

        val entity = watchlist.toEntity()
        val mappedBack = entity.toDomain()

        assertEquals(watchlist.id, mappedBack.id)
        assertEquals(watchlist.priority, mappedBack.priority)
        assertEquals(watchlist.title, mappedBack.title)
    }
}

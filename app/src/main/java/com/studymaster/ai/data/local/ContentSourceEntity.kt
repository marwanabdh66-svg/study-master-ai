package com.studymaster.ai.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Provenance registry for external educational content.
 * Publicly accessible does not mean licensed for redistribution.
 */
@Entity(
    tableName = "content_sources",
    indices = [Index("countryCode"), Index("sourceType"), Index("rightsStatus")]
)
data class ContentSourceEntity(
    @PrimaryKey val sourceId: String,
    val title: String,
    val canonicalUrl: String,
    val sourceType: String,
    val countryCode: String = "YE",
    val accessedAt: String,
    val publishedAt: String? = null,
    val rightsStatus: String = "link_only",
    val rightsEvidenceUrl: String? = null,
    val notes: String? = null,
    val isActive: Boolean = true,
    val catalogVersion: Long = 1L,
    val updatedAt: Long = System.currentTimeMillis()
)

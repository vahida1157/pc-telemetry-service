package com.vahak.pc.telemetry.repository

import com.vahak.pc.telemetry.domain.BrowserHistory
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

@Repository
interface BrowserHistoryRepository : JpaRepository<BrowserHistory, String> {
    // Client-generated IDs must never overwrite rows belonging to another child.
    @Modifying
    @Query(value = """
        INSERT INTO browser_history (id, child_id, url, title, timestamp)
        VALUES (:id, :childId, :url, :title, :recordedAt)
        ON CONFLICT (id) DO UPDATE SET
            url = EXCLUDED.url,
            title = EXCLUDED.title,
            timestamp = EXCLUDED.timestamp
        WHERE browser_history.child_id = EXCLUDED.child_id
    """, nativeQuery = true)
    fun upsertOwnedHistory(
        @Param("id") id: String,
        @Param("childId") childId: String,
        @Param("url") url: String,
        @Param("title") title: String,
        @Param("recordedAt") recordedAt: Long
    ): Int

    fun findByChildIdAndTimestampBetweenOrderByTimestampDesc(
        childId: String, start: Long, end: Long
    ): List<BrowserHistory>
}
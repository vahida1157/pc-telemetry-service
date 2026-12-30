package com.vahak.pc.telemetry.service

import com.vahak.pc.telemetry.dto.BrowserHistoryDto
import com.vahak.pc.telemetry.repository.BrowserHistoryRepository
import org.springframework.http.HttpStatus
import org.springframework.web.server.ResponseStatusException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class BrowserHistoryService(
    private val historyRepo: BrowserHistoryRepository
) {
    @Transactional
    fun saveHistory(childId: String, historyList: List<BrowserHistoryDto>) {
        historyList.forEach { dto ->
            val affected = historyRepo.upsertOwnedHistory(
                dto.id, childId, dto.url, dto.title, dto.timestamp
            )
            if (affected != 1) {
                throw ResponseStatusException(HttpStatus.FORBIDDEN, "History access denied")
            }
        }
    }

    @Transactional(readOnly = true)
    fun getHistoryForDateRange(childId: String, start: Long, end: Long): List<BrowserHistoryDto> {
        return historyRepo.findByChildIdAndTimestampBetweenOrderByTimestampDesc(childId, start, end).map {
            BrowserHistoryDto(id = it.id, url = it.url, title = it.title, timestamp = it.timestamp)
        }
    }
}
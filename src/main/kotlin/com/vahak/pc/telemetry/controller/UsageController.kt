package com.vahak.pc.telemetry.controller

import com.vahak.pc.telemetry.dto.AppReportResponse
import com.vahak.pc.telemetry.dto.GlobalUsageResponse
import com.vahak.pc.telemetry.dto.UsageSyncPayload
import com.vahak.pc.telemetry.service.UsageReportService
import com.vahak.pc.telemetry.service.UsageSyncService
import com.vahak.pc.telemetry.security.ChildAuthorizationClient
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.time.LocalDate
import java.util.*

@RestController
@RequestMapping("/v1/usage")
class UsageController(
    private val usageSyncService: UsageSyncService,
    private val usageReportService: UsageReportService,
    private val authorization: ChildAuthorizationClient
) {
    @PostMapping("/sync")
    fun syncUsageData(
        @RequestBody payload: UsageSyncPayload,
        @AuthenticationPrincipal jwt: Jwt
    ): ResponseEntity<GlobalUsageResponse> {
        val childIds = buildSet<UUID> {
            payload.activeChildId?.let { add(it) }
            payload.dailyUsages.forEach { add(it.childId) }
            payload.appUsages.forEach { add(it.childId) }
        }
        authorization.requireChildren(jwt, childIds)
        val globalMetrics = usageSyncService.processSyncPayload(payload)
        return ResponseEntity.ok(globalMetrics)
    }

    // 🚀 NEW: The API for the Parent's App
    @GetMapping("/report/{childId}")
    fun getUsageReport(
        @PathVariable childId: UUID,
        @RequestParam("date") date: LocalDate,
        @AuthenticationPrincipal jwt: Jwt
    ): ResponseEntity<AppReportResponse> {
        authorization.requireChild(jwt, childId, "USAGE_REPORTS")
        val report = usageReportService.getDailyReport(childId, date)
        return ResponseEntity.ok(report)
    }
}
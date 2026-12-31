package com.vahak.pc.telemetry.controller

import com.vahak.pc.telemetry.dto.BrowserHistoryDto
import com.vahak.pc.telemetry.service.BrowserHistoryService
import com.vahak.pc.telemetry.security.ChildAuthorizationClient
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.http.ResponseEntity
import java.util.UUID
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/v1/browser")
class BrowserHistoryController(
    private val telemetryService: BrowserHistoryService,
    private val authorization: ChildAuthorizationClient
) {

    @PutMapping("/{childId}/history")
    fun syncBrowserHistory(
        @PathVariable childId: UUID, @RequestBody history: List<BrowserHistoryDto>,
        @AuthenticationPrincipal jwt: Jwt
    ): ResponseEntity<Void> {
        authorization.requireChild(jwt, childId)
        if (history.isNotEmpty()) {
            telemetryService.saveHistory(childId.toString(), history)
        }
        return ResponseEntity.ok().build()
    }

    @GetMapping("/{childId}/history")
    fun getBrowserHistory(
        @PathVariable childId: UUID,
        @RequestParam start: Long,
        @RequestParam end: Long,
        @AuthenticationPrincipal jwt: Jwt
    ): ResponseEntity<List<BrowserHistoryDto>> {
        authorization.requireChild(jwt, childId, "BROWSER_HISTORY")
        val history = telemetryService.getHistoryForDateRange(childId.toString(), start, end)
        return ResponseEntity.ok(history)
    }
}
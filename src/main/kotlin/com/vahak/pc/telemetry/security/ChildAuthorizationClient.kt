package com.vahak.pc.telemetry.security

import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.client.SimpleClientHttpRequestFactory
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.stereotype.Component
import org.springframework.web.client.HttpStatusCodeException
import org.springframework.web.client.RestClientException
import org.springframework.web.client.RestTemplate
import org.springframework.web.client.postForEntity
import org.springframework.web.server.ResponseStatusException
import java.util.*

@Component
class ChildAuthorizationClient(
	@Value($$"${app.identity.base-url:http://identity-service:8080}")
	identityBaseUrl: String
) {
	private val authorizeUrl = identityBaseUrl.trimEnd('/') + "/v1/children/authorize"

	private val restTemplate = RestTemplate(SimpleClientHttpRequestFactory().apply {
		setConnectTimeout(2000)
		setReadTimeout(3000)
	})

	fun requireChild(jwt: Jwt, childId: UUID, requiredCapability: String? = null) =
		requireChildren(jwt, setOf(childId), requiredCapability)

	fun requireChildren(jwt: Jwt, childIds: Collection<UUID>, requiredCapability: String? = null) {
		val uniqueIds = childIds.toSet()
		if (uniqueIds.isEmpty()) return // No child data requested.

		val headers = HttpHeaders().apply {
			setBearerAuth(jwt.tokenValue)
			contentType = MediaType.APPLICATION_JSON
		}
		val body = mutableMapOf<String, Any>("childIds" to uniqueIds)
		requiredCapability?.let { body["requiredCapability"] = it }
		val request = HttpEntity(body, headers)

		val status = try {
			restTemplate.postForEntity<Void>(authorizeUrl, request).statusCode
		} catch (ex: HttpStatusCodeException) {
			when (ex.statusCode.value()) {
				401 -> throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid or revoked session")
				403 -> throw ResponseStatusException(HttpStatus.FORBIDDEN, "Child access denied")
				else -> throw unavailable()
			}
		} catch (_: RestClientException) {
			throw unavailable()
		}

		if (status.value() != 204) throw unavailable()
	}

	private fun unavailable() = ResponseStatusException(
		HttpStatus.SERVICE_UNAVAILABLE, "Child authorization temporarily unavailable"
	)
}

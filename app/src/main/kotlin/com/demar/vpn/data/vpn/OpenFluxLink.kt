package com.demar.vpn.data.vpn

import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.util.Base64
import java.util.zip.Inflater
import java.util.zip.InflaterInputStream

/** Decoded openflux://v1 share link (Yandex Telemost / Boards carrier). */
data class OpenFluxLinkConfig(
  val secret: String,
  /** Carrier document/conference URL. */
  val boardsUrl: String,
  val transport: String,
)

object OpenFluxLink {
  private const val PREFIX = "openflux://v1/"
  private const val MAX_PAYLOAD = 16 * 1024
  private val KNOWN = setOf("telemost", "boards", "yandex", "vyandex", "mailru")

  fun decode(link: String): OpenFluxLinkConfig {
    val trimmed = link.trim()
    require(trimmed.startsWith(PREFIX)) { "not an openflux://v1 link" }
    val body = normalizeBody(trimmed.removePrefix(PREFIX))
    val packed = Base64.getUrlDecoder().decode(padBase64(body))
    val raw = inflateRaw(packed)
    require(raw.size <= MAX_PAYLOAD) { "link payload too large" }
    val json = JSONObject(String(raw, Charsets.UTF_8))
    val secret = json.optString("secret").trim()
    require(secret.length >= 16) { "short secret" }
    val transports = json.optJSONArray("transports")
      ?: throw IllegalArgumentException("no transports")
    var transport = ""
    var url = ""
    for (i in 0 until transports.length()) {
      val t = transports.optJSONObject(i) ?: continue
      val type = t.optString("type").trim()
      val u = t.optString("url").trim()
      if (type.isEmpty() || u.isEmpty()) continue
      if (KNOWN.contains(type) || transport.isEmpty()) {
        transport = type
        url = u
        if (KNOWN.contains(type)) break
      }
    }
    if (url.isEmpty()) url = json.optString("context").trim()
    if (transport.isEmpty()) {
      transport = when {
        url.contains("telemost.yandex", ignoreCase = true) -> "telemost"
        url.contains("boards.yandex", ignoreCase = true) -> "boards"
        else -> "telemost"
      }
    }
    require(url.isNotEmpty()) { "carrier url missing" }
    return OpenFluxLinkConfig(secret = secret, boardsUrl = url, transport = transport)
  }

  private fun normalizeBody(b: String): String =
    b.filterNot { it in " \t\r\n\u00a0\u200b" }
      .replace('+', '-')
      .replace('/', '_')
      .trimEnd('=')

  private fun padBase64(s: String): String {
    val rem = s.length % 4
    return if (rem == 0) s else s + "=".repeat(4 - rem)
  }

  private fun inflateRaw(packed: ByteArray): ByteArray {
    val inflater = Inflater(true)
    return InflaterInputStream(ByteArrayInputStream(packed), inflater).use { it.readBytes() }
  }
}

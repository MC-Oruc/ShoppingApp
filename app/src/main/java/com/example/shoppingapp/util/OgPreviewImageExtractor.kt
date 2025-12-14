package com.example.shoppingapp.util

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.parser.Parser
import java.net.URI

object OgPreviewImageExtractor {

    /** Fetches the page and extracts a best-effort preview image URL (OG/Twitter/LD+JSON fallbacks). */
    suspend fun fetchPreviewImageUrl(pageUrl: String): String? = withContext(Dispatchers.IO) {
        val normalized = pageUrl.trim()
        if (normalized.isEmpty()) return@withContext null

        val scheme = runCatching { URI(normalized).scheme?.lowercase() }.getOrNull()
        if (scheme != "http" && scheme != "https") return@withContext null

        runCatching {
            val doc = Jsoup
                .connect(normalized)
                .userAgent(
                    "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/122.0.0.0 Mobile Safari/537.36"
                )
                .referrer("https://www.google.com")
                .followRedirects(true)
                .timeout(12_000)
                .get()

            extractPreviewImageUrl(doc)
        }.getOrNull()
    }

    /** Pure extraction logic; safe to unit test without network. */
    fun extractPreviewImageUrl(doc: Document): String? {
        val baseUrl = doc.location().ifBlank { doc.baseUri() }

        // 1) Open Graph
        firstMetaContent(doc, "meta[property=og:image:secure_url]")?.let { return resolveUrl(baseUrl, it) }
        firstMetaContent(doc, "meta[property=og:image]")?.let { return resolveUrl(baseUrl, it) }

        // 2) Twitter cards
        firstMetaContent(doc, "meta[name=twitter:image]")?.let { return resolveUrl(baseUrl, it) }
        firstMetaContent(doc, "meta[name=twitter:image:src]")?.let { return resolveUrl(baseUrl, it) }

        // 3) Legacy
        doc.selectFirst("link[rel=image_src]")
            ?.attr("href")
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?.let { return resolveUrl(baseUrl, it) }

        // 4) JSON-LD (best effort)
        extractFromJsonLd(doc, baseUrl)?.let { return it }

        return null
    }

    /** Convenience for tests (single). */
    fun extractPreviewImageUrlFromHtml(html: String, baseUrl: String): String? {
        val doc = Jsoup.parse(html, baseUrl)
        // Jsoup.parse doesn't always set location() to baseUrl, so we force baseUri.
        doc.setBaseUri(baseUrl)
        return extractPreviewImageUrl(doc)
    }

    private fun firstMetaContent(doc: Document, cssQuery: String): String? {
        return doc.selectFirst(cssQuery)
            ?.attr("content")
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
    }

    private fun resolveUrl(baseUrl: String, candidate: String): String? {
        val trimmed = candidate.trim()
        if (trimmed.isEmpty()) return null
        if (trimmed.startsWith("data:", ignoreCase = true)) return null

        return runCatching {
            // URI.resolve handles relative paths; if candidate is absolute it stays as-is.
            val base = URI(baseUrl)
            base.resolve(trimmed).toString()
        }.getOrElse {
            // Fallback: if base is somehow broken, keep the candidate as-is.
            trimmed
        }
    }

    private fun extractFromJsonLd(doc: Document, baseUrl: String): String? {
        val scripts = doc.select("script[type=application/ld+json]")
        for (el in scripts) {
            val raw = sequenceOf(
                el.data().trim(),
                el.html().trim(),
                // Some Jsoup versions expose script content more reliably via dataNodes.
                el.dataNodes().joinToString(separator = "") { it.wholeData }.trim(),
                el.wholeText().trim()
            ).firstOrNull { it.isNotEmpty() } ?: ""
            if (raw.isEmpty()) continue

            // Be tolerant of leading CDATA wrappers / comments / junk.
            val trimmed = raw.trim()
            val firstJsonStart = trimmed.indexOfFirst { it == '{' || it == '[' }
            if (firstJsonStart == -1) continue
            val jsonText = Parser.unescapeEntities(trimmed.substring(firstJsonStart).trim(), false)

            // Some pages embed arrays; others embed objects.
            val candidate: String? = runCatching {
                when {
                    jsonText.startsWith("[") -> extractImagesFromJsonLdArray(JSONArray(jsonText)).firstOrNull()
                    jsonText.startsWith("{") -> extractImagesFromJsonLdObject(JSONObject(jsonText)).firstOrNull()
                    else -> null
                }
            }.getOrNull()

            val regexCandidate = extractFirstImageFromJsonLdWithRegex(jsonText)
            val best = candidate ?: regexCandidate
            if (!best.isNullOrBlank()) return resolveUrl(baseUrl, best)
        }
        return null
    }

    private fun extractFirstImageFromJsonLdWithRegex(jsonText: String): String? {
        // Best-effort fallback for messy JSON-LD blobs. Handles common shapes:
        // 1) "image": "..."
        // 2) "image": ["...", ...]
        // 3) "image": {"url": "..."}
        val opts = setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)

        // image: "..."
        Regex("\\\"image\\\"\\s*:\\s*\\\"(.*?)\\\"", opts)
            .find(jsonText)
            ?.groupValues
            ?.getOrNull(1)
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?.let { return it }

        // image: { url: "..." }
        Regex("\\\"image\\\"\\s*:\\s*\\{.*?\\\"url\\\"\\s*:\\s*\\\"(.*?)\\\"", opts)
            .find(jsonText)
            ?.groupValues
            ?.getOrNull(1)
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?.let { return it }

        // image: ["...", "...", ...] -> return first quoted item inside the bracket
        val bracketInside = Regex("\\\"image\\\"\\s*:\\s*\\[(.*?)]", opts)
            .find(jsonText)
            ?.groupValues
            ?.getOrNull(1)
            ?: return null

        return Regex("\\\"(.*?)\\\"", opts)
            .find(bracketInside)
            ?.groupValues
            ?.getOrNull(1)
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
    }

    private fun extractImagesFromJsonLdArray(arr: JSONArray): List<String> {
        val results = LinkedHashSet<String>()
        for (i in 0 until arr.length()) {
            val value = arr.opt(i)
            when (value) {
                is JSONObject -> results.addAll(extractImagesFromJsonLdObject(value))
                is JSONArray -> results.addAll(extractImagesFromJsonLdArray(value))
            }
        }
        return results.toList()
    }

    private fun extractImagesFromJsonLdObject(obj: JSONObject): List<String> {
        val results = LinkedHashSet<String>()

        // Try common shapes: { image: "..." } or { image: ["...", ...] }
        if (obj.has("image") && !obj.isNull("image")) {
            val imageAny = obj.opt("image")
            when (imageAny) {
                is String -> imageAny.trim().ifEmpty { null }?.let { results.add(it) }
                is JSONArray -> {
                    for (i in 0 until imageAny.length()) {
                        val s = imageAny.optString(i).trim()
                        if (s.isNotEmpty()) results.add(s)
                    }
                }
                is JSONObject -> {
                    // Sometimes { image: { url: "..." } }
                    val url = imageAny.optString("url").trim()
                    if (url.isNotEmpty()) results.add(url)
                }
            }
        }

        // Walk @graph if present
        if (obj.has("@graph") && !obj.isNull("@graph")) {
            val graph = obj.opt("@graph")
            if (graph is JSONArray) {
                results.addAll(extractImagesFromJsonLdArray(graph))
            }
        }

        // Some sites nest the Product under "mainEntity" etc.
        val keys = obj.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val value = obj.opt(key)
            when (value) {
                is JSONObject -> results.addAll(extractImagesFromJsonLdObject(value))
                is JSONArray -> results.addAll(extractImagesFromJsonLdArray(value))
            }
        }

        return results.toList()
    }
}

package com.andikatp.devkit.features.tools

import java.net.URLDecoder
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID
import kotlin.io.encoding.Base64
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement

private val pretty = Json { prettyPrint = true }

internal enum class LocalTool(
    val title: String, val summary: String, val example: String, val primary: String, val secondary: String
) {
    DENSITY("DP ↔ PX", "Convert using this display’s density", "24", "DP → PX", "PX → DP"),
    JSON("JSON formatter", "Validate, format or minify JSON", """{"app":"DevKit","free":true}""", "FORMAT", "MINIFY"),
    BASE64("Base64", "Encode or decode UTF-8 text", "DevKit", "ENCODE", "DECODE"),
    URL("URL component", "Escape or decode a single parameter", "DevKit + Android", "ENCODE", "DECODE"),
    TIME("Unix timestamp", "Seconds or milliseconds to UTC and local time", "1700000000", "SECONDS", "MILLIS"),
    UUIDS("UUID generator", "Generate a random version 4 identifier", "", "GENERATE", "");

    fun transform(input: String, reverse: Boolean, density: Float): String {
        require(input.length <= 32768) { "Input exceeds 32,768 characters." }
        return when (this) {
            DENSITY -> {
                val value = input.trim().toDoubleOrNull()
                require(value != null && value.isFinite()) { "Enter a number." }
                val converted = if (reverse) value / density else value * density
                require(converted.isFinite()) { "Number is too large." }
                String.format(Locale.US, "%.4f", converted).trimEnd('0').trimEnd('.') +
                    if (reverse) " dp" else " px"
            }
            JSON -> {
                var depth = 0
                var quoted = false
                var escape = false
                for (char in input) {
                    when {
                        escape -> escape = false
                        quoted && char == '\\' -> escape = true
                        char == '"' -> quoted = !quoted
                        !quoted && char in "[{" -> require(++depth <= 64) { "JSON nesting exceeds 64 levels." }
                        !quoted && char in "]}" -> depth--
                    }
                }
                val element = Json.parseToJsonElement(input)
                if (reverse) element.toString() else pretty.encodeToString(JsonElement.serializer(), element)
            }
            BASE64 -> if (reverse) Base64.decode(input.filterNot { it.isWhitespace() }).decodeToString(throwOnInvalidSequence = true)
                else Base64.encode(input.encodeToByteArray())
            URL -> if (reverse) URLDecoder.decode(input.replace("+", "%2B"), "UTF-8")
                else URLEncoder.encode(input, "UTF-8").replace("+", "%20").replace("*", "%2A").replace("%7E", "~")
            TIME -> {
                val epoch = input.trim().toLongOrNull() ?: error("Enter a whole Unix timestamp.")
                val date = Date(if (reverse) epoch else Math.multiplyExact(epoch, 1000L))
                val format = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS z", Locale.US)
                val local = format.format(date)
                format.timeZone = TimeZone.getTimeZone("UTC")
                format.format(date) + "\n" + local
            }
            UUIDS -> UUID.randomUUID().toString()
        }
    }
}

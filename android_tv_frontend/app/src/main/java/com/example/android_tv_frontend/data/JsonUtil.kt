package com.example.android_tv_frontend.data

import com.example.android_tv_frontend.model.Note

/**
 * Very small JSON-like encoder/decoder for a list of Note objects to avoid adding new dependencies.
 * This is NOT a general JSON parser, but sufficient for our simple persistence needs.
 */
object JsonUtil {
    // PUBLIC_INTERFACE
    fun encodeNotes(notes: List<Note>): String {
        /**
         * Encode notes list into a simple JSON-like array of objects.
         * Escapes quotes and newlines in strings minimally.
         */
        val esc: (String) -> String = { s ->
            s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
        }
        val items = notes.joinToString(separator = ",") { n ->
            """{"id":"${esc(n.id)}","title":"${esc(n.title)}","content":"${esc(n.content)}","createdAt":${n.createdAt},"updatedAt":${n.updatedAt}}"""
        }
        return "[$items]"
    }

    // PUBLIC_INTERFACE
    fun decodeNotes(text: String): List<Note> {
        /**
         * Decode the simple array produced by encodeNotes back to objects.
         * If parsing fails, returns empty list.
         */
        if (text.isBlank()) return emptyList()
        val trimmed = text.trim()
        if (trimmed.length < 2 || trimmed.first() != '[' || trimmed.last() != ']') return emptyList()
        val body = trimmed.substring(1, trimmed.length - 1).trim()
        if (body.isBlank()) return emptyList()

        val items = splitTopLevelObjects(body)
        val result = mutableListOf<Note>()
        for (obj in items) {
            parseObject(obj)?.let { result.add(it) }
        }
        return result
    }

    private fun splitTopLevelObjects(s: String): List<String> {
        val list = mutableListOf<String>()
        var depth = 0
        var start = 0
        for (i in s.indices) {
            val c = s[i]
            if (c == '{') depth++
            if (c == '}') {
                depth--
                if (depth == 0) {
                    list.add(s.substring(start, i + 1))
                    // skip comma after object if present
                    var j = i + 1
                    while (j < s.length && s[j].isWhitespace()) j++
                    if (j < s.length && s[j] == ',') {
                        j++
                    }
                    start = j
                }
            }
        }
        return list.filter { it.isNotBlank() }
    }

    private fun unescape(s: String): String {
        val sb = StringBuilder()
        var i = 0
        while (i < s.length) {
            val c = s[i]
            if (c == '\\' && i + 1 < s.length) {
                val n = s[i + 1]
                when (n) {
                    '\\' -> { sb.append('\\'); i++ }
                    '"' -> { sb.append('"'); i++ }
                    'n' -> { sb.append('\n'); i++ }
                    else -> sb.append(n)
                }
            } else {
                sb.append(c)
            }
            i++
        }
        return sb.toString()
    }

    private fun parseObject(obj: String): Note? {
        // Very small key/value extraction for our known keys
        fun getString(key: String): String? {
            val pattern = """"$key"\s*:\s*"(.*?)"""".toRegex()
            val m = pattern.find(obj) ?: return null
            return unescape(m.groupValues[1])
        }
        fun getLong(key: String): Long? {
            val pattern = """"$key"\s*:\s*([0-9]+)""".toRegex()
            val m = pattern.find(obj) ?: return null
            return m.groupValues[1].toLongOrNull()
        }
        val id = getString("id") ?: return null
        val title = getString("title") ?: ""
        val content = getString("content") ?: ""
        val createdAt = getLong("createdAt") ?: System.currentTimeMillis()
        val updatedAt = getLong("updatedAt") ?: createdAt
        return com.example.android_tv_frontend.model.Note(
            id = id,
            title = title,
            content = content,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }
}

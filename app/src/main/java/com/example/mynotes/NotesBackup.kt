package com.example.mynotes

import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/** Notes export/import format: {"format":"mynotes","version":1,"notes":[{"title","body","updatedAt"}]}. */
internal object NotesBackup {
    private const val FORMAT = "mynotes"
    private const val VERSION = 1

    fun toJson(notes: List<Note>): String {
        val items = JSONArray()
        notes.forEach { note ->
            items.put(
                JSONObject()
                    .put("title", note.title)
                    .put("body", note.body)
                    .put("updatedAt", note.updatedAt),
            )
        }
        return JSONObject()
            .put("format", FORMAT)
            .put("version", VERSION)
            .put("exportedAt", System.currentTimeMillis())
            .put("notes", items)
            .toString(2)
    }

    /** Returns notes without ids; throws [JSONException] when the file is not a My Notes export. */
    fun fromJson(json: String): List<Note> {
        val root = JSONObject(json)
        if (root.optString("format") != FORMAT) throw JSONException("Not a My Notes export")
        val version = root.optInt("version")
        if (version < 1 || version > VERSION) throw JSONException("Unsupported export version $version")
        val items = root.getJSONArray("notes")
        return List(items.length()) { index ->
            val item = items.getJSONObject(index)
            Note(
                id = 0,
                title = item.optString("title"),
                body = item.optString("body"),
                updatedAt = item.optLong("updatedAt", System.currentTimeMillis()),
            )
        }
    }
}

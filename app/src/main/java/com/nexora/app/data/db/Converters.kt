package com.nexora.app.data.db

import androidx.room.TypeConverter
import org.json.JSONArray
import org.json.JSONObject

class Converters {
    @TypeConverter
    fun fromChecklist(items: List<ChecklistItem>?): String {
        val list = items ?: emptyList()
        val array = JSONArray()
        list.forEach {
            array.put(JSONObject().put("text", it.text).put("done", it.done))
        }
        return array.toString()
    }

    @TypeConverter
    fun toChecklist(raw: String?): List<ChecklistItem> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { i ->
                val obj = array.optJSONObject(i) ?: return@mapNotNull null
                ChecklistItem(obj.optString("text"), obj.optBoolean("done"))
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
}

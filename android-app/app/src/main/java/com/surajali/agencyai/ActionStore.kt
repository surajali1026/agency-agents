package com.surajali.agencyai

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class ActionProposal(
    val id: String = UUID.randomUUID().toString(),
    val path: String,
    val content: String,
    val commitMessage: String,
    val status: String = "PENDING",
    val result: String = ""
)

class ActionStore(context: Context) {
    private val prefs = context.getSharedPreferences("agency_action_queue", Context.MODE_PRIVATE)

    fun load(): List<ActionProposal> = try {
        val array = JSONArray(prefs.getString("items", "[]"))
        (0 until array.length()).map { index ->
            val item = array.getJSONObject(index)
            ActionProposal(
                id = item.optString("id"),
                path = item.optString("path"),
                content = item.optString("content"),
                commitMessage = item.optString("commitMessage"),
                status = item.optString("status", "PENDING"),
                result = item.optString("result")
            )
        }
    } catch (_: Exception) {
        emptyList()
    }

    fun save(items: List<ActionProposal>) {
        val array = JSONArray()
        items.forEach { item ->
            array.put(JSONObject().apply {
                put("id", item.id)
                put("path", item.path)
                put("content", item.content)
                put("commitMessage", item.commitMessage)
                put("status", item.status)
                put("result", item.result)
            })
        }
        prefs.edit().putString("items", array.toString()).apply()
    }
}

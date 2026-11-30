package com.surajali.agencyai

import android.util.Base64
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

private class GitHubHttpException(val code: Int, message: String) : IOException(message)

object GitHubApi {
    private const val API = "https://api.github.com"

    private fun request(token: String, method: String, path: String, body: JSONObject? = null): JSONObject {
        val connection = (URL("$API$path").openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 15000
            readTimeout = 25000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
            setRequestProperty("User-Agent", "Agency-AI-Team-Android")
            if (token.isNotBlank()) setRequestProperty("Authorization", "Bearer $token")
            if (body != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
            }
        }
        if (body != null) {
            connection.outputStream.use { it.write(body.toString().toByteArray(StandardCharsets.UTF_8)) }
        }
        val code = connection.responseCode
        val stream = if (code in 200..299) connection.inputStream else connection.errorStream
        val text = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
        connection.disconnect()
        val json = try { if (text.isBlank()) JSONObject() else JSONObject(text) } catch (_: Exception) { JSONObject() }
        if (code !in 200..299) {
            throw GitHubHttpException(code, json.optString("message", "GitHub request failed ($code)"))
        }
        return json
    }

    fun testToken(token: String): String {
        require(token.isNotBlank()) { "GitHub token সেটিংসে যোগ করো।" }
        val user = request(token, "GET", "/user")
        return "GitHub connected: @${user.optString("login")}"
    }

    fun repositoryInfo(repo: String, token: String): String {
        require(repo.matches(Regex("[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+"))) { "owner/repository ফরম্যাট দাও।" }
        val json = request(token, "GET", "/repos/$repo")
        return "Repository: ${json.optString("full_name")}\nDefault branch: ${json.optString("default_branch")}\nVisibility: ${if (json.optBoolean("private")) "Private" else "Public"}"
    }

    /**
     * An approved proposal is committed to a new branch, never directly to the
     * repository's default branch. The function then opens a pull request.
     */
    fun applyApprovedProposal(token: String, repo: String, proposal: ActionProposal): String {
        require(token.isNotBlank()) { "GitHub token সেটিংসে যোগ করো।" }
        require(repo.matches(Regex("[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+"))) { "owner/repository ফরম্যাট দাও।" }
        val pathParts = proposal.path.split("/")
        require(
            proposal.path.isNotBlank() &&
                !proposal.path.startsWith("/") &&
                !pathParts.contains("..") &&
                pathParts.none { it == ".env" || it.startsWith(".env.") } &&
                !proposal.path.startsWith(".github/workflows/")
        ) {
            "AI প্রস্তাবিত file path নিরাপদ নয় বা এই app থেকে পরিবর্তনের অনুমতি নেই।"
        }
        require(proposal.content.isNotBlank() && proposal.content.length <= 180000) {
            "প্রস্তাবিত file content খালি বা অনুমোদিত সীমার চেয়ে বড়।"
        }

        val repoInfo = request(token, "GET", "/repos/$repo")
        val base = repoInfo.optString("default_branch").ifBlank { "main" }
        val baseRef = request(token, "GET", "/repos/$repo/git/ref/heads/${encode(base)}")
        val baseSha = baseRef.getJSONObject("object").getString("sha")
        val branch = "ai-team/${System.currentTimeMillis()}"

        request(token, "POST", "/repos/$repo/git/refs", JSONObject().apply {
            put("ref", "refs/heads/$branch")
            put("sha", baseSha)
        })

        val path = proposal.path.split("/").joinToString("/") { encode(it) }
        val contentsPath = "/repos/$repo/contents/$path"
        val existingSha = try {
            request(token, "GET", "$contentsPath?ref=${encode(base)}").optString("sha").takeIf { it.isNotBlank() }
        } catch (error: GitHubHttpException) {
            if (error.code == 404) null else throw error
        }

        val payload = JSONObject().apply {
            put("message", proposal.commitMessage.ifBlank { "AI Team: update ${proposal.path}" })
            put("content", Base64.encodeToString(proposal.content.toByteArray(StandardCharsets.UTF_8), Base64.NO_WRAP))
            put("branch", branch)
            if (existingSha != null) put("sha", existingSha)
        }
        request(token, "PUT", contentsPath, payload)

        val pull = request(token, "POST", "/repos/$repo/pulls", JSONObject().apply {
            put("title", "AI Team proposal: ${proposal.path}")
            put("head", branch)
            put("base", base)
            put("body", "This change was prepared by Agency AI Team and committed to a separate branch after explicit approval in the Android app.\n\nFile: ${proposal.path}\n\nPlease review before merging.")
        })
        return "Pull request created: ${pull.optString("html_url")}"
    }

    private fun encode(value: String): String =
        URLEncoder.encode(value, StandardCharsets.UTF_8.toString()).replace("+", "%20")
}

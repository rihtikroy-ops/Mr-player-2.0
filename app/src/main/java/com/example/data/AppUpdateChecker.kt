package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

sealed class UpdateCheckState {
    data object Idle : UpdateCheckState()
    data object Checking : UpdateCheckState()
    data class UpToDate(
        val currentVersion: String,
        val latestTag: String? = null,
        val releasePageUrl: String? = null
    ) : UpdateCheckState()

    data class UpdateAvailable(
        val currentVersion: String,
        val latestTag: String,
        val title: String,
        val changelog: String,
        val publishedAt: String,
        val downloadUrl: String,
        val releasePageUrl: String,
        val isDirectApk: Boolean
    ) : UpdateCheckState()

    data class LiveAppReady(
        val currentVersion: String,
        val appUrl: String,
        val message: String
    ) : UpdateCheckState()

    data class Error(val message: String) : UpdateCheckState()
}

object AppUpdateChecker {

    const val DEFAULT_APP_UPDATE_URL =
        "https://ais-pre-v6w2wdn63e6kob3l3xm5pv-727876561245.asia-southeast1.run.app"

    private val repoRegex = Regex("^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$")

    fun normalizeRepo(raw: String): String {
        val trimmed = raw.trim()
            .removePrefix("https://github.com/")
            .removePrefix("http://github.com/")
            .removePrefix("github.com/")
            .removeSuffix(".git")
            .trim('/')
        return trimmed
    }

    fun isValidRepo(repo: String): Boolean = repoRegex.matches(repo)

    suspend fun checkLatestRelease(
        rawRepo: String,
        currentVersionName: String
    ): UpdateCheckState = withContext(Dispatchers.IO) {
        val repo = normalizeRepo(rawRepo)
        if (!isValidRepo(repo)) {
            return@withContext UpdateCheckState.Error(
                "Enter your GitHub repository as owner/repo (or paste its GitHub URL)."
            )
        }

        val apiUrl = "https://api.github.com/repos/$repo/releases/latest"
        var connection: HttpURLConnection? = null
        try {
            connection = (URL(apiUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 10_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "MrPlayer2/$currentVersionName")
            }

            val code = connection.responseCode
            when (code) {
                HttpURLConnection.HTTP_OK -> {
                    val body = BufferedReader(InputStreamReader(connection.inputStream)).use {
                        it.readText()
                    }
                    parseReleaseResponse(body, currentVersionName)
                }

                HttpURLConnection.HTTP_NOT_FOUND -> {
                    UpdateCheckState.Error(
                        "No published GitHub release found for $repo yet. Push a release with an APK to enable updates."
                    )
                }

                HttpURLConnection.HTTP_FORBIDDEN -> {
                    UpdateCheckState.Error(
                        "GitHub API rate limit reached. Please try again in a few minutes."
                    )
                }

                else -> {
                    UpdateCheckState.Error("Update server returned HTTP $code.")
                }
            }
        } catch (e: Exception) {
            val detail = e.localizedMessage?.takeIf { it.isNotBlank() } ?: "Check your internet connection."
            UpdateCheckState.Error("Unable to check updates: $detail")
        } finally {
            connection?.disconnect()
        }
    }

    private fun parseReleaseResponse(jsonText: String, currentVersionName: String): UpdateCheckState {
        val root = JSONObject(jsonText)
        val tagName = root.optString("tag_name").trim()
        if (tagName.isBlank()) {
            return UpdateCheckState.Error("Latest release is missing a version tag.")
        }

        val title = root.optString("name").trim().ifBlank { "Mr Player 2.0 $tagName" }
        val body = root.optString("body").trim()
            .ifBlank { "Includes the latest fixes and improvements." }
        val publishedRaw = root.optString("published_at").trim()
        val publishedDate = publishedRaw.substringBefore('T').ifBlank { "" }
        val htmlUrl = root.optString("html_url").trim()

        val apkUrl = findApkDownloadUrl(root.optJSONArray("assets"))
        val safeDownloadUrl = apkUrl ?: htmlUrl
        if (safeDownloadUrl.isBlank() ||
            (!safeDownloadUrl.startsWith("https://") && !safeDownloadUrl.startsWith("http://"))
        ) {
            return UpdateCheckState.Error("Release does not contain a valid download link.")
        }

        return if (isNewerVersion(tagName, currentVersionName)) {
            UpdateCheckState.UpdateAvailable(
                currentVersion = currentVersionName,
                latestTag = tagName,
                title = title,
                changelog = body,
                publishedAt = publishedDate,
                downloadUrl = safeDownloadUrl,
                releasePageUrl = htmlUrl.ifBlank { safeDownloadUrl },
                isDirectApk = apkUrl != null
            )
        } else {
            UpdateCheckState.UpToDate(
                currentVersion = currentVersionName,
                latestTag = tagName,
                releasePageUrl = htmlUrl.takeIf { it.startsWith("https://") || it.startsWith("http://") }
            )
        }
    }

    private fun findApkDownloadUrl(assets: JSONArray?): String? {
        if (assets == null) return null
        for (i in 0 until assets.length()) {
            val asset = assets.optJSONObject(i) ?: continue
            val name = asset.optString("name").lowercase()
            val url = asset.optString("browser_download_url").trim()
            if (name.endsWith(".apk") && url.startsWith("https://")) {
                return url
            }
        }
        return null
    }

    /**
     * Compares version strings like "v1.2.0" vs "1.0".
     * Returns true strictly when remoteVersion > currentVersion.
     */
    fun isNewerVersion(remoteTag: String, currentVersion: String): Boolean {
        val remoteParts = extractNumericSegments(remoteTag)
        val currentParts = extractNumericSegments(currentVersion)
        if (remoteParts.isEmpty()) return false
        val maxLen = maxOf(remoteParts.size, currentParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (r > c) return true
            if (r < c) return false
        }
        return false
    }

    private fun extractNumericSegments(raw: String): List<Int> {
        val cleaned = raw.trim()
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore('-')
            .substringBefore('+')
        return cleaned.split('.')
            .mapNotNull { segment ->
                segment.filter { it.isDigit() }.toIntOrNull()
            }
    }
}

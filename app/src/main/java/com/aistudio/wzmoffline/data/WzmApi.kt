package com.aistudio.wzmoffline.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class WzmApi(private val prefs: PrefsStore) {

    private fun openConn(path: String, method: String = "GET"): HttpURLConnection {
        val url = URL(if (path.startsWith("http")) path else "${AppConstants.API_BASE}$path")
        return (url.openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 8000
            readTimeout = 10000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("X-WZM-Lang", if (prefs.isZh) "zh" else "en")
            val tok = prefs.authToken
            if (tok.isNotEmpty()) {
                setRequestProperty("Authorization", "Bearer $tok")
            }
        }
    }

    private fun readBody(conn: HttpURLConnection): String {
        val stream = if (conn.responseCode in 200..299) conn.inputStream else conn.errorStream
        if (stream == null) return ""
        return BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
    }

    private suspend fun getText(path: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val conn = openConn(path, "GET")
            try {
                val code = conn.responseCode
                val body = readBody(conn)
                if (code !in 200..299) {
                    error("HTTP $code")
                }
                body
            } finally {
                conn.disconnect()
            }
        }
    }

    private suspend fun postJson(path: String, payload: JSONObject): Result<JSONObject> =
        withContext(Dispatchers.IO) {
            runCatching {
                val conn = openConn(path, "POST").apply {
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=utf-8")
                }
                try {
                    OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use {
                        it.write(payload.toString())
                    }
                    val code = conn.responseCode
                    val body = readBody(conn)
                    val json = if (body.trim().startsWith("{")) JSONObject(body) else JSONObject()
                    if (code !in 200..299) {
                        val msg = json.optString("error", json.optString("message", "HTTP $code"))
                        error(msg.ifEmpty { "HTTP $code" })
                    }
                    json
                } finally {
                    conn.disconnect()
                }
            }
        }

    suspend fun fetchHotBuild(): Result<Int> = getText("/hot/manifest.json").mapCatching { body ->
        val obj = JSONObject(body)
        obj.optInt("build", obj.optInt("version", AppConstants.DEFAULT_BUILD))
    }

    suspend fun fetchPackMetadata(): Result<PackMetadata> = getText("/pack.txt").map { text ->
        var mirror = AppConstants.DEFAULT_PACK_MIRROR
        var minPack = 10
        var unpacked = 12
        var minRam = 4
        var minAndroid = 13
        text.lineSequence().forEach { raw ->
            val line = raw.trim()
            if (line.isEmpty() || line.startsWith("#") || !line.contains("=")) return@forEach
            val k = line.substringBefore("=").trim()
            val v = line.substringAfter("=").trim()
            when (k) {
                "下载地址", "官网下载地址" -> if (v.startsWith("http")) mirror = v
                "数据包至少GB" -> v.toIntOrNull()?.let { minPack = it }
                "解压后大小GB" -> v.toIntOrNull()?.let { unpacked = it }
                "最低内存GB" -> v.toIntOrNull()?.let { minRam = it }
                "最低安卓" -> v.toIntOrNull()?.let { minAndroid = it }
            }
        }
        PackMetadata(mirror, minPack, unpacked, minRam, minAndroid)
    }

    suspend fun fetchNotice(): Result<NoticeInfo> = getText("/api/v1/notice").mapCatching { body ->
        val obj = JSONObject(body)
        val data = obj.optJSONObject("data") ?: obj
        val text = data.optString("text", "")
        val time = data.optString("time", "")
        val unread = text.isNotEmpty() && text != prefs.lastNoticeText
        NoticeInfo(text = text, time = time, unread = unread)
    }

    suspend fun fetchPosts(section: String, sort: String, query: String): Result<List<CommunityPost>> {
        val qEnc = URLEncoder.encode(query, "UTF-8")
        val path = when (section) {
            "search" -> "/api/v1/posts?q=$qEnc"
            "follow" -> "/api/v1/posts?follow=1&sort=$sort"
            "config", "bug", "keymap", "gun" -> "/api/v1/posts?kind=$section&sort=$sort"
            else -> "/api/v1/posts?sort=$sort"
        }
        return getText(path).mapCatching { body ->
            val obj = JSONObject(body)
            val arr = obj.optJSONArray("items")
                ?: obj.optJSONObject("data")?.optJSONArray("items")
                ?: obj.optJSONArray("data")
                ?: JSONArray()
            buildList {
                for (i in 0 until arr.length()) {
                    add(parsePost(arr.getJSONObject(i)))
                }
            }
        }
    }

    private fun parsePost(o: JSONObject): CommunityPost {
        val authorObj = o.optJSONObject("author") ?: JSONObject()
        val imagesArr = o.optJSONArray("images") ?: JSONArray()
        val images = buildList {
            for (i in 0 until imagesArr.length()) {
                val u = imagesArr.optString(i, "")
                if (u.isNotEmpty()) {
                    add(if (u.startsWith("http")) u else "${AppConstants.API_BASE}$u")
                }
            }
        }
        val configMap = mutableMapOf<String, Int>()
        val cfgObj = o.optJSONObject("config") ?: o.optJSONObject("cfg")
        if (cfgObj != null) {
            val keys = cfgObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val v = cfgObj.optInt(k, Int.MIN_VALUE)
                if (v != Int.MIN_VALUE) configMap[k] = v
            }
        }
        val avatarRaw = authorObj.optString("avatar", "")
        return CommunityPost(
            id = o.optInt("id"),
            author = PostAuthor(
                nickname = authorObj.optString("nickname", authorObj.optString("name", "Player")),
                avatar = if (avatarRaw.startsWith("http") || avatarRaw.isEmpty()) avatarRaw else "${AppConstants.API_BASE}$avatarRaw",
                lv = authorObj.optInt("lv", 0),
                role = authorObj.optString("role", "")
            ),
            kind = o.optString("kind", "post"),
            title = o.optString("title", ""),
            content = o.optString("content", o.optString("body", "")),
            images = images,
            device = o.optString("device", ""),
            createdAt = o.optLong("created_at", 0L),
            pinned = o.optBoolean("pinned", false) || o.optInt("pinned", 0) == 1,
            liked = o.optBoolean("liked", false),
            likes = o.optInt("likes", 0),
            faved = o.optBoolean("faved", false),
            favs = o.optInt("favs", 0),
            comments = o.optInt("comments", 0),
            views = o.optInt("views", 0),
            configValues = configMap
        )
    }

    suspend fun fetchComments(postId: Int): Result<List<CommentItem>> =
        getText("/api/v1/posts/$postId/comments").mapCatching { body ->
            val obj = JSONObject(body)
            val arr = obj.optJSONArray("items")
                ?: obj.optJSONObject("data")?.optJSONArray("items")
                ?: JSONArray()
            buildList {
                for (i in 0 until arr.length()) {
                    val c = arr.getJSONObject(i)
                    val a = c.optJSONObject("author") ?: JSONObject()
                    add(
                        CommentItem(
                            id = c.optInt("id"),
                            author = PostAuthor(
                                nickname = a.optString("nickname", "Player"),
                                avatar = a.optString("avatar", ""),
                                lv = a.optInt("lv", 0),
                                role = a.optString("role", "")
                            ),
                            content = c.optString("content", ""),
                            createdAt = c.optLong("created_at", 0L)
                        )
                    )
                }
            }
        }

    suspend fun toggleReaction(postId: Int, action: String): Result<Boolean> =
        postJson("/api/v1/posts/$postId/$action", JSONObject()).map { obj ->
            val o = obj.optJSONObject("data")
            o?.let { it.optBoolean("on", it.optBoolean("${action}d", true)) } ?: true
        }

    suspend fun submitComment(postId: Int, content: String): Result<Unit> =
        postJson("/api/v1/posts/$postId/comments", JSONObject().put("content", content)).map { }

    suspend fun submitPost(
        kind: String,
        title: String,
        content: String,
        configValues: Map<String, Int>,
        encodedImages: List<String>
    ): Result<Unit> {
        val payload = JSONObject()
            .put("kind", kind)
            .put("title", title)
            .put("content", content)
        if (configValues.isNotEmpty()) {
            val cfg = JSONObject()
            configValues.forEach { (k, v) -> cfg.put(k, v) }
            payload.put("config", cfg)
        }
        if (encodedImages.isNotEmpty()) {
            val arr = JSONArray()
            encodedImages.forEach { arr.put(it) }
            payload.put("images", arr)
        }
        return postJson("/api/v1/posts", payload).map { }
    }

    suspend fun signIn(account: String, password: String): Result<ProfileInfo> =
        postJson(
            "/api/v1/auth/login",
            JSONObject().put("account", account).put("password", password)
        ).mapCatching { obj ->
            val d = obj.optJSONObject("data") ?: obj
            val token = d.optString("token", "")
            if (token.isNotEmpty()) prefs.authToken = token
            parseProfile(d.optJSONObject("user") ?: d)
        }

    suspend fun fetchMe(): Result<ProfileInfo> = getText("/api/v1/me").mapCatching { body ->
        val obj = JSONObject(body)
        parseProfile(obj.optJSONObject("data") ?: obj)
    }

    private fun parseProfile(u: JSONObject): ProfileInfo = ProfileInfo(
        nickname = u.optString("nickname", "Player"),
        lv = u.optInt("lv", 1),
        exp = u.optInt("exp", 0),
        floor = u.optInt("floor", 0),
        next = u.optInt("next", 100),
        points = u.optInt("points", 0),
        signed = u.optBoolean("signed", false)
    )

    suspend fun checkIn(): Result<ProfileInfo> =
        postJson("/api/v1/grow/checkin", JSONObject()).mapCatching { obj ->
            val d = obj.optJSONObject("data") ?: obj
            parseProfile(d.optJSONObject("user") ?: d)
        }

    suspend fun fetchLedger(points: Boolean): Result<List<LedgerEntry>> =
        getText("/api/v1/grow/ledger?type=${if (points) "points" else "exp"}").mapCatching { body ->
            val obj = JSONObject(body)
            val arr = obj.optJSONArray("items")
                ?: obj.optJSONObject("data")?.optJSONArray("items")
                ?: JSONArray()
            buildList {
                for (i in 0 until arr.length()) {
                    val e = arr.getJSONObject(i)
                    add(
                        LedgerEntry(
                            label = e.optString("reason", e.optString("label", "Event")),
                            delta = e.optInt("delta", 0),
                            createdAt = e.optLong("created_at", 0L)
                        )
                    )
                }
            }
        }

    suspend fun fetchStickers(): Result<Pair<Int, List<StickerPack>>> =
        getText("/api/v1/stickers").mapCatching { body ->
            val obj = JSONObject(body)
            val d = obj.optJSONObject("data") ?: obj
            val pts = d.optInt("points", 0)
            val arr = d.optJSONArray("packs") ?: d.optJSONArray("items") ?: JSONArray()
            val packs = buildList {
                for (i in 0 until arr.length()) {
                    val p = arr.getJSONObject(i)
                    val cover = p.optString("cover", "")
                    add(
                        StickerPack(
                            id = p.optInt("id"),
                            name = p.optString("name", ""),
                            nameEn = p.optString("name_en", ""),
                            coverUrl = if (cover.startsWith("http") || cover.isEmpty()) cover else "${AppConstants.API_BASE}$cover",
                            count = p.optInt("count", 0),
                            price = p.optInt("price", 0),
                            owned = p.optBoolean("owned", false)
                        )
                    )
                }
            }
            pts to packs
        }
}

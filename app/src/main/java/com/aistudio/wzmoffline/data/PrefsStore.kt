package com.aistudio.wzmoffline.data

import android.content.Context
import android.content.SharedPreferences

class PrefsStore(context: Context) {
    private val sp: SharedPreferences =
        context.applicationContext.getSharedPreferences("wzm_prefs", Context.MODE_PRIVATE)

    var isZh: Boolean
        get() = sp.getBoolean("is_zh", false)
        set(v) = sp.edit().putBoolean("is_zh", v).apply()

    var authToken: String
        get() = sp.getString("auth_token", "") ?: ""
        set(v) = sp.edit().putString("auth_token", v).apply()

    var installedBuild: Int
        get() = sp.getInt("installed_build", AppConstants.DEFAULT_BUILD)
        set(v) = sp.edit().putInt("installed_build", v).apply()

    var lastNoticeText: String
        get() = sp.getString("notice_text", "") ?: ""
        set(v) = sp.edit().putString("notice_text", v).apply()

    var fpsOverlay: Boolean
        get() = sp.getBoolean("fps_overlay", false)
        set(v) = sp.edit().putBoolean("fps_overlay", v).apply()

    var highRefresh: Boolean
        get() = sp.getBoolean("high_refresh", false)
        set(v) = sp.edit().putBoolean("high_refresh", v).apply()

    var ballMode: Int
        get() = sp.getInt("ball_mode", 0)
        set(v) = sp.edit().putInt("ball_mode", v).apply()

    var ballAlpha: Int
        get() = sp.getInt("ball_alpha", 8)
        set(v) = sp.edit().putInt("ball_alpha", v).apply()

    var padKeep: Boolean
        get() = sp.getBoolean("pad_keep", false)
        set(v) = sp.edit().putBoolean("pad_keep", v).apply()

    fun loadMatch(): MatchConfig = MatchConfig(
        mapKey = sp.getString("match_map", "mp_nuketown") ?: "mp_nuketown",
        modeKey = sp.getString("match_mode", "tdm") ?: "tdm",
        difficulty = sp.getInt("match_diff", 1),
        classIndex = sp.getInt("match_class", 0),
        randomLoadout = sp.getBoolean("match_rand", false),
        thirdPerson = sp.getBoolean("match_3p", false),
        enemies = sp.getInt("match_enemies", 5),
        friends = sp.getInt("match_friends", 5)
    )

    fun saveMatch(m: MatchConfig) {
        sp.edit()
            .putString("match_map", m.mapKey)
            .putString("match_mode", m.modeKey)
            .putInt("match_diff", m.difficulty)
            .putInt("match_class", m.classIndex)
            .putBoolean("match_rand", m.randomLoadout)
            .putBoolean("match_3p", m.thirdPerson)
            .putInt("match_enemies", m.enemies)
            .putInt("match_friends", m.friends)
            .apply()
    }

    fun loadGfx(): GfxConfig {
        val values = GameSpecs.defaultGfxValues.toMutableMap()
        GameSpecs.gfxSpecs.forEach { spec ->
            if (sp.contains("gfx_${spec.key}")) {
                values[spec.key] = sp.getInt("gfx_${spec.key}", spec.defaultValue)
            }
        }
        return GfxConfig(
            enabled = sp.getBoolean("gfx_on", true),
            cellDl = sp.getBoolean("gfx_cell_dl", false),
            values = values
        )
    }

    fun saveGfx(g: GfxConfig) {
        val edit = sp.edit()
            .putBoolean("gfx_on", g.enabled)
            .putBoolean("gfx_cell_dl", g.cellDl)
        g.values.forEach { (k, v) -> edit.putInt("gfx_$k", v) }
        edit.apply()
    }

    fun getDraft(kind: String): String = sp.getString("draft_$kind", "") ?: ""

    fun saveDraft(kind: String, text: String) {
        sp.edit().putString("draft_$kind", text).apply()
    }

    fun dumpSummary(): String = buildString {
        appendLine("App: WZM Offline ${AppConstants.APK_VERSION} ${AppConstants.VERSION_LABEL} (build $installedBuild)")
        appendLine("Language: ${if (isZh) "zh" else "en"}")
        appendLine("Match: ${loadMatch()}")
        val gfx = loadGfx()
        appendLine("Graphics enabled=${gfx.enabled} cellDl=${gfx.cellDl}")
        gfx.values.forEach { (k, v) -> appendLine("  $k=$v") }
        appendLine("Tools: fps=$fpsOverlay highRefresh=$highRefresh ballMode=$ballMode ballAlpha=$ballAlpha padKeep=$padKeep")
    }
}

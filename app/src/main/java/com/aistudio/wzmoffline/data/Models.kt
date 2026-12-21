package com.aistudio.wzmoffline.data

object AppConstants {
    const val API_BASE = "https://wzm.tomato.loan"
    const val APK_VERSION = "4.5.2"
    const val VERSION_LABEL = "r22"
    const val DEFAULT_BUILD = 2556
    const val QQ_GROUP = "746670281"
    const val LINK_X = "https://x.com/4k_isn"
    const val LINK_BILIBILI = "https://space.bilibili.com/479923956"
    const val LINK_QQ_GROUP = "https://qm.qq.com/q/746670281"
    const val DEFAULT_PACK_MIRROR = "https://1823187554.share.123pan.cn/123pan/zM5wjv-Oi43A"
}

enum class SessionPhase { LOBBY, IN_MATCH }

sealed class UiResult<out T> {
    data object Idle : UiResult<Nothing>()
    data object Loading : UiResult<Nothing>()
    data class Success<T>(val data: T) : UiResult<T>()
    data class Error(val message: String) : UiResult<Nothing>()
}

data class SelectOption(
    val key: String,
    val labelEn: String,
    val labelZh: String,
    val subtitleEn: String = "",
    val subtitleZh: String = ""
)

data class GfxSettingSpec(
    val key: String,
    val tab: String,
    val labelEn: String,
    val labelZh: String,
    val descEn: String,
    val descZh: String,
    val type: String, // "toggle", "chip", "stepper"
    val defaultValue: Int,
    val min: Int = 0,
    val max: Int = 1,
    val step: Int = 1,
    val options: List<Pair<String, String>> = emptyList(),
    val formatSuffix: String = "",
    val holdInMatch: Boolean = false
)

data class MatchConfig(
    val mapKey: String = "mp_nuketown",
    val modeKey: String = "tdm",
    val difficulty: Int = 1,
    val classIndex: Int = 0,
    val randomLoadout: Boolean = false,
    val thirdPerson: Boolean = false,
    val enemies: Int = 5,
    val friends: Int = 5
)

data class GfxConfig(
    val enabled: Boolean = true,
    val cellDl: Boolean = false,
    val values: Map<String, Int> = GameSpecs.defaultGfxValues
)

data class NoticeInfo(
    val text: String = "",
    val time: String = "",
    val unread: Boolean = false
)

enum class StepStatus { PENDING, ACTIVE, DONE, WARN }

data class LauncherStep(
    val id: String,
    val labelEn: String,
    val labelZh: String,
    val detail: String = "",
    val status: StepStatus = StepStatus.PENDING
)

data class LauncherState(
    val titleEn: String = "Checking script updates",
    val titleZh: String = "检查脚本更新",
    val statusText: String = "",
    val progress: Float = 0f,
    val indeterminate: Boolean = true,
    val elapsedSec: Int = 0,
    val rateText: String = "",
    val canEnterLobby: Boolean = false,
    val showImportButton: Boolean = false,
    val currentBuild: Int = AppConstants.DEFAULT_BUILD,
    val remoteBuild: Int = AppConstants.DEFAULT_BUILD,
    val localPackBytes: Long = 0L,
    val localPackFiles: Int = 0,
    val packMirrorUrl: String = AppConstants.DEFAULT_PACK_MIRROR,
    val minPackGb: Int = 10,
    val unpackedGb: Int = 12,
    val minRamGb: Int = 4,
    val minAndroid: Int = 13,
    val freeBytes: Long = 0L,
    val targetDirPath: String = "Android/data/com.aistudio.wzmoffline.k7m4pq/files/wzm_datapack/",
    val steps: List<LauncherStep> = emptyList()
)

data class PackMetadata(
    val mirrorUrl: String = AppConstants.DEFAULT_PACK_MIRROR,
    val minPackGb: Int = 10,
    val unpackedGb: Int = 12,
    val minRamGb: Int = 4,
    val minAndroid: Int = 13
)

data class PostAuthor(
    val nickname: String,
    val avatar: String = "",
    val lv: Int = 0,
    val role: String = ""
)

data class CommunityPost(
    val id: Int,
    val author: PostAuthor,
    val kind: String,
    val title: String,
    val content: String,
    val images: List<String> = emptyList(),
    val device: String = "",
    val createdAt: Long = 0L,
    val pinned: Boolean = false,
    val liked: Boolean = false,
    val likes: Int = 0,
    val faved: Boolean = false,
    val favs: Int = 0,
    val comments: Int = 0,
    val views: Int = 0,
    val configValues: Map<String, Int> = emptyMap()
)

data class CommentItem(
    val id: Int,
    val author: PostAuthor,
    val content: String,
    val createdAt: Long
)

data class ProfileInfo(
    val nickname: String,
    val lv: Int,
    val exp: Int,
    val floor: Int,
    val next: Int,
    val points: Int,
    val signed: Boolean
)

data class LedgerEntry(
    val label: String,
    val delta: Int,
    val createdAt: Long
)

data class StickerPack(
    val id: Int,
    val name: String,
    val nameEn: String,
    val coverUrl: String,
    val count: Int,
    val price: Int,
    val owned: Boolean
)

object GameSpecs {
    val maps = listOf(
        SelectOption("mp_nuketown", "Nuketown", "核弹小镇", "Classic close-quarters", "经典近战地图"),
        SelectOption("mp_shipment", "Shipment", "货场", "Fast 6v6 chaos", "极速巷战"),
        SelectOption("mp_rust", "Rust", "锈迹", "Compact desert yard", "紧凑荒漠油田"),
        SelectOption("mp_shoot_house", "Shoot House", "杀戮屋", "Three-lane training ground", "三线战术训练场"),
        SelectOption("mp_scrapyard", "Scrapyard", "废料场", "Airfield boneyard", "飞机坟场"),
        SelectOption("mp_crash", "Crash", "坠机之地", "Rooftops & alleys", "屋顶与街巷"),
        SelectOption("mp_meat", "Meat", "屠宰场", "Tight indoor lanes", "狭窄室内战")
    )

    val modes = listOf(
        SelectOption("tdm", "Team Deathmatch", "团队竞技"),
        SelectOption("dom", "Domination", "据点争夺"),
        SelectOption("hp", "Hardpoint", "热点争夺"),
        SelectOption("ffa", "Free-for-All", "个人混战"),
        SelectOption("kc", "Kill Confirmed", "确认击杀")
    )

    val difficulties = listOf(
        "Recruit" to "新兵",
        "Regular" to "普通",
        "Hardened" to "老兵",
        "Veteran" to "精英"
    )

    val classes = listOf(
        "Slot 1" to "背包 1",
        "Slot 2" to "背包 2",
        "Slot 3" to "背包 3",
        "Slot 4" to "背包 4",
        "Slot 5" to "背包 5"
    )

    val ballModeOptions = listOf(
        "Always" to "始终显示",
        "Lobby only" to "仅大厅",
        "Hidden" to "隐藏"
    )

    val gfxSubTabs = listOf(
        Triple("display", "Display", "显示"),
        Triple("quality", "Quality", "画质"),
        Triple("effects", "Effects", "特效"),
        Triple("advanced", "Advanced", "高级")
    )

    val gfxSpecs = listOf(
        // Display
        GfxSettingSpec(
            key = "res", tab = "display",
            labelEn = "Render scale", labelZh = "渲染分辨率",
            descEn = "Internal rendering resolution multiplier.", descZh = "内部渲染分辨率倍率。",
            type = "stepper", defaultValue = 100, min = 50, max = 150, step = 5,
            formatSuffix = "%", holdInMatch = true
        ),
        GfxSettingSpec(
            key = "fps", tab = "display",
            labelEn = "Frame rate cap", labelZh = "帧率上限",
            descEn = "Target maximum FPS.", descZh = "目标最高帧率。",
            type = "chip", defaultValue = 2,
            options = listOf("30" to "30", "60" to "60", "90" to "90", "120" to "120", "Max" to "无上限")
        ),
        GfxSettingSpec(
            key = "dynamic", tab = "display",
            labelEn = "Dynamic resolution", labelZh = "动态分辨率",
            descEn = "Scales down during heavy scenes to stay smooth.", descZh = "团战掉帧时自动降低分辨率。",
            type = "toggle", defaultValue = 0, holdInMatch = true
        ),
        GfxSettingSpec(
            key = "fov", tab = "display",
            labelEn = "Field of view", labelZh = "视野角度 (FOV)",
            descEn = "Horizontal camera FOV angle.", descZh = "水平视角范围。",
            type = "stepper", defaultValue = 80, min = 60, max = 110, step = 5,
            formatSuffix = "°"
        ),
        // Quality
        GfxSettingSpec(
            key = "preset", tab = "quality",
            labelEn = "Quality preset", labelZh = "画质预设",
            descEn = "Base engine quality tier.", descZh = "引擎基础画质档位。",
            type = "chip", defaultValue = 2,
            options = listOf("Min" to "极低", "Low" to "低", "Mid" to "中", "High" to "高", "Peak" to "极高"),
            holdInMatch = true
        ),
        GfxSettingSpec(
            key = "tex", tab = "quality",
            labelEn = "Texture detail", labelZh = "贴图精度",
            descEn = "Surface material sharpness.", descZh = "材质纹理清晰度。",
            type = "chip", defaultValue = 1,
            options = listOf("Low" to "低", "Mid" to "中", "High" to "高")
        ),
        GfxSettingSpec(
            key = "aa", tab = "quality",
            labelEn = "Anti-aliasing", labelZh = "抗锯齿",
            descEn = "Edge smoothing pass.", descZh = "边缘平滑处理。",
            type = "chip", defaultValue = 1,
            options = listOf("Off" to "关", "FXAA" to "FXAA", "SMAA" to "SMAA", "TAA" to "TAA")
        ),
        GfxSettingSpec(
            key = "shadow", tab = "quality",
            labelEn = "Shadow quality", labelZh = "阴影质量",
            descEn = "Dynamic map & operator shadows.", descZh = "动态场景与人物阴影。",
            type = "chip", defaultValue = 1,
            options = listOf("Off" to "关", "Low" to "低", "Mid" to "中", "High" to "高")
        ),
        // Effects
        GfxSettingSpec(
            key = "bloom", tab = "effects",
            labelEn = "Bloom glow", labelZh = "泛光效果",
            descEn = "Bright light halation on explosions and sights.", descZh = "强光与爆炸光晕。",
            type = "toggle", defaultValue = 1
        ),
        GfxSettingSpec(
            key = "blur", tab = "effects",
            labelEn = "Motion blur", labelZh = "动态模糊",
            descEn = "Camera velocity blur.", descZh = "镜头高速转动模糊。",
            type = "toggle", defaultValue = 0
        ),
        GfxSettingSpec(
            key = "ao", tab = "effects",
            labelEn = "Ambient occlusion", labelZh = "环境光遮蔽",
            descEn = "Contact shadowing in corners.", descZh = "角落与接触面阴影。",
            type = "toggle", defaultValue = 0
        ),
        GfxSettingSpec(
            key = "sharpen", tab = "effects",
            labelEn = "Image sharpening", labelZh = "画面锐化",
            descEn = "Post-process edge clarity boost.", descZh = "后期边缘清晰度增强。",
            type = "stepper", defaultValue = 2, min = 0, max = 5, step = 1
        ),
        // Advanced Dvars (adv1 - adv12)
        GfxSettingSpec("adv1", "advanced", "Volumetric fog", "体积雾", "Atmospheric scattering pass.", "大气散射雾效。", "toggle", 0),
        GfxSettingSpec("adv2", "advanced", "Screen-space reflections", "屏幕空间反射", "Wet floor and metallic reflections.", "水面与金属反射。", "toggle", 0),
        GfxSettingSpec("adv3", "advanced", "Anisotropic filtering", "各向异性过滤", "Sharpens angled ground textures.", "斜视角地面纹理清晰度。", "chip", 1, options = listOf("Off" to "关", "4x" to "4x", "8x" to "8x", "16x" to "16x")),
        GfxSettingSpec("adv4", "advanced", "Sun shadows", "阳光实时阴影", "Cascade sun shadow map.", "太阳级联阴影贴图。", "toggle", 1),
        GfxSettingSpec("adv5", "advanced", "Spot light limit", "聚光灯数量", "Dynamic local light cap.", "动态局部光源上限。", "stepper", 4, 1, 8, 1),
        GfxSettingSpec("adv6", "advanced", "Particle density", "粒子密度", "Smoke, sparks, and debris.", "烟雾、火花与碎屑密度。", "chip", 1, options = listOf("Low" to "低", "Mid" to "中", "High" to "高")),
        GfxSettingSpec("adv7", "advanced", "Foliage draw distance", "植被视距", "Distance to render grass & shrubs.", "草木渲染距离。", "stepper", 60, 20, 100, 10, formatSuffix = "%"),
        GfxSettingSpec("adv8", "advanced", "LOD bias", "模型细节偏移", "Higher favors sharpness over FPS.", "越高越精细但更耗性能。", "stepper", 0, -2, 2, 1),
        GfxSettingSpec("adv9", "advanced", "Async compute", "异步计算", "Overlaps GPU compute queues.", "重叠 GPU 计算队列。", "toggle", 1),
        GfxSettingSpec("adv10", "advanced", "Shader pre-cache", "着色器预缓存", "Reduces first-match stutter.", "减少首局卡顿。", "toggle", 1),
        GfxSettingSpec("adv11", "advanced", "V-Sync pacing", "垂直同步", "Prevents tearing at slight latency.", "减少撕裂，略微增加延迟。", "toggle", 0),
        GfxSettingSpec("adv12", "advanced", "Weapon DOF", "武器景深", "Blurs optics edges while aiming.", "开镜时虚化边缘。", "toggle", 0)
    )

    val defaultGfxValues: Map<String, Int> = gfxSpecs.associate { it.key to it.defaultValue }

    fun mapLabel(key: String, zh: Boolean): String =
        maps.firstOrNull { it.key == key }?.let { if (zh) it.labelZh else it.labelEn } ?: key

    fun modeLabel(key: String, zh: Boolean): String =
        modes.firstOrNull { it.key == key }?.let { if (zh) it.labelZh else it.labelEn } ?: key
}

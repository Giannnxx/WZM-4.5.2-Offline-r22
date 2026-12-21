package com.aistudio.wzmoffline.ui.state

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.aistudio.wzmoffline.data.AppConstants
import com.aistudio.wzmoffline.data.CommentItem
import com.aistudio.wzmoffline.data.CommunityPost
import com.aistudio.wzmoffline.data.GameSpecs
import com.aistudio.wzmoffline.data.GfxConfig
import com.aistudio.wzmoffline.data.L10n
import com.aistudio.wzmoffline.data.LauncherState
import com.aistudio.wzmoffline.data.LauncherStep
import com.aistudio.wzmoffline.data.LedgerEntry
import com.aistudio.wzmoffline.data.MatchConfig
import com.aistudio.wzmoffline.data.NoticeInfo
import com.aistudio.wzmoffline.data.PackManager
import com.aistudio.wzmoffline.data.PrefsStore
import com.aistudio.wzmoffline.data.ProfileInfo
import com.aistudio.wzmoffline.data.SessionPhase
import com.aistudio.wzmoffline.data.StepStatus
import com.aistudio.wzmoffline.data.StickerPack
import com.aistudio.wzmoffline.data.UiResult
import com.aistudio.wzmoffline.data.WzmApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AppUiState(
    val isZh: Boolean = false,
    val showLauncher: Boolean = true,
    val sessionPhase: SessionPhase = SessionPhase.LOBBY,
    val launcher: LauncherState = LauncherState(),
    val match: MatchConfig = MatchConfig(),
    val gfx: GfxConfig = GfxConfig(),
    val gfxSubTab: String = "display",
    val pendingLobbyKeys: Set<String> = emptySet(),
    val fpsOverlay: Boolean = false,
    val highRefresh: Boolean = false,
    val ballMode: Int = 0,
    val ballAlpha: Int = 8,
    val padKeep: Boolean = false,
    val hotCheckStatus: String = "",
    val notice: NoticeInfo = NoticeInfo(),
    val showNoticeDialog: Boolean = false,
    // Community state
    val commSection: String = "feed",
    val commSort: String = "new",
    val searchQuery: String = "",
    val postsState: UiResult<List<CommunityPost>> = UiResult.Idle,
    val selectedPost: CommunityPost? = null,
    val commentsState: UiResult<List<CommentItem>> = UiResult.Idle,
    val signedIn: Boolean = false,
    val authBusy: Boolean = false,
    val authError: String = "",
    val me: ProfileInfo? = null,
    val ledgerIsPoints: Boolean = false,
    val ledgerState: UiResult<List<LedgerEntry>> = UiResult.Idle,
    val stickersState: UiResult<List<StickerPack>> = UiResult.Idle,
    val stickerPoints: Int = 0
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = PrefsStore(application)
    private val api = WzmApi(prefs)
    private val packManager = PackManager(application)

    private val _uiState = MutableStateFlow(
        AppUiState(
            isZh = prefs.isZh,
            match = prefs.loadMatch(),
            gfx = prefs.loadGfx(),
            fpsOverlay = prefs.fpsOverlay,
            highRefresh = prefs.highRefresh,
            ballMode = prefs.ballMode,
            ballAlpha = prefs.ballAlpha,
            padKeep = prefs.padKeep,
            signedIn = prefs.authToken.isNotEmpty(),
            launcher = LauncherState(currentBuild = prefs.installedBuild)
        )
    )
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    private val _toasts = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toasts: SharedFlow<String> = _toasts.asSharedFlow()

    private var timerJob: Job? = null

    init {
        startLauncherCheck()
        loadNotice()
        if (prefs.authToken.isNotEmpty()) {
            refreshMe()
        }
    }

    private fun toast(en: String, zh: String) {
        _toasts.tryEmit(L10n.t(_uiState.value.isZh, en, zh))
    }

    private fun toastRaw(msg: String) {
        _toasts.tryEmit(msg)
    }

    fun toggleLanguage() {
        val next = !_uiState.value.isZh
        prefs.isZh = next
        _uiState.update { it.copy(isZh = next) }
    }

    // ---------- Launcher & Data Pack ----------

    fun startLauncherCheck() {
        timerJob?.cancel()
        val initialSteps = listOf(
            LauncherStep("update", "Check script update", "检查脚本更新", status = StepStatus.ACTIVE),
            LauncherStep("meta", "Fetch pack mirror info", "读取数据包镜像信息", status = StepStatus.PENDING),
            LauncherStep("pack", "Scan local data pack", "扫描本地数据包", status = StepStatus.PENDING),
            LauncherStep("ready", "Ready for lobby", "准备进入大厅", status = StepStatus.PENDING)
        )
        _uiState.update {
            it.copy(
                launcher = it.launcher.copy(
                    titleEn = "Checking script updates",
                    titleZh = "检查脚本更新",
                    statusText = L10n.t(it.isZh, "Connecting to update manifest…", "正在读取更新清单…"),
                    progress = 0.1f,
                    indeterminate = true,
                    elapsedSec = 0,
                    rateText = "",
                    canEnterLobby = false,
                    showImportButton = false,
                    steps = initialSteps
                )
            )
        }
        timerJob = viewModelScope.launch {
            while (_uiState.value.showLauncher && !_uiState.value.launcher.canEnterLobby) {
                delay(1000L)
                _uiState.update { st ->
                    st.copy(launcher = st.launcher.copy(elapsedSec = st.launcher.elapsedSec + 1))
                }
            }
        }

        viewModelScope.launch {
            val buildRes = api.fetchHotBuild()
            val remoteBuild = buildRes.getOrDefault(prefs.installedBuild)
            val updateDetail = if (buildRes.isSuccess) {
                if (remoteBuild > prefs.installedBuild) "Build $remoteBuild available"
                else "Up to date ($remoteBuild)"
            } else {
                "Offline mode"
            }
            updateStep(
                id = "update",
                status = if (buildRes.isSuccess) StepStatus.DONE else StepStatus.WARN,
                detail = updateDetail,
                nextActive = "meta",
                progress = 0.35f,
                titleEn = "Loading pack metadata",
                titleZh = "读取数据包配置",
                statusEn = "Reading mirror & requirements…",
                statusZh = "正在读取镜像与设备要求…"
            )

            val metaRes = api.fetchPackMetadata()
            val meta = metaRes.getOrDefault(com.aistudio.wzmoffline.data.PackMetadata())
            _uiState.update {
                it.copy(
                    launcher = it.launcher.copy(
                        remoteBuild = remoteBuild,
                        packMirrorUrl = meta.mirrorUrl,
                        minPackGb = meta.minPackGb,
                        unpackedGb = meta.unpackedGb,
                        minRamGb = meta.minRamGb,
                        minAndroid = meta.minAndroid,
                        targetDirPath = packManager.displayTargetPath
                    )
                )
            }
            updateStep(
                id = "meta",
                status = if (metaRes.isSuccess) StepStatus.DONE else StepStatus.WARN,
                detail = if (metaRes.isSuccess) "${meta.minPackGb} GB+ required" else "Default mirror",
                nextActive = "pack",
                progress = 0.65f,
                titleEn = "Scanning local pack",
                titleZh = "扫描本地数据包",
                statusEn = "Checking app external files folder…",
                statusZh = "正在检查应用外部文件目录…"
            )

            val (bytes, files) = packManager.scanLocalPack()
            val freeBytes = packManager.availableFreeBytes()
            val minBytes = meta.minPackGb.toLong() * 1024L * 1024L * 1024L
            val packOk = bytes >= minBytes && files > 0
            _uiState.update { st ->
                val steps = st.launcher.steps.map { s ->
                    when (s.id) {
                        "pack" -> s.copy(
                            status = if (packOk) StepStatus.DONE else StepStatus.WARN,
                            detail = if (files > 0) "${L10n.formatBytes(bytes)} ($files files)" else L10n.t(st.isZh, "Not imported", "尚未导入")
                        )
                        "ready" -> s.copy(
                            status = StepStatus.DONE,
                            detail = L10n.t(st.isZh, "Companion ready", "已就绪")
                        )
                        else -> s
                    }
                }
                st.copy(
                    launcher = st.launcher.copy(
                        titleEn = if (packOk) "Ready to enter lobby" else "Data pack optional or missing",
                        titleZh = if (packOk) "已就绪，可进入大厅" else "未检测到完整数据包",
                        statusText = if (packOk) {
                            L10n.t(st.isZh, "Local data pack verified (${L10n.formatBytes(bytes)}).", "已检测到本地数据包（${L10n.formatBytes(bytes)}）。")
                        } else {
                            L10n.t(
                                st.isZh,
                                "Download the data pack separately from the mirror below, then import the .zip here or enter the lobby directly.",
                                "可从下方网盘镜像单独下载数据包，然后选择 .zip 导入，或直接进入大厅。"
                            )
                        },
                        progress = 1f,
                        indeterminate = false,
                        canEnterLobby = true,
                        showImportButton = true,
                        localPackBytes = bytes,
                        localPackFiles = files,
                        freeBytes = freeBytes,
                        steps = steps
                    )
                )
            }
            timerJob?.cancel()
        }
    }

    private fun updateStep(
        id: String,
        status: StepStatus,
        detail: String,
        nextActive: String,
        progress: Float,
        titleEn: String,
        titleZh: String,
        statusEn: String,
        statusZh: String
    ) {
        _uiState.update { st ->
            st.copy(
                launcher = st.launcher.copy(
                    titleEn = titleEn,
                    titleZh = titleZh,
                    statusText = L10n.t(st.isZh, statusEn, statusZh),
                    progress = progress,
                    steps = st.launcher.steps.map { s ->
                        when (s.id) {
                            id -> s.copy(status = status, detail = detail)
                            nextActive -> s.copy(status = StepStatus.ACTIVE)
                            else -> s
                        }
                    }
                )
            )
        }
    }

    fun importDataPack(uri: Uri) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    launcher = it.launcher.copy(
                        titleEn = "Importing data pack",
                        titleZh = "正在导入数据包",
                        statusText = L10n.t(it.isZh, "Extracting archive safely…", "正在安全解压数据包…"),
                        indeterminate = true,
                        canEnterLobby = false
                    )
                )
            }
            val res = packManager.importZip(uri) { files ->
                _uiState.update {
                    it.copy(
                        launcher = it.launcher.copy(
                            rateText = "$files files"
                        )
                    )
                }
            }
            val (bytes, files) = packManager.scanLocalPack()
            res.onSuccess { (addedBytes, addedFiles) ->
                _uiState.update {
                    it.copy(
                        launcher = it.launcher.copy(
                            titleEn = "Import complete",
                            titleZh = "导入完成",
                            statusText = L10n.t(
                                it.isZh,
                                "Extracted $addedFiles files (${L10n.formatBytes(addedBytes)}).",
                                "已解压 $addedFiles 个文件（${L10n.formatBytes(addedBytes)}）。"
                            ),
                            progress = 1f,
                            indeterminate = false,
                            rateText = "",
                            canEnterLobby = true,
                            localPackBytes = bytes,
                            localPackFiles = files
                        )
                    )
                }
                toast("Data pack imported.", "数据包导入完成。")
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        launcher = it.launcher.copy(
                            titleEn = "Import failed",
                            titleZh = "导入失败",
                            statusText = err.message ?: "Error",
                            progress = 1f,
                            indeterminate = false,
                            rateText = "",
                            canEnterLobby = true,
                            localPackBytes = bytes,
                            localPackFiles = files
                        )
                    )
                }
                toastRaw(err.message ?: "Import failed")
            }
        }
    }

    fun enterLobby() {
        _uiState.update { it.copy(showLauncher = false) }
    }

    fun openLauncherPackView() {
        _uiState.update { it.copy(showLauncher = true) }
        startLauncherCheck()
    }

    // ---------- Match Configuration (kcFix preserved) ----------

    fun selectMap(key: String) {
        _uiState.update { st ->
            var next = st.match.copy(mapKey = key)
            if (key != "mp_nuketown" && next.modeKey == "kc") {
                next = next.copy(modeKey = "tdm")
                toast(
                    "Kill Confirmed is Nuketown-only. Switched to Team Deathmatch.",
                    "确认击杀仅限核弹小镇，已切换为团队竞技。"
                )
            }
            prefs.saveMatch(next)
            st.copy(match = next)
        }
    }

    fun selectMode(key: String) {
        _uiState.update { st ->
            var next = st.match.copy(modeKey = key)
            if (key == "kc" && next.mapKey != "mp_nuketown") {
                next = next.copy(mapKey = "mp_nuketown")
                toast(
                    "Kill Confirmed requires Nuketown. Map locked to Nuketown.",
                    "确认击杀仅支持核弹小镇，已自动切换地图。"
                )
            }
            prefs.saveMatch(next)
            st.copy(match = next)
        }
    }

    fun selectDifficulty(idx: Int) {
        val next = _uiState.value.match.copy(difficulty = idx.coerceIn(0, GameSpecs.difficulties.lastIndex))
        prefs.saveMatch(next)
        _uiState.update { it.copy(match = next) }
    }

    fun selectClass(idx: Int) {
        val next = _uiState.value.match.copy(classIndex = idx.coerceIn(0, GameSpecs.classes.lastIndex))
        prefs.saveMatch(next)
        _uiState.update { it.copy(match = next) }
    }

    fun setRandomLoadout(on: Boolean) {
        val next = _uiState.value.match.copy(randomLoadout = on)
        prefs.saveMatch(next)
        _uiState.update { it.copy(match = next) }
    }

    fun setThirdPerson(on: Boolean) {
        val next = _uiState.value.match.copy(thirdPerson = on)
        prefs.saveMatch(next)
        _uiState.update { it.copy(match = next) }
    }

    fun setEnemies(n: Int) {
        val next = _uiState.value.match.copy(enemies = n.coerceIn(0, 11))
        prefs.saveMatch(next)
        _uiState.update { it.copy(match = next) }
    }

    fun setFriends(n: Int) {
        val next = _uiState.value.match.copy(friends = n.coerceIn(0, 11))
        prefs.saveMatch(next)
        _uiState.update { it.copy(match = next) }
    }

    fun onPlayAction() {
        val nextPhase = if (_uiState.value.sessionPhase == SessionPhase.LOBBY) {
            toast("Match profile active (companion mode).", "对局配置已激活（伴侣模式）。")
            SessionPhase.IN_MATCH
        } else {
            toast("Returned to lobby. Held graphics settings unlocked.", "已返回大厅，待生效画质参数已解锁。")
            SessionPhase.LOBBY
        }
        _uiState.update {
            it.copy(
                sessionPhase = nextPhase,
                pendingLobbyKeys = if (nextPhase == SessionPhase.LOBBY) emptySet() else it.pendingLobbyKeys
            )
        }
    }

    // ---------- Graphics Settings ----------

    fun selectGfxSubTab(tab: String) {
        _uiState.update { it.copy(gfxSubTab = tab) }
    }

    fun setGfxOn(on: Boolean) {
        val next = _uiState.value.gfx.copy(enabled = on)
        prefs.saveGfx(next)
        _uiState.update { st ->
            val pending = if (st.sessionPhase == SessionPhase.IN_MATCH) st.pendingLobbyKeys + "on" else st.pendingLobbyKeys
            st.copy(gfx = next, pendingLobbyKeys = pending)
        }
    }

    fun setCellDl(on: Boolean) {
        val next = _uiState.value.gfx.copy(cellDl = on)
        prefs.saveGfx(next)
        _uiState.update { it.copy(gfx = next) }
    }

    fun setGfxSetting(key: String, value: Int) {
        val spec = GameSpecs.gfxSpecs.firstOrNull { it.key == key } ?: return
        val nextVals = _uiState.value.gfx.values.toMutableMap().apply { put(key, value) }
        val next = _uiState.value.gfx.copy(values = nextVals)
        prefs.saveGfx(next)
        _uiState.update { st ->
            val pending = if (st.sessionPhase == SessionPhase.IN_MATCH && spec.holdInMatch) {
                st.pendingLobbyKeys + key
            } else st.pendingLobbyKeys
            st.copy(gfx = next, pendingLobbyKeys = pending)
        }
    }

    fun resetGfxDefaults() {
        val next = GfxConfig(enabled = true, cellDl = false, values = GameSpecs.defaultGfxValues)
        prefs.saveGfx(next)
        _uiState.update { it.copy(gfx = next, pendingLobbyKeys = emptySet()) }
        toast("Graphics reset to defaults.", "画质已恢复默认设置。")
    }

    // ---------- Tools ----------

    fun setFpsOverlay(on: Boolean) {
        prefs.fpsOverlay = on
        _uiState.update { it.copy(fpsOverlay = on) }
    }

    fun setHighRefresh(on: Boolean) {
        prefs.highRefresh = on
        _uiState.update { it.copy(highRefresh = on) }
    }

    fun setBallMode(mode: Int) {
        prefs.ballMode = mode
        _uiState.update { it.copy(ballMode = mode) }
    }

    fun setBallAlpha(alpha: Int) {
        prefs.ballAlpha = alpha.coerceIn(2, 10)
        _uiState.update { it.copy(ballAlpha = alpha.coerceIn(2, 10)) }
    }

    fun setPadKeep(on: Boolean) {
        prefs.padKeep = on
        _uiState.update { it.copy(padKeep = on) }
    }

    fun exportDiagnosticLogs() {
        val summary = buildString {
            appendLine("=== WZM Offline Diagnostics ===")
            appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL} (Android ${Build.VERSION.RELEASE}, SDK ${Build.VERSION.SDK_INT})")
            append(prefs.dumpSummary())
        }
        packManager.shareLogs(summary)
    }

    fun checkScriptUpdateNow() {
        viewModelScope.launch {
            _uiState.update { it.copy(hotCheckStatus = L10n.t(it.isZh, "Checking…", "检查中…")) }
            val res = api.fetchHotBuild()
            res.onSuccess { b ->
                val cur = prefs.installedBuild
                val msg = if (b > cur) {
                    L10n.t(_uiState.value.isZh, "New build $b available (current $cur)", "发现新版本 Build $b（当前 $cur）")
                } else {
                    L10n.t(_uiState.value.isZh, "Already up to date (Build $cur)", "已是最新（Build $cur）")
                }
                _uiState.update {
                    it.copy(hotCheckStatus = msg, launcher = it.launcher.copy(remoteBuild = b))
                }
                toastRaw(msg)
            }.onFailure { err ->
                val msg = L10n.t(_uiState.value.isZh, "Check failed: ${err.message}", "检查失败：${err.message}")
                _uiState.update { it.copy(hotCheckStatus = msg) }
                toastRaw(msg)
            }
        }
    }

    // ---------- Notice & Utilities ----------

    private fun loadNotice() {
        viewModelScope.launch {
            api.fetchNotice().onSuccess { n ->
                _uiState.update { it.copy(notice = n) }
            }
        }
    }

    fun openNoticeDialog() {
        _uiState.update { it.copy(showNoticeDialog = true) }
    }

    fun dismissNoticeDialog(markRead: Boolean) {
        if (markRead && _uiState.value.notice.text.isNotEmpty()) {
            prefs.lastNoticeText = _uiState.value.notice.text
        }
        _uiState.update { st ->
            st.copy(
                showNoticeDialog = false,
                notice = if (markRead) st.notice.copy(unread = false) else st.notice
            )
        }
    }

    fun copyToClipboard(label: String, text: String) {
        val cm = getApplication<Application>().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText(label, text))
        toast("Copied $label: $text", "已复制 $label：$text")
    }

    fun openExternalUrl(url: String) {
        runCatching { packManager.openUrl(url) }
            .onFailure { toast("Cannot open link.", "无法打开链接。") }
    }

    // ---------- Community ----------

    fun selectCommunitySection(section: String) {
        _uiState.update { it.copy(commSection = section, selectedPost = null) }
        when (section) {
            "me" -> if (prefs.authToken.isNotEmpty()) refreshMe()
            "stickers" -> loadStickers()
            else -> loadPosts()
        }
    }

    fun setCommunitySort(sort: String) {
        _uiState.update { it.copy(commSort = sort) }
        loadPosts()
    }

    fun updateSearchQuery(q: String) {
        _uiState.update { it.copy(searchQuery = q) }
    }

    fun loadPosts() {
        val st = _uiState.value
        _uiState.update { it.copy(postsState = UiResult.Loading) }
        viewModelScope.launch {
            api.fetchPosts(st.commSection, st.commSort, st.searchQuery)
                .onSuccess { list -> _uiState.update { it.copy(postsState = UiResult.Success(list)) } }
                .onFailure { err ->
                    _uiState.update { it.copy(postsState = UiResult.Error(err.message ?: "Network error")) }
                }
        }
    }

    fun openPostDetail(post: CommunityPost) {
        _uiState.update { it.copy(selectedPost = post, commentsState = UiResult.Loading) }
        viewModelScope.launch {
            api.fetchComments(post.id)
                .onSuccess { list -> _uiState.update { it.copy(commentsState = UiResult.Success(list)) } }
                .onFailure { err -> _uiState.update { it.copy(commentsState = UiResult.Error(err.message ?: "Failed")) } }
        }
    }

    fun closePostDetail() {
        _uiState.update { it.copy(selectedPost = null) }
    }

    fun toggleLike(post: CommunityPost) {
        if (!_uiState.value.signedIn) {
            toast("Sign in under Me to like posts.", "请先在「我的」登录账号。")
            return
        }
        viewModelScope.launch {
            api.toggleReaction(post.id, "like").onSuccess { on ->
                updatePostInState(post.id) { p ->
                    p.copy(liked = on, likes = (p.likes + if (on) 1 else -1).coerceAtLeast(0))
                }
            }.onFailure { err -> toastRaw(err.message ?: "Action failed") }
        }
    }

    fun toggleFav(post: CommunityPost) {
        if (!_uiState.value.signedIn) {
            toast("Sign in under Me to save posts.", "请先在「我的」登录账号。")
            return
        }
        viewModelScope.launch {
            api.toggleReaction(post.id, "fav").onSuccess { on ->
                updatePostInState(post.id) { p ->
                    p.copy(faved = on, favs = (p.favs + if (on) 1 else -1).coerceAtLeast(0))
                }
            }.onFailure { err -> toastRaw(err.message ?: "Action failed") }
        }
    }

    private fun updatePostInState(postId: Int, transform: (CommunityPost) -> CommunityPost) {
        _uiState.update { st ->
            val postsRes = st.postsState
            val updatedPosts = if (postsRes is UiResult.Success) {
                UiResult.Success(postsRes.data.map { if (it.id == postId) transform(it) else it })
            } else postsRes
            val updatedSel = st.selectedPost?.let { if (it.id == postId) transform(it) else it }
            st.copy(postsState = updatedPosts, selectedPost = updatedSel)
        }
    }

    fun applySharedConfig(post: CommunityPost) {
        if (post.configValues.isEmpty()) return
        val merged = _uiState.value.gfx.values.toMutableMap()
        post.configValues.forEach { (k, v) ->
            if (merged.containsKey(k)) merged[k] = v
        }
        val next = _uiState.value.gfx.copy(enabled = true, values = merged)
        prefs.saveGfx(next)
        _uiState.update { it.copy(gfx = next) }
        toast(
            "Applied ${post.configValues.size} graphics parameters.",
            "已套用 ${post.configValues.size} 项画质参数。"
        )
    }

    fun submitComment(postId: Int, text: String, onDone: () -> Unit) {
        if (text.isBlank()) return
        if (!_uiState.value.signedIn) {
            toast("Sign in under Me to reply.", "请先在「我的」登录账号。")
            return
        }
        viewModelScope.launch {
            api.submitComment(postId, text.trim()).onSuccess {
                onDone()
                _uiState.value.selectedPost?.let { openPostDetail(it.copy(comments = it.comments + 1)) }
                toast("Reply posted.", "评论已发布。")
            }.onFailure { err -> toastRaw(err.message ?: "Reply failed") }
        }
    }

    fun getDraft(kind: String): String = prefs.getDraft(kind)

    fun saveDraft(kind: String, text: String) {
        prefs.saveDraft(kind, text)
    }

    fun submitPost(
        kind: String,
        title: String,
        content: String,
        imageUris: List<Uri>,
        onFinished: (Boolean) -> Unit
    ) {
        if (!_uiState.value.signedIn) {
            toast("Sign in under Me to publish posts.", "请先在「我的」登录账号。")
            onFinished(false)
            return
        }
        viewModelScope.launch {
            val encoded = imageUris.mapNotNull { packManager.encodeImageBase64(it) }
            val cfg = if (kind == "config") _uiState.value.gfx.values else emptyMap()
            api.submitPost(kind, title.trim(), content.trim(), cfg, encoded)
                .onSuccess {
                    prefs.saveDraft(kind, "")
                    toast("Post published.", "发布成功。")
                    onFinished(true)
                    loadPosts()
                }
                .onFailure { err ->
                    toastRaw(err.message ?: "Post failed")
                    onFinished(false)
                }
        }
    }

    fun signIn(account: String, password: String) {
        _uiState.update { it.copy(authBusy = true, authError = "") }
        viewModelScope.launch {
            api.signIn(account.trim(), password)
                .onSuccess { profile ->
                    _uiState.update {
                        it.copy(signedIn = true, authBusy = false, me = profile, authError = "")
                    }
                    toast("Signed in as ${profile.nickname}.", "已登录：${profile.nickname}")
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(authBusy = false, authError = err.message ?: "Sign-in failed")
                    }
                }
        }
    }

    fun signOut() {
        prefs.authToken = ""
        _uiState.update { it.copy(signedIn = false, me = null, authError = "") }
        toast("Signed out.", "已退出登录。")
    }

    private fun refreshMe() {
        viewModelScope.launch {
            api.fetchMe()
                .onSuccess { p -> _uiState.update { it.copy(signedIn = true, me = p) } }
                .onFailure {
                    // Keep token until explicit sign-out if temporarily offline
                }
        }
    }

    fun dailyCheckIn() {
        viewModelScope.launch {
            api.checkIn()
                .onSuccess { p ->
                    _uiState.update { it.copy(me = p) }
                    toast("Check-in complete!", "签到成功！")
                }
                .onFailure { err -> toastRaw(err.message ?: "Check-in failed") }
        }
    }

    fun loadLedger(isPoints: Boolean) {
        _uiState.update { it.copy(ledgerIsPoints = isPoints, ledgerState = UiResult.Loading) }
        viewModelScope.launch {
            api.fetchLedger(isPoints)
                .onSuccess { items -> _uiState.update { it.copy(ledgerState = UiResult.Success(items)) } }
                .onFailure { err -> _uiState.update { it.copy(ledgerState = UiResult.Error(err.message ?: "Error")) } }
        }
    }

    private fun loadStickers() {
        _uiState.update { it.copy(stickersState = UiResult.Loading) }
        viewModelScope.launch {
            api.fetchStickers()
                .onSuccess { (pts, packs) ->
                    _uiState.update { it.copy(stickerPoints = pts, stickersState = UiResult.Success(packs)) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(stickersState = UiResult.Error(err.message ?: "Unavailable")) }
                }
        }
    }
}

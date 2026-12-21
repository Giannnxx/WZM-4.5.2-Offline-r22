package com.aistudio.wzmoffline

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.aistudio.wzmoffline.data.AppConstants
import com.aistudio.wzmoffline.data.L10n
import com.aistudio.wzmoffline.data.SessionPhase
import com.aistudio.wzmoffline.ui.components.FloatingBallOverlay
import com.aistudio.wzmoffline.ui.components.FpsOverlayChip
import com.aistudio.wzmoffline.ui.screens.AboutScreen
import com.aistudio.wzmoffline.ui.screens.CommunityScreen
import com.aistudio.wzmoffline.ui.screens.GraphicsScreen
import com.aistudio.wzmoffline.ui.screens.LauncherScreen
import com.aistudio.wzmoffline.ui.screens.MatchScreen
import com.aistudio.wzmoffline.ui.screens.ToolsScreen
import com.aistudio.wzmoffline.ui.state.MainViewModel
import com.aistudio.wzmoffline.ui.theme.AmberAccent
import com.aistudio.wzmoffline.ui.theme.AmberTint
import com.aistudio.wzmoffline.ui.theme.BgCharcoal
import com.aistudio.wzmoffline.ui.theme.DangerRed
import com.aistudio.wzmoffline.ui.theme.OnAmber
import com.aistudio.wzmoffline.ui.theme.SurfaceRaised
import com.aistudio.wzmoffline.ui.theme.TextMuted
import com.aistudio.wzmoffline.ui.theme.TextPrimary
import com.aistudio.wzmoffline.ui.theme.TextSub
import com.aistudio.wzmoffline.ui.theme.WzmOfflineTheme
import kotlinx.serialization.Serializable

@Serializable data object RouteMatch
@Serializable data object RouteGraphics
@Serializable data object RouteCommunity
@Serializable data object RouteTools
@Serializable data object RouteAbout

private data class NavTab(
    val route: Any,
    val routeName: String,
    val labelEn: String,
    val labelZh: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val NAV_TABS = listOf(
    NavTab(RouteMatch, "RouteMatch", "Match", "对局", Icons.Filled.SportsEsports, Icons.Outlined.SportsEsports),
    NavTab(RouteGraphics, "RouteGraphics", "Graphics", "画面", Icons.Filled.Tune, Icons.Outlined.Tune),
    NavTab(RouteCommunity, "RouteCommunity", "Community", "社区", Icons.Filled.Forum, Icons.Outlined.Forum),
    NavTab(RouteTools, "RouteTools", "Tools", "工具", Icons.Filled.Build, Icons.Outlined.Build),
    NavTab(RouteAbout, "RouteAbout", "About", "关于", Icons.Filled.Info, Icons.Outlined.Info)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WzmOfflineTheme {
                val vm: MainViewModel = viewModel()
                val uiState by vm.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(uiState.highRefresh) {
                    applyHighRefreshRate(uiState.highRefresh)
                }

                WzmAppRoot(vm = vm, uiState = uiState)
            }
        }
    }

    private fun applyHighRefreshRate(enable: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val disp = display ?: return
            val mode = if (enable) disp.supportedModes.maxByOrNull { it.refreshRate } else null
            val params: WindowManager.LayoutParams = window.attributes
            params.preferredDisplayModeId = mode?.modeId ?: 0
            window.attributes = params
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WzmAppRoot(
    vm: MainViewModel,
    uiState: com.aistudio.wzmoffline.ui.state.AppUiState
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: ""

    LaunchedEffect(Unit) {
        vm.toasts.collect { msg ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(BgCharcoal)) {
        Crossfade(targetState = uiState.showLauncher, label = "launcher_crossfade") { showingLauncher ->
            if (showingLauncher) {
                Box(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                    LauncherScreen(
                        isZh = uiState.isZh,
                        state = uiState.launcher,
                        onEnterLobby = vm::enterLobby,
                        onImportZip = vm::importDataPack,
                        onOpenMirror = { vm.openExternalUrl(uiState.launcher.packMirrorUrl) },
                        onCopyText = vm::copyToClipboard,
                        onRecheck = vm::startLauncherCheck,
                        onToggleLang = vm::toggleLanguage
                    )
                }
            } else {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useRail = maxWidth >= 600.dp

                    Row(modifier = Modifier.fillMaxSize()) {
                        if (useRail) {
                            NavigationRail(
                                containerColor = SurfaceRaised,
                                contentColor = TextSub,
                                windowInsets = WindowInsets.safeDrawing
                            ) {
                                Spacer(modifier = Modifier.weight(0.5f))
                                NAV_TABS.forEach { tab ->
                                    val selected = currentRoute.contains(tab.routeName)
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = {
                                            navController.navigate(tab.route) {
                                                popUpTo(RouteMatch) { saveState = true }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = if (uiState.isZh) tab.labelZh else tab.labelEn
                                            )
                                        },
                                        label = { Text(if (uiState.isZh) tab.labelZh else tab.labelEn) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = AmberAccent,
                                            selectedTextColor = AmberAccent,
                                            indicatorColor = AmberTint,
                                            unselectedIconColor = TextMuted,
                                            unselectedTextColor = TextMuted
                                        )
                                    )
                                }
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }

                        Scaffold(
                            containerColor = BgCharcoal,
                            snackbarHost = { SnackbarHost(snackbarHostState) },
                            topBar = {
                                TopAppBar(
                                    colors = TopAppBarDefaults.topAppBarColors(
                                        containerColor = SurfaceRaised,
                                        titleContentColor = TextPrimary
                                    ),
                                    title = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "WZM",
                                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                                color = TextPrimary
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = AppConstants.VERSION_LABEL,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = AmberAccent
                                            )
                                        }
                                    },
                                    actions = {
                                        IconButton(
                                            onClick = vm::openNoticeDialog,
                                            modifier = Modifier.testTag("topbar_notice_button")
                                        ) {
                                            Box {
                                                Icon(
                                                    imageVector = Icons.Outlined.Notifications,
                                                    contentDescription = stringResource(R.string.cd_notifications),
                                                    tint = TextSub
                                                )
                                                if (uiState.notice.unread) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(8.dp)
                                                            .clip(CircleShape)
                                                            .background(DangerRed)
                                                            .align(Alignment.TopEnd)
                                                    )
                                                }
                                            }
                                        }
                                        TextButton(
                                            onClick = vm::toggleLanguage,
                                            modifier = Modifier.testTag("topbar_lang_button")
                                        ) {
                                            Text(
                                                text = if (uiState.isZh) "EN" else "中",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = AmberAccent
                                            )
                                        }
                                    }
                                )
                            },
                            bottomBar = {
                                if (!useRail) {
                                    NavigationBar(
                                        containerColor = SurfaceRaised,
                                        windowInsets = WindowInsets.navigationBars
                                    ) {
                                        NAV_TABS.forEach { tab ->
                                            val selected = currentRoute.contains(tab.routeName)
                                            NavigationBarItem(
                                                selected = selected,
                                                onClick = {
                                                    navController.navigate(tab.route) {
                                                        popUpTo(RouteMatch) { saveState = true }
                                                        launchSingleTop = true
                                                        restoreState = true
                                                    }
                                                },
                                                icon = {
                                                    Icon(
                                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                        contentDescription = if (uiState.isZh) tab.labelZh else tab.labelEn
                                                    )
                                                },
                                                label = {
                                                    Text(
                                                        text = if (uiState.isZh) tab.labelZh else tab.labelEn,
                                                        maxLines = 1
                                                    )
                                                },
                                                colors = NavigationBarItemDefaults.colors(
                                                    selectedIconColor = AmberAccent,
                                                    selectedTextColor = AmberAccent,
                                                    indicatorColor = AmberTint,
                                                    unselectedIconColor = TextMuted,
                                                    unselectedTextColor = TextMuted
                                                ),
                                                modifier = Modifier.testTag("nav_${tab.routeName.lowercase()}")
                                            )
                                        }
                                    }
                                }
                            }
                        ) { innerPadding ->
                            NavHost(
                                navController = navController,
                                startDestination = RouteMatch,
                                modifier = Modifier.padding(innerPadding)
                            ) {
                                composable<RouteMatch> {
                                    MatchScreen(
                                        state = uiState,
                                        onSelectMap = vm::selectMap,
                                        onSelectMode = vm::selectMode,
                                        onSelectDifficulty = vm::selectDifficulty,
                                        onSelectClass = vm::selectClass,
                                        onRandomLoadout = vm::setRandomLoadout,
                                        onThirdPerson = vm::setThirdPerson,
                                        onEnemiesChange = vm::setEnemies,
                                        onFriendsChange = vm::setFriends,
                                        onPlayAction = vm::onPlayAction
                                    )
                                }
                                composable<RouteGraphics> {
                                    GraphicsScreen(
                                        state = uiState,
                                        onSelectSubTab = vm::selectGfxSubTab,
                                        onGfxOnChange = vm::setGfxOn,
                                        onCellDlChange = vm::setCellDl,
                                        onSetGfx = vm::setGfxSetting,
                                        onResetDefaults = vm::resetGfxDefaults
                                    )
                                }
                                composable<RouteCommunity> {
                                    CommunityScreen(
                                        state = uiState,
                                        onSelectSection = vm::selectCommunitySection,
                                        onSelectSort = vm::setCommunitySort,
                                        onSearchQueryChange = vm::updateSearchQuery,
                                        onRefresh = vm::loadPosts,
                                        onOpenPost = vm::openPostDetail,
                                        onClosePost = vm::closePostDetail,
                                        onToggleLike = vm::toggleLike,
                                        onToggleFav = vm::toggleFav,
                                        onApplyConfig = vm::applySharedConfig,
                                        onSubmitComment = vm::submitComment,
                                        onGetDraft = vm::getDraft,
                                        onSaveDraft = vm::saveDraft,
                                        onSubmitPost = vm::submitPost,
                                        onSignIn = vm::signIn,
                                        onSignOut = vm::signOut,
                                        onCheckIn = vm::dailyCheckIn,
                                        onLoadLedger = vm::loadLedger
                                    )
                                }
                                composable<RouteTools> {
                                    ToolsScreen(
                                        state = uiState,
                                        onFpsOverlayChange = vm::setFpsOverlay,
                                        onHighRefreshChange = vm::setHighRefresh,
                                        onBallModeChange = vm::setBallMode,
                                        onBallAlphaChange = vm::setBallAlpha,
                                        onPadKeepChange = vm::setPadKeep,
                                        onExportLogs = vm::exportDiagnosticLogs,
                                        onCheckUpdates = vm::checkScriptUpdateNow,
                                        onOpenPackPage = vm::openLauncherPackView
                                    )
                                }
                                composable<RouteAbout> {
                                    AboutScreen(
                                        isZh = uiState.isZh,
                                        build = uiState.launcher.currentBuild,
                                        onCopy = vm::copyToClipboard,
                                        onOpenUrl = vm::openExternalUrl
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Live FPS overlay chip when enabled in Tools
        if (uiState.fpsOverlay && !uiState.showLauncher) {
            FpsOverlayChip(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(start = 10.dp, top = 58.dp)
            )
        }

        // Optional draggable floating quick ball (mirrors Ball.java)
        val showBall = !uiState.showLauncher &&
            (uiState.ballMode == 0 || (uiState.ballMode == 1 && uiState.sessionPhase != SessionPhase.IN_MATCH))
        if (showBall) {
            FloatingBallOverlay(
                alphaFraction = uiState.ballAlpha / 10f,
                onClick = {
                    navController.navigate(RouteMatch) {
                        popUpTo(RouteMatch) { saveState = true }
                        launchSingleTop = true
                    }
                },
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 8.dp)
            )
        }
    }

    if (uiState.showNoticeDialog) {
        AlertDialog(
            onDismissRequest = { vm.dismissNoticeDialog(markRead = false) },
            containerColor = SurfaceRaised,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = L10n.t(uiState.isZh, "Announcement", "公告"),
                    color = TextPrimary
                )
            },
            text = {
                Text(
                    text = if (uiState.notice.text.isNotEmpty()) {
                        buildString {
                            if (uiState.notice.time.isNotEmpty()) appendLine(uiState.notice.time)
                            append(uiState.notice.text)
                        }
                    } else {
                        L10n.t(uiState.isZh, "No announcements yet.", "暂无公告。")
                    },
                    color = TextSub,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = { vm.dismissNoticeDialog(markRead = true) },
                    colors = ButtonDefaults.buttonColors(containerColor = AmberAccent, contentColor = OnAmber),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(L10n.t(uiState.isZh, "OK", "知道了"))
                }
            }
        )
    }
}

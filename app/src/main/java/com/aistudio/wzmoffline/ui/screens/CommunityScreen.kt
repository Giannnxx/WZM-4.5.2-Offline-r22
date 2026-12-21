package com.aistudio.wzmoffline.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.aistudio.wzmoffline.R
import com.aistudio.wzmoffline.data.CommunityPost
import com.aistudio.wzmoffline.data.L10n
import com.aistudio.wzmoffline.data.UiResult
import com.aistudio.wzmoffline.ui.components.LevelBadge
import com.aistudio.wzmoffline.ui.components.TagPill
import com.aistudio.wzmoffline.ui.components.WzmChip
import com.aistudio.wzmoffline.ui.state.AppUiState
import com.aistudio.wzmoffline.ui.theme.AmberAccent
import com.aistudio.wzmoffline.ui.theme.AmberTint
import com.aistudio.wzmoffline.ui.theme.BgCharcoal
import com.aistudio.wzmoffline.ui.theme.ChipTrack
import com.aistudio.wzmoffline.ui.theme.DangerRed
import com.aistudio.wzmoffline.ui.theme.OnAmber
import com.aistudio.wzmoffline.ui.theme.RuleSolid
import com.aistudio.wzmoffline.ui.theme.StatusGreen
import com.aistudio.wzmoffline.ui.theme.SurfaceRaised
import com.aistudio.wzmoffline.ui.theme.TextMuted
import com.aistudio.wzmoffline.ui.theme.TextPrimary
import com.aistudio.wzmoffline.ui.theme.TextSub

@Composable
fun CommunityScreen(
    state: AppUiState,
    onSelectSection: (String) -> Unit,
    onSelectSort: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onOpenPost: (CommunityPost) -> Unit,
    onClosePost: () -> Unit,
    onToggleLike: (CommunityPost) -> Unit,
    onToggleFav: (CommunityPost) -> Unit,
    onApplyConfig: (CommunityPost) -> Unit,
    onSubmitComment: (Int, String, () -> Unit) -> Unit,
    onGetDraft: (String) -> String,
    onSaveDraft: (String, String) -> Unit,
    onSubmitPost: (String, String, String, List<Uri>, (Boolean) -> Unit) -> Unit,
    onSignIn: (String, String) -> Unit,
    onSignOut: () -> Unit,
    onCheckIn: () -> Unit,
    onLoadLedger: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val zh = state.isZh
    var showCompose by remember { mutableStateOf(false) }

    LaunchedEffect(state.commSection) {
        if (state.postsState is UiResult.Idle && state.commSection != "me" && state.commSection != "stickers") {
            onRefresh()
        }
    }

    if (state.selectedPost != null) {
        BackHandler { onClosePost() }
        PostDetailView(
            zh = zh,
            post = state.selectedPost,
            state = state,
            onBack = onClosePost,
            onToggleLike = { onToggleLike(state.selectedPost) },
            onToggleFav = { onToggleFav(state.selectedPost) },
            onApplyConfig = { onApplyConfig(state.selectedPost) },
            onSubmitComment = { txt, done -> onSubmitComment(state.selectedPost.id, txt, done) },
            modifier = modifier
        )
        return
    }

    val sections = listOf(
        Triple("feed", "Square", "广场"),
        Triple("config", "Settings", "配置"),
        Triple("bug", "Bugs", "反馈"),
        Triple("keymap", "Controls", "键位"),
        Triple("gun", "Weapons", "枪械"),
        Triple("follow", "Following", "关注"),
        Triple("search", "Search", "搜索"),
        Triple("stickers", "Stickers", "贴纸"),
        Triple("me", "Me", "我的")
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BgCharcoal)
    ) {
        // Section tabs strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            sections.forEach { (id, en, cn) ->
                WzmChip(
                    label = if (zh) cn else en,
                    selected = state.commSection == id,
                    onClick = { onSelectSection(id) },
                    testTag = "comm_tab_$id"
                )
            }
        }

        when (state.commSection) {
            "me" -> AccountView(
                zh = zh,
                state = state,
                onSignIn = onSignIn,
                onSignOut = onSignOut,
                onCheckIn = onCheckIn,
                onLoadLedger = onLoadLedger
            )
            "stickers" -> StickerShopView(zh = zh, state = state, onRetry = { onSelectSection("stickers") })
            else -> {
                // Sort / Search / Action header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (state.commSection == "search") {
                        OutlinedTextField(
                            value = state.searchQuery,
                            onValueChange = onSearchQueryChange,
                            placeholder = { Text(L10n.t(zh, "Search posts…", "搜索帖子…"), color = TextMuted) },
                            singleLine = true,
                            colors = textFieldColors(),
                            modifier = Modifier.weight(1f).testTag("comm_search_input")
                        )
                        IconButton(onClick = onRefresh, modifier = Modifier.testTag("comm_search_go")) {
                            Icon(Icons.Outlined.Search, contentDescription = "Search", tint = AmberAccent)
                        }
                    } else {
                        if (state.commSection in listOf("feed", "config", "keymap", "gun")) {
                            WzmChip(
                                label = L10n.t(zh, "Latest", "最新"),
                                selected = state.commSort == "new",
                                onClick = { onSelectSort("new") },
                                testTag = "comm_sort_new"
                            )
                            WzmChip(
                                label = L10n.t(zh, "Hot", "热门"),
                                selected = state.commSort == "hot",
                                onClick = { onSelectSort("hot") },
                                testTag = "comm_sort_hot"
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        IconButton(onClick = onRefresh, modifier = Modifier.testTag("comm_refresh_button")) {
                            Icon(Icons.Outlined.Refresh, contentDescription = stringResource(R.string.cd_refresh), tint = TextSub)
                        }
                        Button(
                            onClick = { showCompose = true },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AmberAccent, contentColor = OnAmber),
                            modifier = Modifier.height(48.dp).testTag("comm_compose_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(L10n.t(zh, "Post", "发帖"))
                        }
                    }
                }

                when (val res = state.postsState) {
                    is UiResult.Idle, is UiResult.Loading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = AmberAccent)
                        }
                    }
                    is UiResult.Error -> {
                        EmptyOrErrorState(
                            icon = Icons.Outlined.CloudOff,
                            title = L10n.t(zh, "Could not reach community server", "无法连接社区服务器"),
                            subtitle = res.message,
                            actionLabel = L10n.t(zh, "Retry", "重试"),
                            onAction = onRefresh
                        )
                    }
                    is UiResult.Success -> {
                        if (res.data.isEmpty()) {
                            EmptyOrErrorState(
                                icon = Icons.Outlined.Forum,
                                title = L10n.t(zh, "No posts here yet", "暂时没有帖子"),
                                subtitle = L10n.t(zh, "Pull fresh posts or share your setup.", "刷新看看或发帖分享你的配置。"),
                                actionLabel = L10n.t(zh, "Refresh", "刷新"),
                                onAction = onRefresh
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                items(res.data, key = { it.id }) { post ->
                                    PostCard(
                                        zh = zh,
                                        post = post,
                                        detail = false,
                                        onClick = { onOpenPost(post) },
                                        onLike = { onToggleLike(post) },
                                        onFav = { onToggleFav(post) },
                                        onApply = { onApplyConfig(post) },
                                        modifier = Modifier.widthIn(max = 720.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCompose) {
        ComposePostDialog(
            zh = zh,
            initialKind = if (state.commSection in listOf("bug", "config", "keymap", "gun")) state.commSection else "post",
            getDraft = onGetDraft,
            saveDraft = onSaveDraft,
            onDismiss = { showCompose = false },
            onSubmit = { kind, title, body, uris, cb ->
                onSubmitPost(kind, title, body, uris) { ok ->
                    cb(ok)
                    if (ok) showCompose = false
                }
            }
        )
    }
}

@Composable
private fun PostCard(
    zh: Boolean,
    post: CommunityPost,
    detail: Boolean,
    onClick: () -> Unit,
    onLike: () -> Unit,
    onFav: () -> Unit,
    onApply: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SurfaceRaised,
        border = BorderStroke(1.dp, RuleSolid),
        modifier = modifier
            .fillMaxWidth()
            .then(if (!detail) Modifier.clickable(onClick = onClick) else Modifier)
            .testTag("post_card_${post.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(ChipTrack),
                    contentAlignment = Alignment.Center
                ) {
                    if (post.author.avatar.isNotEmpty()) {
                        AsyncImage(
                            model = post.author.avatar,
                            contentDescription = post.author.nickname,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = post.author.nickname.take(1).uppercase().ifEmpty { "W" },
                            color = AmberAccent,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = post.author.nickname.ifEmpty { "Player" },
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (post.author.lv > 0) LevelBadge(post.author.lv)
                        if (post.author.role == "dev") TagPill(L10n.t(zh, "Dev", "开发者"), AmberAccent)
                        if (post.pinned) TagPill(L10n.t(zh, "Pinned", "置顶"), AmberAccent)
                        when (post.kind) {
                            "bug" -> TagPill(L10n.t(zh, "Bug", "反馈"), DangerRed)
                            "config" -> TagPill(L10n.t(zh, "Config", "配置"), StatusGreen)
                            "keymap" -> TagPill(L10n.t(zh, "Controls", "键位"), TextSub)
                            "gun" -> TagPill(L10n.t(zh, "Weapon", "枪械"), TextSub)
                        }
                    }
                    Text(
                        text = buildString {
                            append(if (detail) L10n.formatDateTime(post.createdAt) else L10n.formatAgo(zh, post.createdAt))
                            if (post.device.isNotEmpty()) append(" · ${post.device}")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }

            if (post.title.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = post.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
            }

            if (post.content.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = post.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary,
                    maxLines = if (detail) Int.MAX_VALUE else 5,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (post.kind == "config" && post.configValues.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ChipTrack,
                    border = BorderStroke(1.dp, RuleSolid)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.Tune, contentDescription = null, tint = AmberAccent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = L10n.t(
                                zh,
                                "${post.configValues.size} graphics parameters",
                                "包含 ${post.configValues.size} 项画质参数"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSub,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = onApply,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AmberAccent, contentColor = OnAmber),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(L10n.t(zh, "Apply", "套用"))
                        }
                    }
                }
            }

            if (post.images.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    post.images.take(3).forEach { url ->
                        AsyncImage(
                            model = url,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1.33f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(ChipTrack)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ActionCountButton(
                    icon = if (post.liked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    label = if (post.likes > 0) L10n.formatCount(zh, post.likes) else L10n.t(zh, "Like", "赞"),
                    tint = if (post.liked) DangerRed else TextSub,
                    onClick = onLike
                )
                ActionCountButton(
                    icon = Icons.Outlined.ChatBubbleOutline,
                    label = if (post.comments > 0) L10n.formatCount(zh, post.comments) else L10n.t(zh, "Reply", "评论"),
                    tint = TextSub,
                    onClick = onClick
                )
                ActionCountButton(
                    icon = if (post.faved) Icons.Filled.Star else Icons.Outlined.StarBorder,
                    label = if (post.favs > 0) L10n.formatCount(zh, post.favs) else L10n.t(zh, "Save", "收藏"),
                    tint = if (post.faved) AmberAccent else TextSub,
                    onClick = onFav
                )
                Spacer(modifier = Modifier.weight(1f))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Visibility, contentDescription = null, tint = TextMuted, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(L10n.formatCount(zh, post.views), style = MaterialTheme.typography.bodySmall, color = TextMuted)
                }
            }
        }
    }
}

@Composable
private fun ActionCountButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(16.dp))
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = tint)
    }
}

@Composable
private fun PostDetailView(
    zh: Boolean,
    post: CommunityPost,
    state: AppUiState,
    onBack: () -> Unit,
    onToggleLike: () -> Unit,
    onToggleFav: () -> Unit,
    onApplyConfig: () -> Unit,
    onSubmitComment: (String, () -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    var replyText by remember { mutableStateOf("") }

    Column(modifier = modifier.fillMaxSize().background(BgCharcoal)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("post_detail_back")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = TextPrimary)
            }
            Text(text = L10n.t(zh, "Post", "帖子详情"), style = MaterialTheme.typography.titleLarge, color = TextPrimary)
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                PostCard(
                    zh = zh, post = post, detail = true,
                    onClick = {}, onLike = onToggleLike, onFav = onToggleFav, onApply = onApplyConfig
                )
            }
            item {
                Text(
                    text = L10n.t(zh, "Replies (${post.comments})", "评论 (${post.comments})"),
                    style = MaterialTheme.typography.titleSmall,
                    color = TextSub
                )
            }
            when (val cm = state.commentsState) {
                is UiResult.Loading -> item {
                    Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = AmberAccent, modifier = Modifier.size(24.dp))
                    }
                }
                is UiResult.Error -> item {
                    Text(cm.message, color = DangerRed, style = MaterialTheme.typography.bodySmall)
                }
                is UiResult.Success -> {
                    if (cm.data.isEmpty()) {
                        item {
                            Text(
                                L10n.t(zh, "No replies yet.", "还没有评论。"),
                                color = TextMuted,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    } else {
                        items(cm.data, key = { it.id }) { c ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = SurfaceRaised,
                                border = BorderStroke(1.dp, RuleSolid),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(c.author.nickname.ifEmpty { "Player" }, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                                        if (c.author.lv > 0) LevelBadge(c.author.lv)
                                        Spacer(modifier = Modifier.weight(1f))
                                        Text(L10n.formatAgo(zh, c.createdAt), style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(c.content, style = MaterialTheme.typography.bodyMedium, color = TextSub)
                                }
                            }
                        }
                    }
                }
                else -> Unit
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceRaised)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = replyText,
                onValueChange = { replyText = it },
                placeholder = { Text(L10n.t(zh, "Write a reply…", "说点什么…"), color = TextMuted) },
                singleLine = true,
                colors = textFieldColors(),
                modifier = Modifier.weight(1f).testTag("reply_input")
            )
            IconButton(
                onClick = { onSubmitComment(replyText) { replyText = "" } },
                modifier = Modifier.testTag("reply_send_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = AmberAccent)
            }
        }
    }
}

@Composable
private fun AccountView(
    zh: Boolean,
    state: AppUiState,
    onSignIn: (String, String) -> Unit,
    onSignOut: () -> Unit,
    onCheckIn: () -> Unit,
    onLoadLedger: (Boolean) -> Unit
) {
    var account by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showLedger by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (!state.signedIn || state.me == null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SurfaceRaised,
                        border = BorderStroke(1.dp, RuleSolid)
                    ) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = L10n.t(zh, "Sign in to WZM Community", "登录 WZM 社区账号"),
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = L10n.t(
                                    zh,
                                    "Use your community account to post, check in, earn points, and sync stickers.",
                                    "登录同一社区账号，即可发帖、签到、领积分与使用贴纸。"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSub
                            )
                            OutlinedTextField(
                                value = account,
                                onValueChange = { account = it },
                                label = { Text(L10n.t(zh, "Account or email", "账号或邮箱")) },
                                singleLine = true,
                                colors = textFieldColors(),
                                modifier = Modifier.fillMaxWidth().testTag("login_account_input")
                            )
                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = { Text(L10n.t(zh, "Password", "密码")) },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                colors = textFieldColors(),
                                modifier = Modifier.fillMaxWidth().testTag("login_password_input")
                            )
                            if (state.authError.isNotEmpty()) {
                                Text(state.authError, color = DangerRed, style = MaterialTheme.typography.bodySmall)
                            }
                            Button(
                                onClick = { onSignIn(account, password) },
                                enabled = !state.authBusy,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AmberAccent, contentColor = OnAmber),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("login_submit_button")
                            ) {
                                Text(
                                    if (state.authBusy) L10n.t(zh, "Signing in…", "登录中…")
                                    else L10n.t(zh, "Sign in", "登录")
                                )
                            }
                        }
                    }
                } else {
                    val u = state.me
                    val span = (u.next - u.floor).coerceAtLeast(1)
                    val progress = if (u.lv >= 10) 1f else ((u.exp - u.floor).toFloat() / span).coerceIn(0f, 1f)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SurfaceRaised,
                        border = BorderStroke(1.dp, RuleSolid)
                    ) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Box(
                                    modifier = Modifier.size(52.dp).clip(CircleShape).background(ChipTrack),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(u.nickname.take(1).uppercase().ifEmpty { "W" }, color = AmberAccent, style = MaterialTheme.typography.headlineMedium)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(u.nickname, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                                        LevelBadge(u.lv)
                                    }
                                    Text("${u.points} ${L10n.t(zh, "pts", "积分")} · ${u.exp} / ${u.next} XP", style = MaterialTheme.typography.bodySmall, color = TextSub)
                                }
                            }
                            LinearProgressIndicator(
                                progress = { progress },
                                color = AmberAccent,
                                trackColor = ChipTrack,
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = onCheckIn,
                                    enabled = !u.signed,
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = AmberAccent, contentColor = OnAmber),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("checkin_button")
                                ) {
                                    Text(
                                        if (u.signed) L10n.t(zh, "Checked in", "今日已签")
                                        else L10n.t(zh, "Daily check-in", "每日签到")
                                    )
                                }
                                OutlinedButton(
                                    onClick = onSignOut,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, RuleSolid),
                                    modifier = Modifier.height(48.dp).testTag("signout_button")
                                ) {
                                    Text(L10n.t(zh, "Sign out", "退出"), color = TextSub)
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { showLedger = true; onLoadLedger(false) },
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Text(L10n.t(zh, "XP history", "经验明细"), color = TextSub)
                                }
                                OutlinedButton(
                                    onClick = { showLedger = true; onLoadLedger(true) },
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Text(L10n.t(zh, "Points history", "积分明细"), color = TextSub)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLedger) {
        AlertDialog(
            onDismissRequest = { showLedger = false },
            containerColor = SurfaceRaised,
            title = {
                Text(
                    if (state.ledgerIsPoints) L10n.t(zh, "Points history", "积分明细")
                    else L10n.t(zh, "XP history", "经验明细"),
                    color = TextPrimary
                )
            },
            text = {
                when (val l = state.ledgerState) {
                    is UiResult.Loading -> CircularProgressIndicator(color = AmberAccent)
                    is UiResult.Error -> Text(l.message, color = DangerRed)
                    is UiResult.Success -> {
                        if (l.data.isEmpty()) Text(L10n.t(zh, "No entries yet.", "还没有记录。"), color = TextMuted)
                        else Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            l.data.take(10).forEach { entry ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(entry.label, color = TextPrimary, style = MaterialTheme.typography.bodySmall)
                                    Text(
                                        "${if (entry.delta > 0) "+" else ""}${entry.delta}",
                                        color = if (entry.delta > 0) AmberAccent else TextSub,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
                    }
                    else -> Unit
                }
            },
            confirmButton = {
                TextButton(onClick = { showLedger = false }) {
                    Text(L10n.t(zh, "Close", "关闭"), color = AmberAccent)
                }
            }
        )
    }
}

@Composable
private fun StickerShopView(zh: Boolean, state: AppUiState, onRetry: () -> Unit) {
    when (val res = state.stickersState) {
        is UiResult.Idle, is UiResult.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = AmberAccent)
        }
        is UiResult.Error -> EmptyOrErrorState(
            icon = Icons.Outlined.CloudOff,
            title = L10n.t(zh, "Sticker shop unavailable", "贴纸商店暂时不可用"),
            subtitle = res.message,
            actionLabel = L10n.t(zh, "Retry", "重试"),
            onAction = onRetry
        )
        is UiResult.Success -> {
            if (res.data.isEmpty()) {
                EmptyOrErrorState(
                    icon = Icons.Outlined.Forum,
                    title = L10n.t(zh, "No sticker packs yet", "商店还没有上架贴纸"),
                    subtitle = "${state.stickerPoints} ${L10n.t(zh, "points available", "积分可用")}",
                    actionLabel = L10n.t(zh, "Refresh", "刷新"),
                    onAction = onRetry
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Text(
                            text = L10n.t(zh, "Balance: ${state.stickerPoints} pts", "当前积分：${state.stickerPoints}"),
                            style = MaterialTheme.typography.titleMedium,
                            color = AmberAccent
                        )
                    }
                    items(res.data, key = { it.id }) { pack ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceRaised,
                            border = BorderStroke(1.dp, RuleSolid),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AsyncImage(
                                    model = pack.coverUrl,
                                    contentDescription = pack.name,
                                    modifier = Modifier.size(56.dp).clip(RoundedCornerShape(8.dp)).background(ChipTrack)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        if (zh || pack.nameEn.isEmpty()) pack.name else pack.nameEn,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary
                                    )
                                    Text(
                                        L10n.t(zh, "${pack.count} stickers", "${pack.count} 张"),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMuted
                                    )
                                }
                                TagPill(
                                    text = when {
                                        pack.owned -> L10n.t(zh, "Owned", "已拥有")
                                        pack.price > 0 -> "${pack.price} pts"
                                        else -> L10n.t(zh, "Free", "免费")
                                    },
                                    color = if (pack.owned) StatusGreen else AmberAccent
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ComposePostDialog(
    zh: Boolean,
    initialKind: String,
    getDraft: (String) -> String,
    saveDraft: (String, String) -> Unit,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, List<Uri>, (Boolean) -> Unit) -> Unit
) {
    var kind by remember { mutableStateOf(initialKind) }
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf(getDraft(initialKind)) }
    var busy by remember { mutableStateOf(false) }
    val pickedImages = remember { mutableStateListOf<Uri>() }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(6)
    ) { uris ->
        uris.forEach { if (pickedImages.size < 6 && it !in pickedImages) pickedImages.add(it) }
    }

    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        containerColor = SurfaceRaised,
        title = { Text(L10n.t(zh, "New post", "发帖"), color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("post" to ("Post" to "帖子"), "bug" to ("Bug" to "反馈"), "config" to ("Config" to "分享配置")).forEach { (k, labels) ->
                        WzmChip(
                            label = if (zh) labels.second else labels.first,
                            selected = kind == k,
                            onClick = {
                                saveDraft(kind, content)
                                kind = k
                                content = getDraft(k)
                            }
                        )
                    }
                }
                if (kind == "config") {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(L10n.t(zh, "Config title", "配置名称")) },
                        singleLine = true,
                        colors = textFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it; saveDraft(kind, it) },
                    label = { Text(L10n.t(zh, "Share details…", "写点什么…")) },
                    minLines = 3,
                    maxLines = 6,
                    colors = textFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("compose_body_input")
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Outlined.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("${pickedImages.size}/6")
                    }
                    if (pickedImages.isNotEmpty()) {
                        TextButton(onClick = { pickedImages.clear() }) {
                            Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.cd_close), modifier = Modifier.size(16.dp))
                            Text(L10n.t(zh, "Clear", "清空"))
                        }
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !busy) {
                Text(L10n.t(zh, "Cancel", "取消"), color = TextSub)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    busy = true
                    onSubmit(kind, title, content, pickedImages.toList()) { busy = false }
                },
                enabled = !busy && (content.isNotBlank() || kind == "config" || pickedImages.isNotEmpty()),
                colors = ButtonDefaults.buttonColors(containerColor = AmberAccent, contentColor = OnAmber)
            ) {
                Text(if (busy) L10n.t(zh, "Posting…", "发布中…") else L10n.t(zh, "Publish", "发布"))
            }
        }
    )
}

@Composable
private fun EmptyOrErrorState(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = null, tint = TextMuted, modifier = Modifier.size(44.dp))
        Spacer(modifier = Modifier.height(12.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        if (subtitle.isNotEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedButton(
            onClick = onAction,
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.6f)),
            modifier = Modifier.height(48.dp)
        ) {
            Text(actionLabel, color = AmberAccent)
        }
    }
}

@Composable
private fun textFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AmberAccent,
    unfocusedBorderColor = RuleSolid,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedLabelColor = AmberAccent,
    unfocusedLabelColor = TextMuted,
    cursorColor = AmberAccent
)

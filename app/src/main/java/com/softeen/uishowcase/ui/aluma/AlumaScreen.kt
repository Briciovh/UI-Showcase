package com.softeen.uishowcase.ui.aluma

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.softeen.uishowcase.R
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// --- Palette (night forest, peach and mint) ---

private val AlumaNight = Color(0xFF0E1C19)
private val AlumaMoss  = Color(0xFF17302A)
private val AlumaPeach = Color(0xFFFFB08C)
private val AlumaMint  = Color(0xFF9ADBB8)
private val AlumaSand  = Color(0xFFF5EBDD)

private val AlumaColors = darkColorScheme(
    primary              = AlumaPeach,
    onPrimary            = Color(0xFF45180A),
    primaryContainer     = Color(0xFF5A3224),
    onPrimaryContainer   = Color(0xFFFFE0D2),
    secondary            = AlumaMint,
    onSecondary          = Color(0xFF00382A),
    secondaryContainer   = Color(0xFF24493D),
    onSecondaryContainer = Color(0xFFD6F5E5),
    background           = AlumaNight,
    onBackground         = AlumaSand,
    surface              = AlumaNight,
    onSurface            = AlumaSand,
    surfaceVariant       = AlumaMoss,
    onSurfaceVariant     = Color(0xFFB9C9C1),
    surfaceContainer     = AlumaMoss,
    surfaceContainerHigh = Color(0xFF1F3B34),
    surfaceContainerLow  = AlumaMoss
)

@Composable
private fun AlumaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = AlumaColors, content = content)
}

// --- Fake data (demo content only) ---

private data class Group(
    val id: Int,
    val name: String,
    val topic: String,
    val moderator: String,
    val members: Int,
    val nextMeeting: String,
    val color: Color
)

private data class Post(val id: Int, val group: Int, val alias: String, val text: String, val mine: Boolean = false)

private val groups = listOf(
    Group(0, "Amanecer", "Ánimo bajo y rutinas que ayudan", "Mod. Sauce", 14, "Martes 19:00", Color(0xFFFFB08C)),
    Group(1, "Puente", "Acompañar a alguien con depresión", "Mod. Coral", 9, "Miércoles 18:00", Color(0xFF9ADBB8)),
    Group(2, "Marea", "Duelo y cambios difíciles", "Mod. Lino", 11, "Jueves 20:00", Color(0xFF9EC8FF)),
    Group(3, "Brote", "Primeros pasos para pedir ayuda", "Mod. Sauce", 7, "Sábado 11:00", Color(0xFFF2D478)),
    Group(4, "Faro", "Noches largas y soledad", "Mod. Coral", 16, "Diario 22:00", Color(0xFFD3B4F5))
)

private val seedPosts = groups.flatMap { group ->
    listOf(
        Post(group.id * 10, group.id, "Colibrí", "Qué gusto leerlos. Hoy logré salir a caminar un rato."),
        Post(group.id * 10 + 1, group.id, "Nogal", "Eso es un gran paso. A mí me ayuda avisarle a alguien cuando salgo."),
        Post(group.id * 10 + 2, group.id, "Brisa", "Llegué con pocas ganas, pero aquí estoy.")
    )
}

private val avatarColors = listOf(AlumaPeach, AlumaMint, Color(0xFF9EC8FF), Color(0xFFD3B4F5), Color(0xFFF2D478))

// Phrases that trigger a supportive check before a message is posted
private val distressPhrases = listOf("no puedo más", "no puedo mas", "can't go on", "não aguento mais")
private val longNumber = Regex("(\\d[\\s-]?){7,}")

private enum class SendCheck { PersonalData, Distress }

// --- Screen ---

@Composable
fun AlumaScreen(navController: NavController) {
    AlumaTheme { AlumaContent(navController) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AlumaContent(navController: NavController) {
    var tab by remember { mutableIntStateOf(0) }
    var openGroup by remember { mutableStateOf<Group?>(null) }
    var joining by remember { mutableStateOf<Group?>(null) }
    var showHelp by remember { mutableStateOf(false) }
    var alias by remember { mutableStateOf("Luciérnaga") }
    var avatar by remember { mutableIntStateOf(0) }

    val joined = remember { mutableStateListOf(0) }
    val posts = remember { mutableStateListOf<Post>().apply { addAll(seedPosts) } }
    val blocked = remember { mutableStateListOf<String>() }
    val interests = remember { mutableStateListOf(0) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    fun notify(message: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    BackHandler(enabled = openGroup != null) { openGroup = null }

    val tabLabels = listOf(
        stringResource(R.string.aluma_tab_circles),
        stringResource(R.string.aluma_tab_chats),
        stringResource(R.string.aluma_tab_learn),
        stringResource(R.string.aluma_tab_profile)
    )
    val tabIcons = listOf(Icons.Default.Favorite, Icons.Default.Email, Icons.Default.Info, Icons.Default.AccountCircle)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(openGroup?.name ?: stringResource(R.string.aluma_title), fontWeight = FontWeight.Bold)
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (openGroup != null) openGroup = null else navController.popBackStack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.common_back))
                    }
                },
                actions = {
                    // Help stays one tap away on every screen
                    FilledTonalButton(onClick = { showHelp = true }, modifier = Modifier.padding(end = 8.dp)) {
                        Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.aluma_help_short))
                    }
                }
            )
        },
        bottomBar = {
            if (openGroup == null) {
                NavigationBar {
                    tabLabels.forEachIndexed { index, label ->
                        NavigationBarItem(
                            selected = tab == index,
                            onClick = { tab = index },
                            icon = { Icon(tabIcons[index], contentDescription = null) },
                            label = { Text(label, maxLines = 1) }
                        )
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        val group = openGroup
        when {
            group != null -> GroupChat(
                padding = padding,
                group = group,
                alias = alias,
                posts = posts,
                blocked = blocked,
                notify = ::notify,
                onHelp = { showHelp = true }
            )
            tab == 0 -> CirclesTab(
                padding = padding,
                joined = joined,
                onJoin = { joining = it },
                onLeave = { joined.remove(it.id) },
                onOpen = { openGroup = it }
            )
            tab == 1 -> ChatsTab(padding, joined, posts, blocked, onOpen = { openGroup = it })
            tab == 2 -> LearnTab(padding)
            else -> ProfileTab(
                padding = padding,
                alias = alias,
                onAlias = { alias = it },
                avatar = avatar,
                onAvatar = { avatar = it },
                interests = interests,
                blocked = blocked,
                groupCount = joined.size
            )
        }
    }

    joining?.let { group ->
        RulesDialog(
            group = group,
            onAccept = {
                joined.add(group.id)
                joining = null
            },
            onDismiss = { joining = null }
        )
    }

    if (showHelp) {
        HelpDialog(onDismiss = { showHelp = false })
    }
}

// --- Circles: the groups orbit around the person ---

@Composable
private fun CirclesTab(
    padding: PaddingValues,
    joined: List<Int>,
    onJoin: (Group) -> Unit,
    onLeave: (Group) -> Unit,
    onOpen: (Group) -> Unit
) {
    var selected by remember { mutableIntStateOf(0) }
    val group = groups[selected]
    val isMember = group.id in joined

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = padding,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                stringResource(R.string.aluma_circles_title),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
        }
        item { CircleMap(selected, joined) { selected = it } }
        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = AlumaMoss)
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(group.name, style = MaterialTheme.typography.headlineSmall, color = group.color)
                    Text(group.topic)
                    Text(
                        stringResource(R.string.aluma_members, group.members, group.moderator),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        stringResource(R.string.aluma_next_meeting, group.nextMeeting),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    if (isMember) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { onOpen(group) }) {
                                Text(stringResource(R.string.aluma_open_chat))
                            }
                            OutlinedButton(onClick = { onLeave(group) }) {
                                Text(stringResource(R.string.aluma_leave))
                            }
                        }
                    } else {
                        Button(onClick = { onJoin(group) }) { Text(stringResource(R.string.aluma_join)) }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun CircleMap(selected: Int, joined: List<Int>, onSelect: (Int) -> Unit) {
    val transition = rememberInfiniteTransition(label = "pulse")
    val pulse by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 2600), RepeatMode.Reverse),
        label = "pulseScale"
    )
    Box(Modifier.size(310.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(AlumaMint.copy(alpha = 0.18f), radius = 115.dp.toPx(), style = Stroke(1.5.dp.toPx()))
            drawCircle(AlumaPeach.copy(alpha = 0.15f), radius = 50.dp.toPx() * pulse)
            drawCircle(AlumaPeach.copy(alpha = 0.30f), radius = 34.dp.toPx() * pulse)
        }
        Text(stringResource(R.string.aluma_you), fontWeight = FontWeight.Bold)
        groups.forEachIndexed { index, group ->
            // Spread evenly around the ring, starting at the top
            val angle = 2 * PI * index / groups.size - PI / 2
            val isMember = group.id in joined
            Surface(
                shape = CircleShape,
                color = if (isMember) group.color else AlumaMoss,
                contentColor = if (isMember) AlumaNight else AlumaSand,
                border = BorderStroke(if (index == selected) 4.dp else 1.dp, if (index == selected) AlumaSand else group.color),
                modifier = Modifier
                    .offset(x = (115 * cos(angle)).dp, y = (115 * sin(angle)).dp)
                    .size(76.dp)
                    .clip(CircleShape)
                    .selectable(selected = index == selected, onClick = { onSelect(index) })
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(group.name, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun RulesDialog(group: Group, onAccept: () -> Unit, onDismiss: () -> Unit) {
    var agreed by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.aluma_rules_title, group.name)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.aluma_rule_respect))
                Text(stringResource(R.string.aluma_rule_privacy))
                Text(stringResource(R.string.aluma_rule_not_therapy))
                Row(
                    Modifier.fillMaxWidth().toggleable(value = agreed, onValueChange = { agreed = it }),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = agreed, onCheckedChange = null)
                    Spacer(Modifier.width(10.dp))
                    Text(stringResource(R.string.aluma_rules_agree))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onAccept, enabled = agreed) { Text(stringResource(R.string.aluma_join)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.aluma_cancel)) }
        }
    )
}

// --- Chats ---

@Composable
private fun ChatsTab(
    padding: PaddingValues,
    joined: List<Int>,
    posts: List<Post>,
    blocked: List<String>,
    onOpen: (Group) -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = padding) {
        if (joined.isEmpty()) {
            item { Text(stringResource(R.string.aluma_no_groups), Modifier.padding(24.dp)) }
        }
        items(groups.filter { it.id in joined }) { group ->
            val last = posts.lastOrNull { it.group == group.id && it.alias !in blocked }
            ListItem(
                modifier = Modifier.clickable { onOpen(group) },
                headlineContent = { Text(group.name, fontWeight = FontWeight.SemiBold) },
                supportingContent = { Text(last?.text.orEmpty(), maxLines = 1) },
                leadingContent = { Box(Modifier.size(40.dp).background(group.color, CircleShape)) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GroupChat(
    padding: PaddingValues,
    group: Group,
    alias: String,
    posts: MutableList<Post>,
    blocked: MutableList<String>,
    notify: (String) -> Unit,
    onHelp: () -> Unit
) {
    var draft by remember { mutableStateOf("") }
    var pendingCheck by remember { mutableStateOf<SendCheck?>(null) }
    var moderating by remember { mutableStateOf<Post?>(null) }
    var blocking by remember { mutableStateOf<String?>(null) }
    var replyRequests by remember { mutableIntStateOf(0) }
    var typing by remember { mutableStateOf(false) }

    val replyText = stringResource(R.string.aluma_auto_reply)
    val reported = stringResource(R.string.aluma_report_sent)
    val blockedMessage = stringResource(R.string.aluma_blocked_done)

    fun post() {
        val nextId = (posts.maxOfOrNull { it.id } ?: 0) + 1
        posts.add(Post(nextId, group.id, alias, draft.trim(), mine = true))
        draft = ""
        replyRequests++
    }

    // Simulated real-time answer from another member
    LaunchedEffect(replyRequests) {
        if (replyRequests > 0) {
            typing = true
            delay(1800)
            val nextId = (posts.maxOfOrNull { it.id } ?: 0) + 1
            posts.add(Post(nextId, group.id, "Nogal", replyText))
            typing = false
        }
    }

    val visible = posts.filter { it.group == group.id && it.alias !in blocked }

    Column(Modifier.fillMaxSize().padding(padding).imePadding()) {
        Surface(color = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.fillMaxWidth()) {
            Text(
                stringResource(R.string.aluma_moderated_by, group.moderator),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(12.dp)
            )
        }
        LazyColumn(
            modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.Bottom),
            reverseLayout = true
        ) {
            items(visible.asReversed(), key = { it.id }) { item ->
                PostBubble(item, onModerate = { moderating = item })
            }
        }
        AnimatedVisibility(typing) {
            Text(
                stringResource(R.string.aluma_typing),
                color = AlumaMint,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text(stringResource(R.string.aluma_message_hint)) },
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.weight(1f)
            )
            IconButton(
                enabled = draft.isNotBlank(),
                onClick = {
                    val text = draft.lowercase()
                    when {
                        distressPhrases.any { it in text } -> pendingCheck = SendCheck.Distress
                        longNumber.containsMatchIn(text) -> pendingCheck = SendCheck.PersonalData
                        else -> post()
                    }
                }
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, stringResource(R.string.aluma_send))
            }
        }
    }

    pendingCheck?.let { check ->
        val distress = check == SendCheck.Distress
        AlertDialog(
            onDismissRequest = { pendingCheck = null },
            title = {
                Text(stringResource(if (distress) R.string.aluma_distress_title else R.string.aluma_data_title))
            },
            text = {
                Text(stringResource(if (distress) R.string.aluma_distress_body else R.string.aluma_data_body))
            },
            confirmButton = {
                TextButton(onClick = {
                    pendingCheck = null
                    if (distress) onHelp()
                }) {
                    Text(stringResource(if (distress) R.string.aluma_see_help else R.string.aluma_edit_message))
                }
            },
            dismissButton = {
                if (distress) {
                    TextButton(onClick = {
                        pendingCheck = null
                        post()
                    }) {
                        Text(stringResource(R.string.aluma_send_anyway))
                    }
                }
            }
        )
    }

    moderating?.let { target ->
        ReportSheet(
            author = target.alias,
            onReport = {
                moderating = null
                notify(reported)
            },
            onBlock = {
                moderating = null
                blocking = target.alias
            },
            onDismiss = { moderating = null }
        )
    }

    blocking?.let { person ->
        AlertDialog(
            onDismissRequest = { blocking = null },
            title = { Text(stringResource(R.string.aluma_block_title, person)) },
            text = { Text(stringResource(R.string.aluma_block_body)) },
            confirmButton = {
                TextButton(onClick = {
                    blocked.add(person)
                    blocking = null
                    notify(blockedMessage)
                }) {
                    Text(stringResource(R.string.aluma_block))
                }
            },
            dismissButton = {
                TextButton(onClick = { blocking = null }) { Text(stringResource(R.string.aluma_cancel)) }
            }
        )
    }
}

@Composable
private fun PostBubble(post: Post, onModerate: () -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = if (post.mine) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            color = if (post.mine) MaterialTheme.colorScheme.primaryContainer else AlumaMoss,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.weight(1f, fill = false)
        ) {
            Column(Modifier.padding(14.dp)) {
                Text(
                    post.alias,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = AlumaMint
                )
                Text(post.text)
            }
        }
        if (!post.mine) {
            IconButton(onClick = onModerate) {
                Icon(Icons.Default.MoreVert, stringResource(R.string.aluma_moderation))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReportSheet(author: String, onReport: () -> Unit, onBlock: () -> Unit, onDismiss: () -> Unit) {
    var reason by remember { mutableIntStateOf(-1) }
    val reasons = listOf(
        stringResource(R.string.aluma_reason_disrespect),
        stringResource(R.string.aluma_reason_data),
        stringResource(R.string.aluma_reason_risk),
        stringResource(R.string.aluma_reason_spam)
    )
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 24.dp)) {
            Text(stringResource(R.string.aluma_report_title, author), style = MaterialTheme.typography.titleLarge)
            reasons.forEachIndexed { index, label ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .selectable(selected = reason == index, onClick = { reason = index })
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = reason == index, onClick = null)
                    Spacer(Modifier.width(12.dp))
                    Text(label)
                }
            }
            Button(onClick = onReport, enabled = reason >= 0, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.aluma_send_report))
            }
            TextButton(onClick = onBlock, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.aluma_block))
            }
        }
    }
}

// --- Learn ---

@Composable
private fun LearnTab(padding: PaddingValues) {
    val articles = listOf(
        R.string.aluma_info_when_title to R.string.aluma_info_when_body,
        R.string.aluma_info_support_title to R.string.aluma_info_support_body,
        R.string.aluma_info_signs_title to R.string.aluma_info_signs_body,
        R.string.aluma_info_moderation_title to R.string.aluma_info_moderation_body
    )
    var expanded by remember { mutableIntStateOf(0) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = padding,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(articles.size) { index ->
            val (title, body) = articles[index]
            val open = expanded == index
            Surface(
                color = AlumaMoss,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { expanded = if (open) -1 else index }
            ) {
                Column(Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(title), fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        Icon(
                            if (open) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = AlumaPeach
                        )
                    }
                    AnimatedVisibility(open) {
                        Text(stringResource(body), modifier = Modifier.padding(top = 10.dp))
                    }
                }
            }
        }
    }
}

// --- Profile ---

@Composable
private fun ProfileTab(
    padding: PaddingValues,
    alias: String,
    onAlias: (String) -> Unit,
    avatar: Int,
    onAvatar: (Int) -> Unit,
    interests: MutableList<Int>,
    blocked: MutableList<String>,
    groupCount: Int
) {
    var hideActivity by remember { mutableStateOf(true) }
    var allowMessages by remember { mutableStateOf(false) }
    val topics = listOf(
        stringResource(R.string.aluma_topic_mood),
        stringResource(R.string.aluma_topic_grief),
        stringResource(R.string.aluma_topic_loneliness),
        stringResource(R.string.aluma_topic_family)
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = padding,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Box(
                Modifier.size(96.dp).background(avatarColors[avatar], CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    alias.take(1).uppercase(),
                    style = MaterialTheme.typography.displaySmall,
                    color = AlumaNight
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                avatarColors.forEachIndexed { index, color ->
                    Surface(
                        shape = CircleShape,
                        color = color,
                        border = if (index == avatar) BorderStroke(3.dp, AlumaSand) else null,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .selectable(selected = index == avatar, onClick = { onAvatar(index) })
                    ) {}
                }
            }
        }
        item {
            OutlinedTextField(
                value = alias,
                onValueChange = { onAlias(it.take(20)) },
                label = { Text(stringResource(R.string.aluma_alias)) },
                supportingText = { Text(stringResource(R.string.aluma_alias_hint)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            )
        }
        item {
            Row(
                Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                topics.forEachIndexed { index, label ->
                    FilterChip(
                        selected = index in interests,
                        onClick = { if (!interests.remove(index)) interests.add(index) },
                        label = { Text(label) }
                    )
                }
            }
        }
        item { Text(stringResource(R.string.aluma_my_groups, groupCount)) }
        item {
            Column {
                ListItem(
                    headlineContent = { Text(stringResource(R.string.aluma_hide_activity)) },
                    trailingContent = { Switch(checked = hideActivity, onCheckedChange = { hideActivity = it }) }
                )
                ListItem(
                    headlineContent = { Text(stringResource(R.string.aluma_allow_messages)) },
                    trailingContent = { Switch(checked = allowMessages, onCheckedChange = { allowMessages = it }) }
                )
            }
        }
        items(blocked) { person ->
            ListItem(
                headlineContent = { Text(stringResource(R.string.aluma_blocked_person, person)) },
                trailingContent = {
                    TextButton(onClick = { blocked.remove(person) }) {
                        Text(stringResource(R.string.aluma_unblock))
                    }
                }
            )
        }
        item { Spacer(Modifier.height(8.dp)) }
    }
}

// --- Help ---

@Composable
private fun HelpDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.Call, contentDescription = null) },
        title = { Text(stringResource(R.string.aluma_help_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.aluma_help_emergency), fontWeight = FontWeight.SemiBold)
                Text(stringResource(R.string.aluma_help_trusted))
                Text(stringResource(R.string.aluma_help_demo))
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.aluma_close)) }
        }
    )
}

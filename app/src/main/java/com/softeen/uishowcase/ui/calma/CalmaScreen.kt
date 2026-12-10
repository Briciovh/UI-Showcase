package com.softeen.uishowcase.ui.calma

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.softeen.uishowcase.R
import kotlinx.coroutines.launch

// --- Palette (soft lavender + apricot) ---

private val CalmaLavender = Color(0xFF7E6BC4)
private val CalmaApricot  = Color(0xFFF2A97E)
private val CalmaSage     = Color(0xFF8DB89A)

private val CalmaColors = lightColorScheme(
    primary              = CalmaLavender,
    onPrimary            = Color.White,
    primaryContainer     = Color(0xFFE9E2FB),
    onPrimaryContainer   = Color(0xFF251A52),
    secondaryContainer   = Color(0xFFFDE5D6),
    onSecondaryContainer = Color(0xFF4A230C),
    tertiaryContainer    = Color(0xFFDCEFE1),
    onTertiaryContainer  = Color(0xFF143220),
    background           = Color(0xFFFFFBF8),
    onBackground         = Color(0xFF26222F),
    surface              = Color(0xFFFFFBF8),
    onSurface            = Color(0xFF26222F),
    surfaceVariant       = Color(0xFFF2EEF7),
    onSurfaceVariant     = Color(0xFF625C70)
)

@Composable
private fun CalmaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = CalmaColors, content = content)
}

// --- Fake data (demo content only) ---

private data class Room(
    val name: String,
    val topic: String,
    val moderator: String,
    val people: Int,
    val capacity: Int
)

private data class Message(val alias: String, val text: String, val mine: Boolean = false)

private enum class ResourceKind { Line, Center, Professional }

private data class Resource(val name: String, val detail: String, val kind: ResourceKind)

private val rooms = listOf(
    Room("Noches difíciles", "Cuando cuesta dormir y la mente no para", "Mod. Brisa", 8, 12),
    Room("Un día a la vez", "Pequeños avances que vale la pena contar", "Mod. Roble", 11, 12),
    Room("Ansiedad en el trabajo", "Presión, juntas y cómo poner pausas", "Mod. Nube", 5, 15),
    Room("Nuevos comienzos", "Mudanzas, cambios y soledad", "Mod. Brisa", 3, 10)
)

private val seedMessages = listOf(
    Message("Colibrí", "Hoy me costó levantarme, pero salí a caminar diez minutos."),
    Message("Marea", "Eso cuenta muchísimo. A mí me ayuda poner música mientras me preparo."),
    Message("Faro", "Gracias por compartirlo, me animó a intentarlo mañana.")
)

private val resources = listOf(
    Resource("Línea de escucha (ejemplo)", "Atención 24 h · dato de muestra", ResourceKind.Line),
    Resource("Chat de orientación (ejemplo)", "Lunes a domingo · dato de muestra", ResourceKind.Line),
    Resource("Centro comunitario Jacaranda", "Grupos presenciales · centro ficticio", ResourceKind.Center),
    Resource("Casa de apoyo El Puente", "Orientación sin costo · centro ficticio", ResourceKind.Center),
    Resource("Psic. Alba (perfil ficticio)", "Terapia en línea · ansiedad", ResourceKind.Professional),
    Resource("Psic. Teo (perfil ficticio)", "Duelo y acompañamiento", ResourceKind.Professional)
)

// Mood scores for the last seven days, from 1 (very low) to 5 (very good)
private val weekMood = listOf(2, 3, 2, 4, 3, 4, 4)

// --- Screen ---

@Composable
fun CalmaScreen(navController: NavController) {
    CalmaTheme { CalmaContent(navController) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CalmaContent(navController: NavController) {
    var tab by remember { mutableIntStateOf(0) }
    var openRoom by remember { mutableStateOf<Room?>(null) }
    var showHelp by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    fun notify(message: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    val tabs = listOf(
        stringResource(R.string.calma_tab_today),
        stringResource(R.string.calma_tab_rooms),
        stringResource(R.string.calma_tab_resources)
    )

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(openRoom?.name ?: stringResource(R.string.calma_title), fontWeight = FontWeight.SemiBold)
                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            if (openRoom != null) openRoom = null else navController.popBackStack()
                        }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.common_back))
                        }
                    },
                    actions = {
                        // The crisis entry point stays visible on every tab and inside rooms
                        FilledTonalButton(onClick = { showHelp = true }, modifier = Modifier.padding(end = 8.dp)) {
                            Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.calma_help_short))
                        }
                    }
                )
                if (openRoom == null) {
                    SecondaryTabRow(selectedTabIndex = tab) {
                        tabs.forEachIndexed { index, label ->
                            Tab(selected = tab == index, onClick = { tab = index }, text = { Text(label) })
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            if (openRoom == null && tab == 0) {
                ExtendedFloatingActionButton(
                    onClick = { tab = 1 },
                    icon = { Icon(Icons.Default.Favorite, contentDescription = null) },
                    text = { Text(stringResource(R.string.calma_find_room)) }
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        val room = openRoom
        when {
            room != null -> RoomChat(innerPadding, room, ::notify)
            tab == 0 -> TodayTab(innerPadding, ::notify)
            tab == 1 -> RoomsTab(innerPadding, onJoin = { openRoom = it })
            else -> ResourcesTab(innerPadding)
        }
    }

    if (showHelp) {
        HelpDialog(onDismiss = { showHelp = false })
    }
}

// --- Today ---

@Composable
private fun TodayTab(padding: PaddingValues, notify: (String) -> Unit) {
    var mood by remember { mutableIntStateOf(-1) }
    val feelings = listOf(
        stringResource(R.string.calma_feeling_tired),
        stringResource(R.string.calma_feeling_anxious),
        stringResource(R.string.calma_feeling_lonely),
        stringResource(R.string.calma_feeling_hopeful)
    )
    val selectedFeelings = remember { mutableStateListOf<Int>() }
    val saved = stringResource(R.string.calma_checkin_saved)
    val moodNames = listOf(
        stringResource(R.string.calma_mood_very_low),
        stringResource(R.string.calma_mood_low),
        stringResource(R.string.calma_mood_neutral),
        stringResource(R.string.calma_mood_good),
        stringResource(R.string.calma_mood_very_good)
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = padding,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(stringResource(R.string.calma_checkin_title), style = MaterialTheme.typography.titleLarge)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        moodNames.forEachIndexed { index, name ->
                            MoodFace(index, name, selected = mood == index) { mood = index }
                        }
                    }
                    if (mood >= 0) {
                        Text(moodNames[mood], fontWeight = FontWeight.SemiBold)
                    }
                    Row(
                        Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        feelings.forEachIndexed { index, label ->
                            FilterChip(
                                selected = index in selectedFeelings,
                                onClick = {
                                    if (!selectedFeelings.remove(index)) selectedFeelings.add(index)
                                },
                                label = { Text(label) }
                            )
                        }
                    }
                    Button(onClick = { notify(saved) }, enabled = mood >= 0) {
                        Text(stringResource(R.string.calma_checkin_save))
                    }
                }
            }
        }
        item { BreathingCard() }
        item { WeekChart() }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
private fun MoodFace(index: Int, name: String, selected: Boolean, onClick: () -> Unit) {
    val fill = if (selected) CalmaApricot else Color.White
    val ink = Color(0xFF3A3150)
    Canvas(
        Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .semantics { contentDescription = name }
    ) {
        val w = size.width
        drawCircle(fill)
        drawCircle(ink, radius = w * 0.06f, center = Offset(w * 0.35f, w * 0.40f))
        drawCircle(ink, radius = w * 0.06f, center = Offset(w * 0.65f, w * 0.40f))
        // Mouth curves from sad (index 0) to happy (index 4)
        val bend = (index - 2) * w * 0.10f
        val mouth = Path().apply {
            moveTo(w * 0.32f, w * 0.67f)
            quadraticTo(w * 0.50f, w * 0.67f + bend, w * 0.68f, w * 0.67f)
        }
        drawPath(mouth, ink, style = Stroke(width = w * 0.06f, cap = StrokeCap.Round))
    }
}

@Composable
private fun BreathingCard() {
    var breathing by remember { mutableStateOf(false) }
    ElevatedCard(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        shape = RoundedCornerShape(28.dp)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(stringResource(R.string.calma_breathe_title), style = MaterialTheme.typography.titleMedium)
            if (breathing) {
                BreathingCircle()
            } else {
                Text(
                    stringResource(R.string.calma_breathe_hint),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            FilledTonalButton(onClick = { breathing = !breathing }) {
                Text(
                    stringResource(
                        if (breathing) R.string.calma_breathe_stop else R.string.calma_breathe_start
                    )
                )
            }
        }
    }
}

@Composable
private fun BreathingCircle() {
    val transition = rememberInfiniteTransition(label = "breathing")
    val scale by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 4000), RepeatMode.Reverse),
        label = "breathingScale"
    )
    Canvas(Modifier.size(160.dp)) {
        val radius = size.minDimension / 2f
        drawCircle(CalmaLavender.copy(alpha = 0.15f), radius = radius)
        drawCircle(CalmaLavender.copy(alpha = 0.35f), radius = radius * scale)
        drawCircle(CalmaLavender, radius = radius * scale * 0.55f)
    }
}

@Composable
private fun WeekChart() {
    Column(Modifier.padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.calma_week_title), style = MaterialTheme.typography.titleMedium)
        Canvas(Modifier.fillMaxWidth().height(96.dp)) {
            val slot = size.width / weekMood.size
            weekMood.forEachIndexed { index, score ->
                val barHeight = size.height * score / 5f
                drawRoundRect(
                    color = if (score >= 4) CalmaSage else CalmaApricot,
                    topLeft = Offset(slot * index + slot * 0.25f, size.height - barHeight),
                    size = Size(slot * 0.5f, barHeight),
                    cornerRadius = CornerRadius(slot * 0.25f)
                )
            }
        }
        Text(
            stringResource(R.string.calma_week_caption),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// --- Rooms ---

@Composable
private fun RoomsTab(padding: PaddingValues, onJoin: (Room) -> Unit) {
    var useAlias by remember { mutableStateOf(true) }
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = padding,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ListItem(
                headlineContent = { Text(stringResource(R.string.calma_alias_title)) },
                supportingContent = { Text(stringResource(R.string.calma_alias_hint)) },
                leadingContent = { Icon(Icons.Default.Lock, contentDescription = null) },
                trailingContent = { Switch(checked = useAlias, onCheckedChange = { useAlias = it }) }
            )
            HorizontalDivider()
        }
        items(rooms) { room ->
            val full = room.people >= room.capacity
            ElevatedCard(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            room.name,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f)
                        )
                        Badge(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                        ) {
                            Text(stringResource(R.string.calma_moderated))
                        }
                    }
                    Text(room.topic, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LinearProgressIndicator(
                        progress = { room.people.toFloat() / room.capacity },
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp))
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(room.moderator, style = MaterialTheme.typography.bodySmall)
                            Text(
                                stringResource(R.string.calma_people, room.people, room.capacity),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Button(onClick = { onJoin(room) }, enabled = !full) {
                            Text(stringResource(R.string.calma_join))
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun RoomChat(padding: PaddingValues, room: Room, notify: (String) -> Unit) {
    val messages = remember(room) { mutableStateListOf<Message>().apply { addAll(seedMessages) } }
    var draft by remember(room) { mutableStateOf("") }
    val reported = stringResource(R.string.calma_snack_reported)
    val blocked = stringResource(R.string.calma_snack_blocked)
    val me = stringResource(R.string.calma_you)

    Column(Modifier.fillMaxSize().padding(padding)) {
        Surface(color = MaterialTheme.colorScheme.tertiaryContainer, modifier = Modifier.fillMaxWidth()) {
            Text(
                stringResource(R.string.calma_room_rules, room.moderator),
                modifier = Modifier.padding(12.dp),
                style = MaterialTheme.typography.bodySmall
            )
        }
        LazyColumn(
            modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages) { message ->
                MessageBubble(
                    message = message,
                    onReport = { notify(reported) },
                    onBlock = {
                        messages.removeAll { it.alias == message.alias }
                        notify(blocked)
                    }
                )
            }
        }
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text(stringResource(R.string.calma_message_hint)) },
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = {
                    messages.add(Message(me, draft.trim(), mine = true))
                    draft = ""
                },
                enabled = draft.isNotBlank()
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, stringResource(R.string.calma_send))
            }
        }
    }
}

@Composable
private fun MessageBubble(message: Message, onReport: () -> Unit, onBlock: () -> Unit) {
    var menuOpen by remember { mutableStateOf(false) }
    val bubble = if (message.mine) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.mine) Arrangement.End else Arrangement.Start
    ) {
        Column(
            Modifier
                .weight(1f, fill = false)
                .clip(RoundedCornerShape(20.dp))
                .background(bubble)
                .padding(14.dp)
        ) {
            Text(message.alias, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelMedium)
            Text(message.text)
        }
        if (!message.mine) {
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(Icons.Default.MoreVert, stringResource(R.string.calma_message_options))
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.calma_report)) },
                        onClick = {
                            menuOpen = false
                            onReport()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.calma_block)) },
                        onClick = {
                            menuOpen = false
                            onBlock()
                        }
                    )
                }
            }
        }
    }
}

// --- Resources ---

@Composable
private fun ResourcesTab(padding: PaddingValues) {
    var query by remember { mutableStateOf("") }
    var kind by remember { mutableIntStateOf(0) }
    val kinds = listOf(
        stringResource(R.string.common_all),
        stringResource(R.string.calma_kind_lines),
        stringResource(R.string.calma_kind_centers),
        stringResource(R.string.calma_kind_professionals)
    )
    val results = resources.filter {
        (kind == 0 || it.kind == ResourceKind.entries[kind - 1]) &&
            (it.name.contains(query, ignoreCase = true) || it.detail.contains(query, ignoreCase = true))
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = padding
    ) {
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(stringResource(R.string.common_search)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
            )
        }
        item {
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                kinds.forEachIndexed { index, label ->
                    FilterChip(selected = kind == index, onClick = { kind = index }, label = { Text(label) })
                }
            }
        }
        if (results.isEmpty()) {
            item { Text(stringResource(R.string.calma_no_results), Modifier.padding(24.dp)) }
        }
        items(results) { resource ->
            ListItem(
                headlineContent = { Text(resource.name) },
                supportingContent = { Text(resource.detail) },
                leadingContent = { ResourceDot(resource.kind) }
            )
            HorizontalDivider()
        }
    }
}

@Composable
private fun ResourceDot(kind: ResourceKind) {
    val color = when (kind) {
        ResourceKind.Line -> CalmaApricot
        ResourceKind.Center -> CalmaSage
        ResourceKind.Professional -> CalmaLavender
    }
    Box(Modifier.size(14.dp).border(4.dp, color, CircleShape))
}

// --- Crisis help ---

@Composable
private fun HelpDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.Call, contentDescription = null) },
        title = { Text(stringResource(R.string.calma_help_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.calma_help_emergency), fontWeight = FontWeight.SemiBold)
                Text(stringResource(R.string.calma_help_demo_notice))
                resources.filter { it.kind == ResourceKind.Line }.forEach {
                    Column {
                        Text(it.name, fontWeight = FontWeight.SemiBold)
                        Text(it.detail, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.calma_close)) }
        }
    )
}

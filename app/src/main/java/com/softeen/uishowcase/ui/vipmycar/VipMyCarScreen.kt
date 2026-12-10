package com.softeen.uishowcase.ui.vipmycar

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.softeen.uishowcase.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.TimeZone
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// --- Palette (ivory, wine and champagne gold) ---

private val VipWine     = Color(0xFF7A1F3D)
private val VipWineDeep = Color(0xFF4A0F24)
private val VipGold     = Color(0xFFC9A45C)
private val VipIvory    = Color(0xFFFBF7EF)
private val VipGraphite = Color(0xFF2B2628)

private val VipMyCarColors = lightColorScheme(
    primary              = VipWine,
    onPrimary            = Color.White,
    primaryContainer     = Color(0xFFF6DCE2),
    onPrimaryContainer   = Color(0xFF3B0A1B),
    secondary            = Color(0xFF7D6130),
    secondaryContainer   = Color(0xFFF3E6C8),
    onSecondaryContainer = Color(0xFF2E2208),
    tertiaryContainer    = Color(0xFFF3E6C8),
    onTertiaryContainer  = Color(0xFF2E2208),
    background           = VipIvory,
    onBackground         = VipGraphite,
    surface              = VipIvory,
    onSurface            = VipGraphite,
    surfaceVariant       = Color(0xFFEFE8DC),
    onSurfaceVariant     = Color(0xFF665C55),
    surfaceContainer     = Color(0xFFF4EEE2),
    surfaceContainerLow  = Color(0xFFFFFCF7)
)

@Composable
private fun VipMyCarTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = VipMyCarColors, content = content)
}

// --- Fake data (demo content only) ---

private enum class Category { Documents, Policies, Infractions, Receipts, Invoices, Tickets }

private data class VaultRecord(val category: Category, val title: String, val detail: String)

private data class Reminder(val id: Int, val title: String, val date: String, val enabled: Boolean = true)

private data class ChatLine(val text: String, val fromBot: Boolean)

private val seedRecords = listOf(
    VaultRecord(Category.Tickets, "Carga de gasolina 35 L", "Estación Norte (ficticia) · $ 840"),
    VaultRecord(Category.Invoices, "Cambio de aceite y filtros", "Taller Roble (ficticio) · $ 1,450"),
    VaultRecord(Category.Policies, "Póliza de cobertura amplia", "Aseguradora Demo · vence 18 mar 2027"),
    VaultRecord(Category.Documents, "Tarjeta de circulación", "Archivo de muestra · PDF"),
    VaultRecord(Category.Documents, "Licencia de conducir", "Archivo de muestra · foto"),
    VaultRecord(Category.Receipts, "Pago de tenencia", "Comprobante de muestra · $ 2,100"),
    VaultRecord(Category.Infractions, "Estacionamiento en zona restringida", "Folio de muestra · pagada")
)

private val seedReminders = listOf(
    Reminder(1, "Verificación vehicular", "15 ene 2027"),
    Reminder(2, "Renovar póliza de seguro", "18 mar 2027"),
    Reminder(3, "Rotación de llantas", "2 abr 2027", enabled = false)
)

private const val ODOMETER_KM = 42_380
private const val SERVICE_INTERVAL_KM = 10_000
private const val KM_TO_SERVICE = 2_620

// --- Screen ---

@Composable
fun VipMyCarScreen(navController: NavController) {
    VipMyCarTheme { VipMyCarContent(navController) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VipMyCarContent(navController: NavController) {
    var tab by remember { mutableIntStateOf(0) }
    var showBot by remember { mutableStateOf(false) }
    var showManual by remember { mutableStateOf(false) }

    // Shared by the three tabs, the manual form and the assistant
    val records = remember { mutableStateListOf<VaultRecord>().apply { addAll(seedRecords) } }
    val reminders = remember { mutableStateListOf<Reminder>().apply { addAll(seedReminders) } }
    val chat = remember { mutableStateListOf<ChatLine>() }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val savedMessage = stringResource(R.string.vipmycar_saved)

    val tabLabels = listOf(
        stringResource(R.string.vipmycar_tab_garage),
        stringResource(R.string.vipmycar_tab_vault),
        stringResource(R.string.vipmycar_tab_reminders)
    )
    val tabIcons = listOf(Icons.Default.Home, Icons.AutoMirrored.Filled.List, Icons.Default.DateRange)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.vipmycar_title), fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.common_back))
                    }
                },
                actions = {
                    IconButton(onClick = { tab = 2 }) {
                        BadgedBox(badge = { Badge { Text("${reminders.count { it.enabled }}") } }) {
                            Icon(Icons.Default.Notifications, stringResource(R.string.vipmycar_tab_reminders))
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                tabLabels.forEachIndexed { index, label ->
                    NavigationBarItem(
                        selected = tab == index,
                        onClick = { tab = index },
                        icon = { Icon(tabIcons[index], contentDescription = null) },
                        label = { Text(label) }
                    )
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showBot = true },
                containerColor = VipWine,
                contentColor = Color.White,
                icon = { MicGlyph(VipGold, Modifier.size(22.dp)) },
                text = { Text(stringResource(R.string.vipmycar_bot_name)) }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        when (tab) {
            0 -> GarageTab(innerPadding, records, onManualEntry = { showManual = true })
            1 -> VaultTab(innerPadding, records)
            else -> RemindersTab(innerPadding, reminders)
        }
    }

    if (showBot) {
        BotSheet(chat = chat, records = records, onDismiss = { showBot = false })
    }

    if (showManual) {
        ManualEntrySheet(
            onSave = { record ->
                records.add(0, record)
                showManual = false
                scope.launch { snackbarHostState.showSnackbar(savedMessage) }
            },
            onDismiss = { showManual = false }
        )
    }
}

// --- Garage ---

@Composable
private fun GarageTab(padding: PaddingValues, records: List<VaultRecord>, onManualEntry: () -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = padding,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(50),
                modifier = Modifier.padding(start = 16.dp, top = 8.dp)
            ) {
                Text(
                    stringResource(R.string.vipmycar_concept),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }
        item { VehicleHero() }
        item { ServiceGauge() }
        item {
            OutlinedCard(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                ListItem(
                    headlineContent = { Text(stringResource(R.string.vipmycar_migrated_title)) },
                    supportingContent = { Text(stringResource(R.string.vipmycar_migrated_body)) },
                    leadingContent = {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                )
            }
        }
        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    stringResource(R.string.vipmycar_recent),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onManualEntry) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.vipmycar_manual_add))
                }
            }
        }
        items(records.take(3)) { record -> RecordRow(record) }
        // Keeps the last row clear of the assistant button
        item { Spacer(Modifier.height(88.dp)) }
    }
}

@Composable
private fun VehicleHero() {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent, contentColor = Color.White)
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(VipWine, VipWineDeep)))
                .padding(20.dp)
        ) {
            Text(stringResource(R.string.vipmycar_vehicle_name), style = MaterialTheme.typography.titleLarge)
            Text(stringResource(R.string.vipmycar_vehicle_plate), color = VipGold)
            CarSilhouette(Modifier.fillMaxWidth().height(110.dp).padding(vertical = 10.dp))
            Text(
                stringResource(R.string.vipmycar_odometer, ODOMETER_KM),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun CarSilhouette(modifier: Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val body = Path().apply {
            moveTo(w * 0.08f, h * 0.72f)
            lineTo(w * 0.10f, h * 0.50f)
            quadraticTo(w * 0.18f, h * 0.44f, w * 0.30f, h * 0.42f)
            quadraticTo(w * 0.40f, h * 0.10f, w * 0.52f, h * 0.10f)
            quadraticTo(w * 0.68f, h * 0.12f, w * 0.74f, h * 0.42f)
            quadraticTo(w * 0.92f, h * 0.46f, w * 0.92f, h * 0.60f)
            lineTo(w * 0.92f, h * 0.72f)
            close()
        }
        drawPath(body, VipGold, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
        listOf(0.27f, 0.73f).forEach { x ->
            val center = Offset(w * x, h * 0.74f)
            drawCircle(VipWineDeep, radius = h * 0.19f, center = center)
            drawCircle(VipGold, radius = h * 0.19f, center = center, style = Stroke(width = 3.dp.toPx()))
            drawCircle(VipGold, radius = h * 0.05f, center = center)
        }
    }
}

@Composable
private fun ServiceGauge() {
    val progress = 1f - KM_TO_SERVICE.toFloat() / SERVICE_INTERVAL_KM
    val track = MaterialTheme.colorScheme.surfaceVariant
    ElevatedCard(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        shape = RoundedCornerShape(24.dp)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Canvas(Modifier.size(width = 96.dp, height = 56.dp)) {
                val stroke = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                val inset = stroke.width / 2f
                val arc = Size(size.width - stroke.width, (size.height - inset) * 2f - inset)
                drawArc(track, 180f, 180f, useCenter = false, topLeft = Offset(inset, inset), size = arc, style = stroke)
                drawArc(VipGold, 180f, 180f * progress, useCenter = false, topLeft = Offset(inset, inset), size = arc, style = stroke)
            }
            Spacer(Modifier.width(16.dp))
            Column {
                Text(stringResource(R.string.vipmycar_next_service), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(R.string.vipmycar_km_left, KM_TO_SERVICE),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// --- Vault ---

@Composable
private fun categoryName(category: Category): String = stringResource(
    when (category) {
        Category.Documents -> R.string.vipmycar_cat_documents
        Category.Policies -> R.string.vipmycar_cat_policies
        Category.Infractions -> R.string.vipmycar_cat_infractions
        Category.Receipts -> R.string.vipmycar_cat_receipts
        Category.Invoices -> R.string.vipmycar_cat_invoices
        Category.Tickets -> R.string.vipmycar_cat_tickets
    }
)

@Composable
private fun RecordRow(record: VaultRecord) {
    OutlinedCard(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        ListItem(
            overlineContent = { Text(categoryName(record.category)) },
            headlineContent = { Text(record.title) },
            supportingContent = { Text(record.detail) }
        )
    }
}

@Composable
private fun VaultTab(padding: PaddingValues, records: List<VaultRecord>) {
    var selected by remember { mutableStateOf(Category.Documents) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = padding,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column(
                Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Category.entries.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { category ->
                            val active = category == selected
                            Card(
                                onClick = { selected = category },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(20.dp),
                                border = if (active) BorderStroke(2.dp, VipGold) else null,
                                colors = CardDefaults.cardColors(
                                    containerColor = if (active) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    }
                                )
                            ) {
                                Column(Modifier.padding(14.dp)) {
                                    Text(
                                        "${records.count { it.category == category }}",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(categoryName(category), maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }
        items(records.filter { it.category == selected }) { record -> RecordRow(record) }
        item { Spacer(Modifier.height(88.dp)) }
    }
}

// --- Reminders ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RemindersTab(padding: PaddingValues, reminders: MutableList<Reminder>) {
    var showPicker by remember { mutableStateOf(false) }
    val newTitle = stringResource(R.string.vipmycar_new_reminder_title)
    val locale = LocalConfiguration.current.locales[0]

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = padding
    ) {
        items(reminders, key = { it.id }) { reminder ->
            ListItem(
                headlineContent = { Text(reminder.title) },
                supportingContent = { Text(reminder.date) },
                leadingContent = { Icon(Icons.Default.Notifications, contentDescription = null) },
                trailingContent = {
                    Switch(
                        checked = reminder.enabled,
                        onCheckedChange = { enabled ->
                            val index = reminders.indexOfFirst { it.id == reminder.id }
                            reminders[index] = reminder.copy(enabled = enabled)
                        }
                    )
                }
            )
            HorizontalDivider()
        }
        item {
            OutlinedButton(onClick = { showPicker = true }, modifier = Modifier.padding(16.dp)) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.vipmycar_add_reminder))
            }
        }
        item { Spacer(Modifier.height(88.dp)) }
    }

    if (showPicker) {
        val pickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(
                    enabled = pickerState.selectedDateMillis != null,
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            // The picker returns UTC midnight, so format in UTC to keep the chosen day
                            val formatter = SimpleDateFormat("d MMM yyyy", locale)
                            formatter.timeZone = TimeZone.getTimeZone("UTC")
                            val nextId = (reminders.maxOfOrNull { it.id } ?: 0) + 1
                            reminders.add(Reminder(nextId, newTitle, formatter.format(Date(millis))))
                        }
                        showPicker = false
                    }
                ) {
                    Text(stringResource(R.string.vipmycar_save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) {
                    Text(stringResource(R.string.vipmycar_cancel))
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

// --- Manual entry ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ManualEntrySheet(onSave: (VaultRecord) -> Unit, onDismiss: () -> Unit) {
    val types = listOf(Category.Tickets, Category.Invoices, Category.Receipts)
    var type by remember { mutableIntStateOf(0) }
    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            Modifier.fillMaxWidth().imePadding().padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(stringResource(R.string.vipmycar_manual_title), style = MaterialTheme.typography.titleLarge)
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                types.forEachIndexed { index, category ->
                    SegmentedButton(
                        selected = type == index,
                        onClick = { type = index },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = types.size)
                    ) {
                        Text(categoryName(category), maxLines = 1)
                    }
                }
            }
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(stringResource(R.string.vipmycar_field_description)) },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text(stringResource(R.string.vipmycar_field_amount)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = { onSave(VaultRecord(types[type], title.trim(), "$ ${amount.trim()}")) },
                enabled = title.isNotBlank() && amount.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.vipmycar_save))
            }
        }
    }
}

// --- Assistant (simulated: matches keywords, no real AI or speech recognition) ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BotSheet(
    chat: MutableList<ChatLine>,
    records: MutableList<VaultRecord>,
    onDismiss: () -> Unit
) {
    var draft by remember { mutableStateOf("") }
    var listening by remember { mutableStateOf(false) }

    val fuelCommand = stringResource(R.string.vipmycar_cmd_fuel)
    val suggestions = listOf(
        fuelCommand,
        stringResource(R.string.vipmycar_cmd_insurance),
        stringResource(R.string.vipmycar_cmd_infractions)
    )
    val insuranceReply = stringResource(R.string.vipmycar_reply_insurance)
    val infractionsReply = stringResource(R.string.vipmycar_reply_infractions)
    val fallbackReply = stringResource(R.string.vipmycar_reply_fallback)
    val fuelReply = stringResource(R.string.vipmycar_reply_fuel)
    val fuelTitle = stringResource(R.string.vipmycar_fuel_title)
    val fuelDetail = stringResource(R.string.vipmycar_fuel_detail)

    fun send(command: String) {
        val text = command.lowercase()
        chat.add(ChatLine(command, fromBot = false))
        val liters = Regex("\\d+").find(text)?.value
        val reply = when {
            liters != null && ("lit" in text) -> {
                records.add(0, VaultRecord(Category.Tickets, "$fuelTitle $liters L", fuelDetail))
                fuelReply.format(liters)
            }
            "insur" in text || "segur" in text || "póliza" in text -> insuranceReply
            "fine" in text || "infrac" in text || "multa" in text -> infractionsReply
            else -> fallbackReply
        }
        chat.add(ChatLine(reply, fromBot = true))
    }

    // Simulated dictation: "listens" for a moment and then sends a sample command
    LaunchedEffect(listening) {
        if (listening) {
            delay(2200)
            listening = false
            send(fuelCommand)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(Modifier.fillMaxWidth().imePadding().padding(start = 16.dp, end = 16.dp, bottom = 20.dp)) {
            Text(stringResource(R.string.vipmycar_bot_name), style = MaterialTheme.typography.titleLarge)
            Text(
                stringResource(R.string.vipmycar_bot_intro),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            LazyColumn(
                modifier = Modifier.fillMaxWidth().height(220.dp),
                contentPadding = PaddingValues(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.Bottom),
                reverseLayout = true
            ) {
                items(chat.asReversed()) { line -> ChatBubble(line) }
            }
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                suggestions.forEach { suggestion ->
                    SuggestionChip(onClick = { send(suggestion) }, label = { Text(suggestion) })
                }
            }
            if (listening) {
                Text(stringResource(R.string.vipmycar_listening), color = MaterialTheme.colorScheme.primary)
                VoiceWave(Modifier.fillMaxWidth().height(48.dp))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text(stringResource(R.string.vipmycar_bot_hint)) },
                    shape = RoundedCornerShape(24.dp),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        send(draft.trim())
                        draft = ""
                    },
                    enabled = draft.isNotBlank()
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, stringResource(R.string.vipmycar_send))
                }
                val micLabel = stringResource(R.string.vipmycar_mic)
                FilledIconButton(
                    onClick = { listening = true },
                    enabled = !listening,
                    modifier = Modifier.size(52.dp).semantics { contentDescription = micLabel }
                ) {
                    MicGlyph(VipGold, Modifier.size(26.dp))
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(line: ChatLine) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = if (line.fromBot) Arrangement.Start else Arrangement.End
    ) {
        Surface(
            color = if (line.fromBot) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.primaryContainer
            },
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.weight(1f, fill = false)
        ) {
            Text(line.text, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp))
        }
    }
}

// material-icons-core has no microphone, so it is drawn by hand
@Composable
private fun MicGlyph(color: Color, modifier: Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val line = Stroke(width = w * 0.09f, cap = StrokeCap.Round)
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.34f, h * 0.06f),
            size = Size(w * 0.32f, h * 0.54f),
            cornerRadius = CornerRadius(w * 0.16f)
        )
        drawArc(
            color, 0f, 180f, useCenter = false,
            topLeft = Offset(w * 0.20f, h * 0.18f), size = Size(w * 0.60f, h * 0.56f), style = line
        )
        drawLine(color, Offset(w * 0.5f, h * 0.76f), Offset(w * 0.5f, h * 0.92f), line.width, StrokeCap.Round)
    }
}

@Composable
private fun VoiceWave(modifier: Modifier) {
    val transition = rememberInfiniteTransition(label = "voice")
    val phase by transition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 420), RepeatMode.Reverse),
        label = "voicePhase"
    )
    Canvas(modifier) {
        val bars = 24
        val slot = size.width / bars
        repeat(bars) { i ->
            // Alternating bars move in opposite directions
            val level = if (i % 2 == 0) phase else 1.2f - phase
            val height = size.height * level * (0.45f + (i % 5) * 0.12f).coerceAtMost(1f)
            drawRoundRect(
                color = if (i % 3 == 0) VipGold else VipWine,
                topLeft = Offset(slot * i + slot * 0.3f, (size.height - height) / 2f),
                size = Size(slot * 0.4f, height),
                cornerRadius = CornerRadius(slot * 0.2f)
            )
        }
    }
}

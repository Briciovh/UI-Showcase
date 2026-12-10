package com.softeen.uishowcase.ui.vipmycar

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.softeen.uishowcase.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.TimeZone
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// --- Palette: continuity with the current product (electric blue, grey pills, traffic-light alerts) ---

private val VipBlue     = Color(0xFF0A7CF5)
private val VipBlueDeep = Color(0xFF0B4A9E)
private val VipNavy     = Color(0xFF07162F)
private val VipSlate    = Color(0xFF6B6F78)
private val VipInk      = Color(0xFF1A1D23)
private val VipGreen    = Color(0xFF1E9E5A)
private val VipRed      = Color(0xFFC5101C)
private val VipOrange   = Color(0xFFF7A35C)
private val VipYellow   = Color(0xFFFFC60A)

private val VipMyCarColors = lightColorScheme(
    primary              = VipBlue,
    onPrimary            = Color.White,
    primaryContainer     = Color(0xFFD9EAFF),
    onPrimaryContainer   = VipNavy,
    secondaryContainer   = Color(0xFFD9EAFF),
    onSecondaryContainer = VipNavy,
    background           = Color(0xFFEEF1F5),
    onBackground         = VipInk,
    surface              = Color.White,
    onSurface            = VipInk,
    surfaceVariant       = Color(0xFFE4E8EF),
    onSurfaceVariant     = Color(0xFF575C66),
    surfaceContainer     = Color.White,
    surfaceContainerLow  = Color.White
)

@Composable
private fun VipMyCarTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = VipMyCarColors, content = content)
}

// --- Fake data (demo content only) ---

private enum class Module { Vehicles, Documents, Insurance, Infractions, Alerts, Services, Expenses, Parking }

private enum class Category { Documents, Policies, Infractions, Receipts, Invoices, Tickets }

private enum class Bucket { Overdue, In15Days, In30Days, Scheduled }

private data class Vehicle(val name: String, val plate: String, val odometer: Int)

private data class VaultRecord(
    val vehicle: Int,
    val category: Category,
    val title: String,
    val detail: String,
    val amount: Int = 0
)

private data class Alert(val id: Int, val bucket: Bucket, val title: String, val detail: String, val module: Module)

private data class ChatLine(val text: String, val fromBot: Boolean, val action: Module? = null)

private val seedVehicles = listOf(
    Vehicle("Sedán de ejemplo", "DEM-001", 115_009),
    Vehicle("Camioneta de ejemplo", "DEM-002", 48_320)
)

private val seedRecords = listOf(
    VaultRecord(0, Category.Tickets, "Carga de gasolina 35 L", "Estación Norte (ficticia)", 840),
    VaultRecord(0, Category.Invoices, "Cambio de aceite y filtros", "Taller Roble (ficticio)", 1450),
    VaultRecord(0, Category.Receipts, "Pago de tenencia", "Comprobante de muestra", 2100),
    VaultRecord(0, Category.Policies, "Seguro de auto, cobertura amplia", "Aseguradora Demo · vence 18 mar 2027"),
    VaultRecord(0, Category.Documents, "Tarjeta de circulación", "Archivo de muestra · PDF"),
    VaultRecord(0, Category.Documents, "Licencia de conducir", "Archivo de muestra · foto"),
    VaultRecord(0, Category.Infractions, "Estacionamiento en zona restringida", "Folio de muestra · pagada", 540),
    VaultRecord(1, Category.Tickets, "Carga de gasolina 50 L", "Estación Sur (ficticia)", 1200),
    VaultRecord(1, Category.Documents, "Tarjeta de circulación", "Archivo de muestra · PDF"),
    VaultRecord(1, Category.Policies, "Seguro de auto, responsabilidad civil", "Aseguradora Demo · vence 2 feb 2027")
)

private val seedAlerts = listOf(
    Alert(1, Bucket.Overdue, "Kilometraje sin actualizar", "Registra la lectura actual de tu vehículo", Module.Services),
    Alert(2, Bucket.In15Days, "Seguro por vencer", "La póliza de ejemplo vence en 4 días", Module.Insurance),
    Alert(3, Bucket.In30Days, "Servicio de transmisión", "Cambio de líquido pendiente en 23 días", Module.Services)
)

private const val SERVICE_EVERY_KM = 10_000

// --- Screen ---

@Composable
fun VipMyCarScreen(navController: NavController) {
    VipMyCarTheme { VipMyCarContent(navController) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VipMyCarContent(navController: NavController) {
    var tab by remember { mutableIntStateOf(0) }
    var module by remember { mutableStateOf<Module?>(null) }
    var vehicleIndex by remember { mutableIntStateOf(0) }
    var showBot by remember { mutableStateOf(false) }
    var startListening by remember { mutableStateOf(false) }
    var entryCategory by remember { mutableStateOf<Category?>(null) }
    var parked by remember { mutableStateOf(false) }

    // One source of truth shared by every module and the assistant
    val vehicles = remember { mutableStateListOf<Vehicle>().apply { addAll(seedVehicles) } }
    val records = remember { mutableStateListOf<VaultRecord>().apply { addAll(seedRecords) } }
    val alerts = remember { mutableStateListOf<Alert>().apply { addAll(seedAlerts) } }
    val chat = remember { mutableStateListOf<ChatLine>() }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val savedMessage = stringResource(R.string.vipmycar_saved)

    fun open(target: Module) {
        tab = 0
        module = target
    }

    fun goHome() {
        tab = 0
        module = null
    }

    val atHome = tab == 0 && module == null
    BackHandler(enabled = !atHome) { goHome() }

    val tabLabels = listOf(
        stringResource(R.string.vipmycar_tab_home),
        stringResource(R.string.vipmycar_tab_tutorials),
        stringResource(R.string.vipmycar_tab_summary),
        stringResource(R.string.vipmycar_tab_profile)
    )
    val tabIcons = listOf(
        Icons.Default.Home,
        Icons.Default.PlayArrow,
        Icons.AutoMirrored.Filled.List,
        Icons.Default.Person
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(R.string.vipmycar_title),
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Italic
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { if (atHome) navController.popBackStack() else goHome() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.common_back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = VipBlue,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        bottomBar = {
            NavigationBar {
                tabLabels.forEachIndexed { index, label ->
                    NavigationBarItem(
                        selected = tab == index,
                        onClick = {
                            tab = index
                            module = null
                        },
                        icon = { Icon(tabIcons[index], contentDescription = null) },
                        label = { Text(label, maxLines = 1) }
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        val current = module
        when {
            tab == 1 -> TutorialsTab(padding, onTry = { showBot = true })
            tab == 2 -> SummaryTab(padding, records, vehicles)
            tab == 3 -> ProfileTab(padding)
            current == null -> HomeMenu(
                padding = padding,
                vehicles = vehicles,
                vehicleIndex = vehicleIndex,
                onVehicle = { vehicleIndex = it },
                records = records,
                alerts = alerts,
                onOpen = ::open,
                onAsk = { showBot = true },
                onTalk = {
                    startListening = true
                    showBot = true
                }
            )
            else -> ModulePage(padding, current, vehicles, vehicleIndex, onVehicle = { vehicleIndex = it }) {
                when (current) {
                    Module.Vehicles -> vehiclesContent(vehicles, vehicleIndex) { vehicleIndex = it }
                    Module.Documents -> item { DocumentsContent(records, vehicleIndex) { entryCategory = it } }
                    Module.Insurance -> item {
                        InsuranceContent(records, vehicleIndex) { entryCategory = Category.Policies }
                    }
                    Module.Infractions -> item {
                        InfractionsContent(records, vehicleIndex) { entryCategory = Category.Infractions }
                    }
                    Module.Alerts -> item { AlertsContent(alerts, onOpen = ::open) }
                    Module.Services -> item { ServicesContent(vehicles, vehicleIndex, records) }
                    Module.Expenses -> item {
                        ExpensesContent(records, vehicleIndex) { entryCategory = Category.Tickets }
                    }
                    Module.Parking -> item { ParkingContent(parked) { parked = !parked } }
                }
            }
        }
    }

    if (showBot) {
        BotSheet(
            chat = chat,
            records = records,
            vehicleIndex = vehicleIndex,
            startListening = startListening,
            onPark = { parked = true },
            onOpen = {
                showBot = false
                startListening = false
                open(it)
            },
            onDismiss = {
                showBot = false
                startListening = false
            }
        )
    }

    entryCategory?.let { preset ->
        ManualEntrySheet(
            preset = preset,
            vehicleIndex = vehicleIndex,
            onSave = { record ->
                records.add(0, record)
                entryCategory = null
                scope.launch { snackbarHostState.showSnackbar(savedMessage) }
            },
            onDismiss = { entryCategory = null }
        )
    }
}

// --- Shared pieces ---

@Composable
private fun moduleName(module: Module): String = stringResource(
    when (module) {
        Module.Vehicles -> R.string.vipmycar_mod_vehicles
        Module.Documents -> R.string.vipmycar_mod_documents
        Module.Insurance -> R.string.vipmycar_mod_insurance
        Module.Infractions -> R.string.vipmycar_mod_infractions
        Module.Alerts -> R.string.vipmycar_mod_alerts
        Module.Services -> R.string.vipmycar_mod_services
        Module.Expenses -> R.string.vipmycar_mod_expenses
        Module.Parking -> R.string.vipmycar_mod_parking
    }
)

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
private fun VehicleSelector(vehicles: List<Vehicle>, index: Int, onSelect: (Int) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box(Modifier.padding(horizontal = 16.dp)) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.5.dp, VipBlue),
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable { expanded = true }
        ) {
            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = VipGreen)
                Spacer(Modifier.width(12.dp))
                Text(vehicles[index].name, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Text(vehicles[index].plate, fontWeight = FontWeight.Bold)
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = VipBlue)
            }
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            vehicles.forEachIndexed { i, vehicle ->
                DropdownMenuItem(
                    text = { Text("${vehicle.name} · ${vehicle.plate}") },
                    onClick = {
                        onSelect(i)
                        expanded = false
                    }
                )
            }
        }
    }
}

// The product's signature blue gradient button
@Composable
private fun GradientButton(text: String, onClick: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.horizontalGradient(listOf(VipBlue, VipBlueDeep)))
            .clickable(onClick = onClick)
            .padding(vertical = 15.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text.uppercase(), color = Color.White, fontWeight = FontWeight.Bold)
    }
}

// Line icons drawn by hand: core icons have no car, shield or wrench
@Composable
private fun ModuleGlyph(module: Module, color: Color, modifier: Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.075f, cap = StrokeCap.Round)
        fun line(x1: Float, y1: Float, x2: Float, y2: Float) =
            drawLine(color, Offset(w * x1, h * y1), Offset(w * x2, h * y2), stroke.width, StrokeCap.Round)
        fun box(x: Float, y: Float, bw: Float, bh: Float, r: Float) =
            drawRoundRect(color, Offset(w * x, h * y), Size(w * bw, h * bh), CornerRadius(w * r), style = stroke)
        fun ring(x: Float, y: Float, r: Float) =
            drawCircle(color, w * r, Offset(w * x, h * y), style = stroke)

        when (module) {
            Module.Vehicles -> {
                box(0.08f, 0.46f, 0.84f, 0.28f, 0.10f)
                line(0.24f, 0.46f, 0.34f, 0.24f)
                line(0.34f, 0.24f, 0.66f, 0.24f)
                line(0.66f, 0.24f, 0.76f, 0.46f)
                line(0.22f, 0.74f, 0.22f, 0.86f)
                line(0.78f, 0.74f, 0.78f, 0.86f)
            }
            Module.Documents -> {
                box(0.22f, 0.08f, 0.56f, 0.84f, 0.08f)
                line(0.36f, 0.32f, 0.64f, 0.32f)
                line(0.36f, 0.50f, 0.64f, 0.50f)
                line(0.36f, 0.68f, 0.54f, 0.68f)
            }
            Module.Insurance -> {
                val shield = Path().apply {
                    moveTo(w * 0.50f, h * 0.08f)
                    lineTo(w * 0.86f, h * 0.22f)
                    quadraticTo(w * 0.84f, h * 0.74f, w * 0.50f, h * 0.92f)
                    quadraticTo(w * 0.16f, h * 0.74f, w * 0.14f, h * 0.22f)
                    close()
                }
                drawPath(shield, color, style = stroke)
                line(0.34f, 0.48f, 0.46f, 0.60f)
                line(0.46f, 0.60f, 0.68f, 0.38f)
            }
            Module.Infractions -> {
                val triangle = Path().apply {
                    moveTo(w * 0.50f, h * 0.12f)
                    lineTo(w * 0.92f, h * 0.84f)
                    lineTo(w * 0.08f, h * 0.84f)
                    close()
                }
                drawPath(triangle, color, style = stroke)
                line(0.50f, 0.40f, 0.50f, 0.60f)
                line(0.50f, 0.72f, 0.50f, 0.73f)
            }
            Module.Alerts -> {
                val bell = Path().apply {
                    moveTo(w * 0.16f, h * 0.72f)
                    quadraticTo(w * 0.28f, h * 0.66f, w * 0.28f, h * 0.44f)
                    quadraticTo(w * 0.30f, h * 0.14f, w * 0.50f, h * 0.14f)
                    quadraticTo(w * 0.70f, h * 0.14f, w * 0.72f, h * 0.44f)
                    quadraticTo(w * 0.72f, h * 0.66f, w * 0.84f, h * 0.72f)
                    close()
                }
                drawPath(bell, color, style = stroke)
                line(0.44f, 0.86f, 0.56f, 0.86f)
            }
            Module.Services -> {
                ring(0.34f, 0.34f, 0.20f)
                line(0.48f, 0.48f, 0.84f, 0.84f)
                line(0.20f, 0.20f, 0.32f, 0.32f)
            }
            Module.Expenses -> {
                ring(0.50f, 0.50f, 0.40f)
                line(0.50f, 0.22f, 0.50f, 0.78f)
                line(0.62f, 0.35f, 0.42f, 0.38f)
                line(0.42f, 0.38f, 0.58f, 0.60f)
                line(0.58f, 0.60f, 0.38f, 0.64f)
            }
            Module.Parking -> {
                val pin = Path().apply {
                    moveTo(w * 0.50f, h * 0.92f)
                    quadraticTo(w * 0.16f, h * 0.55f, w * 0.18f, h * 0.38f)
                    quadraticTo(w * 0.22f, h * 0.08f, w * 0.50f, h * 0.08f)
                    quadraticTo(w * 0.78f, h * 0.08f, w * 0.82f, h * 0.38f)
                    quadraticTo(w * 0.84f, h * 0.55f, w * 0.50f, h * 0.92f)
                }
                drawPath(pin, color, style = stroke)
                ring(0.50f, 0.38f, 0.11f)
            }
        }
    }
}

// --- Home: the familiar 2x4 menu, now with live status and the assistant on top ---

@Composable
private fun HomeMenu(
    padding: PaddingValues,
    vehicles: List<Vehicle>,
    vehicleIndex: Int,
    onVehicle: (Int) -> Unit,
    records: List<VaultRecord>,
    alerts: List<Alert>,
    onOpen: (Module) -> Unit,
    onAsk: () -> Unit,
    onTalk: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = padding,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(50),
                modifier = Modifier.padding(start = 16.dp, top = 12.dp)
            ) {
                Text(
                    stringResource(R.string.vipmycar_concept),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                )
            }
        }
        item { VehicleSelector(vehicles, vehicleIndex, onVehicle) }
        item { AssistantBar(onAsk, onTalk) }
        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    Bucket.Overdue to R.string.vipmycar_chip_overdue,
                    Bucket.In15Days to R.string.vipmycar_chip_15,
                    Bucket.In30Days to R.string.vipmycar_chip_30
                ).forEach { (bucket, label) ->
                    val (fill, ink) = bucketColors(bucket)
                    Surface(
                        color = fill,
                        contentColor = ink,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onOpen(Module.Alerts) }
                    ) {
                        Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "${alerts.count { it.bucket == bucket }}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(stringResource(label), style = MaterialTheme.typography.labelSmall, maxLines = 1)
                        }
                    }
                }
            }
        }
        Module.entries.chunked(2).forEach { pair ->
            item {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { module ->
                        val badge = when (module) {
                            Module.Alerts -> alerts.size
                            Module.Documents -> records.count {
                                it.vehicle == vehicleIndex && it.category == Category.Documents
                            }
                            else -> 0
                        }
                        ModuleTile(module, badge, Modifier.weight(1f)) { onOpen(module) }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun ModuleTile(module: Module, badge: Int, modifier: Modifier, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Box(Modifier.fillMaxWidth()) {
            Column(
                Modifier.fillMaxWidth().padding(vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ModuleGlyph(module, VipInk, Modifier.size(40.dp))
                Text(moduleName(module), fontWeight = FontWeight.SemiBold, maxLines = 1)
            }
            if (badge > 0) {
                Badge(
                    containerColor = VipBlue,
                    contentColor = Color.White,
                    modifier = Modifier.align(Alignment.TopEnd).padding(10.dp)
                ) {
                    Text("$badge")
                }
            }
        }
    }
}

@Composable
private fun AssistantBar(onAsk: () -> Unit, onTalk: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(50))
            .background(Brush.horizontalGradient(listOf(VipBlue, VipBlueDeep)))
            .clickable(onClick = onAsk)
            .padding(start = 20.dp, top = 6.dp, bottom = 6.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.vipmycar_bot_name), color = Color.White, fontWeight = FontWeight.Bold)
            Text(
                stringResource(R.string.vipmycar_bot_hint),
                color = Color.White.copy(alpha = 0.85f),
                style = MaterialTheme.typography.bodySmall
            )
        }
        val micLabel = stringResource(R.string.vipmycar_mic)
        FilledIconButton(
            onClick = onTalk,
            modifier = Modifier.size(48.dp).semantics { contentDescription = micLabel }
        ) {
            MicGlyph(Color.White, Modifier.size(24.dp))
        }
    }
}

// --- Module pages: blue duotone band and grey title pill, as users already know them ---

@Composable
private fun ModulePage(
    padding: PaddingValues,
    module: Module,
    vehicles: List<Vehicle>,
    vehicleIndex: Int,
    onVehicle: (Int) -> Unit,
    content: LazyListScope.() -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = padding,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { ModuleHeader(module) }
        if (module != Module.Vehicles && module != Module.Alerts) {
            item { VehicleSelector(vehicles, vehicleIndex, onVehicle) }
        }
        content()
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun ModuleHeader(module: Module) {
    Box(Modifier.fillMaxWidth().height(148.dp)) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(120.dp)
                .background(Brush.linearGradient(listOf(VipBlue, VipNavy)))
        ) {
            Canvas(Modifier.fillMaxSize()) {
                repeat(3) { i ->
                    drawCircle(
                        Color.White.copy(alpha = 0.07f),
                        radius = size.height * (0.5f + i * 0.35f),
                        center = Offset(size.width * 0.82f, size.height * 0.4f)
                    )
                }
            }
            ModuleGlyph(
                module,
                Color.White.copy(alpha = 0.55f),
                Modifier.align(Alignment.CenterEnd).padding(end = 32.dp).size(72.dp)
            )
        }
        Row(
            Modifier.align(Alignment.BottomStart).padding(start = 16.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(shape = CircleShape, shadowElevation = 4.dp, modifier = Modifier.size(56.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    ModuleGlyph(module, VipInk, Modifier.size(30.dp))
                }
            }
            Surface(
                color = VipSlate,
                contentColor = Color.White,
                shape = RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    moduleName(module).uppercase(),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
                )
            }
        }
    }
}

private fun LazyListScope.vehiclesContent(vehicles: List<Vehicle>, selected: Int, onSelect: (Int) -> Unit) {
    items(vehicles.size) { index ->
        val vehicle = vehicles[index]
        Surface(
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(if (index == selected) 2.dp else 1.dp, VipBlue),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable { onSelect(index) }
        ) {
            ListItem(
                headlineContent = { Text(vehicle.name, fontWeight = FontWeight.SemiBold) },
                supportingContent = { Text(stringResource(R.string.vipmycar_odometer, vehicle.odometer)) },
                trailingContent = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(vehicle.plate, fontWeight = FontWeight.Bold)
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = VipBlue)
                    }
                }
            )
        }
    }
}

@Composable
private fun Accordion(title: String, records: List<VaultRecord>, onAdd: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Surface(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Column {
            Row(
                Modifier.fillMaxWidth().clickable { expanded = !expanded }.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Badge(containerColor = MaterialTheme.colorScheme.primaryContainer) { Text("${records.size}") }
                Spacer(Modifier.width(10.dp))
                Icon(
                    if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = VipBlue
                )
            }
            AnimatedVisibility(expanded) {
                Column {
                    records.forEach { record ->
                        HorizontalDivider()
                        RecordRow(record)
                    }
                    TextButton(onClick = onAdd, modifier = Modifier.padding(horizontal = 8.dp)) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.vipmycar_manual_add))
                    }
                }
            }
        }
    }
}

@Composable
private fun RecordRow(record: VaultRecord) {
    ListItem(
        headlineContent = { Text(record.title) },
        supportingContent = { Text(record.detail) },
        trailingContent = if (record.amount > 0) {
            { Text("$ %,d".format(record.amount), fontWeight = FontWeight.Bold) }
        } else {
            null
        },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent)
    )
}

@Composable
private fun DocumentsContent(records: List<VaultRecord>, vehicle: Int, onAdd: (Category) -> Unit) {
    Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Category.entries.forEach { category ->
            Accordion(
                title = categoryName(category),
                records = records.filter { it.vehicle == vehicle && it.category == category },
                onAdd = { onAdd(category) }
            )
        }
    }
}

@Composable
private fun InsuranceContent(records: List<VaultRecord>, vehicle: Int, onAdd: () -> Unit) {
    var claimSent by remember { mutableStateOf(false) }
    Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Accordion(
            title = stringResource(R.string.vipmycar_policy),
            records = records.filter { it.vehicle == vehicle && it.category == Category.Policies },
            onAdd = onAdd
        )
        GradientButton(stringResource(R.string.vipmycar_claim)) { claimSent = true }
        if (claimSent) {
            Text(stringResource(R.string.vipmycar_claim_note), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun InfractionsContent(records: List<VaultRecord>, vehicle: Int, onAdd: () -> Unit) {
    var showList by remember { mutableStateOf(false) }
    val mine = records.filter { it.vehicle == vehicle && it.category == Category.Infractions }
    Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        GradientButton(stringResource(R.string.vipmycar_add_infraction), onAdd)
        GradientButton(stringResource(R.string.vipmycar_loaded_infractions, mine.size)) { showList = !showList }
        AnimatedVisibility(showList) {
            Surface(shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.fillMaxWidth()) {
                    if (mine.isEmpty()) {
                        Text(stringResource(R.string.vipmycar_empty), Modifier.padding(16.dp))
                    }
                    mine.forEach { RecordRow(it) }
                }
            }
        }
    }
}

// --- Alerts, grouped by urgency like the current app, now actionable ---

private fun bucketColors(bucket: Bucket): Pair<Color, Color> = when (bucket) {
    Bucket.Overdue -> VipRed to Color.White
    Bucket.In15Days -> VipOrange to VipInk
    Bucket.In30Days -> VipYellow to VipInk
    Bucket.Scheduled -> VipBlue to Color.White
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AlertsContent(alerts: MutableList<Alert>, onOpen: (Module) -> Unit) {
    var showPicker by remember { mutableStateOf(false) }
    val newTitle = stringResource(R.string.vipmycar_new_reminder_title)
    val locale = LocalConfiguration.current.locales[0]
    val headers = mapOf(
        Bucket.Overdue to stringResource(R.string.vipmycar_group_overdue),
        Bucket.In15Days to stringResource(R.string.vipmycar_group_15),
        Bucket.In30Days to stringResource(R.string.vipmycar_group_30),
        Bucket.Scheduled to stringResource(R.string.vipmycar_group_scheduled)
    )

    Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Bucket.entries.forEach { bucket ->
            val group = alerts.filter { it.bucket == bucket }
            if (group.isNotEmpty()) {
                val (fill, ink) = bucketColors(bucket)
                Surface(shape = RoundedCornerShape(16.dp), shadowElevation = 2.dp) {
                    Column {
                        Text(
                            headers.getValue(bucket),
                            color = ink,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.fillMaxWidth().background(fill).padding(12.dp)
                        )
                        group.forEach { alert ->
                            AlertRow(
                                alert = alert,
                                fill = fill,
                                ink = ink,
                                onOpen = { onOpen(alert.module) },
                                onDone = { alerts.remove(alert) }
                            )
                        }
                    }
                }
            }
        }
        if (alerts.isEmpty()) {
            Text(stringResource(R.string.vipmycar_all_clear), color = VipGreen, fontWeight = FontWeight.Bold)
        }
        GradientButton(stringResource(R.string.vipmycar_add_reminder)) { showPicker = true }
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
                            val nextId = (alerts.maxOfOrNull { it.id } ?: 0) + 1
                            val date = formatter.format(Date(millis))
                            alerts.add(Alert(nextId, Bucket.Scheduled, newTitle, date, Module.Vehicles))
                        }
                        showPicker = false
                    }
                ) {
                    Text(stringResource(R.string.vipmycar_save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) { Text(stringResource(R.string.vipmycar_cancel)) }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
private fun AlertRow(
    alert: Alert,
    fill: Color,
    ink: Color,
    onOpen: () -> Unit,
    onDone: () -> Unit
) {
    var menu by remember { mutableStateOf(false) }
    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        ModuleGlyph(alert.module, VipInk, Modifier.size(26.dp))
        Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
            Text(alert.title, fontWeight = FontWeight.SemiBold)
            Text(alert.detail, style = MaterialTheme.typography.bodySmall)
        }
        Box {
            Button(
                onClick = { menu = true },
                colors = ButtonDefaults.buttonColors(containerColor = fill, contentColor = ink)
            ) {
                Text(stringResource(R.string.vipmycar_actions))
            }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.vipmycar_open)) },
                    onClick = {
                        menu = false
                        onOpen()
                    }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.vipmycar_mark_done)) },
                    onClick = {
                        menu = false
                        onDone()
                    }
                )
            }
        }
    }
}

// --- Services: odometer, next service and pre-trip checklist ---

@Composable
private fun ServicesContent(vehicles: MutableList<Vehicle>, index: Int, records: List<VaultRecord>) {
    var editing by remember { mutableStateOf(false) }
    var showChecklist by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }
    val checks = listOf(
        stringResource(R.string.vipmycar_check_tires),
        stringResource(R.string.vipmycar_check_oil),
        stringResource(R.string.vipmycar_check_lights),
        stringResource(R.string.vipmycar_check_documents)
    )
    val done = remember(index) { mutableStateListOf<Int>() }
    val vehicle = vehicles[index]
    val kmLeft = SERVICE_EVERY_KM - vehicle.odometer % SERVICE_EVERY_KM

    Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(shape = RoundedCornerShape(16.dp), border = BorderStroke(1.5.dp, VipBlue)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    stringResource(R.string.vipmycar_odometer, vehicle.odometer),
                    style = MaterialTheme.typography.headlineMedium,
                    fontFamily = FontFamily.Monospace,
                    fontStyle = FontStyle.Italic,
                    color = VipBlue
                )
                LinearProgressIndicator(
                    progress = { 1f - kmLeft.toFloat() / SERVICE_EVERY_KM },
                    modifier = Modifier.fillMaxWidth()
                )
                Text(stringResource(R.string.vipmycar_km_left, kmLeft))
            }
        }
        GradientButton(stringResource(R.string.vipmycar_edit_odometer)) { editing = true }
        GradientButton(stringResource(R.string.vipmycar_checklist)) { showChecklist = !showChecklist }
        AnimatedVisibility(showChecklist) {
            Surface(shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.fillMaxWidth().padding(8.dp)) {
                    checks.forEachIndexed { i, label ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = i in done,
                                onCheckedChange = { checked -> if (checked) done.add(i) else done.remove(i) }
                            )
                            Text(label)
                        }
                    }
                    Text(
                        stringResource(R.string.vipmycar_check_progress, done.size, checks.size),
                        color = if (done.size == checks.size) VipGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
        GradientButton(stringResource(R.string.vipmycar_history)) { showHistory = !showHistory }
        AnimatedVisibility(showHistory) {
            Surface(shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.fillMaxWidth()) {
                    val history = records.filter { it.vehicle == index && it.category == Category.Invoices }
                    if (history.isEmpty()) {
                        Text(stringResource(R.string.vipmycar_empty), Modifier.padding(16.dp))
                    }
                    history.forEach { RecordRow(it) }
                }
            }
        }
    }

    if (editing) {
        var value by remember { mutableStateOf(vehicle.odometer.toString()) }
        val parsed = value.toIntOrNull()
        AlertDialog(
            onDismissRequest = { editing = false },
            title = { Text(stringResource(R.string.vipmycar_edit_odometer)) },
            text = {
                OutlinedTextField(
                    value = value,
                    onValueChange = { text -> value = text.filter { it.isDigit() }.take(7) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    enabled = parsed != null,
                    onClick = {
                        if (parsed != null) vehicles[index] = vehicle.copy(odometer = parsed)
                        editing = false
                    }
                ) {
                    Text(stringResource(R.string.vipmycar_save))
                }
            },
            dismissButton = {
                TextButton(onClick = { editing = false }) { Text(stringResource(R.string.vipmycar_cancel)) }
            }
        )
    }
}

// --- Expenses and parking ---

@Composable
private fun ExpensesContent(records: List<VaultRecord>, vehicle: Int, onAdd: () -> Unit) {
    val categories = listOf(Category.Tickets, Category.Invoices, Category.Receipts, Category.Infractions)
    val totals = categories.map { category ->
        records.filter { it.vehicle == vehicle && it.category == category }.sumOf { it.amount }
    }
    val top = (totals.maxOrNull() ?: 0).coerceAtLeast(1)
    Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.vipmycar_total), color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    "$ %,d".format(totals.sum()),
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = VipBlueDeep
                )
                categories.forEachIndexed { i, category ->
                    Row {
                        Text(categoryName(category), Modifier.weight(1f))
                        Text("$ %,d".format(totals[i]), fontWeight = FontWeight.Bold)
                    }
                    LinearProgressIndicator(
                        progress = { totals[i].toFloat() / top },
                        modifier = Modifier.fillMaxWidth().height(8.dp)
                    )
                }
            }
        }
        GradientButton(stringResource(R.string.vipmycar_manual_add), onAdd)
    }
}

@Composable
private fun ParkingContent(parked: Boolean, onToggle: () -> Unit) {
    Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(Modifier.fillMaxWidth().height(260.dp).clip(RoundedCornerShape(16.dp))) {
            Canvas(Modifier.fillMaxSize().background(Color(0xFFE3E8DF))) {
                val road = 14.dp.toPx()
                for (i in 1..4) {
                    val y = size.height * i / 5f
                    drawLine(Color.White, Offset(0f, y + 30f), Offset(size.width, y - 30f), road)
                    val x = size.width * i / 5f
                    drawLine(Color.White, Offset(x - 40f, 0f), Offset(x + 40f, size.height), road)
                }
                val here = Offset(size.width / 2f, size.height / 2f)
                drawCircle(VipBlue.copy(alpha = 0.2f), 32.dp.toPx(), here)
                drawCircle(VipBlue, 8.dp.toPx(), here)
            }
            if (parked) {
                ModuleGlyph(
                    Module.Parking,
                    VipRed,
                    Modifier.align(Alignment.Center).padding(bottom = 44.dp).size(44.dp)
                )
            }
        }
        if (parked) {
            Text(stringResource(R.string.vipmycar_parked), color = VipGreen, fontWeight = FontWeight.Bold)
        }
        GradientButton(
            stringResource(if (parked) R.string.vipmycar_unpark else R.string.vipmycar_park),
            onToggle
        )
    }
}

// --- Tabs ---

@Composable
private fun TutorialsTab(padding: PaddingValues, onTry: () -> Unit) {
    val tips = listOf(
        R.string.vipmycar_cmd_fuel,
        R.string.vipmycar_cmd_insurance,
        R.string.vipmycar_cmd_infractions,
        R.string.vipmycar_cmd_park
    )
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = padding
    ) {
        item {
            Text(
                stringResource(R.string.vipmycar_tutorials_title),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(16.dp)
            )
        }
        items(tips) { tip ->
            ListItem(
                headlineContent = { Text("“${stringResource(tip)}”") },
                leadingContent = { MicGlyph(VipBlue, Modifier.size(24.dp)) },
                trailingContent = {
                    TextButton(onClick = onTry) { Text(stringResource(R.string.vipmycar_try)) }
                }
            )
            HorizontalDivider()
        }
    }
}

@Composable
private fun SummaryTab(padding: PaddingValues, records: List<VaultRecord>, vehicles: List<Vehicle>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = padding,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(vehicles.size) { index ->
            val mine = records.filter { it.vehicle == index }
            Surface(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("${vehicles[index].name} · ${vehicles[index].plate}", fontWeight = FontWeight.Bold)
                    Text(stringResource(R.string.vipmycar_odometer, vehicles[index].odometer))
                    Text(stringResource(R.string.vipmycar_record_count, mine.size))
                    Text("$ %,d".format(mine.sumOf { it.amount }), color = VipBlueDeep, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ProfileTab(padding: PaddingValues) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = padding
    ) {
        item {
            ListItem(
                headlineContent = { Text(stringResource(R.string.vipmycar_plan)) },
                supportingContent = { Text(stringResource(R.string.vipmycar_migrated_body)) },
                leadingContent = { Icon(Icons.Default.CheckCircle, contentDescription = null, tint = VipGreen) }
            )
            HorizontalDivider()
            Text(
                stringResource(R.string.vipmycar_concept),
                modifier = Modifier.padding(16.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// --- Manual entry (kept, as the brief asks) ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ManualEntrySheet(
    preset: Category,
    vehicleIndex: Int,
    onSave: (VaultRecord) -> Unit,
    onDismiss: () -> Unit
) {
    var category by remember { mutableStateOf(preset) }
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
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Category.entries.forEach { option ->
                    FilterChip(
                        selected = category == option,
                        onClick = { category = option },
                        label = { Text(categoryName(option)) }
                    )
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
                onValueChange = { text -> amount = text.filter { it.isDigit() }.take(7) },
                label = { Text(stringResource(R.string.vipmycar_field_amount)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            val manual = stringResource(R.string.vipmycar_manual_detail)
            GradientButton(stringResource(R.string.vipmycar_save)) {
                if (title.isNotBlank()) {
                    onSave(VaultRecord(vehicleIndex, category, title.trim(), manual, amount.toIntOrNull() ?: 0))
                }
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
    vehicleIndex: Int,
    startListening: Boolean,
    onPark: () -> Unit,
    onOpen: (Module) -> Unit,
    onDismiss: () -> Unit
) {
    var draft by remember { mutableStateOf("") }
    var listening by remember { mutableStateOf(startListening) }

    val fuelCommand = stringResource(R.string.vipmycar_cmd_fuel)
    val suggestions = listOf(
        fuelCommand,
        stringResource(R.string.vipmycar_cmd_insurance),
        stringResource(R.string.vipmycar_cmd_infractions),
        stringResource(R.string.vipmycar_cmd_park)
    )
    val insuranceReply = stringResource(R.string.vipmycar_reply_insurance)
    val infractionsReply = stringResource(R.string.vipmycar_reply_infractions)
    val parkReply = stringResource(R.string.vipmycar_reply_park)
    val fallbackReply = stringResource(R.string.vipmycar_reply_fallback)
    val fuelReply = stringResource(R.string.vipmycar_reply_fuel)
    val fuelTitle = stringResource(R.string.vipmycar_fuel_title)
    val fuelDetail = stringResource(R.string.vipmycar_fuel_detail)

    fun send(command: String) {
        val text = command.lowercase()
        chat.add(ChatLine(command, fromBot = false))
        val liters = Regex("\\d+").find(text)?.value
        val reply = when {
            liters != null && "lit" in text -> {
                records.add(0, VaultRecord(vehicleIndex, Category.Tickets, "$fuelTitle $liters L", fuelDetail))
                ChatLine(fuelReply.format(liters), fromBot = true, action = Module.Documents)
            }
            "insur" in text || "segur" in text ->
                ChatLine(insuranceReply, fromBot = true, action = Module.Insurance)
            "fine" in text || "infrac" in text || "multa" in text ->
                ChatLine(infractionsReply, fromBot = true, action = Module.Infractions)
            "park" in text || "estacion" in text -> {
                onPark()
                ChatLine(parkReply, fromBot = true, action = Module.Parking)
            }
            else -> ChatLine(fallbackReply, fromBot = true)
        }
        chat.add(reply)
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
            Text(stringResource(R.string.vipmycar_bot_intro), color = MaterialTheme.colorScheme.onSurfaceVariant)
            LazyColumn(
                modifier = Modifier.fillMaxWidth().height(220.dp),
                contentPadding = PaddingValues(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.Bottom),
                reverseLayout = true
            ) {
                items(chat.asReversed()) { line -> ChatBubble(line, onOpen) }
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
                Text(stringResource(R.string.vipmycar_listening), color = VipBlue)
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
                    MicGlyph(Color.White, Modifier.size(26.dp))
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(line: ChatLine, onOpen: (Module) -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = if (line.fromBot) Arrangement.Start else Arrangement.End
    ) {
        Surface(
            color = if (line.fromBot) {
                MaterialTheme.colorScheme.surfaceVariant
            } else {
                MaterialTheme.colorScheme.primaryContainer
            },
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.weight(1f, fill = false)
        ) {
            Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Text(line.text)
                line.action?.let { module ->
                    AssistChip(
                        onClick = { onOpen(module) },
                        label = { Text("${stringResource(R.string.vipmycar_open)}: ${moduleName(module)}") }
                    )
                }
            }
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
                color = if (i % 3 == 0) VipBlueDeep else VipBlue,
                topLeft = Offset(slot * i + slot * 0.3f, (size.height - height) / 2f),
                size = Size(slot * 0.4f, height),
                cornerRadius = CornerRadius(slot * 0.2f)
            )
        }
    }
}

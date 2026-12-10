package com.softeen.uishowcase.ui.kivo

import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.softeen.uishowcase.R
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.launch

// --- Palette: warm sand, terracotta and olive ---

private val KivoTerracotta = Color(0xFFC4572E)
private val KivoOlive      = Color(0xFF5F6F3A)
private val KivoMustard    = Color(0xFFC99312)
private val KivoPlum       = Color(0xFF7B3F61)
private val KivoSand       = Color(0xFFFBF3E7)
private val KivoCream      = Color(0xFFFFFAF3)
private val KivoInk        = Color(0xFF2E241E)
private val KivoMuted      = Color(0xFF6E5F54)
private val KivoAlert      = Color(0xFFB3261E)

private val KivoColors = lightColorScheme(
    primary                 = KivoTerracotta,
    onPrimary               = Color.White,
    primaryContainer        = Color(0xFFFFDBCD),
    onPrimaryContainer      = Color(0xFF3A0B00),
    secondary               = KivoOlive,
    onSecondary             = Color.White,
    secondaryContainer      = Color(0xFFE4EDC4),
    onSecondaryContainer    = Color(0xFF1C2400),
    tertiary                = KivoPlum,
    tertiaryContainer       = Color(0xFFFFD8E8),
    onTertiaryContainer     = Color(0xFF31101F),
    background              = KivoSand,
    onBackground            = KivoInk,
    surface                 = KivoSand,
    onSurface               = KivoInk,
    surfaceVariant          = Color(0xFFF1E4D4),
    onSurfaceVariant        = KivoMuted,
    surfaceContainerLowest  = Color.White,
    surfaceContainerLow     = KivoCream,
    surfaceContainer        = Color(0xFFF7EDDF),
    surfaceContainerHigh    = Color(0xFFF4E9DA),
    surfaceContainerHighest = Color(0xFFEFE2D1),
    outline                 = Color(0xFF8A7A6D),
    outlineVariant          = Color(0xFFE0D0BF),
    error                   = KivoAlert,
)

@Composable
private fun KivoTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = KivoColors, content = content)
}

// --- Sample data ---

private data class KivoCategory(
    @param:StringRes val nameRes: Int,
    val color: Color,
    val usedMinutes: Int,
    val limitMinutes: Int,
)

private val kivoCategories = listOf(
    KivoCategory(R.string.kivo_cat_video, KivoTerracotta, usedMinutes = 52, limitMinutes = 60),
    KivoCategory(R.string.kivo_cat_photos, KivoOlive, usedMinutes = 41, limitMinutes = 60),
    KivoCategory(R.string.kivo_cat_chat, KivoMustard, usedMinutes = 34, limitMinutes = 90),
    KivoCategory(R.string.kivo_cat_forums, KivoPlum, usedMinutes = 20, limitMinutes = 45),
)

// Total minutes of the six days before today.
private val kivoPreviousDays = listOf(212, 188, 240, 265, 276, 195)

private const val LIMIT_MIN = 15
private const val LIMIT_MAX = 180
private const val LIMIT_STEP = 15
private const val USE_STEP = 15
private const val GRACE_MINUTES = 5
private const val WARNING_RATIO = 0.8f

@Composable
fun KivoScreen(navController: NavController) {
    KivoTheme {
        KivoContent(onBack = { navController.popBackStack() })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun KivoContent(onBack: () -> Unit) {
    val used = remember { mutableStateListOf(*kivoCategories.map { it.usedMinutes }.toTypedArray()) }
    val limits = remember { mutableStateListOf(*kivoCategories.map { it.limitMinutes }.toTypedArray()) }
    val paused = remember { mutableStateListOf(*Array(kivoCategories.size) { false }) }
    var selected by remember { mutableIntStateOf(0) }
    var weekView by remember { mutableStateOf(false) }
    var warningsOn by remember { mutableStateOf(true) }
    var restOn by remember { mutableStateOf(true) }
    var restStart by remember { mutableIntStateOf(22 * 60 + 30) }
    var restEnd by remember { mutableIntStateOf(7 * 60) }
    var editingStart by remember { mutableStateOf<Boolean?>(null) }
    var limitReached by remember { mutableStateOf<Int?>(null) }

    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val names = kivoCategories.map { stringResource(it.nameRes) }
    val warnMessages = names.map { stringResource(R.string.kivo_warning_snack, it) }
    val pausedMessages = names.map { stringResource(R.string.kivo_paused_snack, it) }
    val graceMessage = stringResource(R.string.kivo_grace_snack, GRACE_MINUTES)

    fun showMessage(message: String) {
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(message)
        }
    }

    fun simulateUse() {
        val index = selected
        if (paused[index]) {
            showMessage(pausedMessages[index])
            return
        }
        val before = used[index]
        val after = before + USE_STEP
        val limit = limits[index]
        used[index] = after
        if (after >= limit) {
            limitReached = index
        } else if (warningsOn && before < limit * WARNING_RATIO && after >= limit * WARNING_RATIO) {
            showMessage(warnMessages[index])
        }
    }

    val alertCount = kivoCategories.indices.count { used[it] >= limits[it] * WARNING_RATIO }
    val alertsDescription = stringResource(R.string.kivo_alerts_count, alertCount)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.kivo_title), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.common_back),
                        )
                    }
                },
                actions = {
                    BadgedBox(
                        badge = { if (alertCount > 0) Badge { Text("$alertCount") } },
                        modifier = Modifier
                            .padding(end = 20.dp)
                            .semantics { contentDescription = alertsDescription },
                    ) {
                        Icon(Icons.Default.Notifications, contentDescription = null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = KivoSand),
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { simulateUse() },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.kivo_simulate, USE_STEP)) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = innerPadding,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                val ranges = listOf(
                    stringResource(R.string.kivo_range_today),
                    stringResource(R.string.kivo_range_week),
                )
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                ) {
                    ranges.forEachIndexed { index, label ->
                        SegmentedButton(
                            selected = weekView == (index == 1),
                            onClick = { weekView = index == 1 },
                            shape = SegmentedButtonDefaults.itemShape(index, ranges.size),
                        ) { Text(label) }
                    }
                }
            }
            item {
                KivoCard {
                    if (weekView) {
                        WeekSummary(todayMinutes = used.sum(), dailyLimit = limits.sum())
                    } else {
                        TodaySummary(
                            used = used,
                            limits = limits,
                            names = names,
                            selected = selected,
                            onSelect = { selected = it },
                        )
                    }
                }
            }
            item {
                KivoCard {
                    LimitEditor(
                        names = names,
                        selected = selected,
                        usedMinutes = used[selected],
                        limitMinutes = limits[selected],
                        paused = paused[selected],
                        onSelect = { selected = it },
                        onLimitChange = { limits[selected] = it },
                    )
                }
            }
            item {
                KivoCard {
                    SwitchRow(
                        title = stringResource(R.string.kivo_warnings_title),
                        body = stringResource(R.string.kivo_warnings_body),
                        checked = warningsOn,
                        onCheckedChange = { warningsOn = it },
                    )
                    HorizontalDivider(Modifier.padding(vertical = 12.dp))
                    SwitchRow(
                        title = stringResource(R.string.kivo_rest_title),
                        body = stringResource(R.string.kivo_rest_body),
                        checked = restOn,
                        onCheckedChange = { restOn = it },
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = { editingStart = true },
                            enabled = restOn,
                            modifier = Modifier.weight(1f),
                        ) { Text(stringResource(R.string.kivo_rest_from, clock(restStart))) }
                        OutlinedButton(
                            onClick = { editingStart = false },
                            enabled = restOn,
                            modifier = Modifier.weight(1f),
                        ) { Text(stringResource(R.string.kivo_rest_to, clock(restEnd))) }
                    }
                }
            }
            item {
                Text(
                    text = stringResource(R.string.kivo_demo_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                )
            }
            // Room so the FAB never covers the last item.
            item { Spacer(Modifier.height(88.dp)) }
        }
    }

    editingStart?.let { isStart ->
        RestTimeDialog(
            initialMinutes = if (isStart) restStart else restEnd,
            onDismiss = { editingStart = null },
            onConfirm = { minutes ->
                if (isStart) restStart = minutes else restEnd = minutes
                editingStart = null
            },
        )
    }

    limitReached?.let { index ->
        AlertDialog(
            onDismissRequest = { limitReached = null },
            icon = { Icon(Icons.Default.Notifications, contentDescription = null) },
            title = { Text(stringResource(R.string.kivo_limit_title)) },
            text = {
                Text(
                    stringResource(
                        R.string.kivo_limit_body,
                        duration(used[index]),
                        names[index],
                    )
                )
            },
            confirmButton = {
                Button(onClick = {
                    paused[index] = true
                    limitReached = null
                }) { Text(stringResource(R.string.kivo_limit_close)) }
            },
            dismissButton = {
                TextButton(onClick = {
                    limits[index] = used[index] + GRACE_MINUTES
                    limitReached = null
                    showMessage(graceMessage)
                }) { Text(stringResource(R.string.kivo_limit_extend, GRACE_MINUTES)) }
            },
        )
    }
}

@Composable
private fun KivoCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.padding(16.dp)) { content() }
    }
}

@Composable
private fun TodaySummary(
    used: List<Int>,
    limits: List<Int>,
    names: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
) {
    val total = used.sum()
    val totalLimit = limits.sum()
    val ringsDescription = stringResource(R.string.kivo_rings_description, duration(total), duration(totalLimit))

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier = Modifier
                .size(280.dp)
                .semantics { contentDescription = ringsDescription },
        ) {
            val stroke = 14.dp.toPx()
            val gap = 5.dp.toPx()
            kivoCategories.forEachIndexed { index, category ->
                val inset = stroke / 2 + index * (stroke + gap)
                val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                val topLeft = Offset(inset, inset)
                val ratio = used[index].toFloat() / limits[index]
                drawArc(
                    color = category.color.copy(alpha = 0.16f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(stroke),
                )
                drawArc(
                    color = if (ratio >= 1f) KivoAlert else category.color,
                    startAngle = -90f,
                    sweepAngle = 360f * ratio.coerceAtMost(1f),
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(stroke, cap = StrokeCap.Round),
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                duration(total),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                stringResource(R.string.kivo_of_limit, duration(totalLimit)),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

    Spacer(Modifier.height(12.dp))

    kivoCategories.forEachIndexed { index, category ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    if (index == selected) category.color.copy(alpha = 0.12f) else Color.Transparent,
                    RoundedCornerShape(12.dp),
                )
                .selectable(
                    selected = index == selected,
                    role = Role.RadioButton,
                    onClick = { onSelect(index) },
                )
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(12.dp)
                    .background(category.color, CircleShape)
            )
            Spacer(Modifier.width(12.dp))
            Text(names[index], modifier = Modifier.weight(1f))
            Text(
                stringResource(R.string.kivo_used_of, duration(used[index]), duration(limits[index])),
                style = MaterialTheme.typography.labelLarge,
                color = if (used[index] >= limits[index]) KivoAlert else MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun WeekSummary(todayMinutes: Int, dailyLimit: Int) {
    val days = kivoPreviousDays + todayMinutes
    val labels = stringResource(R.string.kivo_week_days).split(",") +
        stringResource(R.string.kivo_range_today)
    val average = days.average().roundToInt()
    val within = days.count { it <= dailyLimit }
    val chartDescription = stringResource(R.string.kivo_week_description, duration(average))
    val maxValue = maxOf(days.max(), dailyLimit) * 1.08f

    Text(
        stringResource(R.string.kivo_week_average, duration(average)),
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
    )
    Text(
        stringResource(R.string.kivo_week_within, within, days.size),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(Modifier.height(16.dp))
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .semantics { contentDescription = chartDescription },
    ) {
        val slot = size.width / days.size
        val barWidth = slot * 0.56f
        days.forEachIndexed { index, minutes ->
            val barHeight = size.height * (minutes / maxValue)
            drawRoundRect(
                color = if (minutes > dailyLimit) KivoTerracotta else KivoOlive,
                topLeft = Offset(slot * index + (slot - barWidth) / 2, size.height - barHeight),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(8.dp.toPx()),
            )
        }
        val limitY = size.height * (1 - dailyLimit / maxValue)
        drawLine(
            color = KivoInk,
            start = Offset(0f, limitY),
            end = Offset(size.width, limitY),
            strokeWidth = 2.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 6.dp.toPx())),
        )
    }
    Row(Modifier.fillMaxWidth()) {
        labels.forEach { label ->
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
        }
    }
    Spacer(Modifier.height(8.dp))
    Text(
        stringResource(R.string.kivo_week_legend, duration(dailyLimit)),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun LimitEditor(
    names: List<String>,
    selected: Int,
    usedMinutes: Int,
    limitMinutes: Int,
    paused: Boolean,
    onSelect: (Int) -> Unit,
    onLimitChange: (Int) -> Unit,
) {
    val color = kivoCategories[selected].color
    val reached = usedMinutes >= limitMinutes

    Text(
        stringResource(R.string.kivo_limit_section),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        names.forEachIndexed { index, name ->
            FilterChip(
                selected = index == selected,
                onClick = { onSelect(index) },
                label = { Text(name) },
            )
        }
    }
    Spacer(Modifier.height(8.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextButton(
            onClick = { onLimitChange((limitMinutes - LIMIT_STEP).coerceAtLeast(LIMIT_MIN)) },
            enabled = limitMinutes > LIMIT_MIN,
        ) { Text("−$LIMIT_STEP") }
        LimitDial(minutes = limitMinutes, color = color, key = selected, onChange = onLimitChange)
        TextButton(
            onClick = { onLimitChange((limitMinutes + LIMIT_STEP).coerceAtMost(LIMIT_MAX)) },
            enabled = limitMinutes < LIMIT_MAX,
        ) { Text("+$LIMIT_STEP") }
    }
    Text(
        stringResource(R.string.kivo_dial_hint),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
    )
    Spacer(Modifier.height(12.dp))
    LinearProgressIndicator(
        progress = { (usedMinutes.toFloat() / limitMinutes).coerceAtMost(1f) },
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp),
        color = if (reached) KivoAlert else color,
        trackColor = color.copy(alpha = 0.16f),
    )
    Spacer(Modifier.height(8.dp))
    Text(
        text = when {
            paused -> stringResource(R.string.kivo_status_paused)
            reached -> stringResource(R.string.kivo_status_reached)
            else -> stringResource(R.string.kivo_status_left, duration(limitMinutes - usedMinutes))
        },
        style = MaterialTheme.typography.labelLarge,
        color = if (paused || reached) KivoAlert else MaterialTheme.colorScheme.onSurface,
    )
}

/** Circular dial: drag along the ring (or tap it) to set the daily limit. Starts at 12 o'clock. */
@Composable
private fun LimitDial(minutes: Int, color: Color, key: Int, onChange: (Int) -> Unit) {
    val currentMinutes by rememberUpdatedState(minutes)
    val currentOnChange by rememberUpdatedState(onChange)
    val description = stringResource(R.string.kivo_dial_description, duration(minutes))

    Box(contentAlignment = Alignment.Center) {
        Canvas(
            modifier = Modifier
                .size(180.dp)
                .semantics { contentDescription = description }
                .pointerInput(key) {
                    fun minutesAt(position: Offset): Int {
                        val x = position.x - size.width / 2f
                        val y = position.y - size.height / 2f
                        val degrees = (atan2(y, x) * 180f / PI.toFloat() + 450f) % 360f
                        val steps = (degrees / 360f * LIMIT_MAX / LIMIT_STEP).roundToInt()
                        return (steps * LIMIT_STEP).coerceIn(LIMIT_MIN, LIMIT_MAX)
                    }
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val ringRadius = size.width / 2f - 14.dp.toPx()
                        val distance = (down.position - center).getDistance()
                        // Touches away from the ring are left to the list so it can scroll.
                        if (abs(distance - ringRadius) > 28.dp.toPx()) return@awaitEachGesture
                        down.consume()
                        var last = minutesAt(down.position)
                        currentOnChange(last)
                        drag(down.id) { change ->
                            val next = minutesAt(change.position)
                            // Ignore the jump between the maximum and the minimum at the top.
                            if (abs(next - last) <= LIMIT_MAX / 2) {
                                last = next
                                if (next != currentMinutes) currentOnChange(next)
                            }
                            change.consume()
                        }
                    }
                },
        ) {
            val stroke = 16.dp.toPx()
            val inset = 14.dp.toPx()
            val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
            val topLeft = Offset(inset, inset)
            val sweep = 360f * minutes / LIMIT_MAX
            drawArc(
                color = color.copy(alpha = 0.16f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(stroke),
            )
            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(stroke, cap = StrokeCap.Round),
            )
            val angle = (sweep - 90f) * PI.toFloat() / 180f
            val radius = size.width / 2f - inset
            val knob = Offset(center.x + radius * cos(angle), center.y + radius * sin(angle))
            drawCircle(color = Color.White, radius = 13.dp.toPx(), center = knob)
            drawCircle(color = color, radius = 13.dp.toPx(), center = knob, style = Stroke(4.dp.toPx()))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                duration(minutes),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            Text(
                stringResource(R.string.kivo_per_day),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SwitchRow(
    title: String,
    body: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(
                body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.semantics { contentDescription = title },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RestTimeDialog(
    initialMinutes: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
) {
    val state = rememberTimePickerState(
        initialHour = initialMinutes / 60,
        initialMinute = initialMinutes % 60,
        is24Hour = true,
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.kivo_rest_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                TimePicker(state = state)
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(state.hour * 60 + state.minute) }) {
                Text(stringResource(R.string.kivo_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.kivo_cancel)) }
        },
    )
}

@Composable
private fun duration(minutes: Int): String {
    val hours = minutes / 60
    val rest = minutes % 60
    return when {
        hours == 0 -> stringResource(R.string.kivo_minutes, rest)
        rest == 0 -> stringResource(R.string.kivo_hours, hours)
        else -> stringResource(R.string.kivo_hours_minutes, hours, rest)
    }
}

private fun clock(minutes: Int): String =
    String.format(Locale.US, "%02d:%02d", minutes / 60, minutes % 60)

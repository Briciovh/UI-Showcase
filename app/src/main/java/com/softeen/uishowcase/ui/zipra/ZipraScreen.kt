package com.softeen.uishowcase.ui.zipra

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.softeen.uishowcase.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// --- Palette (emerald on warm paper, with a dark twin) ---

private val ZipraEmerald = Color(0xFF00875A)
private val ZipraMint    = Color(0xFF5FE0AE)
private val ZipraFolder  = Color(0xFFE8A33D)
private val ZipraImage   = Color(0xFF8E6CD1)
private val ZipraDoc     = Color(0xFF3F7FD1)
private val ZipraMedia   = Color(0xFFD1594F)

private val ZipraLightColors = lightColorScheme(
    primary            = ZipraEmerald,
    onPrimary          = Color.White,
    primaryContainer   = Color(0xFFC9F2DE),
    onPrimaryContainer = Color(0xFF002114),
    secondaryContainer = Color(0xFFDCEBDF),
    onSecondaryContainer = Color(0xFF14201A),
    background         = Color(0xFFFBF7EF),
    onBackground       = Color(0xFF1D1B16),
    surface            = Color(0xFFFBF7EF),
    onSurface          = Color(0xFF1D1B16),
    surfaceVariant     = Color(0xFFEFE9DC),
    onSurfaceVariant   = Color(0xFF5C584E),
    surfaceContainer   = Color(0xFFF3EEE2)
)

private val ZipraDarkColors = darkColorScheme(
    primary            = ZipraMint,
    onPrimary          = Color(0xFF003825),
    primaryContainer   = Color(0xFF005138),
    onPrimaryContainer = Color(0xFFC9F2DE),
    secondaryContainer = Color(0xFF25382E),
    onSecondaryContainer = Color(0xFFDCEBDF),
    background         = Color(0xFF101512),
    onBackground       = Color(0xFFE2E6E1),
    surface            = Color(0xFF101512),
    onSurface          = Color(0xFFE2E6E1),
    surfaceVariant     = Color(0xFF222A25),
    onSurfaceVariant   = Color(0xFFA9B4AC),
    surfaceContainer   = Color(0xFF19201C)
)

@Composable
private fun ZipraTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (darkTheme) ZipraDarkColors else ZipraLightColors, content = content)
}

// --- Fake data ---

private enum class FileKind { Folder, Image, Document, Media }

private data class FileEntry(
    val name: String,
    val kind: FileKind,
    val sizeMb: Float,
    val children: List<FileEntry> = emptyList()
)

private data class ZipArchive(
    val name: String,
    val files: List<String>,
    val sizeMb: Float,
    val savedPercent: Int
)

private data class ZipTask(
    val archiveName: String,
    val files: List<String>,
    val originalMb: Float,
    val level: Int,
    val extracting: Boolean
)

private val rootEntries = listOf(
    FileEntry("Trip photos", FileKind.Folder, 184.2f, listOf(
        FileEntry("beach_01.jpg", FileKind.Image, 4.8f),
        FileEntry("sunset_02.jpg", FileKind.Image, 5.1f),
        FileEntry("drone_clip.mp4", FileKind.Media, 174.3f)
    )),
    FileEntry("Invoices", FileKind.Folder, 12.6f, listOf(
        FileEntry("invoice_october.pdf", FileKind.Document, 4.1f),
        FileEntry("invoice_november.pdf", FileKind.Document, 8.5f)
    )),
    FileEntry("proposal_v3.pdf", FileKind.Document, 2.4f),
    FileEntry("team_photo.png", FileKind.Image, 7.9f),
    FileEntry("podcast_ep12.mp3", FileKind.Media, 48.6f),
    FileEntry("budget.xlsx", FileKind.Document, 0.8f),
    FileEntry("screen_recording.mp4", FileKind.Media, 96.0f)
)

private val seedArchives = listOf(
    ZipArchive("backup_september.zip", listOf("notes.txt", "contacts.csv", "photos/"), 214.5f, 18),
    ZipArchive("design_assets.zip", listOf("icons/", "mockup_home.png", "palette.pdf"), 36.2f, 41)
)

private fun formatMb(value: Float): String = "%.1f MB".format(value)

private fun kindColor(kind: FileKind): Color = when (kind) {
    FileKind.Folder -> ZipraFolder
    FileKind.Image -> ZipraImage
    FileKind.Document -> ZipraDoc
    FileKind.Media -> ZipraMedia
}

// --- Screen ---

@Composable
fun ZipraScreen(navController: NavController) {
    val systemDark = isSystemInDarkTheme()
    var darkTheme by remember { mutableStateOf(systemDark) }

    ZipraTheme(darkTheme = darkTheme) {
        ZipraContent(
            navController = navController,
            darkTheme = darkTheme,
            onToggleTheme = { darkTheme = !darkTheme }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ZipraContent(
    navController: NavController,
    darkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    var openFolder by remember { mutableStateOf<FileEntry?>(null) }
    var filter by remember { mutableIntStateOf(0) }
    val selected = remember { mutableStateListOf<FileEntry>() }
    val archives = remember { mutableStateListOf<ZipArchive>().apply { addAll(seedArchives) } }
    var showCompressSheet by remember { mutableStateOf(false) }
    var task by remember { mutableStateOf<ZipTask?>(null) }
    var progress by remember { mutableFloatStateOf(0f) }
    var isPro by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val createdTemplate = stringResource(R.string.zipra_snack_created)
    val extractedTemplate = stringResource(R.string.zipra_snack_extracted)
    val sharingTemplate = stringResource(R.string.zipra_snack_sharing)
    val openLabel = stringResource(R.string.zipra_action_open)
    val shareLabel = stringResource(R.string.zipra_action_share)
    val proWelcome = stringResource(R.string.zipra_snack_pro)
    val nothingToRestore = stringResource(R.string.zipra_snack_restore)

    fun notify(message: String, action: String? = null, onAction: () -> Unit = {}) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(message, actionLabel = action)
            if (result == SnackbarResult.ActionPerformed) onAction()
        }
    }

    fun share(name: String) = notify(sharingTemplate.format(name))

    // Simulated compression / extraction progress
    LaunchedEffect(task) {
        val current = task ?: return@LaunchedEffect
        progress = 0f
        for (step in 1..100) {
            delay(25L)
            progress = step / 100f
        }
        if (current.extracting) {
            val folder = current.archiveName.removeSuffix(".zip")
            notify(extractedTemplate.format(folder), shareLabel) { share(folder) }
        } else {
            val saved = 12 + current.level * 14
            archives.add(
                0,
                ZipArchive(current.archiveName, current.files, current.originalMb * (100 - saved) / 100f, saved)
            )
            selected.clear()
            notify(createdTemplate.format(current.archiveName), openLabel) { tab = 1 }
        }
        task = null
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.zipra_title), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.common_back))
                    }
                },
                actions = { ThemeToggle(darkTheme, onToggleTheme) }
            )
        },
        bottomBar = {
            Column {
                AnimatedVisibility(visible = tab == 0 && selected.isNotEmpty()) {
                    SelectionBar(
                        count = selected.size,
                        sizeMb = selected.sumOf { it.sizeMb.toDouble() }.toFloat(),
                        onClear = { selected.clear() },
                        onCompress = { showCompressSheet = true }
                    )
                }
                ZipraNavigation(tab = tab, archiveCount = archives.size, onSelect = { tab = it })
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        when (tab) {
            0 -> FilesTab(
                padding = innerPadding,
                openFolder = openFolder,
                onOpenFolder = { openFolder = it },
                filter = filter,
                onFilter = { filter = it },
                selected = selected,
                onToggle = { entry -> if (!selected.remove(entry)) selected.add(entry) }
            )
            1 -> ArchivesTab(
                padding = innerPadding,
                archives = archives,
                onExtract = {
                    progress = 0f
                    task = ZipTask(it.name, it.files, it.sizeMb, 1, extracting = true)
                },
                onShare = { share(it.name) }
            )
            else -> ProTab(
                padding = innerPadding,
                isPro = isPro,
                onSubscribe = {
                    isPro = true
                    notify(proWelcome)
                },
                onRestore = { notify(nothingToRestore) }
            )
        }
    }

    if (showCompressSheet) {
        ModalBottomSheet(onDismissRequest = { showCompressSheet = false }) {
            CompressSheet(
                isPro = isPro,
                onNeedPro = {
                    showCompressSheet = false
                    tab = 2
                },
                onCreate = { name, level ->
                    showCompressSheet = false
                    progress = 0f
                    task = ZipTask(
                        archiveName = "$name.zip",
                        files = selected.map { it.name },
                        originalMb = selected.sumOf { it.sizeMb.toDouble() }.toFloat(),
                        level = level,
                        extracting = false
                    )
                }
            )
        }
    }

    task?.let { current ->
        ProgressDialog(task = current, progress = progress, onCancel = { task = null })
    }
}

// --- Bars ---

@Composable
private fun ThemeToggle(darkTheme: Boolean, onToggle: () -> Unit) {
    val label = stringResource(R.string.zipra_toggle_theme)
    val color = MaterialTheme.colorScheme.onSurface
    val background = MaterialTheme.colorScheme.surface
    IconButton(onClick = onToggle, modifier = Modifier.semantics { contentDescription = label }) {
        Canvas(Modifier.size(22.dp)) {
            if (darkTheme) {
                drawCircle(color, radius = size.minDimension * 0.28f)
                drawCircle(color, radius = size.minDimension * 0.46f, style = androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx()))
            } else {
                drawCircle(color, radius = size.minDimension * 0.45f)
                drawCircle(background, radius = size.minDimension * 0.38f, center = Offset(size.width * 0.68f, size.height * 0.34f))
            }
        }
    }
}

@Composable
private fun SelectionBar(count: Int, sizeMb: Float, onClear: () -> Unit, onCompress: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.zipra_selected, count), fontWeight = FontWeight.SemiBold)
                Text(formatMb(sizeMb), style = MaterialTheme.typography.bodySmall)
            }
            TextButton(onClick = onClear) { Text(stringResource(R.string.zipra_clear)) }
            Button(onClick = onCompress) { Text(stringResource(R.string.zipra_compress)) }
        }
    }
}

@Composable
private fun ZipraNavigation(tab: Int, archiveCount: Int, onSelect: (Int) -> Unit) {
    NavigationBar {
        NavigationBarItem(
            selected = tab == 0,
            onClick = { onSelect(0) },
            icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) },
            label = { Text(stringResource(R.string.zipra_tab_files)) }
        )
        NavigationBarItem(
            selected = tab == 1,
            onClick = { onSelect(1) },
            icon = {
                BadgedBox(badge = { Badge { Text(archiveCount.toString()) } }) {
                    ArchiveGlyph(Modifier.size(24.dp), MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            label = { Text(stringResource(R.string.zipra_tab_archives)) }
        )
        NavigationBarItem(
            selected = tab == 2,
            onClick = { onSelect(2) },
            icon = { Icon(Icons.Default.Star, contentDescription = null) },
            label = { Text(stringResource(R.string.zipra_tab_pro)) }
        )
    }
}

// --- Files tab ---

@Composable
private fun FilesTab(
    padding: PaddingValues,
    openFolder: FileEntry?,
    onOpenFolder: (FileEntry?) -> Unit,
    filter: Int,
    onFilter: (Int) -> Unit,
    selected: List<FileEntry>,
    onToggle: (FileEntry) -> Unit
) {
    val filterLabels = listOf(
        stringResource(R.string.common_all),
        stringResource(R.string.zipra_filter_images),
        stringResource(R.string.zipra_filter_documents),
        stringResource(R.string.zipra_filter_media)
    )
    val entries = (openFolder?.children ?: rootEntries).filter { entry ->
        filter == 0 || entry.kind == FileKind.entries[filter]
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = padding
    ) {
        item { StorageCard() }
        item {
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AssistChip(
                    onClick = { onOpenFolder(null) },
                    label = { Text(stringResource(R.string.zipra_internal_storage)) }
                )
                if (openFolder != null) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                    AssistChip(onClick = {}, label = { Text(openFolder.name) })
                }
            }
        }
        item {
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filterLabels.forEachIndexed { index, label ->
                    FilterChip(
                        selected = filter == index,
                        onClick = { onFilter(index) },
                        label = { Text(label) }
                    )
                }
            }
        }
        if (entries.isEmpty()) {
            item {
                Text(
                    stringResource(R.string.zipra_empty_folder),
                    modifier = Modifier.padding(32.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        items(entries, key = { it.name }) { entry ->
            FileRow(
                entry = entry,
                checked = entry in selected,
                onToggle = { onToggle(entry) },
                onClick = {
                    if (entry.kind == FileKind.Folder) onOpenFolder(entry) else onToggle(entry)
                }
            )
        }
    }
}

@Composable
private fun StorageCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.zipra_storage_used, "86 GB", "128 GB"), fontWeight = FontWeight.SemiBold)
            LinearProgressIndicator(
                progress = { 0.67f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
            Text(
                stringResource(R.string.zipra_storage_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FileRow(entry: FileEntry, checked: Boolean, onToggle: () -> Unit, onClick: () -> Unit) {
    val rowColor = if (checked) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(rowColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FileGlyph(entry.kind)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(entry.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
            val detail = if (entry.kind == FileKind.Folder) {
                stringResource(R.string.zipra_items_count, entry.children.size) + " · " + formatMb(entry.sizeMb)
            } else {
                formatMb(entry.sizeMb)
            }
            Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Checkbox(checked = checked, onCheckedChange = { onToggle() })
    }
}

@Composable
private fun FileGlyph(kind: FileKind) {
    val color = kindColor(kind)
    Canvas(Modifier.size(40.dp)) {
        val w = size.width
        val h = size.height
        if (kind == FileKind.Folder) {
            drawRoundRect(color, Offset(w * 0.06f, h * 0.18f), Size(w * 0.42f, h * 0.22f), CornerRadius(6f, 6f))
            drawRoundRect(color, Offset(w * 0.06f, h * 0.28f), Size(w * 0.88f, h * 0.56f), CornerRadius(10f, 10f))
        } else {
            drawRoundRect(color.copy(alpha = 0.2f), Offset(w * 0.16f, h * 0.06f), Size(w * 0.68f, h * 0.88f), CornerRadius(10f, 10f))
            drawRoundRect(color, Offset(w * 0.28f, h * 0.56f), Size(w * 0.44f, h * 0.22f), CornerRadius(5f, 5f))
        }
    }
}

@Composable
private fun ArchiveGlyph(modifier: Modifier, color: Color) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        drawRoundRect(color.copy(alpha = 0.25f), Offset(w * 0.12f, h * 0.04f), Size(w * 0.76f, h * 0.92f), CornerRadius(w * 0.12f))
        // Zipper teeth
        repeat(5) { index ->
            val x = if (index % 2 == 0) w * 0.40f else w * 0.50f
            drawRect(color, Offset(x, h * (0.12f + index * 0.11f)), Size(w * 0.10f, h * 0.07f))
        }
        drawRoundRect(color, Offset(w * 0.37f, h * 0.68f), Size(w * 0.26f, h * 0.18f), CornerRadius(w * 0.05f))
    }
}

// --- Archives tab ---

@Composable
private fun ArchivesTab(
    padding: PaddingValues,
    archives: List<ZipArchive>,
    onExtract: (ZipArchive) -> Unit,
    onShare: (ZipArchive) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = padding,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(archives) { archive ->
            ArchiveCard(archive, onExtract = { onExtract(archive) }, onShare = { onShare(archive) })
        }
    }
}

@Composable
private fun ArchiveCard(archive: ZipArchive, onExtract: () -> Unit, onShare: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ElevatedCard(onClick = { expanded = !expanded }, modifier = Modifier.fillMaxWidth()) {
        Column(
            Modifier
                .animateContentSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ArchiveGlyph(Modifier.size(40.dp), MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(archive.name, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        formatMb(archive.sizeMb) + " · " + stringResource(R.string.zipra_saved_percent, archive.savedPercent),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (expanded) {
                archive.files.forEach { file ->
                    Text("•  $file", style = MaterialTheme.typography.bodySmall)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(onClick = onExtract) { Text(stringResource(R.string.zipra_extract)) }
                TextButton(onClick = onShare) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.zipra_action_share))
                }
            }
        }
    }
}

// --- Compress sheet and progress ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CompressSheet(
    isPro: Boolean,
    onNeedPro: () -> Unit,
    onCreate: (name: String, level: Int) -> Unit
) {
    var name by remember { mutableStateOf("my_files") }
    var destination by remember { mutableIntStateOf(0) }
    var level by remember { mutableFloatStateOf(1f) }
    var usePassword by remember { mutableStateOf(false) }

    val destinations = listOf(
        stringResource(R.string.zipra_dest_downloads),
        stringResource(R.string.zipra_dest_documents),
        stringResource(R.string.zipra_dest_same)
    )
    val levels = listOf(
        stringResource(R.string.zipra_level_fast),
        stringResource(R.string.zipra_level_normal),
        stringResource(R.string.zipra_level_max)
    )

    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(stringResource(R.string.zipra_sheet_title), style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text(stringResource(R.string.zipra_archive_name)) },
            suffix = { Text(".zip") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Text(stringResource(R.string.zipra_destination), style = MaterialTheme.typography.labelLarge)
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            destinations.forEachIndexed { index, label ->
                SegmentedButton(
                    selected = destination == index,
                    onClick = { destination = index },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = destinations.size)
                ) {
                    Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
        Text(
            stringResource(R.string.zipra_compression_level, levels[level.toInt()]),
            style = MaterialTheme.typography.labelLarge
        )
        Slider(value = level, onValueChange = { level = it }, valueRange = 0f..2f, steps = 1)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.zipra_password))
                if (!isPro) {
                    Text(
                        stringResource(R.string.zipra_pro_only),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Switch(
                checked = usePassword,
                onCheckedChange = {
                    if (isPro) { usePassword = it } else { onNeedPro() }
                }
            )
        }
        Button(
            onClick = { onCreate(name.trim(), level.toInt()) },
            enabled = name.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.zipra_create))
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun ProgressDialog(task: ZipTask, progress: Float, onCancel: () -> Unit) {
    AlertDialog(
        onDismissRequest = {},
        title = {
            Text(
                stringResource(
                    if (task.extracting) R.string.zipra_extracting else R.string.zipra_compressing
                )
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val index = (progress * task.files.size).toInt().coerceIn(0, task.files.lastIndex)
                Text(task.files[index], maxLines = 1, overflow = TextOverflow.Ellipsis)
                LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            TextButton(onClick = onCancel) { Text(stringResource(R.string.zipra_cancel)) }
        }
    )
}

// --- Pro tab ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProTab(
    padding: PaddingValues,
    isPro: Boolean,
    onSubscribe: () -> Unit,
    onRestore: () -> Unit
) {
    var plan by remember { mutableIntStateOf(1) }
    val plans = listOf(stringResource(R.string.zipra_plan_monthly), stringResource(R.string.zipra_plan_yearly))
    val benefits = listOf(
        stringResource(R.string.zipra_benefit_password),
        stringResource(R.string.zipra_benefit_large),
        stringResource(R.string.zipra_benefit_batch),
        stringResource(R.string.zipra_benefit_no_ads)
    )
    val headerBrush = Brush.linearGradient(listOf(ZipraEmerald, Color(0xFF0B4F3A)))

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = padding,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(headerBrush)
                    .padding(24.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = Color.White)
                    Text(
                        stringResource(R.string.zipra_pro_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(stringResource(R.string.zipra_pro_subtitle), color = Color.White)
                }
            }
        }
        items(benefits) { benefit ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(12.dp))
                Text(benefit)
            }
        }
        item {
            if (isPro) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Text(stringResource(R.string.zipra_pro_active), fontWeight = FontWeight.SemiBold)
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                        plans.forEachIndexed { index, label ->
                            SegmentedButton(
                                selected = plan == index,
                                onClick = { plan = index },
                                shape = SegmentedButtonDefaults.itemShape(index = index, count = plans.size)
                            ) {
                                Text(label)
                            }
                        }
                    }
                    Text(
                        if (plan == 0) "US$1.99" else "US$14.99",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold
                    )
                    Button(onClick = onSubscribe, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.zipra_subscribe))
                    }
                    TextButton(onClick = onRestore) { Text(stringResource(R.string.zipra_restore)) }
                }
            }
        }
    }
}

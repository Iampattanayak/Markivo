package com.example.ui

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.utils.ReportExporter
import com.example.viewmodel.MarksViewModel
import com.example.viewmodel.Screen
import com.example.ui.theme.LocalDarkTheme
import java.io.BufferedReader
import java.io.InputStreamReader
import java.text.DecimalFormat
import java.util.Calendar
import java.util.Date
import java.text.SimpleDateFormat
import java.util.Locale
import android.app.DatePickerDialog

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.sp

@Composable
fun GlassyBackground() {
    val isDark = LocalDarkTheme.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                if (isDark) {
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF030712), // Cosmic Black
                            Color(0xFF0B0F19)  // Dark Blue-Grey Slate
                        )
                    )
                } else {
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFF8FAFC), // Pure Glacier White
                            Color(0xFFE2E8F0)  // Soft Blue-Slate
                        )
                    )
                }
            )
    ) {
        // Glowing Neon Aurora Orbs drawn on a Canvas behind content
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            
            if (isDark) {
                // Indigo Orb top left
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x3B6366F1), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(width * 0.1f, height * 0.15f),
                        radius = width * 0.7f
                    ),
                    radius = width * 0.7f,
                    center = androidx.compose.ui.geometry.Offset(width * 0.1f, height * 0.15f)
                )
                // Fuchsia Orb bottom right
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x2EEC4899), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(width * 0.9f, height * 0.8f),
                        radius = width * 0.8f
                    ),
                    radius = width * 0.8f,
                    center = androidx.compose.ui.geometry.Offset(width * 0.9f, height * 0.8f)
                )
                // Cyan Orb middle left
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x2606B6D4), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(width * 0.05f, height * 0.55f),
                        radius = width * 0.6f
                    ),
                    radius = width * 0.6f,
                    center = androidx.compose.ui.geometry.Offset(width * 0.05f, height * 0.55f)
                )
            } else {
                // Soft blue top left
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x2E818CF8), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(width * 0.15f, height * 0.15f),
                        radius = width * 0.6f
                    ),
                    radius = width * 0.6f,
                    center = androidx.compose.ui.geometry.Offset(width * 0.15f, height * 0.15f)
                )
                // Soft pink bottom right
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x1FF472B6), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(width * 0.85f, height * 0.85f),
                        radius = width * 0.7f
                    ),
                    radius = width * 0.7f,
                    center = androidx.compose.ui.geometry.Offset(width * 0.85f, height * 0.85f)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarksManagerApp(viewModel: MarksViewModel) {
    val context = LocalContext.current
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val notebooks by viewModel.notebooks.collectAsStateWithLifecycle(emptyList<Notebook>())

    // File picker launcher for Restore
    val restoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    val reader = BufferedReader(InputStreamReader(inputStream))
                    val jsonString = reader.readText()
                    viewModel.importBackup(
                        jsonString = jsonString,
                        onSuccess = {
                            Toast.makeText(context, "Database restored successfully!", Toast.LENGTH_SHORT).show()
                            viewModel.navigateTo(Screen.Home)
                        },
                        onError = { error ->
                            Toast.makeText(context, "Restore failed: $error", Toast.LENGTH_LONG).show()
                        }
                    )
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Failed to read file: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GlassyBackground()

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = when (currentScreen) {
                                is Screen.Dashboard -> "Academic Dashboard"
                                is Screen.Home -> "Class Registers"
                                is Screen.Settings -> "Settings"
                                is Screen.ReportIssue -> "Report an Issue"
                                is Screen.CreateNotebook -> "Create Class Register"
                                is Screen.InsideNotebook -> {
                                    val notebook = (viewModel.selectedNotebook.collectAsStateWithLifecycle().value)
                                    notebook?.let { "${it.className} - ${it.subjectCode}" } ?: "Loading Class..."
                                }
                            },
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    },
                    navigationIcon = {
                        if (currentScreen !is Screen.Dashboard) {
                            IconButton(onClick = {
                                when (currentScreen) {
                                    is Screen.InsideNotebook -> viewModel.navigateTo(Screen.Home)
                                    is Screen.Settings -> viewModel.navigateTo(Screen.Dashboard)
                                    is Screen.ReportIssue -> viewModel.navigateTo(Screen.Settings)
                                    else -> viewModel.navigateTo(Screen.Dashboard)
                                }
                            }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    },

                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = MaterialTheme.colorScheme.primary
                    )
                )
            },
            bottomBar = {
                if (currentScreen != Screen.ReportIssue) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
                        tonalElevation = 0.dp
                    ) {
                        NavigationBarItem(
                            selected = currentScreen is Screen.Dashboard,
                            onClick = { viewModel.navigateTo(Screen.Dashboard) },
                            icon = { Icon(Icons.Filled.Dashboard, contentDescription = "Dashboard") },
                            label = { Text("Stats") },
                            modifier = Modifier.testTag("nav_dashboard")
                        )
                        NavigationBarItem(
                            selected = currentScreen is Screen.Home,
                            onClick = { viewModel.navigateTo(Screen.Home) },
                            icon = { Icon(Icons.Filled.Book, contentDescription = "Registers") },
                            label = { Text("Registers") },
                            modifier = Modifier.testTag("nav_registers")
                        )
                        NavigationBarItem(
                            selected = currentScreen is Screen.Settings,
                            onClick = { viewModel.navigateTo(Screen.Settings) },
                            icon = { Icon(Icons.Filled.Settings, contentDescription = "Settings") },
                            label = { Text("Settings") },
                            modifier = Modifier.testTag("nav_settings")
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (val screen = currentScreen) {
                    is Screen.Dashboard -> DashboardScreen(viewModel)
                    is Screen.Home -> HomeShelfScreen(viewModel)
                    is Screen.Settings -> SettingsScreen(viewModel)
                    is Screen.ReportIssue -> ReportIssueScreen(viewModel)
                    is Screen.CreateNotebook -> CreateNotebookScreen(viewModel)
                    is Screen.InsideNotebook -> InsideNotebookScreen(viewModel, screen.initialTab)
                }
            }
        }
    }
}

// ==========================================
// 1. DASHBOARD SCREEN
// ==========================================
@Composable
fun MarkivoLogo(modifier: Modifier = Modifier, includeText: Boolean = false) {
    var hasDrawingError by remember { mutableStateOf(false) }

    val logoBlock = @Composable {
        Box(
            modifier = Modifier
                .aspectRatio(1f)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF0F1322), Color(0xFF07090E))
                    ),
                    shape = RoundedCornerShape(percent = 28)
                )
                .shadow(
                    elevation = 4.dp,
                    shape = RoundedCornerShape(percent = 28),
                    clip = false
                )
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.15f),
                            Color.White.copy(alpha = 0.02f),
                            Color(0xFF3B82F6).copy(alpha = 0.25f)
                        )
                    ),
                    shape = RoundedCornerShape(percent = 28)
                )
                .padding(10.dp),
            contentAlignment = Alignment.Center
        ) {
            if (hasDrawingError) {
                // High-quality text-based brand representation as a premium fallback
                Text(
                    text = "M",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif,
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFFFFFFFF), Color(0xFF3B82F6))
                        )
                    )
                )
            } else {
                val context = androidx.compose.ui.platform.LocalContext.current
                val hasDrawable = remember {
                    try {
                        context.resources.openRawResource(com.example.R.drawable.ic_markivo_symbol).close()
                        true
                    } catch (e: Throwable) {
                        false
                    }
                }

                if (hasDrawable) {
                    val painter = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.ic_markivo_symbol)
                    Image(
                        painter = painter,
                        contentDescription = "Markivo Logo Symbol",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = androidx.compose.ui.layout.ContentScale.Fit
                    )
                } else {
                    // High-quality text-based brand representation as a premium fallback
                    Text(
                        text = "M",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif,
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFFFFFFFF), Color(0xFF3B82F6))
                            )
                        )
                    )
                }
            }
        }
    }

    if (includeText) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = modifier
        ) {
            Box(modifier = Modifier.weight(1f)) {
                logoBlock()
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Markivo",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                ),
                color = Color.White
            )
        }
    } else {
        Box(modifier = modifier) {
            logoBlock()
        }
    }
}

@Composable
fun DashboardHeroBanner() {
    val isDark = LocalDarkTheme.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Draw visual ambient lighting behind the text
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                // Draw a beautiful warm radiant light in the center-right
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = if (isDark) {
                            listOf(Color(0x3B6366F1), Color.Transparent)
                        } else {
                            listOf(Color(0x2E818CF8), Color.Transparent)
                        },
                        center = androidx.compose.ui.geometry.Offset(w * 0.8f, h * 0.5f),
                        radius = w * 0.4f
                    ),
                    radius = w * 0.4f,
                    center = androidx.compose.ui.geometry.Offset(w * 0.8f, h * 0.5f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = if (isDark) {
                            listOf(Color(0x2EEC4899), Color.Transparent)
                        } else {
                            listOf(Color(0x1FF472B6), Color.Transparent)
                        },
                        center = androidx.compose.ui.geometry.Offset(w * 0.9f, h * 0.2f),
                        radius = w * 0.3f
                    ),
                    radius = w * 0.3f,
                    center = androidx.compose.ui.geometry.Offset(w * 0.9f, h * 0.2f)
                )
            }
            
            // Content
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Markivo Workspace",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Seamless offline register, marks, and statistics tracker.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

@Composable
fun DashboardScreen(viewModel: MarksViewModel) {
    val context = LocalContext.current
    val totalClasses by viewModel.totalClasses.collectAsStateWithLifecycle()
    val totalStudents by viewModel.totalStudents.collectAsStateWithLifecycle()
    val notebooksWithStats by viewModel.notebookStats.collectAsStateWithLifecycle()
    var showReportsSelectDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        DashboardHeroBanner()
        Spacer(modifier = Modifier.height(24.dp))

        // --- Quick Stats Section ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            StatCard(
                title = "Total Classes",
                value = "$totalClasses",
                icon = Icons.Filled.Class,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                title = "Total Students",
                value = "$totalStudents",
                icon = Icons.Filled.People,
                color = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- Quick Actions ---
        Text(
            text = "Quick Actions",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                QuickActionButton(
                    icon = Icons.Filled.Add,
                    label = "New Class",
                    onClick = { viewModel.navigateTo(Screen.CreateNotebook) }
                )
                QuickActionButton(
                    icon = Icons.Filled.Grade,
                    label = "Enter Marks",
                    onClick = { viewModel.navigateTo(Screen.Home) }
                )
                QuickActionButton(
                    icon = Icons.Filled.Leaderboard,
                    label = "Reports",
                    onClick = {
                        if (notebooksWithStats.isNotEmpty()) {
                            showReportsSelectDialog = true
                        } else {
                            Toast.makeText(context, "Please create a class register first", Toast.LENGTH_SHORT).show()
                            viewModel.navigateTo(Screen.Home)
                        }
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- Recent Activity & Averages ---
        Text(
            text = "Class Performance Summary",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        if (notebooksWithStats.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No classes created yet. Get started by clicking 'New Class'.",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                notebooksWithStats.take(3).forEach { stats ->
                    ClassStatRow(stats) {
                        viewModel.navigateTo(Screen.InsideNotebook(stats.notebook.id))
                    }
                }
            }
        }

        // --- Select Class Register Dialog for Reports ---
        if (showReportsSelectDialog) {
            AlertDialog(
                onDismissRequest = { showReportsSelectDialog = false },
                title = {
                    Text(
                        text = "Select Class Register",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Choose a class register to view detailed academic reports and grade distributions.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 280.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(notebooksWithStats) { stats ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            showReportsSelectDialog = false
                                            viewModel.navigateTo(
                                                Screen.InsideNotebook(
                                                    stats.notebook.id,
                                                    initialTab = 3
                                                )
                                            )
                                        },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                    ),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(
                                            alpha = 0.2f
                                        )
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            modifier = Modifier.size(40.dp),
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.primary
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = stats.notebook.className.take(2).uppercase(),
                                                    style = MaterialTheme.typography.titleMedium.copy(
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = MaterialTheme.colorScheme.onPrimary
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = stats.notebook.className,
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = stats.notebook.subjectName,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Filled.ArrowForward,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                                alpha = 0.6f
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = { showReportsSelectDialog = false }) {
                        Text("Close")
                    }
                },
                shape = RoundedCornerShape(24.dp),
                containerColor = MaterialTheme.colorScheme.surface
            )
        }
    }
}

@Composable
fun StatCard(title: String, value: String, icon: ImageVector, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = color.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Light),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun QuickActionButton(icon: ImageVector, label: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(6.dp)
            .width(84.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(54.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

@Composable
fun ClassStatRow(stats: NotebookStats, onClick: () -> Unit) {
    val df = remember { DecimalFormat("#.##") }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Class,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = stats.notebook.className,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stats.notebook.subjectName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${df.format(stats.classAverage)}%",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${stats.studentCount} Students",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// ==========================================
// 2. HOME SCREEN (NOTEBOOK SHELF)
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterDropdownChip(
    label: String,
    selectedValue: String?,
    options: List<String>,
    leadingIcon: ImageVector,
    onSelected: (String?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        FilterChip(
            selected = selectedValue != null,
            onClick = { expanded = true },
            label = { 
                Text(
                    text = selectedValue ?: label,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1
                ) 
            },
            trailingIcon = {
                if (selectedValue != null) {
                    IconButton(
                        onClick = { 
                            onSelected(null) 
                        },
                        modifier = Modifier.size(18.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Clear $label",
                            modifier = Modifier.size(12.dp)
                        )
                    }
                } else {
                    Icon(
                        imageVector = if (expanded) Icons.Filled.ArrowDropUp else Icons.Filled.ArrowDropDown,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            },
            leadingIcon = {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = if (selectedValue != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                selectedLeadingIconColor = MaterialTheme.colorScheme.primary,
                selectedTrailingIconColor = MaterialTheme.colorScheme.primary,
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f),
                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
            ),
            shape = RoundedCornerShape(12.dp),
            border = FilterChipDefaults.filterChipBorder(
                borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f),
                selectedBorderColor = MaterialTheme.colorScheme.primary,
                enabled = true,
                selected = selectedValue != null
            )
        )
        
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
        ) {
            DropdownMenuItem(
                text = { Text("All $label", fontWeight = FontWeight.SemiBold) },
                onClick = {
                    onSelected(null)
                    expanded = false
                }
            )
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeShelfScreen(viewModel: MarksViewModel) {
    val notebooksWithStats by viewModel.notebookStats.collectAsStateWithLifecycle()
    var notebookToDelete by remember { mutableStateOf<Notebook?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    var selectedDepartment by remember { mutableStateOf<String?>(null) }
    var selectedProgram by remember { mutableStateOf<String?>(null) }
    var selectedAcademicYear by remember { mutableStateOf<String?>(null) }
    var showFilterSheet by remember { mutableStateOf(false) }

    val departments = remember(notebooksWithStats) {
        notebooksWithStats.map { it.notebook.department }.filter { it.isNotBlank() }.distinct().sorted()
    }
    val programs = remember(notebooksWithStats) {
        notebooksWithStats.map { it.notebook.program }.filter { it.isNotBlank() }.distinct().sorted()
    }
    val academicYears = remember(notebooksWithStats) {
        notebooksWithStats.map { it.notebook.academicYear }.filter { it.isNotBlank() }.distinct().sorted()
    }

    val filteredNotebooks = remember(notebooksWithStats, searchQuery, selectedDepartment, selectedProgram, selectedAcademicYear) {
        notebooksWithStats.filter { stats ->
            val matchesSearch = if (searchQuery.isBlank()) {
                true
            } else {
                stats.notebook.className.contains(searchQuery, ignoreCase = true) ||
                stats.notebook.subjectName.contains(searchQuery, ignoreCase = true) ||
                stats.notebook.subjectCode.contains(searchQuery, ignoreCase = true) ||
                stats.notebook.department.contains(searchQuery, ignoreCase = true)
            }
            val matchesDepartment = selectedDepartment == null || stats.notebook.department.equals(selectedDepartment, ignoreCase = true)
            val matchesProgram = selectedProgram == null || stats.notebook.program.equals(selectedProgram, ignoreCase = true)
            val matchesAcademicYear = selectedAcademicYear == null || stats.notebook.academicYear.equals(selectedAcademicYear, ignoreCase = true)
            
            matchesSearch && matchesDepartment && matchesProgram && matchesAcademicYear
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (notebooksWithStats.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MarkivoLogo(
                    modifier = Modifier.size(100.dp),
                    includeText = false
                )
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "Create Your First Class Register",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Manage your subject sections, student list, internal marks, and export report sheets offline.",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = { viewModel.navigateTo(Screen.CreateNotebook) },
                    modifier = Modifier.testTag("create_first_class_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("New Class Register")
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                // High-fidelity Floating Search Bar Container & Filter Button Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { 
                            Text(
                                "Search registers...",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                            ) 
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "Search Icon",
                                tint = if (searchQuery.isNotEmpty()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { searchQuery = "" },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Clear Search",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("class_search_input"),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.05f),
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        )
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    val isFilterActive = selectedDepartment != null || selectedProgram != null || selectedAcademicYear != null
                    Box {
                        IconButton(
                            onClick = { showFilterSheet = true },
                            modifier = Modifier
                                .size(56.dp)
                                .background(
                                    color = if (isFilterActive) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f)
                                    },
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isFilterActive) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outline.copy(alpha = 0.20f)
                                    },
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .testTag("filter_toggle_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (isFilterActive) {
                                        val count = listOfNotNull(selectedDepartment, selectedProgram, selectedAcademicYear).size
                                        Badge(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.offset(x = (-4).dp, y = (-4).dp)
                                        ) {
                                            Text(text = count.toString(), style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.FilterList,
                                    contentDescription = "Filters",
                                    tint = if (isFilterActive) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                    }
                }

                // Beautifully designed horizontal active filter chips
                val isFilterActive = selectedDepartment != null || selectedProgram != null || selectedAcademicYear != null
                if (isFilterActive) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Active:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )

                        selectedDepartment?.let { dept ->
                            InputChip(
                                selected = true,
                                onClick = { selectedDepartment = null },
                                label = { Text("Dept: $dept", style = MaterialTheme.typography.bodyMedium) },
                                trailingIcon = { Icon(Icons.Filled.Close, contentDescription = "Clear", modifier = Modifier.size(12.dp)) },
                                shape = RoundedCornerShape(12.dp)
                            )
                        }

                        selectedProgram?.let { prog ->
                            InputChip(
                                selected = true,
                                onClick = { selectedProgram = null },
                                label = { Text("Prog: $prog", style = MaterialTheme.typography.bodyMedium) },
                                trailingIcon = { Icon(Icons.Filled.Close, contentDescription = "Clear", modifier = Modifier.size(12.dp)) },
                                shape = RoundedCornerShape(12.dp)
                            )
                        }

                        selectedAcademicYear?.let { year ->
                            InputChip(
                                selected = true,
                                onClick = { selectedAcademicYear = null },
                                label = { Text("Year: $year", style = MaterialTheme.typography.bodyMedium) },
                                trailingIcon = { Icon(Icons.Filled.Close, contentDescription = "Clear", modifier = Modifier.size(12.dp)) },
                                shape = RoundedCornerShape(12.dp)
                            )
                        }

                        TextButton(
                            onClick = {
                                selectedDepartment = null
                                selectedProgram = null
                                selectedAcademicYear = null
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier.height(32.dp),
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Icon(Icons.Filled.ClearAll, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Reset", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                // Collapsible Filters Bottom Sheet
                if (showFilterSheet) {
                    ModalBottomSheet(
                        onDismissRequest = { showFilterSheet = false },
                        containerColor = MaterialTheme.colorScheme.surface,
                        dragHandle = { BottomSheetDefaults.DragHandle() }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp)
                                .padding(bottom = 36.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Filter Registers",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                IconButton(onClick = { showFilterSheet = false }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Close Filters")
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Refine the list of class registers by applying filters below.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                            )
                            Spacer(modifier = Modifier.height(24.dp))

                            // Department Selection Group
                            Text(
                                text = "Department",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            FilterDropdownChip(
                                label = "Select Department",
                                selectedValue = selectedDepartment,
                                options = departments,
                                leadingIcon = Icons.Filled.Business,
                                onSelected = { selectedDepartment = it }
                            )
                            
                            Spacer(modifier = Modifier.height(20.dp))

                            // Program Selection Group
                            Text(
                                text = "Program",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            FilterDropdownChip(
                                label = "Select Program",
                                selectedValue = selectedProgram,
                                options = programs,
                                leadingIcon = Icons.Filled.School,
                                onSelected = { selectedProgram = it }
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            // Academic Year Selection Group
                            Text(
                                text = "Academic Year",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            FilterDropdownChip(
                                label = "Select Academic Year",
                                selectedValue = selectedAcademicYear,
                                options = academicYears,
                                leadingIcon = Icons.Filled.CalendarToday,
                                onSelected = { selectedAcademicYear = it }
                            )

                            Spacer(modifier = Modifier.height(32.dp))

                            // Reset and Apply Buttons
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        selectedDepartment = null
                                        selectedProgram = null
                                        selectedAcademicYear = null
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = MaterialTheme.colorScheme.error
                                    ),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f))
                                ) {
                                    Icon(Icons.Filled.ClearAll, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Reset All")
                                }

                                Button(
                                    onClick = { showFilterSheet = false },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Filled.Done, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Apply")
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                if (filteredNotebooks.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(32.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SearchOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No Classes Found",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Try adjusting your search query",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredNotebooks) { stats ->
                            NotebookCard(
                                stats = stats,
                                onClick = { viewModel.navigateTo(Screen.InsideNotebook(stats.notebook.id)) },
                                onDelete = { notebookToDelete = stats.notebook }
                            )
                        }
                    }
                }
            }

            FloatingActionButton(
                onClick = { viewModel.navigateTo(Screen.CreateNotebook) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(24.dp)
                    .testTag("fab_new_class")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add New Class")
            }
        }

        // --- Delete Confirmation Dialog ---
        notebookToDelete?.let { notebook ->
            AlertDialog(
                onDismissRequest = { notebookToDelete = null },
                title = { Text("Delete Class Register?") },
                text = { Text("Are you absolutely sure you want to delete ${notebook.className} (${notebook.subjectName})? This will permanently remove all associated student records, assessments, and grade history.") },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.deleteNotebook(notebook)
                            notebookToDelete = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Delete")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { notebookToDelete = null }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
fun SettingsScreen(viewModel: MarksViewModel) {
    val context = LocalContext.current
    val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current

    val restoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    val reader = BufferedReader(InputStreamReader(inputStream))
                    val jsonString = reader.readText()
                    viewModel.importBackup(
                        jsonString = jsonString,
                        onSuccess = {
                            Toast.makeText(context, "Database restored successfully!", Toast.LENGTH_SHORT).show()
                            viewModel.navigateTo(Screen.Home)
                        },
                        onError = { error ->
                            Toast.makeText(context, "Restore failed: $error", Toast.LENGTH_LONG).show()
                        }
                    )
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Failed to read file: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    var showResetDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Developer Profile Card matching theme aesthetics beautifully!
        Card(
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Circular Avatar with elegant initial typography matching Professional Polish
                Surface(
                    modifier = Modifier.size(72.dp),
                    shape = androidx.compose.foundation.shape.CircleShape,
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "AP",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Akash Pattanayak",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "App Developer & Designer",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        try {
                            uriHandler.openUri("https://www.linkedin.com/in/akashpattanayak2006/")
                        } catch (e: Exception) {
                            Toast.makeText(context, "Cannot open link", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Filled.Link,
                        contentDescription = "LinkedIn",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Connect on LinkedIn")
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        viewModel.navigateTo(Screen.ReportIssue)
                    },
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Filled.Email,
                        contentDescription = "Email",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Report an Issue via Email")
                }
            }
        }

        // Section Title: App Preferences
        Text(
            text = "App Preferences",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 4.dp, top = 8.dp)
        )

        val currentTheme by viewModel.themeMode.collectAsState()

        Card(
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = when (currentTheme) {
                                    "Light" -> Icons.Filled.WbSunny
                                    "Dark" -> Icons.Filled.NightsStay
                                    else -> Icons.Filled.Settings
                                },
                                contentDescription = "Theme",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Display Theme",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Customize the application interface styling preference.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Modern Segmented Control Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val themeOptions = listOf("System", "Light", "Dark")
                    themeOptions.forEach { option ->
                        val isSelected = currentTheme == option
                        val optionIcon = when (option) {
                            "Light" -> Icons.Filled.WbSunny
                            "Dark" -> Icons.Filled.NightsStay
                            else -> Icons.Filled.Settings
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { viewModel.setThemeMode(option) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = optionIcon,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = option,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section Title: Data Management
        Text(
            text = "Data Management",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 4.dp, top = 8.dp)
        )

        // Backup Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Backup,
                            contentDescription = "Backup",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Export Database Backup",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Creates a local JSON backup of all class registers, students, assessments, and marks.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            viewModel.exportBackup { json ->
                                try {
                                    val cacheFile = java.io.File(context.cacheDir, "marks_manager_backup.json")
                                    java.io.FileOutputStream(cacheFile).use { it.write(json.toByteArray()) }
                                    val authority = "${context.packageName}.fileprovider"
                                    val uri = androidx.core.content.FileProvider.getUriForFile(
                                        context,
                                        authority,
                                        cacheFile
                                    )
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "application/json"
                                        putExtra(Intent.EXTRA_STREAM, uri)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(Intent.createChooser(intent, "Export Database Backup"))
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Backup failed: ${e.message}", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("settings_export_button")
                    ) {
                        Text("Export Data")
                    }
                }
            }
        }

        // Restore Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Restore,
                            contentDescription = "Restore",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Import Database Backup",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Restores all class registers, students, assessments, and marks from a valid backup file.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            restoreLauncher.launch("application/json")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("settings_import_button")
                    ) {
                        Text("Import Data")
                    }
                }
            }
        }

        // Reset Database Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "Reset",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Reset All Database Data",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "This will delete all your data permanently.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            showResetDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("settings_reset_button")
                    ) {
                        Text("Reset All Data")
                    }
                }
            }
        }

        if (showResetDialog) {
            AlertDialog(
                onDismissRequest = { showResetDialog = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = "Warning",
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Reset All Data?")
                    }
                },
                text = {
                    Text(
                        text = "This will delete all your data permanently. This action is irreversible and cannot be undone. Are you sure you want to proceed?",
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.resetAllData {
                                Toast.makeText(context, "All data has been reset permanently.", Toast.LENGTH_SHORT).show()
                                showResetDialog = false
                                viewModel.navigateTo(Screen.Home)
                            }
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Reset Permanently", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showResetDialog = false }
                    ) {
                        Text("Cancel")
                    }
                },
                shape = RoundedCornerShape(20.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun ReportIssueScreen(viewModel: MarksViewModel) {
    val context = LocalContext.current
    var issueDescription by remember { mutableStateOf("") }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = "We appreciate your help in making this app better. Please describe the issue you are facing in detail.\n\nIf possible add screenshots or screen recording of the issue.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.9f),
            lineHeight = 22.sp
        )
        
        OutlinedTextField(
            value = issueDescription,
            onValueChange = { issueDescription = it },
            placeholder = {
                Text(
                    text = "Describe the issue or suggestion here...\n\nIn the next step, you will be able to attach screenshots or screen recordings.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .testTag("issue_description_input"),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.1f),
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.05f)
            ),
            textStyle = MaterialTheme.typography.bodyMedium
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Button(
            onClick = {
                if (issueDescription.isBlank()) {
                    Toast.makeText(context, "Please enter a description of the issue.", Toast.LENGTH_SHORT).show()
                    return@Button
                }
                
                try {
                    val packageInfo = try {
                        context.packageManager.getPackageInfo(context.packageName, 0)
                    } catch (e: Exception) {
                        null
                    }
                    val versionName = packageInfo?.versionName ?: "1.0.0"
                    val appName = context.getString(com.example.R.string.app_name) ?: "Markivo"

                    val brand = android.os.Build.BRAND
                    val model = android.os.Build.MODEL
                    val manufacturer = android.os.Build.MANUFACTURER
                    val osRelease = android.os.Build.VERSION.RELEASE
                    val sdkInt = android.os.Build.VERSION.SDK_INT
                    val deviceName = android.os.Build.DEVICE
                    val hardware = android.os.Build.HARDWARE
                    val product = android.os.Build.PRODUCT

                    val isPhysicalDevice = !(android.os.Build.FINGERPRINT.startsWith("generic") || 
                                             android.os.Build.FINGERPRINT.startsWith("unknown") || 
                                             android.os.Build.MODEL.contains("google_sdk") || 
                                             android.os.Build.MODEL.contains("Emulator") || 
                                             android.os.Build.MODEL.contains("Android SDK built for x86"))

                    val displayMetrics = context.resources.displayMetrics
                    val screenWidth = displayMetrics.widthPixels
                    val screenHeight = displayMetrics.heightPixels
                    val density = displayMetrics.density

                    val fullModelName = if (model.startsWith(manufacturer, ignoreCase = true)) {
                        model.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
                    } else {
                        "${manufacturer.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }} $model"
                    }

                    val systemInfoBlock = """
                    =============================================
                    IMPORTANT: Do not remove the information below. It is required for debugging.

                    --- App Info ---
                    Version: $versionName

                    --- Device Info ---
                    Model: $fullModelName
                    OS: Android $osRelease (SDK $sdkInt)
                    Screen Resolution: ${screenWidth}x${screenHeight}
                    Pixel Density: ${"%.2f".format(density)}

                    --- Hardware Details ---
                    - Brand: ${brand.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }}
                    - Device: $deviceName
                    - Hardware: $hardware
                    - Product: $product
                    - Physical Device: $isPhysicalDevice
                    =============================================
                    """.trimIndent()

                    val finalBody = "${issueDescription.trim()}\n\n$systemInfoBlock"
                    val subject = "Feedback/Bug Report for $appName v$versionName"

                    // Auto-copy to clipboard as a reliable backup
                    try {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
                        val clip = android.content.ClipData.newPlainText("Issue Details", finalBody)
                        clipboard?.setPrimaryClip(clip)
                    } catch (_: Exception) {}

                    // Intent.ACTION_SENDTO with "mailto:" scheme and EXTRA_EMAIL / EXTRA_TEXT is the universal Android standard
                    val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                        data = android.net.Uri.parse("mailto:")
                        putExtra(Intent.EXTRA_EMAIL, arrayOf("thesolotechfounder@gmail.com"))
                        putExtra(Intent.EXTRA_SUBJECT, subject)
                        putExtra(Intent.EXTRA_TEXT, finalBody)
                        clipData = android.content.ClipData.newPlainText("Issue Details", finalBody)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }

                    try {
                        context.startActivity(Intent.createChooser(emailIntent, "Report an Issue via Email"))
                        Toast.makeText(context, "Opening email app... (Details also copied to clipboard)", Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        // Fallback to ACTION_SEND
                        val fallbackIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "message/rfc822"
                            putExtra(Intent.EXTRA_EMAIL, arrayOf("thesolotechfounder@gmail.com"))
                            putExtra(Intent.EXTRA_SUBJECT, subject)
                            putExtra(Intent.EXTRA_TEXT, finalBody)
                        }
                        try {
                            context.startActivity(Intent.createChooser(fallbackIntent, "Report an Issue via Email"))
                        } catch (e2: Exception) {
                            Toast.makeText(context, "No email client found. Details copied to clipboard. Please email thesolotechfounder@gmail.com", Toast.LENGTH_LONG).show()
                        }
                    }
                } catch (e: Exception) {
                    Toast.makeText(context, "Could not open email: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("proceed_to_email_button"),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Email,
                contentDescription = "Email",
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Proceed to Email")
        }
    }
}

@Composable
fun NotebookCard(
    stats: NotebookStats,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val df = remember { DecimalFormat("#.##") }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        val programInfo = if (stats.notebook.program.isNotBlank()) {
                            "${stats.notebook.program} (Sem ${stats.notebook.semester}) • "
                        } else {
                            ""
                        }
                        Text(
                            text = "$programInfo${stats.notebook.academicYear}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = stats.notebook.className,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${stats.notebook.subjectCode}: ${stats.notebook.subjectName}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Dept: ${stats.notebook.department}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )
                }

                IconButton(
                    onClick = onDelete,
                    colors = IconButtonDefaults.iconButtonColors(
                        contentColor = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Delete Register"
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.People, contentDescription = null, size = 18.dp, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${stats.studentCount} Students",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.TrendingUp, contentDescription = null, size = 18.dp, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Avg: ${df.format(stats.classAverage)}%",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun Icon(imageVector: ImageVector, contentDescription: String?, size: androidx.compose.ui.unit.Dp, tint: Color) {
    Icon(imageVector = imageVector, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(size))
}

// ==========================================
// 3. CREATE NOTEBOOK SCREEN
// ==========================================
@Composable
fun CreateNotebookScreen(viewModel: MarksViewModel) {
    val depts by viewModel.departments.collectAsStateWithLifecycle()
    val years by viewModel.academicYears.collectAsStateWithLifecycle()
    val progs by viewModel.programs.collectAsStateWithLifecycle()

    var className by remember { mutableStateOf("") }
    var department by remember { mutableStateOf("") }
    var academicYear by remember { mutableStateOf("") }
    var program by remember { mutableStateOf("") }
    var semesterString by remember { mutableStateOf("1") }
    var subjectName by remember { mutableStateOf("") }
    var subjectCode by remember { mutableStateOf("") }

    var showAddDeptDialog by remember { mutableStateOf(false) }
    var showAddYearDialog by remember { mutableStateOf(false) }
    var showAddProgDialog by remember { mutableStateOf(false) }

    var newDeptVal by remember { mutableStateOf("") }
    var newYearVal by remember { mutableStateOf("") }
    var newProgVal by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Create New Class Register",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        OutlinedTextField(
            value = className,
            onValueChange = { className = it },
            label = { Text("Class / Section Name (e.g. CSE-3A)") },
            modifier = Modifier.fillMaxWidth().testTag("input_class_name"),
            singleLine = true
        )

        // Department Selector
        DropdownSelectorWithAdd(
            label = "Department",
            selectedValue = department,
            options = depts,
            onValueChange = { department = it },
            onAddNewClick = { showAddDeptDialog = true },
            onDeleteClick = { viewModel.deleteDropdownItem(it) }
        )

        // Program Selector
        DropdownSelectorWithAdd(
            label = "Program",
            selectedValue = program,
            options = progs,
            onValueChange = { program = it },
            onAddNewClick = { showAddProgDialog = true },
            onDeleteClick = { viewModel.deleteDropdownItem(it) }
        )

        // Semester Input (Numbers only)
        OutlinedTextField(
            value = semesterString,
            onValueChange = { newValue ->
                if (newValue.isEmpty() || newValue.all { it.isDigit() }) {
                    semesterString = newValue
                }
            },
            label = { Text("Semester (Number, e.g. 1)") },
            modifier = Modifier.fillMaxWidth().testTag("input_semester"),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true
        )

        // Academic Year Selector
        DropdownSelectorWithAdd(
            label = "Academic Year",
            selectedValue = academicYear,
            options = years,
            onValueChange = { academicYear = it },
            onAddNewClick = { showAddYearDialog = true },
            onDeleteClick = { viewModel.deleteDropdownItem(it) }
        )

        OutlinedTextField(
            value = subjectName,
            onValueChange = { subjectName = it },
            label = { Text("Subject Name (e.g. Data Structures)") },
            modifier = Modifier.fillMaxWidth().testTag("input_subject_name"),
            singleLine = true
        )

        OutlinedTextField(
            value = subjectCode,
            onValueChange = { subjectCode = it },
            label = { Text("Subject Code (e.g. DS301)") },
            modifier = Modifier.fillMaxWidth().testTag("input_subject_code"),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (className.isNotBlank() && department.isNotBlank() && academicYear.isNotBlank() && 
                    subjectName.isNotBlank() && subjectCode.isNotBlank() && program.isNotBlank() && semesterString.isNotBlank()) {
                    viewModel.createNotebook(
                        className = className,
                        department = department,
                        academicYear = academicYear,
                        subjectName = subjectName,
                        subjectCode = subjectCode,
                        program = program,
                        semester = semesterString.toIntOrNull() ?: 1
                    ) { newId ->
                        // On Created successfully, land on inside notebook (tab 0 is Students)
                        viewModel.navigateTo(Screen.InsideNotebook(newId, initialTab = 0))
                    }
                }
            },
            enabled = className.isNotBlank() && department.isNotBlank() && academicYear.isNotBlank() && 
                      subjectName.isNotBlank() && subjectCode.isNotBlank() && program.isNotBlank() && semesterString.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("save_class_button")
        ) {
            Text("Create & Open Register")
        }

        // Dialogs for Adding Custom Values
        if (showAddDeptDialog) {
            AlertDialog(
                onDismissRequest = { showAddDeptDialog = false },
                title = { Text("Add Department") },
                text = {
                    OutlinedTextField(
                        value = newDeptVal,
                        onValueChange = { newDeptVal = it },
                        label = { Text("Department Name") },
                        singleLine = true
                    )
                },
                confirmButton = {
                    Button(onClick = {
                        if (newDeptVal.isNotBlank()) {
                            viewModel.addDepartment(newDeptVal)
                            department = newDeptVal
                            newDeptVal = ""
                            showAddDeptDialog = false
                        }
                    }) {
                        Text("Add")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDeptDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }

        if (showAddYearDialog) {
            AlertDialog(
                onDismissRequest = { showAddYearDialog = false },
                title = { Text("Add Academic Year") },
                text = {
                    OutlinedTextField(
                        value = newYearVal,
                        onValueChange = { newYearVal = it },
                        label = { Text("Academic Year (e.g. 2026-2027)") },
                        singleLine = true
                    )
                },
                confirmButton = {
                    Button(onClick = {
                        if (newYearVal.isNotBlank()) {
                            viewModel.addAcademicYear(newYearVal)
                            academicYear = newYearVal
                            newYearVal = ""
                            showAddYearDialog = false
                        }
                    }) {
                        Text("Add")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddYearDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }

        if (showAddProgDialog) {
            AlertDialog(
                onDismissRequest = { showAddProgDialog = false },
                title = { Text("Add Program") },
                text = {
                    OutlinedTextField(
                        value = newProgVal,
                        onValueChange = { newProgVal = it },
                        label = { Text("Program Name (e.g. B.Tech)") },
                        singleLine = true
                    )
                },
                confirmButton = {
                    Button(onClick = {
                        if (newProgVal.isNotBlank()) {
                            viewModel.addProgram(newProgVal)
                            program = newProgVal
                            newProgVal = ""
                            showAddProgDialog = false
                        }
                    }) {
                        Text("Add")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddProgDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownSelectorWithAdd(
    label: String,
    selectedValue: String,
    options: List<DropdownItem>,
    onValueChange: (String) -> Unit,
    onAddNewClick: () -> Unit,
    onDeleteClick: (DropdownItem) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var itemToDelete by remember { mutableStateOf<DropdownItem?>(null) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            readOnly = true,
            value = selectedValue,
            onValueChange = {},
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            colors = OutlinedTextFieldDefaults.colors(),
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { item ->
                DropdownMenuItem(
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = item.value,
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodyLarge
                            )
                            IconButton(
                                onClick = {
                                    itemToDelete = item
                                    expanded = false
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Delete,
                                    contentDescription = "Delete ${item.value}",
                                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    onClick = {
                        onValueChange(item.value)
                        expanded = false
                    }
                )
            }
            HorizontalDivider()
            DropdownMenuItem(
                text = { Text("+ Add New...", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) },
                onClick = {
                    onAddNewClick()
                    expanded = false
                }
            )
        }
    }

    if (itemToDelete != null) {
        AlertDialog(
            onDismissRequest = { itemToDelete = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Warning,
                        contentDescription = "Warning",
                        tint = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Delete $label Option?")
                }
            },
            text = {
                Text("Are you sure you want to delete \"${itemToDelete?.value}\" from the $label options? This will remove it from the list of selectable options.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        itemToDelete?.let {
                            if (selectedValue == it.value) {
                                onValueChange("")
                            }
                            onDeleteClick(it)
                        }
                        itemToDelete = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { itemToDelete = null }
                ) {
                    Text("Cancel")
                }
            },
            shape = RoundedCornerShape(20.dp)
        )
    }
}

// ==========================================
// 4. INSIDE A NOTEBOOK VIEW (TABS & LOGIC)
// ==========================================
@Composable
fun InsideNotebookScreen(viewModel: MarksViewModel, initialTab: Int) {
    val notebookState by viewModel.selectedNotebook.collectAsStateWithLifecycle()
    val notebook = notebookState
    var selectedTab by remember { mutableIntStateOf(initialTab) }

    if (notebook == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Subject: ${notebook.subjectName}",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = notebook.academicYear,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Dept: ${notebook.department}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f),
                        modifier = Modifier.weight(1f)
                    )
                    if (notebook.program.isNotBlank()) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${notebook.program} • Sem ${notebook.semester}",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            val tabs = listOf(
                "Students" to Icons.Filled.People,
                "Assessments" to Icons.Filled.Assignment,
                "Marks" to Icons.Filled.Grade,
                "Reports" to Icons.Filled.Assessment
            )
            tabs.forEachIndexed { index, (label, icon) ->
                val selected = selectedTab == index
                Tab(
                    selected = selected,
                    onClick = { selectedTab = index },
                    modifier = Modifier.testTag("tab_${label.lowercase()}")
                ) {
                    Column(
                        Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        }

        Box(modifier = Modifier.fillMaxSize().weight(1f)) {
            when (selectedTab) {
                0 -> StudentsTab(viewModel)
                1 -> AssessmentsTab(viewModel)
                2 -> MarksTab(viewModel)
                3 -> ReportsTab(viewModel)
            }
        }
    }
}

// --------------------- STUDENTS TAB ---------------------
@Composable
fun StudentsTab(viewModel: MarksViewModel) {
    val students by viewModel.selectedStudents.collectAsStateWithLifecycle()
    val notebooks by viewModel.notebooks.collectAsStateWithLifecycle(emptyList<Notebook>())
    val selectedNotebook by viewModel.selectedNotebook.collectAsStateWithLifecycle()

    var isBulkImportMode by remember { mutableStateOf(false) }
    var bulkText by remember { mutableStateOf("") }
    var parsedPreviews by remember { mutableStateOf<List<ParsedStudentPreview>>(emptyList()) }

    var studentToEdit by remember { mutableStateOf<Student?>(null) }
    var studentToDelete by remember { mutableStateOf<Student?>(null) }
    var showAddSingleDialog by remember { mutableStateOf(false) }
    var showCopyDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isBulkImportMode) "Bulk Import Roster" else "Student Roster (${students.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            TextButton(onClick = {
                isBulkImportMode = !isBulkImportMode
                parsedPreviews = emptyList()
            }) {
                Text(if (isBulkImportMode) "View Roster" else "Bulk Import (Paste)")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (isBulkImportMode) {
            // Bulk Import Interface
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = bulkText,
                    onValueChange = {
                        bulkText = it
                        parsedPreviews = viewModel.parseStudentsText(it)
                    },
                    label = { Text("Paste class list (one student per line)") },
                    placeholder = { Text("Format details:\n1. RollNo, Name\n2. Name, RollNo\n3. Just Names (Roll numbers will auto-generate)\nExample:\n101, Rahul Kumar\n102, Priya Sharma") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .testTag("bulk_paste_textarea"),
                    maxLines = 15
                )

                if (parsedPreviews.isNotEmpty()) {
                    Text(
                        text = "Parsed Preview (Verify before importing):",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            parsedPreviews.forEach { preview ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = preview.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                        Text(text = "Roll No: ${preview.rollNo}", style = MaterialTheme.typography.bodySmall)
                                    }
                                    if (preview.isWarning) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Filled.Warning, contentDescription = "Warning", tint = MaterialTheme.colorScheme.error, size = 16.dp)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(text = preview.warningMessage ?: "Warning", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                                        }
                                    } else {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = "Valid", tint = Color(0xFF2E7D32), size = 18.dp)
                                    }
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f))
                            }
                        }
                    }

                    Button(
                        onClick = {
                            viewModel.commitParsedStudents(parsedPreviews)
                            bulkText = ""
                            parsedPreviews = emptyList()
                            isBulkImportMode = false
                        },
                        modifier = Modifier.fillMaxWidth().testTag("commit_bulk_import")
                    ) {
                        Text("Add ${parsedPreviews.size} Students to Roster")
                    }
                }
            }
        } else {
            // Roster Table Mode
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { showAddSingleDialog = true },
                    modifier = Modifier.weight(1f).testTag("btn_add_single_student")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Student")
                }
                
                OutlinedButton(
                    onClick = { showCopyDialog = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Copy Class Roster")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (students.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Roster is empty. Paste your class list in 'Bulk Import' or add a student manually.",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(students) { student ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = student.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(text = "Roll No: ${student.rollNo}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                    student.email?.let {
                                        Text(text = it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                                Row {
                                    IconButton(onClick = { studentToEdit = student }) {
                                        Icon(Icons.Filled.Edit, contentDescription = "Edit Student", tint = MaterialTheme.colorScheme.secondary)
                                    }
                                    IconButton(onClick = { studentToDelete = student }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Delete Student", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Dialogs
        if (showAddSingleDialog) {
            var name by remember { mutableStateOf("") }
            var rollNo by remember { mutableStateOf("") }
            var email by remember { mutableStateOf("") }

            AlertDialog(
                onDismissRequest = { showAddSingleDialog = false },
                title = { Text("Add Student Record") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Student Name") })
                        OutlinedTextField(value = rollNo, onValueChange = { rollNo = it }, label = { Text("Roll Number") })
                        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email (Optional)") })
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (name.isNotBlank() && rollNo.isNotBlank()) {
                                viewModel.addStudent(name, rollNo, email)
                                showAddSingleDialog = false
                            }
                        },
                        enabled = name.isNotBlank() && rollNo.isNotBlank()
                    ) {
                        Text("Add")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddSingleDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }

        studentToEdit?.let { student ->
            var name by remember { mutableStateOf(student.name) }
            var rollNo by remember { mutableStateOf(student.rollNo) }
            var email by remember { mutableStateOf(student.email ?: "") }

            AlertDialog(
                onDismissRequest = { studentToEdit = null },
                title = { Text("Edit Student Details") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Student Name") })
                        OutlinedTextField(value = rollNo, onValueChange = { rollNo = it }, label = { Text("Roll Number") })
                        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email (Optional)") })
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (name.isNotBlank() && rollNo.isNotBlank()) {
                                viewModel.updateStudent(student.copy(name = name, rollNo = rollNo, email = email.ifBlank { null }))
                                studentToEdit = null
                            }
                        },
                        enabled = name.isNotBlank() && rollNo.isNotBlank()
                    ) {
                        Text("Save")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { studentToEdit = null }) {
                        Text("Cancel")
                    }
                }
            )
        }

        studentToDelete?.let { student ->
            AlertDialog(
                onDismissRequest = { studentToDelete = null },
                title = { Text("Delete Student?") },
                text = { Text("Are you sure you want to delete ${student.name} (${student.rollNo})? This will permanently erase their registration and all associated grade/marks record from this class.") },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.deleteStudent(student)
                            studentToDelete = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Delete")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { studentToDelete = null }) {
                        Text("Cancel")
                    }
                }
            )
        }

        if (showCopyDialog) {
            val otherNotebooks = notebooks.filter { it.id != selectedNotebook?.id }
            var chosenNotebookId by remember { mutableStateOf<Int?>(null) }

            AlertDialog(
                onDismissRequest = { showCopyDialog = false },
                title = { Text("Copy Class Roster") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Select a class to copy students from:")
                        if (otherNotebooks.isEmpty()) {
                            Text("No other classes available to copy from.", color = MaterialTheme.colorScheme.error)
                        } else {
                            var dropdownExpanded by remember { mutableStateOf(false) }
                            val currentChoice = otherNotebooks.find { it.id == chosenNotebookId }
                            
                            Box {
                                OutlinedButton(onClick = { dropdownExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                                    Text(currentChoice?.let { "${it.className} (${it.subjectCode})" } ?: "Choose Class...")
                                }
                                DropdownMenu(expanded = dropdownExpanded, onDismissRequest = { dropdownExpanded = false }) {
                                    otherNotebooks.forEach { nb ->
                                        DropdownMenuItem(
                                            text = { Text("${nb.className} - ${nb.subjectCode}") },
                                            onClick = {
                                                chosenNotebookId = nb.id
                                                dropdownExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            chosenNotebookId?.let { id ->
                                viewModel.copyStudentsFromNotebook(id)
                                showCopyDialog = false
                            }
                        },
                        enabled = chosenNotebookId != null
                    ) {
                        Text("Copy Roster")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showCopyDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

// --------------------- ASSESSMENTS TAB ---------------------
@Composable
fun AssessmentsTab(viewModel: MarksViewModel) {
    val assessments by viewModel.selectedAssessments.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }
    var assessmentToEdit by remember { mutableStateOf<Assessment?>(null) }
    var assessmentToDelete by remember { mutableStateOf<Assessment?>(null) }

    Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Assessments (${assessments.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Button(
                    onClick = { showAddDialog = true },
                    modifier = Modifier.testTag("add_assessment_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (assessments.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize().weight(1f), contentAlignment = Alignment.Center) {
                    Text(
                        text = "No assessments defined yet (e.g. IA1, IA2, Quiz, Midterm).",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(assessments) { assessment ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = assessment.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        assessment.date?.let { dateMillis ->
                                            val formattedDate = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(dateMillis))
                                            Surface(
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                                shape = MaterialTheme.shapes.small
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Filled.DateRange,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(12.dp),
                                                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                                                    )
                                                    Text(
                                                        text = formattedDate,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Maximum Marks: ${assessment.maxMarks}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                    )
                                }
                                Row {
                                    IconButton(onClick = { assessmentToEdit = assessment }) {
                                        Icon(Icons.Filled.Edit, contentDescription = "Edit Assessment", tint = MaterialTheme.colorScheme.secondary)
                                    }
                                    IconButton(onClick = { assessmentToDelete = assessment }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Delete Assessment", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Add Assessment Dialog
        if (showAddDialog) {
            var name by remember { mutableStateOf("") }
            var maxMarksStr by remember { mutableStateOf("") }
            var selectedDateMillis by remember { mutableStateOf<Long?>(null) }

            val context = LocalContext.current
            val calendar = Calendar.getInstance()
            val datePickerDialog = remember {
                DatePickerDialog(
                    context,
                    { _, year, month, dayOfMonth ->
                        val selectedCalendar = Calendar.getInstance()
                        selectedCalendar.set(Calendar.YEAR, year)
                        selectedCalendar.set(Calendar.MONTH, month)
                        selectedCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                        selectedCalendar.set(Calendar.HOUR_OF_DAY, 0)
                        selectedCalendar.set(Calendar.MINUTE, 0)
                        selectedCalendar.set(Calendar.SECOND, 0)
                        selectedCalendar.set(Calendar.MILLISECOND, 0)
                        selectedDateMillis = selectedCalendar.timeInMillis
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
                )
            }

            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text("Add New Assessment") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Assessment Name (e.g. Quiz 1, IA 1)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = maxMarksStr,
                            onValueChange = { maxMarksStr = it },
                            label = { Text("Maximum Marks (e.g. 50)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = selectedDateMillis?.let {
                                    SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(it))
                                } ?: "",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Assessment Date (Optional)") },
                                placeholder = { Text("No date set") },
                                modifier = Modifier.weight(1f)
                            )
                            
                            if (selectedDateMillis != null) {
                                IconButton(
                                    onClick = { selectedDateMillis = null },
                                    modifier = Modifier.padding(top = 8.dp)
                                ) {
                                    Icon(Icons.Filled.Clear, contentDescription = "Clear Date", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                            
                            IconButton(
                                onClick = { datePickerDialog.show() },
                                modifier = Modifier.padding(top = 8.dp)
                            ) {
                                Icon(Icons.Filled.DateRange, contentDescription = "Select Date", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                },
                confirmButton = {
                    val maxMarks = maxMarksStr.toIntOrNull()
                    Button(
                        onClick = {
                            if (name.isNotBlank() && maxMarks != null && maxMarks > 0) {
                                viewModel.addAssessment(name, maxMarks, selectedDateMillis)
                                showAddDialog = false
                            }
                        },
                        enabled = name.isNotBlank() && maxMarks != null && maxMarks > 0
                    ) {
                        Text("Add")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }

        // Edit Assessment Dialog
        assessmentToEdit?.let { assessment ->
            var name by remember { mutableStateOf(assessment.name) }
            var maxMarksStr by remember { mutableStateOf(assessment.maxMarks.toString()) }
            var selectedDateMillis by remember { mutableStateOf<Long?>(assessment.date) }

            val context = LocalContext.current
            val calendar = Calendar.getInstance()
            if (selectedDateMillis != null) {
                calendar.timeInMillis = selectedDateMillis!!
            }
            val datePickerDialog = remember {
                DatePickerDialog(
                    context,
                    { _, year, month, dayOfMonth ->
                        val selectedCalendar = Calendar.getInstance()
                        selectedCalendar.set(Calendar.YEAR, year)
                        selectedCalendar.set(Calendar.MONTH, month)
                        selectedCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                        selectedCalendar.set(Calendar.HOUR_OF_DAY, 0)
                        selectedCalendar.set(Calendar.MINUTE, 0)
                        selectedCalendar.set(Calendar.SECOND, 0)
                        selectedCalendar.set(Calendar.MILLISECOND, 0)
                        selectedDateMillis = selectedCalendar.timeInMillis
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
                )
            }

            AlertDialog(
                onDismissRequest = { assessmentToEdit = null },
                title = { Text("Edit Assessment") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Assessment Name") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = maxMarksStr,
                            onValueChange = { maxMarksStr = it },
                            label = { Text("Maximum Marks") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = selectedDateMillis?.let {
                                    SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(it))
                                } ?: "",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Assessment Date (Optional)") },
                                placeholder = { Text("No date set") },
                                modifier = Modifier.weight(1f)
                            )
                            
                            if (selectedDateMillis != null) {
                                IconButton(
                                    onClick = { selectedDateMillis = null },
                                    modifier = Modifier.padding(top = 8.dp)
                                ) {
                                    Icon(Icons.Filled.Clear, contentDescription = "Clear Date", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                            
                            IconButton(
                                onClick = { datePickerDialog.show() },
                                modifier = Modifier.padding(top = 8.dp)
                            ) {
                                Icon(Icons.Filled.DateRange, contentDescription = "Select Date", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                },
                confirmButton = {
                    val maxMarks = maxMarksStr.toIntOrNull()
                    Button(
                        onClick = {
                            if (name.isNotBlank() && maxMarks != null && maxMarks > 0) {
                                viewModel.updateAssessment(assessment.copy(name = name, maxMarks = maxMarks, date = selectedDateMillis))
                                assessmentToEdit = null
                            }
                        },
                        enabled = name.isNotBlank() && maxMarks != null && maxMarks > 0
                    ) {
                        Text("Save")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { assessmentToEdit = null }) {
                        Text("Cancel")
                    }
                }
            )
        }

        // Delete Assessment Dialog
        assessmentToDelete?.let { assessment ->
            AlertDialog(
                onDismissRequest = { assessmentToDelete = null },
                title = { Text("Delete Assessment?") },
                text = { Text("Are you sure you want to delete '${assessment.name}'? This will permanently erase all marks entered against this assessment for all students!") },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.deleteAssessment(assessment)
                            assessmentToDelete = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Delete")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { assessmentToDelete = null }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

// --------------------- MARKS TAB ---------------------
@Composable
fun MarksTab(viewModel: MarksViewModel) {
    val students by viewModel.selectedStudents.collectAsStateWithLifecycle()
    val assessments by viewModel.selectedAssessments.collectAsStateWithLifecycle()
    val marks by viewModel.selectedMarks.collectAsStateWithLifecycle()

    if (students.isEmpty() || assessments.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Setup Required",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "To enter marks, you must define at least one student in the roster AND create at least one assessment.",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        return
    }

    var isIndividualView by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isIndividualView) "Individual Grading" else "Roster Marks Grid",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Individual View", style = MaterialTheme.typography.labelMedium)
                Spacer(modifier = Modifier.width(4.dp))
                Switch(
                    checked = isIndividualView,
                    onCheckedChange = { isIndividualView = it },
                    modifier = Modifier.testTag("toggle_grading_view")
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (isIndividualView) {
            IndividualMarksView(students, assessments, marks, viewModel)
        } else {
            GridMarksView(students, assessments, marks, viewModel)
        }
    }
}

@Composable
fun GridMarksView(
    students: List<Student>,
    assessments: List<Assessment>,
    marks: List<Mark>,
    viewModel: MarksViewModel
) {
    // Spreadsheet-like Grid Entry view
    val scrollState = rememberScrollState()

    Column(modifier = Modifier.fillMaxSize()) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .horizontalScroll(scrollState)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Header Row of Spreadsheet
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Student Name & Roll No",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(180.dp).padding(start = 12.dp)
                        )
                        
                        assessments.forEach { assessment ->
                            Text(
                                text = "${assessment.name}\n(Max: ${assessment.maxMarks})",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.width(100.dp)
                            )
                        }
                    }

                    // Content Rows
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(students) { student ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Student Label Cell
                                Column(
                                    modifier = Modifier
                                        .width(180.dp)
                                        .padding(start = 12.dp)
                                ) {
                                    Text(
                                        text = student.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = student.rollNo,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                    )
                                }

                                // Marks inputs cells
                                assessments.forEach { assessment ->
                                    val currentMark = marks.find { it.studentId == student.id && it.assessmentId == assessment.id }
                                    GridMarkCell(
                                        studentId = student.id,
                                        assessment = assessment,
                                        mark = currentMark,
                                        onSave = { score, isAbsent ->
                                            viewModel.saveMark(student.id, assessment.id, score, isAbsent)
                                        }
                                    )
                                }
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GridMarkCell(
    studentId: Int,
    assessment: Assessment,
    mark: Mark?,
    onSave: (Double?, Boolean) -> Unit
) {
    var textValue by remember(mark) {
        mutableStateOf(
            if (mark?.isAbsent == true) "A"
            else mark?.score?.let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() } ?: ""
        )
    }

    var isError by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = textValue,
        onValueChange = { input ->
            textValue = input
            if (input.isBlank()) {
                isError = false
                onSave(null, false)
            } else if (input.trim().equals("A", ignoreCase = true) || input.trim().equals("AB", ignoreCase = true)) {
                isError = false
                onSave(null, true)
            } else {
                val parsed = input.toDoubleOrNull()
                if (parsed != null && parsed >= 0 && parsed <= assessment.maxMarks) {
                    isError = false
                    onSave(parsed, false)
                } else {
                    isError = true
                }
            }
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Next
        ),
        isError = isError,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = if (isError) MaterialTheme.colorScheme.error else if (mark?.isAbsent == true) MaterialTheme.colorScheme.error.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline,
            focusedContainerColor = if (mark?.isAbsent == true) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f) else Color.Transparent,
            unfocusedContainerColor = if (mark?.isAbsent == true) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f) else Color.Transparent
        ),
        modifier = Modifier
            .width(100.dp)
            .padding(horizontal = 4.dp, vertical = 2.dp)
            .testTag("cell_${studentId}_${assessment.id}"),
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyMedium.copy(
            textAlign = TextAlign.Center,
            fontWeight = if (mark?.isAbsent == true) FontWeight.Bold else FontWeight.Normal,
            color = if (mark?.isAbsent == true) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
        )
    )
}

@Composable
fun IndividualMarksView(
    students: List<Student>,
    assessments: List<Assessment>,
    marks: List<Mark>,
    viewModel: MarksViewModel
) {
    var currentIndex by remember(students) { mutableIntStateOf(0) }
    val student = students.getOrNull(currentIndex) ?: return

    val scoredAssessments = assessments.filter { assessment ->
        marks.any { it.studentId == student.id && it.assessmentId == assessment.id }
    }
    val totalScored = scoredAssessments.sumOf { assessment ->
        marks.find { it.studentId == student.id && it.assessmentId == assessment.id }?.score ?: 0.0
    }
    val totalMax = scoredAssessments.sumOf { it.maxMarks }
    val percentage = if (totalMax > 0) (totalScored / totalMax) * 100 else 0.0
    val status = when {
        scoredAssessments.isEmpty() -> "Pending"
        percentage >= 75.0 -> "Distinction"
        percentage >= 60.0 -> "First Class"
        percentage >= 50.0 -> "Second Class"
        percentage >= 35.0 -> "Pass"
        else -> "Fail"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Selector Header with left/right buttons (Styled with border outline and soft shadow)
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { if (currentIndex > 0) currentIndex-- },
                    enabled = currentIndex > 0,
                    colors = IconButtonDefaults.iconButtonColors(
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        disabledContentColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.3f)
                    )
                ) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Previous student")
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = student.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "Roll No: ${student.rollNo}  |  ${currentIndex + 1} of ${students.size}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                IconButton(
                    onClick = { if (currentIndex < students.size - 1) currentIndex++ },
                    enabled = currentIndex < students.size - 1,
                    colors = IconButtonDefaults.iconButtonColors(
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        disabledContentColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.3f)
                    )
                ) {
                    Icon(Icons.Filled.ArrowForward, contentDescription = "Next student")
                }
            }
        }

        // Cumulative Summary Card (Matching Professional Polish theme exactly!)
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "CUMULATIVE SCORE",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f)
                    )
                    Text(
                        text = if (scoredAssessments.isEmpty()) "0 / 0" else "${if (totalScored % 1.0 == 0.0) totalScored.toInt() else String.format("%.1f", totalScored)} / ${totalMax.toInt()}",
                        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Light),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "STATUS",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f)
                    )
                    Text(
                        text = status,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }

        // Grades Card Title
        Text(
            text = "Assessment Score Card",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
        )

        assessments.forEach { assessment ->
            val currentMark = marks.find { it.studentId == student.id && it.assessmentId == assessment.id }
            val isPending = currentMark == null

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(if (isPending) 0.65f else 1f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            color = if (isPending) MaterialTheme.colorScheme.outline.copy(alpha = 0.12f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.padding(end = 12.dp)
                        ) {
                            Text(
                                text = assessment.name.take(3).uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isPending) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        Column {
                            Text(
                                text = assessment.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Max Marks: ${assessment.maxMarks.toInt()}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Score entry input matching theme filled h-12 style but robustly in Compose OutlinedTextField
                    var rawVal by remember(student.id, assessment.id, currentMark) {
                        mutableStateOf(
                            if (currentMark?.isAbsent == true) "A"
                            else currentMark?.score?.let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() } ?: ""
                        )
                    }
                    var isErr by remember { mutableStateOf(false) }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        OutlinedTextField(
                            value = rawVal,
                            onValueChange = { input ->
                                rawVal = input
                                if (input.isBlank()) {
                                    isErr = false
                                    viewModel.saveMark(student.id, assessment.id, null, false)
                                } else if (input.trim().equals("A", ignoreCase = true) || input.trim().equals("AB", ignoreCase = true)) {
                                    isErr = false
                                    viewModel.saveMark(student.id, assessment.id, null, true)
                                } else {
                                    val num = input.toDoubleOrNull()
                                    if (num != null && num >= 0 && num <= assessment.maxMarks) {
                                        isErr = false
                                        viewModel.saveMark(student.id, assessment.id, num, false)
                                    } else {
                                        isErr = true
                                    }
                                }
                            },
                            placeholder = {
                                Text(
                                    text = "Pending",
                                    style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
                                )
                            },
                            isError = isErr,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Text,
                                imeAction = ImeAction.Next
                            ),
                            modifier = Modifier
                                .width(110.dp)
                                .testTag("cell_${student.id}_${assessment.id}"),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = if (currentMark?.isAbsent == true) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                unfocusedContainerColor = if (currentMark?.isAbsent == true) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.08f),
                                focusedBorderColor = if (currentMark?.isAbsent == true) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = if (currentMark?.isAbsent == true) MaterialTheme.colorScheme.error.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                errorContainerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.15f)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                color = if (currentMark?.isAbsent == true) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                            )
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clickable {
                                    val newAbsent = !(currentMark?.isAbsent ?: false)
                                    viewModel.saveMark(student.id, assessment.id, null, newAbsent)
                                }
                                .padding(top = 4.dp)
                        ) {
                            Checkbox(
                                checked = currentMark?.isAbsent ?: false,
                                onCheckedChange = { isChecked ->
                                    viewModel.saveMark(student.id, assessment.id, null, isChecked)
                                },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = MaterialTheme.colorScheme.error,
                                    checkmarkColor = MaterialTheme.colorScheme.onError
                                ),
                                modifier = Modifier
                                    .scale(0.7f)
                                    .size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Absent",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (currentMark?.isAbsent == true) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

// --------------------- REPORTS TAB ---------------------
@Composable
fun ReportsTab(viewModel: MarksViewModel) {
    val students by viewModel.selectedStudents.collectAsStateWithLifecycle()
    val assessments by viewModel.selectedAssessments.collectAsStateWithLifecycle()
    val marks by viewModel.selectedMarks.collectAsStateWithLifecycle()
    val selectedNotebook by viewModel.selectedNotebook.collectAsStateWithLifecycle()
    val context = LocalContext.current

    if (students.isEmpty() || assessments.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Please add students and assessments first to generate reports.", style = MaterialTheme.typography.bodyMedium)
        }
        return
    }

    var isClassWiseView by remember { mutableStateOf(true) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // View Toggle + Export Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Class Report", style = MaterialTheme.typography.labelMedium)
                Spacer(modifier = Modifier.width(4.dp))
                Switch(
                    checked = !isClassWiseView,
                    onCheckedChange = { isClassWiseView = !it }
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Student Sheet", style = MaterialTheme.typography.labelMedium)
            }

            // EXPORTS
            Row {
                IconButton(onClick = {
                    val notebook = selectedNotebook ?: return@IconButton
                    val headers = listOf("Roll No", "Name") + assessments.map { it.name } + listOf("Total Obtained", "Max Total", "Percentage", "Pass/Fail")
                    val rows = students.map { student ->
                        var totalObtained = 0.0
                        var maxTotal = 0
                        val scores = assessments.map { assessment ->
                            val m = marks.find { it.studentId == student.id && it.assessmentId == assessment.id }
                            totalObtained += m?.score ?: 0.0
                            maxTotal += assessment.maxMarks
                            if (m?.isAbsent == true) "Absent" else m?.score?.toString() ?: "-"
                        }
                        val percent = if (maxTotal > 0) (totalObtained / maxTotal) * 100 else 0.0
                        val passStatus = if (percent >= 40.0) "Pass" else "Fail"
                        listOf(student.rollNo, student.name) + scores + listOf(
                            String.format("%.2f", totalObtained),
                            maxTotal.toString(),
                            String.format("%.2f%%", percent),
                            passStatus
                        )
                    }

                    ReportExporter.shareCsvReport(
                        context = context,
                        fileName = "class_report_${notebook.className}",
                        title = "${notebook.className} - ${notebook.subjectName} (${notebook.subjectCode})" + 
                                (if (notebook.program.isNotBlank()) " - ${notebook.program} (Sem ${notebook.semester})" else "") + " - Report Sheet",
                        headers = headers,
                        rows = rows
                    )
                }) {
                    Icon(Icons.Filled.Share, contentDescription = "Share CSV", tint = MaterialTheme.colorScheme.primary)
                }

                IconButton(onClick = {
                    val notebook = selectedNotebook ?: return@IconButton
                    val headers = listOf("Roll No", "Name") + assessments.map { it.name } + listOf("Total", "Percentage", "Result")
                    val rows = students.map { student ->
                        var totalObtained = 0.0
                        var maxTotal = 0
                        val scores = assessments.map { assessment ->
                            val m = marks.find { it.studentId == student.id && it.assessmentId == assessment.id }
                            totalObtained += m?.score ?: 0.0
                            maxTotal += assessment.maxMarks
                            if (m?.isAbsent == true) "Absent" else m?.score?.let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() } ?: "-"
                        }
                        val percent = if (maxTotal > 0) (totalObtained / maxTotal) * 100 else 0.0
                        val passStatus = if (percent >= 40.0) "PASS" else "FAIL"
                        listOf(student.rollNo, student.name) + scores + listOf(
                            "${String.format("%.1f", totalObtained)}/$maxTotal",
                            "${String.format("%.1f", percent)}%",
                            passStatus
                        )
                    }

                    // Summary Stats
                    val classPercentList = students.map { student ->
                        var totalObtained = 0.0
                        var maxTotal = 0
                        assessments.forEach { assessment ->
                            val m = marks.find { it.studentId == student.id && it.assessmentId == assessment.id }
                            totalObtained += m?.score ?: 0.0
                            maxTotal += assessment.maxMarks
                        }
                        if (maxTotal > 0) (totalObtained / maxTotal) * 100 else 0.0
                    }
                    val passCount = classPercentList.count { it >= 40.0 }
                    val passRate = if (students.isNotEmpty()) (passCount.toDouble() / students.size) * 100 else 0.0

                    ReportExporter.sharePdfReport(
                        context = context,
                        fileName = "academic_report_${notebook.className}",
                        title = "${notebook.className} Register Report Sheet",
                        subtitle = "Subject: ${notebook.subjectName} (${notebook.subjectCode}) | Dept: ${notebook.department}" +
                                (if (notebook.program.isNotBlank()) " | Program: ${notebook.program} (Sem ${notebook.semester})" else ""),
                        headers = headers,
                        rows = rows,
                        summaryStats = listOf(
                            "Total Students" to "${students.size}",
                            "Pass Percentage" to "${String.format("%.1f%%", passRate)}",
                            "Academic Year" to notebook.academicYear
                        )
                    )
                }) {
                    Icon(Icons.Filled.PictureAsPdf, contentDescription = "Share PDF", tint = MaterialTheme.colorScheme.tertiary)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isClassWiseView) {
            ClassWiseReportView(students, assessments, marks)
        } else {
            StudentWiseReportView(students, assessments, marks)
        }
    }
}

@Composable
fun ClassWiseReportView(
    students: List<Student>,
    assessments: List<Assessment>,
    marks: List<Mark>
) {
    // Top Highlights Summary Box
    val calculatedStats = remember(students, assessments, marks) {
        students.map { student ->
            var obtained = 0.0
            var maxTotal = 0
            assessments.forEach { assessment ->
                val m = marks.find { it.studentId == student.id && it.assessmentId == assessment.id }
                obtained += m?.score ?: 0.0
                maxTotal += assessment.maxMarks
            }
            val percentage = if (maxTotal > 0) (obtained / maxTotal) * 100 else 0.0
            Triple(student, obtained to maxTotal, percentage)
        }
    }

    val topper = calculatedStats.maxByOrNull { it.third }
    val passRate = if (calculatedStats.isNotEmpty()) {
        val passCount = calculatedStats.count { it.third >= 40.0 }
        (passCount.toDouble() / calculatedStats.size) * 100
    } else {
        0.0
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Pass Percentage", style = MaterialTheme.typography.labelMedium)
                Text(
                    text = "${String.format("%.1f", passRate)}%",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (passRate >= 60.0) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Class Topper", style = MaterialTheme.typography.labelMedium)
                Text(
                    text = topper?.first?.name?.take(15) ?: "-",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    // List view of student results
    Text(text = "Final Mark Sheet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Spacer(modifier = Modifier.height(8.dp))

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(calculatedStats) { item ->
            val student = item.first
            val scorePair = item.second
            val percentage = item.third
            val isPassed = percentage >= 40.0

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = student.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                        Text(text = "Roll No: ${student.rollNo}  |  Obtained: ${String.format("%.1f", scorePair.first)}/${scorePair.second}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = "${String.format("%.1f", percentage)}%", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                        Surface(
                            color = if (isPassed) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = if (isPassed) "PASS" else "FAIL",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isPassed) Color(0xFF2E7D32) else Color(0xFFC62828),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StudentWiseReportView(
    students: List<Student>,
    assessments: List<Assessment>,
    marks: List<Mark>
) {
    var selectedStudentIndex by remember { mutableIntStateOf(0) }
    val student = students.getOrNull(selectedStudentIndex) ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Picker Header
        var dropdownExpanded by remember { mutableStateOf(false) }

        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { dropdownExpanded = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.People, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Student: ${student.name} (${student.rollNo})")
                Spacer(modifier = Modifier.weight(1f))
                Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
            }

            DropdownMenu(
                expanded = dropdownExpanded,
                onDismissRequest = { dropdownExpanded = false },
                modifier = Modifier.fillMaxWidth()
            ) {
                students.forEachIndexed { idx, s ->
                    DropdownMenuItem(
                        text = { Text("${s.name} (${s.rollNo})") },
                        onClick = {
                            selectedStudentIndex = idx
                            dropdownExpanded = false
                        }
                    )
                }
            }
        }

        // Grades summary card for this student
        var totalObtained = 0.0
        var totalMax = 0

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Internal Marks Record", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(12.dp))

                assessments.forEach { assessment ->
                    val m = marks.find { it.studentId == student.id && it.assessmentId == assessment.id }
                    val score = m?.score
                    if (score != null) {
                        totalObtained += score
                    }
                    totalMax += assessment.maxMarks

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = assessment.name, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = if (m?.isAbsent == true) "Absent" else score?.let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() } ?: "Not Graded",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (m?.isAbsent == true) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                }

                Spacer(modifier = Modifier.height(16.dp))

                val finalPercent = if (totalMax > 0) (totalObtained / totalMax) * 100 else 0.0
                val passed = finalPercent >= 40.0

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "Aggregate Total", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        Text(text = "${String.format("%.1f", totalObtained)} / $totalMax", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = "${String.format("%.1f", finalPercent)}%", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Surface(
                            color = if (passed) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = if (passed) "PASSED" else "FAILED",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (passed) Color(0xFF2E7D32) else Color(0xFFC62828),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

package com.example.genuinecheck.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.genuinecheck.data.db.AppDatabase
import com.example.genuinecheck.data.db.BrandHistoryEntity
import com.example.genuinecheck.data.db.ScanHistoryEntity
import com.example.genuinecheck.ui.components.BrandSecurityAuthView
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    onNavigateBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val db = remember { AppDatabase.getDatabase(context) }

    var selectedTab by remember { mutableStateOf("Scan History") } // "Scan History" or "Brand History"
    var isBrandHistoryUnlocked by remember { mutableStateOf(false) }

    var searchQuery by remember { mutableStateOf("") }
    var showClearConfirmDialog by remember { mutableStateOf(false) }

    // Observe Room DB flows
    val scanHistoryList by db.scanHistoryDao().getConsumerScanHistoryFlow().collectAsState(initial = emptyList())
    val brandHistoryList by db.brandHistoryDao().getAllBrandHistoryFlow().collectAsState(initial = emptyList())

    // If Brand History tab selected and not unlocked yet, prompt Brand Security PIN/Biometrics
    if (selectedTab == "Brand History" && !isBrandHistoryUnlocked) {
        BrandSecurityAuthView(
            onAuthenticated = {
                isBrandHistoryUnlocked = true
            }
        )
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Scan History & Logs", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    if (onNavigateBack != null) {
                        IconButton(onClick = onNavigateBack) {
                            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { showClearConfirmDialog = true }) {
                        Icon(imageVector = Icons.Default.DeleteSweep, contentDescription = "Clear History", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF2E7D32),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF4F6F9))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Filter Tabs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilterChip(
                    selected = selectedTab == "Scan History",
                    onClick = { selectedTab = "Scan History" },
                    label = { Text("Scan History (${scanHistoryList.size})", fontWeight = FontWeight.Bold) },
                    leadingIcon = { Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF2E7D32),
                        selectedLabelColor = Color.White,
                        selectedLeadingIconColor = Color.White
                    )
                )

                FilterChip(
                    selected = selectedTab == "Brand History",
                    onClick = { selectedTab = "Brand History" },
                    label = { Text("Brand History (${brandHistoryList.size}) 🔒", fontWeight = FontWeight.Bold) },
                    leadingIcon = { Icon(Icons.Default.Business, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
            }

            // Search Field
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search by product name, code, or brand...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            // Content List
            if (selectedTab == "Scan History") {
                val filteredScanHistory = scanHistoryList.filter {
                    it.productName.contains(searchQuery, ignoreCase = true) ||
                            it.uniqueCode.contains(searchQuery, ignoreCase = true) ||
                            it.brandName.contains(searchQuery, ignoreCase = true)
                }

                if (filteredScanHistory.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = Color.Gray.copy(alpha = 0.5f)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("No consumer scan history recorded", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                        }
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(filteredScanHistory) { item ->
                            ScanHistoryItemCard(item)
                        }
                    }
                }
            } else {
                // Brand History
                val filteredBrandHistory = brandHistoryList.filter {
                    it.productName.contains(searchQuery, ignoreCase = true) ||
                            it.brandName.contains(searchQuery, ignoreCase = true) ||
                            it.productId.contains(searchQuery, ignoreCase = true)
                }

                if (filteredBrandHistory.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Business,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = Color.Gray.copy(alpha = 0.5f)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("No brand registration history found", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                        }
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(filteredBrandHistory) { item ->
                            BrandHistoryItemCard(item)
                        }
                    }
                }
            }
        }
    }

    // Clear History Confirmation Dialog
    if (showClearConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showClearConfirmDialog = false },
            title = { Text("Clear ${selectedTab}?") },
            text = { Text("Are you sure you want to clear $selectedTab? This action cannot be undone. Registered products will NOT be deleted.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            if (selectedTab == "Scan History") {
                                db.scanHistoryDao().clearScanHistory()
                            } else {
                                db.brandHistoryDao().clearBrandHistory()
                            }
                            showClearConfirmDialog = false
                        }
                    }
                ) {
                    Text("Clear Permanently", color = Color.Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirmDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun ScanHistoryItemCard(item: ScanHistoryEntity) {
    val isAuthentic = item.status.equals("VERIFIED", true) || item.status.equals("AUTHENTIC", true)
    val statusColor = if (isAuthentic) Color(0xFF2E7D32) else Color(0xFFC62828)
    val statusBg = if (isAuthentic) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)

    val dateFormat = remember { SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault()) }
    val formattedTime = dateFormat.format(Date(item.timestamp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(item.productName, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF1F2937))

                Surface(shape = RoundedCornerShape(6.dp), color = statusBg) {
                    Text(
                        text = item.status.uppercase(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text("Brand: ${item.brandName} • Code: ${item.uniqueCode}", fontSize = 12.sp, color = Color.Gray)

            Spacer(modifier = Modifier.height(6.dp))

            // Multiple Scan Monitoring Tag & Count
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (item.scanCount > 1) Color(0xFFFFF3E0) else Color(0xFFE3F2FD)
                ) {
                    Text(
                        text = "${item.scanType} (${item.scanCount} Scans)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (item.scanCount > 1) Color(0xFFE65100) else Color(0xFF1565C0),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Text("📍 ${item.location}", fontSize = 11.sp, color = Color(0xFF4B5563))
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text("Time: $formattedTime", fontSize = 11.sp, color = Color.Gray)
        }
    }
}

@Composable
private fun BrandHistoryItemCard(item: BrandHistoryEntity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(item.productName, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF1F2937))
                Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFE8F5E9)) {
                    Text(
                        text = item.action.uppercase(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D32),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text("Brand: ${item.brandName} • Category: ${item.category}", fontSize = 12.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Product ID: ${item.productId}", fontSize = 11.sp, color = Color.Gray)
            Text("Registered: ${item.registrationDate}", fontSize = 11.sp, color = Color.Gray)
        }
    }
}

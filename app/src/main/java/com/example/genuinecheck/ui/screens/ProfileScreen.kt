package com.example.genuinecheck.ui.screens

import android.media.RingtoneManager
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.VolumeUp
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
import com.example.genuinecheck.SessionManager
import com.example.genuinecheck.data.db.AppDatabase
import com.example.genuinecheck.data.db.BrandSecurityEntity
import com.example.genuinecheck.utils.BiometricHelper
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onNavigateToBrandPortal: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sessionManager = remember { SessionManager(context) }
    val db = remember { AppDatabase.getDatabase(context) }
    val isLoggedIn = sessionManager.isLoggedIn()

    var selectedSoundTone by remember { mutableStateOf("System Notification") }
    val soundTones = listOf("System Notification", "Beep Tone", "Chime Sound", "Success Tone")

    var volumeLevel by remember { mutableFloatStateOf(0.81f) }
    var qrScanningEnabled by remember { mutableStateOf(true) }
    var barcodeScanningEnabled by remember { mutableStateOf(true) }

    // Security & Biometrics
    var securityRecord by remember { mutableStateOf<BrandSecurityEntity?>(null) }
    var isBiometricEnabled by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val record = db.brandSecurityDao().getSecurity()
        securityRecord = record
        isBiometricEnabled = record?.isBiometricEnabled == true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile & Settings", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF2E7D32),
                    titleContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF4F6F9))
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Section 1: Notification Sound Tone
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Notification Sound Tone", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF374151))
                    Spacer(modifier = Modifier.height(8.dp))

                    soundTones.forEach { tone ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = selectedSoundTone == tone,
                                    onClick = { selectedSoundTone = tone },
                                    colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF2E7D32))
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(tone, fontSize = 14.sp, fontWeight = if (selectedSoundTone == tone) FontWeight.Bold else FontWeight.Normal)
                            }

                            IconButton(onClick = {
                                try {
                                    val notification = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                                    val r = RingtoneManager.getRingtone(context, notification)
                                    r.play()
                                } catch (_: Exception) {}
                            }) {
                                Icon(Icons.Default.PlayArrow, contentDescription = "Play Sound", tint = Color(0xFF2E7D32))
                            }
                        }
                    }
                }
            }

            // Section 2: Volume Stream Level
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "System Notification Stream Volume Level: ${(volumeLevel * 100).toInt()}% (13/16)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF374151)
                    )

                    Slider(
                        value = volumeLevel,
                        onValueChange = { volumeLevel = it },
                        colors = SliderDefaults.colors(
                            thumbColor = Color(0xFF2E7D32),
                            activeTrackColor = Color(0xFF2E7D32)
                        )
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                try {
                                    val notification = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                                    val r = RingtoneManager.getRingtone(context, notification)
                                    r.play()
                                } catch (_: Exception) {}
                            },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Test Sound", fontSize = 12.sp)
                        }

                        OutlinedButton(
                            onClick = {},
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Test", fontSize = 12.sp)
                        }
                    }
                }
            }

            // Section 3: Scanner Settings
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Scanner Settings", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF374151))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("QR Code Scanning", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text("QR code recognition, QR seals", fontSize = 11.sp, color = Color.Gray)
                        }
                        Switch(
                            checked = qrScanningEnabled,
                            onCheckedChange = { qrScanningEnabled = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFF2E7D32))
                        )
                    }

                    HorizontalDivider(color = Color(0xFFF3F4F6))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Barcode Scanning", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text("EAN-13, UPC-A, Code 128 barcodes", fontSize = 11.sp, color = Color.Gray)
                        }
                        Switch(
                            checked = barcodeScanningEnabled,
                            onCheckedChange = { barcodeScanningEnabled = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFF2E7D32))
                        )
                    }
                }
            }

            // Section 4: Brand History Security (PIN & Biometrics)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Shield, contentDescription = null, tint = Color(0xFF2E7D32))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Brand History Security", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF374151))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Biometric Authentication", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text("Use fingerprint or face unlock for Brand History", fontSize = 11.sp, color = Color.Gray)
                        }
                        Switch(
                            checked = isBiometricEnabled,
                            onCheckedChange = { enabled ->
                                isBiometricEnabled = enabled
                                scope.launch {
                                    val rec = securityRecord ?: BrandSecurityEntity()
                                    val updated = rec.copy(isBiometricEnabled = enabled)
                                    db.brandSecurityDao().setSecurity(updated)
                                    securityRecord = updated
                                }
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFF2E7D32)),
                            enabled = BiometricHelper.isBiometricAvailable(context)
                        )
                    }
                }
            }

            // Section 5: Brand Portal / Logout
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateToBrandPortal() },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Business, contentDescription = null, tint = Color(0xFF2E7D32))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Brand Portal (Manufacturer Auth)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(
                                    if (isLoggedIn) "Logged in as ${sessionManager.getCompanyName() ?: "Brand"}" else "Login / Signup to register products",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray)
                    }
                }
            }

            if (isLoggedIn) {
                OutlinedButton(
                    onClick = {
                        sessionManager.clearSession()
                        onLogout()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFC62828))
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Log Out")
                }
            }
        }
    }
}

package com.example.genuinecheck.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.example.genuinecheck.data.db.AppDatabase
import com.example.genuinecheck.data.db.BrandSecurityEntity
import com.example.genuinecheck.utils.BiometricHelper
import com.example.genuinecheck.utils.SecurityUtils
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrandSecurityAuthView(
    onAuthenticated: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val db = remember { AppDatabase.getDatabase(context) }

    var securityRecord by remember { mutableStateOf<BrandSecurityEntity?>(null) }
    var isPinConfigured by remember { mutableStateOf(false) }

    // PIN Input State
    var enteredPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var isConfirmStep by remember { mutableStateOf(false) }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var failedCount by remember { mutableStateOf(0) }
    var lockoutSeconds by remember { mutableStateOf(0) }

    fun loadSecurityState() {
        scope.launch {
            val record = db.brandSecurityDao().getSecurity()
            securityRecord = record
            isPinConfigured = record?.pinHash != null
            failedCount = record?.failedAttempts ?: 0

            val now = System.currentTimeMillis()
            if (record != null && record.lockoutUntilTimestamp > now) {
                lockoutSeconds = ((record.lockoutUntilTimestamp - now) / 1000).toInt()
            } else {
                lockoutSeconds = 0
            }
        }
    }

    LaunchedEffect(Unit) {
        loadSecurityState()
    }

    // Auto prompt biometrics if enabled and available
    LaunchedEffect(securityRecord) {
        if (securityRecord?.isBiometricEnabled == true && context is FragmentActivity) {
            if (BiometricHelper.isBiometricAvailable(context)) {
                BiometricHelper.showBiometricPrompt(
                    activity = context,
                    onSuccess = { onAuthenticated() },
                    onError = { /* fallback to PIN */ }
                )
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Brand Security Verification", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF2E7D32),
                    titleContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF4F6F9))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(modifier = Modifier.height(16.dp))

                Surface(
                    shape = CircleShape,
                    color = Color(0xFFE8F5E9),
                    modifier = Modifier.size(80.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = Color(0xFF2E7D32),
                            modifier = Modifier.size(44.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = if (!isPinConfigured) {
                        if (isConfirmStep) "Confirm 6-Digit Security PIN" else "Set Up 6-Digit Brand Security PIN"
                    } else "Enter Brand Security PIN",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1F2937),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = if (!isPinConfigured) {
                        "Brand History contains sensitive registration logs. Create a 6-digit PIN to protect access."
                    } else "Enter your 6-digit PIN to view Brand History logs.",
                    fontSize = 13.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                // PIN Dots Display
                val currentPin = if (!isPinConfigured && isConfirmStep) confirmPin else enteredPin
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(6) { index ->
                        val isFilled = index < currentPin.length
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .background(
                                    if (isFilled) Color(0xFF2E7D32) else Color.LightGray,
                                    CircleShape
                                )
                        )
                    }
                }

                AnimatedVisibility(visible = errorMessage != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = errorMessage ?: "",
                        color = Color(0xFFC62828),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }

                if (lockoutSeconds > 0) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Too many failed attempts. Locked out for $lockoutSeconds seconds.",
                        color = Color(0xFFC62828),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Numeric Keypad
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val numRows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("BIO", "0", "DEL")
                )

                numRows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        row.forEach { key ->
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(60.dp)
                                    .clickable(enabled = lockoutSeconds == 0) {
                                        if (key == "DEL") {
                                            if (!isPinConfigured && isConfirmStep) {
                                                if (confirmPin.isNotEmpty()) confirmPin = confirmPin.dropLast(1)
                                            } else {
                                                if (enteredPin.isNotEmpty()) enteredPin = enteredPin.dropLast(1)
                                            }
                                        } else if (key == "BIO") {
                                            if (context is FragmentActivity && BiometricHelper.isBiometricAvailable(context)) {
                                                BiometricHelper.showBiometricPrompt(
                                                    activity = context,
                                                    onSuccess = { onAuthenticated() },
                                                    onError = { err -> errorMessage = err }
                                                )
                                            } else {
                                                errorMessage = "Biometrics unavailable on this device."
                                            }
                                        } else {
                                            if (!isPinConfigured && isConfirmStep) {
                                                if (confirmPin.length < 6) {
                                                    confirmPin += key
                                                    if (confirmPin.length == 6) {
                                                        if (confirmPin == enteredPin) {
                                                            // Save new PIN
                                                            scope.launch {
                                                                val salt = SecurityUtils.generateSalt()
                                                                val hash = SecurityUtils.hashPin(confirmPin, salt)
                                                                db.brandSecurityDao().setSecurity(
                                                                    BrandSecurityEntity(
                                                                        id = 1,
                                                                        pinHash = hash,
                                                                        pinSalt = salt,
                                                                        isBiometricEnabled = false
                                                                    )
                                                                )
                                                                onAuthenticated()
                                                            }
                                                        } else {
                                                            errorMessage = "PINs do not match. Try again."
                                                            confirmPin = ""
                                                            isConfirmStep = false
                                                            enteredPin = ""
                                                        }
                                                    }
                                                }
                                            } else if (!isPinConfigured) {
                                                if (enteredPin.length < 6) {
                                                    enteredPin += key
                                                    if (enteredPin.length == 6) {
                                                        isConfirmStep = true
                                                    }
                                                }
                                            } else {
                                                if (enteredPin.length < 6) {
                                                    enteredPin += key
                                                    if (enteredPin.length == 6) {
                                                        // Verify PIN
                                                        scope.launch {
                                                            val rec = securityRecord
                                                            if (rec != null && rec.pinHash != null && rec.pinSalt != null) {
                                                                val inputHash = SecurityUtils.hashPin(enteredPin, rec.pinSalt)
                                                                if (inputHash == rec.pinHash) {
                                                                    // Reset failed attempts
                                                                    db.brandSecurityDao().setSecurity(rec.copy(failedAttempts = 0, lockoutUntilTimestamp = 0))
                                                                    onAuthenticated()
                                                                } else {
                                                                    val newFailed = failedCount + 1
                                                                    failedCount = newFailed
                                                                    enteredPin = ""

                                                                    if (newFailed >= 5) {
                                                                        val lockUntil = System.currentTimeMillis() + (30 * 1000)
                                                                        db.brandSecurityDao().setSecurity(rec.copy(failedAttempts = newFailed, lockoutUntilTimestamp = lockUntil))
                                                                        lockoutSeconds = 30
                                                                        errorMessage = "Max 5 incorrect attempts reached. Locked for 30 seconds."
                                                                    } else {
                                                                        db.brandSecurityDao().setSecurity(rec.copy(failedAttempts = newFailed))
                                                                        errorMessage = "Incorrect PIN. ($newFailed/5 attempts)"
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    },
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White,
                                border = TableRowBorder(Color(0xFFE5E7EB))
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    when (key) {
                                        "DEL" -> Icon(Icons.Default.Backspace, contentDescription = "Delete", tint = Color.Gray)
                                        "BIO" -> Icon(Icons.Default.Fingerprint, contentDescription = "Biometrics", tint = Color(0xFF2E7D32))
                                        else -> Text(key, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1F2937))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun TableRowBorder(color: Color) = androidx.compose.foundation.BorderStroke(1.dp, color)

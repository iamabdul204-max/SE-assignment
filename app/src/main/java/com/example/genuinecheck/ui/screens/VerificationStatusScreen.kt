package com.example.genuinecheck.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.example.genuinecheck.AdminRejectRequest
import com.example.genuinecheck.FileUtils
import com.example.genuinecheck.RetrofitClient
import com.example.genuinecheck.SessionManager
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VerificationStatusScreen(
    onNavigateToProductRegistration: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sessionManager = remember { SessionManager(context) }

    var currentStatus by remember { mutableStateOf(sessionManager.getStatus()) }
    var rejectionReason by remember { mutableStateOf(sessionManager.getRejectionReason()) }
    var fullName by remember { mutableStateOf(sessionManager.getFullName()) }
    var companyName by remember { mutableStateOf(sessionManager.getCompanyName()) }

    var selectedFileUri by remember { mutableStateOf<Uri?>(null) }
    var selectedFileName by remember { mutableStateOf("") }

    var isLoading by remember { mutableStateOf(false) }
    var messageText by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val fileName = FileUtils.getFileName(context, uri)
            val ext = fileName.substringAfterLast('.', "").lowercase()
            if (ext in listOf("pdf", "jpg", "jpeg", "png")) {
                selectedFileUri = uri
                selectedFileName = fileName
                messageText = null
            } else {
                messageText = "Invalid file format. Only PDF, JPG, and PNG are allowed."
                isError = true
            }
        }
    }

    val refreshStatus = {
        val authHeader = sessionManager.getAuthHeader()
        if (authHeader != null) {
            isLoading = true
            scope.launch {
                try {
                    val response = RetrofitClient.apiService.getAccountStatus(authHeader)
                    if (response.isSuccessful && response.body() != null) {
                        val user = response.body()!!
                        currentStatus = user.status
                        rejectionReason = user.rejection_reason
                        sessionManager.updateStatus(user.status, user.rejection_reason)
                        messageText = "Status Refreshed: ${user.status.uppercase()}"
                        isError = false
                    } else {
                        messageText = "Failed to fetch status: ${response.message()}"
                        isError = true
                    }
                } catch (e: Exception) {
                    messageText = "Connection Error: ${e.message}"
                    isError = true
                } finally {
                    isLoading = false
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        refreshStatus()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Application Status", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = refreshStatus) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = "Refresh Status")
                    }
                    IconButton(onClick = {
                        sessionManager.clearSession()
                        onLogout()
                    }) {
                        Icon(imageVector = Icons.Default.Logout, contentDescription = "Logout")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // User Info Header
            Text(
                text = companyName ?: "Brand Owner",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Applicant: ${fullName ?: "N/A"}",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            // --- Status Display Cards ---
            when (currentStatus.lowercase()) {
                "approved" -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF2E7D32),
                                modifier = Modifier.size(56.dp)
                            )
                            Text(
                                text = "Approved",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2E7D32)
                            )
                            Text(
                                text = "Your account and business licence document are verified. You can now access Product Registration to protect your products.",
                                fontSize = 14.sp,
                                textAlign = TextAlign.Center,
                                color = Color(0xFF1B5E20)
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                onClick = onNavigateToProductRegistration,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                            ) {
                                Icon(Icons.Default.AddBox, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Proceed to Product Registration", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                "rejected" -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Cancel,
                                contentDescription = null,
                                tint = Color(0xFFC62828),
                                modifier = Modifier.size(56.dp)
                            )
                            Text(
                                text = "Application Rejected",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFC62828)
                            )

                            Text(
                                text = "Rejection Reason:\n${rejectionReason ?: "Your uploaded licence proof document was invalid or unreadable."}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                color = Color(0xFFB71C1C)
                            )

                            HorizontalDivider(color = Color(0xFFEF9A9A))

                            Text(
                                text = "Please upload an updated business licence document to resubmit your application for admin review.",
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                                color = Color(0xFF795548)
                            )

                            // Document Resubmission Section
                            if (selectedFileUri == null) {
                                OutlinedButton(
                                    onClick = { filePickerLauncher.launch("*/*") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.UploadFile, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Select New Document")
                                }
                            } else {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = selectedFileName,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(onClick = { selectedFileUri = null }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Remove", tint = Color.Red)
                                        }
                                    }
                                }

                                Button(
                                    onClick = {
                                        val authHeader = sessionManager.getAuthHeader()
                                        if (authHeader != null && selectedFileUri != null) {
                                            isLoading = true
                                            scope.launch {
                                                try {
                                                    val filePart = FileUtils.prepareFilePart(context, "licence_document", selectedFileUri!!)
                                                    if (filePart == null) {
                                                        messageText = "Failed to process file."
                                                        isError = true
                                                        isLoading = false
                                                        return@launch
                                                    }

                                                    val response = RetrofitClient.apiService.resubmitLicence(authHeader, filePart)
                                                    if (response.isSuccessful && response.body() != null) {
                                                        val user = response.body()!!
                                                        currentStatus = user.status
                                                        rejectionReason = user.rejection_reason
                                                        sessionManager.updateStatus(user.status, user.rejection_reason)
                                                        messageText = "Document Resubmitted Successfully! Status is now PENDING."
                                                        isError = false
                                                        selectedFileUri = null
                                                    } else {
                                                        messageText = "Resubmission Failed: ${response.message()}"
                                                        isError = true
                                                    }
                                                } catch (e: Exception) {
                                                    messageText = "Connection Error: ${e.message}"
                                                    isError = true
                                                } finally {
                                                    isLoading = false
                                                }
                                            }
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                                    enabled = !isLoading
                                ) {
                                    Text("Resubmit Document for Review", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                else -> {
                    // Default Status: PENDING
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1))
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.HourglassTop,
                                contentDescription = null,
                                tint = Color(0xFFF57F17),
                                modifier = Modifier.size(56.dp)
                            )
                            Text(
                                text = "Pending Verification",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFF57F17)
                            )
                            Text(
                                text = "Your business document is awaiting admin verification. Access to product registration will be unlocked once approved.",
                                fontSize = 14.sp,
                                textAlign = TextAlign.Center,
                                color = Color(0xFF5D4037)
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedButton(
                                onClick = refreshStatus,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Check / Refresh Status")
                            }
                        }
                    }
                }
            }

            // Message Banner
            AnimatedVisibility(visible = messageText != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isError) MaterialTheme.colorScheme.errorContainer else Color(0xFFE8F5E9)
                    )
                ) {
                    Text(
                        text = messageText ?: "",
                        color = if (isError) MaterialTheme.colorScheme.onErrorContainer else Color(0xFF2E7D32),
                        fontSize = 13.sp,
                        modifier = Modifier.padding(12.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // --- ADMIN QUICK VERIFICATION TOOL (For Easy Testing) ---
            val userId = sessionManager.getUserId()
            if (userId != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "🛠️ Admin Testing Action Panel",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Use these administrative simulation buttons to test admin approval or rejection workflow without leaving the app:",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    isLoading = true
                                    scope.launch {
                                        try {
                                            val response = RetrofitClient.apiService.approveManufacturer(userId)
                                            if (response.isSuccessful && response.body() != null) {
                                                refreshStatus()
                                            } else {
                                                messageText = "Approval failed: ${response.message()}"
                                                isError = true
                                            }
                                        } catch (e: Exception) {
                                            messageText = "Error: ${e.message}"
                                            isError = true
                                        } finally {
                                            isLoading = false
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Approve (Admin)", fontSize = 12.sp)
                            }

                            Button(
                                onClick = {
                                    isLoading = true
                                    scope.launch {
                                        try {
                                            val response = RetrofitClient.apiService.rejectManufacturer(
                                                userId,
                                                AdminRejectRequest(reason = "Uploaded document is unreadable or expired.")
                                            )
                                            if (response.isSuccessful && response.body() != null) {
                                                refreshStatus()
                                            } else {
                                                messageText = "Rejection failed: ${response.message()}"
                                                isError = true
                                            }
                                        } catch (e: Exception) {
                                            messageText = "Error: ${e.message}"
                                            isError = true
                                        } finally {
                                            isLoading = false
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Reject (Admin)", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = {
                    sessionManager.clearSession()
                    onLogout()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Logout, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Log Out")
            }
        }
    }
}

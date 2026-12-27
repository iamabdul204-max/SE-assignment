package com.example.genuinecheck.ui.screens

import android.net.Uri
import android.util.Patterns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.genuinecheck.FileUtils
import com.example.genuinecheck.RetrofitClient
import com.example.genuinecheck.SessionManager
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManufacturerSignupScreen(
    onNavigateToLogin: () -> Unit,
    onSignupSuccess: () -> Unit
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    val sessionManager = remember { SessionManager(context) }

    // Preserve form state across orientation/configuration changes
    var fullName by rememberSaveable { mutableStateOf("") }
    var companyName by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var isConfirmed by rememberSaveable { mutableStateOf(false) }

    var selectedFileUriString by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedFileName by rememberSaveable { mutableStateOf("") }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    val selectedFileUri = remember(selectedFileUriString) {
        selectedFileUriString?.let { Uri.parse(it) }
    }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val fileName = FileUtils.getFileName(context, uri)
            val ext = fileName.substringAfterLast('.', "").lowercase()
            if (ext in listOf("pdf", "jpg", "jpeg", "png")) {
                selectedFileUriString = uri.toString()
                selectedFileName = fileName
                errorMessage = null
            } else {
                errorMessage = "Invalid file type '$ext'. Only PDF, JPG, and PNG files are supported."
            }
        }
        // Cancelled selection retains existing URI without throwing null exceptions
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Manufacturer Registration", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateToLogin) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Login")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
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
                .background(MaterialTheme.colorScheme.background)
                .imePadding()
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Register Your Brand / Business",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Please provide your business credentials and upload official licence proof for admin verification.",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // --- Form Inputs with IME Actions & Field Focus ---
            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = { Text("Full Name *") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = companyName,
                onValueChange = { companyName = it },
                label = { Text("Company / Brand Name *") },
                leadingIcon = { Icon(Icons.Default.Business, contentDescription = null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            val isEmailInvalid = email.isNotBlank() && !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email Address (Provide Email or Phone) *") },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                isError = isEmailInvalid,
                supportingText = if (isEmailInvalid) { { Text("Enter a valid email address", color = MaterialTheme.colorScheme.error) } } else null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            val isPhoneInvalid = phone.isNotBlank() && phone.trim().length < 8
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Phone Number (Provide Email or Phone) *") },
                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                isError = isPhoneInvalid,
                supportingText = if (isPhoneInvalid) { { Text("Enter a valid phone number (at least 8 digits)", color = MaterialTheme.colorScheme.error) } } else null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password *") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = if (passwordVisible) "Hide Password" else "Show Password"
                        )
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            val isPasswordMismatch = confirmPassword.isNotBlank() && confirmPassword != password
            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = { Text("Confirm Password *") },
                leadingIcon = { Icon(Icons.Default.LockReset, contentDescription = null) },
                isError = isPasswordMismatch,
                supportingText = if (isPasswordMismatch) { { Text("Passwords do not match", color = MaterialTheme.colorScheme.error) } } else null,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(4.dp))

            // --- Document Upload Section ---
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.UploadFile,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Upload Brand / Business Licence Proof *",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }

                    Text(
                        text = "Supported Formats: PDF, JPG, PNG (Mandatory before account creation)",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (selectedFileUri == null) {
                        OutlinedButton(
                            onClick = {
                                filePickerLauncher.launch("*/*")
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.AttachFile, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Select Document")
                        }
                    } else {
                        // Display selected document info with option to remove or replace
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = selectedFileName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = "Type: ${selectedFileName.substringAfterLast('.', "").uppercase()}",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                                    )
                                }

                                Row {
                                    IconButton(onClick = { filePickerLauncher.launch("*/*") }) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Replace Document",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    IconButton(onClick = {
                                        selectedFileUriString = null
                                        selectedFileName = ""
                                    }) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Remove Document",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // --- Confirmation Checkbox ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isConfirmed = !isConfirmed },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = isConfirmed,
                    onCheckedChange = { isConfirmed = it }
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "I confirm that I am an authorized representative of this brand or business and the information provided is genuine.",
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }

            // --- Error / Success Messages ---
            AnimatedVisibility(visible = errorMessage != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Text(
                        text = errorMessage ?: "",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            AnimatedVisibility(visible = successMessage != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
                ) {
                    Text(
                        text = successMessage ?: "",
                        color = Color(0xFF2E7D32),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // --- Create Account Button ---
            val isFormValid = fullName.isNotBlank() &&
                    companyName.isNotBlank() &&
                    (email.isNotBlank() || phone.isNotBlank()) &&
                    !isEmailInvalid &&
                    !isPhoneInvalid &&
                    password.isNotBlank() &&
                    password == confirmPassword &&
                    selectedFileUri != null &&
                    isConfirmed

            Button(
                onClick = {
                    if (email.isBlank() && phone.isBlank()) {
                        errorMessage = "Please provide at least one contact method: Email or Phone."
                        return@Button
                    }
                    if (email.isNotBlank() && isEmailInvalid) {
                        errorMessage = "Please enter a valid email address."
                        return@Button
                    }
                    if (phone.isNotBlank() && isPhoneInvalid) {
                        errorMessage = "Please enter a valid phone number."
                        return@Button
                    }
                    if (password != confirmPassword) {
                        errorMessage = "Passwords do not match."
                        return@Button
                    }
                    if (selectedFileUri == null) {
                        errorMessage = "Please upload brand/business licence proof document."
                        return@Button
                    }
                    if (!isConfirmed) {
                        errorMessage = "Please accept the authorization confirmation statement."
                        return@Button
                    }

                    isLoading = true
                    errorMessage = null

                    scope.launch {
                        try {
                            val filePart = FileUtils.prepareFilePart(context, "licence_document", selectedFileUri)
                            if (filePart == null) {
                                errorMessage = "Failed to read selected document."
                                isLoading = false
                                return@launch
                            }

                            val fullNamePart = FileUtils.createPartFromString(fullName.trim())
                            val companyNamePart = FileUtils.createPartFromString(companyName.trim())
                            val emailPart = if (email.isNotBlank()) FileUtils.createPartFromString(email.trim()) else null
                            val phonePart = if (phone.isNotBlank()) FileUtils.createPartFromString(phone.trim()) else null
                            val passwordPart = FileUtils.createPartFromString(password)
                            val confirmAcceptedPart = FileUtils.createPartFromString("true")

                            val response = RetrofitClient.apiService.signupManufacturer(
                                fullName = fullNamePart,
                                companyName = companyNamePart,
                                email = emailPart,
                                phone = phonePart,
                                password = passwordPart,
                                confirmationAccepted = confirmAcceptedPart,
                                licence_document = filePart
                            )

                            if (response.isSuccessful && response.body() != null) {
                                val body = response.body()!!
                                sessionManager.saveSession(body.access_token, body.user)
                                successMessage = "Registration Successful! Status: PENDING."
                                onSignupSuccess()
                            } else {
                                errorMessage = "Signup Failed: ${response.errorBody()?.string() ?: response.message()}"
                            }
                        } catch (e: Exception) {
                            errorMessage = "Connection Failed: ${e.message}\nEnsure backend server is running on port 5000."
                        } finally {
                            isLoading = false
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                enabled = isFormValid && !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Submitting Application...")
                } else {
                    Text("Create Account", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Already have a Manufacturer account? ", fontSize = 13.sp)
                Text(
                    text = "Log In",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable { onNavigateToLogin() }
                )
            }
        }
    }
}

package com.example.genuinecheck

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.genuinecheck.data.db.AppDatabase
import com.example.genuinecheck.data.db.ScanHistoryEntity
import com.example.genuinecheck.ui.components.LightBeamScannerView
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.launch

// --- GC1 ORIGINAL HOME SCREEN ---
@Composable
fun HomeScreen(
    onNavigateToManufacturerPortal: () -> Unit,
    onNavigateToScan: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F6F9))
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // GenuineCheck Shield Badge
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFFE8F5E9),
            border = BorderStroke(1.dp, Color(0xFFA5D6A7))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF2E7D32),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "GENUINECHECK SHIELD",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E7D32),
                    letterSpacing = 0.5.sp
                )
            }
        }

        // Headline & Subtitle
        Text(
            text = "Stop Fake Products Before You Buy",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1F2937),
            lineHeight = 30.sp
        )

        Text(
            text = "Verify brand seals, generate category-based QR & barcodes, and track scan authenticity with location logs",
            fontSize = 13.sp,
            color = Color(0xFF6B7280),
            lineHeight = 18.sp
        )

        // Action Buttons Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onNavigateToScan,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.QrCodeScanner,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Scan Now", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }

            OutlinedButton(
                onClick = onNavigateToManufacturerPortal,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFF2E7D32))
            ) {
                Icon(
                    imageVector = Icons.Default.Business,
                    contentDescription = null,
                    tint = Color(0xFF2E7D32),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Brand Portal", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF2E7D32))
            }
        }

        // Section 1: Counterfeit & Scam Impact
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Counterfeit & Scam Impact (Market Estimates)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF374151)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Online Market Card
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Online Market", fontSize = 11.sp, color = Color(0xFF8D6E63))
                            Text("~25-30%", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE65100))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Fake listings, lookalike sellers & unverified packaging",
                                fontSize = 10.sp,
                                color = Color(0xFF6D4C41),
                                lineHeight = 14.sp
                            )
                        }
                    }

                    // Offline Market Card
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Offline Market", fontSize = 11.sp, color = Color(0xFF8D6E63))
                            Text("~15-22%", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD84315))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Counterfeit tags, duplicate batches & local retail scams",
                                fontSize = 10.sp,
                                color = Color(0xFF6D4C41),
                                lineHeight = 14.sp
                            )
                        }
                    }
                }
            }
        }

        // Section 2: How to Use GenuineCheck
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "How to Use GenuineCheck",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF374151)
                )

                // Step 1
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFE8F5E9),
                        modifier = Modifier.size(28.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("1", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF2E7D32))
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Register & Generate Seal (Brand Tab)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(
                            "Enter Brand Name, Product Name, upload Licence Photo, pick Category, and export QR/Barcode as PNG or PDF.",
                            fontSize = 11.sp,
                            color = Color(0xFF6B7280),
                            lineHeight = 15.sp
                        )
                    }
                }

                HorizontalDivider(color = Color(0xFFF3F4F6))

                // Step 2
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFE8F5E9),
                        modifier = Modifier.size(28.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("2", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF2E7D32))
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Scan With Light-Beam Sensor (Scan Tab)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(
                            "Point camera at QR or barcode seal for instant cryptographic verification.",
                            fontSize = 11.sp,
                            color = Color(0xFF6B7280),
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }
    }
}

// --- GC1 ORIGINAL REGISTER PRODUCT SCREEN ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterProductScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val sessionManager = remember { SessionManager(context) }
    val db = remember { AppDatabase.getDatabase(context) }

    var selectedPreset by remember { mutableStateOf("Luxury Watch") }
    var name by remember { mutableStateOf("") }
    var brand by remember { mutableStateOf(sessionManager.getCompanyName() ?: "") }
    var category by remember { mutableStateOf("Luxury Goods") }
    var expandedCategory by remember { mutableStateOf(false) }
    val categories = listOf("Luxury Goods", "Electronics", "Food & Beverages", "Apparel & Shoes", "Pharmaceuticals", "Cosmetics")

    var selectedSealFormat by remember { mutableStateOf("QR Code") }
    var description by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }
    var countryOfOrigin by remember { mutableStateOf("India") }
    var manufacturingDate by remember { mutableStateOf("2026-03-01") }

    var resultText by remember { mutableStateOf("") }
    var generatedCode by remember { mutableStateOf("") }
    var generatedSignature by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Register New Product", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Preset Chips Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Presets:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                Spacer(modifier = Modifier.width(8.dp))

                listOf("Luxury Watch", "Organic Honey", "Sport Shoes").forEach { preset ->
                    val isSelected = selectedPreset == preset
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            selectedPreset = preset
                            name = preset
                        },
                        label = { Text(preset, fontSize = 11.sp) },
                        modifier = Modifier.padding(end = 6.dp)
                    )
                }
            }

            Text("Enter Product Details", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Product Name *") },
                placeholder = { Text("Enter product name") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            )

            // Category Dropdown
            ExposedDropdownMenuBox(
                expanded = expandedCategory,
                onExpandedChange = { expandedCategory = !expandedCategory }
            ) {
                OutlinedTextField(
                    value = category,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Category *") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCategory) },
                    modifier = Modifier
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )
                ExposedDropdownMenu(
                    expanded = expandedCategory,
                    onDismissRequest = { expandedCategory = false }
                ) {
                    categories.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat) },
                            onClick = {
                                category = cat
                                expandedCategory = false
                            }
                        )
                    }
                }
            }

            // Seal Format Choice
            Text("Seal Format", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF374151))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("QR Code", "Barcode", "Bulk (QS + Barcode)").forEach { fmt ->
                    FilterChip(
                        selected = selectedSealFormat == fmt,
                        onClick = { selectedSealFormat = fmt },
                        label = { Text(fmt, fontSize = 11.sp) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Product Description") },
                placeholder = { Text("Enter product description...") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text("Price ($) *") },
                    placeholder = { Text("Enter price") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                )
                OutlinedTextField(
                    value = quantity,
                    onValueChange = { quantity = it },
                    label = { Text("Quantity (Pieces) *") },
                    placeholder = { Text("e.g. 10 or 50") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = countryOfOrigin,
                    onValueChange = { countryOfOrigin = it },
                    label = { Text("Country of Origin") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                )
                OutlinedTextField(
                    value = manufacturingDate,
                    onValueChange = { manufacturingDate = it },
                    label = { Text("Manufacturing Date") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    if (name.isBlank()) {
                        resultText = "Please fill all required fields (*)"
                        return@Button
                    }
                    isLoading = true
                    scope.launch {
                        try {
                            val request = ProductRegisterRequest(name, brand, category, "", description, "BATCH-2026-X", manufacturingDate)
                            val authHeader = sessionManager.getAuthHeader()
                            val response = RetrofitClient.apiService.registerProduct(request, authHeader)
                            if (response.isSuccessful && (response.body()?.status == "success")) {
                                val body = response.body()!!
                                generatedCode = body.unique_code ?: ""
                                generatedSignature = body.signature ?: ""
                                resultText = "Product Registered Successfully!"

                                // Save to Room DB & Brand History
                                val productEntity = com.example.genuinecheck.data.db.ProductEntity(
                                    id = body.product_id ?: java.util.UUID.randomUUID().toString(),
                                    uniqueCode = generatedCode,
                                    signature = generatedSignature,
                                    name = name,
                                    brand = brand,
                                    category = category,
                                    sealFormat = selectedSealFormat,
                                    description = description,
                                    price = price,
                                    quantity = quantity,
                                    countryOfOrigin = countryOfOrigin,
                                    manufacturingDate = manufacturingDate
                                )
                                db.productDao().insertProduct(productEntity)

                                db.scanHistoryDao().insertHistory(
                                    ScanHistoryEntity(
                                        productName = name,
                                        brandName = brand,
                                        uniqueCode = generatedCode,
                                        status = "VERIFIED",
                                        isBrandRegistration = true
                                    )
                                )
                            } else {
                                resultText = "Server Error (${response.code()}): ${response.errorBody()?.string() ?: response.message()}"
                            }
                        } catch (e: Exception) {
                            resultText = "Connection Failed: ${e.message}\nMake sure FastAPI backend is running!"
                        } finally {
                            isLoading = false
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                enabled = !isLoading
            ) {
                Text(if (isLoading) "Generating Code..." else "Generate Authenticity Code", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }

            if (resultText.isNotBlank()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (generatedCode.isNotBlank()) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = resultText, fontWeight = FontWeight.Bold, color = if (generatedCode.isNotBlank()) Color(0xFF2E7D32) else Color(0xFFC62828))
                        if (generatedCode.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Unique Code: $generatedCode", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("HMAC Signature: $generatedSignature", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}

// --- GC1 ORIGINAL CONSUMER SCAN SCREEN ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanProductScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val db = remember { AppDatabase.getDatabase(context) }
    val scope = rememberCoroutineScope()

    var showCameraView by remember { mutableStateOf(false) }
    var uniqueCode by remember { mutableStateOf("") }
    var signature by remember { mutableStateOf("") }
    var verificationResult by remember { mutableStateOf("") }
    var resultColor by remember { mutableStateOf(Color.Black) }
    var productDetails by remember { mutableStateOf<Map<String, Any?>?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            showCameraView = true
        } else {
            verificationResult = "Camera permission denied."
            resultColor = Color.Red
        }
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val inputImage = InputImage.fromFilePath(context, uri)
                val scanner = BarcodeScanning.getClient()
                scanner.process(inputImage)
                    .addOnSuccessListener { barcodes ->
                        if (barcodes.isNotEmpty()) {
                            val code = barcodes[0].rawValue ?: ""
                            uniqueCode = code
                            verificationResult = "Decoded Code: $code from image."
                        } else {
                            verificationResult = "No QR/Barcode found in selected image."
                            resultColor = Color.Red
                        }
                    }
                    .addOnFailureListener {
                        verificationResult = "Failed to decode image: ${it.message}"
                        resultColor = Color.Red
                    }
            } catch (_: Exception) {
                verificationResult = "Error loading image."
                resultColor = Color.Red
            }
        }
    }

    if (showCameraView) {
        Box(modifier = Modifier.fillMaxSize()) {
            LightBeamScannerView(
                onBarcodeDetected = { scannedCode ->
                    uniqueCode = scannedCode
                    showCameraView = false

                    // Auto verify scanned code
                    scope.launch {
                        val dbProduct = db.productDao().getProductByCode(scannedCode)
                        if (dbProduct != null) {
                            verificationResult = "GENUINE PRODUCT VERIFIED (ROOM DB)"
                            resultColor = Color(0xFF2E7D32)
                            productDetails = mapOf(
                                "name" to dbProduct.name,
                                "brand" to dbProduct.brand,
                                "category" to dbProduct.category,
                                "batch_number" to dbProduct.batchNumber
                            )
                            db.scanHistoryDao().insertHistory(
                                ScanHistoryEntity(
                                    productName = dbProduct.name,
                                    brandName = dbProduct.brand,
                                    uniqueCode = scannedCode,
                                    status = "VERIFIED",
                                    isBrandRegistration = false
                                )
                            )
                        } else {
                            // Check backend
                            try {
                                val request = ScanRequest(scannedCode, "")
                                val response = RetrofitClient.apiService.scanProduct(request)
                                if (response.isSuccessful && response.body() != null) {
                                    val body = response.body()!!
                                    verificationResult = body.message ?: "Scanned Product Checked"
                                    resultColor = if (body.verification == "AUTHENTIC") Color(0xFF2E7D32) else Color.Red
                                    productDetails = body.product

                                    db.scanHistoryDao().insertHistory(
                                        ScanHistoryEntity(
                                            productName = body.product?.get("name")?.toString() ?: "Scanned Product",
                                            brandName = body.product?.get("brand")?.toString() ?: "Brand",
                                            uniqueCode = scannedCode,
                                            status = body.verification ?: "SUSPICIOUS",
                                            isBrandRegistration = false
                                        )
                                    )
                                }
                            } catch (_: Exception) {
                                verificationResult = "Scanned Code: $scannedCode (Offline)"
                            }
                        }
                    }
                }
            )

            IconButton(
                onClick = { showCameraView = false },
                modifier = Modifier
                    .padding(16.dp)
                    .align(Alignment.TopStart)
                    .background(Color.Black.copy(alpha = 0.6f), CircleShape)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Close Scanner", tint = Color.White)
            }
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Scan & Verify Product", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(imageVector = Icons.Default.QrCodeScanner, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Scan Product QR / Barcode Seal", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("Align code within light-beam scanner or upload label image", fontSize = 12.sp, color = Color.Gray, textAlign = TextAlign.Center)

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                                    showCameraView = true
                                } else {
                                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                        ) {
                            Text("Open Camera")
                        }

                        OutlinedButton(
                            onClick = {
                                imagePickerLauncher.launch("image/*")
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Upload Image")
                        }
                    }
                }
            }

            Text("Or Enter Credentials Manually", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.Gray)

            OutlinedTextField(
                value = uniqueCode,
                onValueChange = { uniqueCode = it },
                label = { Text("Unique Code") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            )

            OutlinedTextField(
                value = signature,
                onValueChange = { signature = it },
                label = { Text("HMAC Signature") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            )

            Button(
                onClick = {
                    if (uniqueCode.isBlank()) {
                        verificationResult = "Please enter Unique Code"
                        resultColor = Color.Red
                        productDetails = null
                        return@Button
                    }
                    isLoading = true
                    scope.launch {
                        try {
                            val dbProduct = db.productDao().getProductByCode(uniqueCode)
                            if (dbProduct != null) {
                                verificationResult = "GENUINE PRODUCT VERIFIED"
                                resultColor = Color(0xFF2E7D32)
                                productDetails = mapOf(
                                    "name" to dbProduct.name,
                                    "brand" to dbProduct.brand,
                                    "category" to dbProduct.category,
                                    "batch_number" to dbProduct.batchNumber
                                )
                                db.scanHistoryDao().insertHistory(
                                    ScanHistoryEntity(
                                        productName = dbProduct.name,
                                        brandName = dbProduct.brand,
                                        uniqueCode = uniqueCode,
                                        status = "VERIFIED",
                                        isBrandRegistration = false
                                    )
                                )
                            } else {
                                val request = ScanRequest(uniqueCode, signature)
                                val response = RetrofitClient.apiService.scanProduct(request)
                                if (response.isSuccessful && response.body() != null) {
                                    val body = response.body()!!
                                    when (body.verification) {
                                        "AUTHENTIC" -> {
                                            verificationResult = "GENUINE PRODUCT VERIFIED"
                                            resultColor = Color(0xFF2E7D32)
                                            productDetails = body.product
                                        }
                                        "COUNTERFEIT" -> {
                                            verificationResult = "WARNING: COUNTERFEIT DETECTED!"
                                            resultColor = Color.Red
                                            productDetails = null
                                        }
                                        else -> {
                                            verificationResult = "INACTIVE OR UNKNOWN PRODUCT"
                                            resultColor = Color(0xFFE65100)
                                            productDetails = null
                                        }
                                    }
                                } else {
                                    verificationResult = "Server Error: ${response.message()}"
                                    resultColor = Color.Red
                                    productDetails = null
                                }
                            }
                        } catch (e: Exception) {
                            verificationResult = "Connection Failed: ${e.message}\nCheck server connection."
                            resultColor = Color.Red
                            productDetails = null
                        } finally {
                            isLoading = false
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                enabled = !isLoading
            ) {
                Text(if (isLoading) "Verifying..." else "Verify Authenticity", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }

            if (verificationResult.isNotBlank()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = resultColor.copy(alpha = 0.1f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (resultColor == Color(0xFF2E7D32)) Icons.Default.Check else Icons.Default.Info,
                                contentDescription = null,
                                tint = resultColor
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = verificationResult,
                                color = resultColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }

                        if (productDetails != null) {
                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider(color = resultColor.copy(alpha = 0.3f))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Product Name: ${productDetails?.get("name") ?: "N/A"}", fontSize = 14.sp)
                            Text("Brand: ${productDetails?.get("brand") ?: "N/A"}", fontSize = 14.sp)
                            Text("Category: ${productDetails?.get("category") ?: "N/A"}", fontSize = 14.sp)
                            Text("Batch: ${productDetails?.get("batch_number") ?: "N/A"}", fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}

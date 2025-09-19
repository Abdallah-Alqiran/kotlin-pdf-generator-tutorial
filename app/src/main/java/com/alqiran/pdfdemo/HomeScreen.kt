package com.alqiran.pdfdemo

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri

@Composable
fun HomeScreen(modifier: Modifier = Modifier) {

    var userName by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var universityName by remember { mutableStateOf("") }
    var yearOfStudy by remember { mutableStateOf("") }

    val context = LocalContext.current
    var uriValue: String? by remember { mutableStateOf(null) }

    val createDocumentLauncher = rememberLauncherForActivityResult(contract = ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        uri?.let {
            val success = generatePDf(userName, age, universityName, yearOfStudy, context, uri)
            if (success) {
                uriValue = uri.toString()
            } else {
                Log.e("Error", "Failed to generate pdf")
            }
        }
    }

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text("Enter Your Details", textAlign = TextAlign.Center)

        Box(Modifier.height(12.dp))
        CustomOutlinedTextFieldWidget(
            text = userName,
            onValueChange = {userName  = it},
            label = "User Name",
        )
        CustomOutlinedTextFieldWidget(
            text = age,
            onValueChange = {age  = it},
            label = "Age",
            keyboardType = KeyboardType.Number
        )
        CustomOutlinedTextFieldWidget(
            text = universityName,
            onValueChange = {universityName  = it},
            label = "University Name",
        )
        CustomOutlinedTextFieldWidget(
            text = yearOfStudy,
            onValueChange = {yearOfStudy  = it},
            label = "Year of Study",
        )
        Box(Modifier.height(12.dp))

        Button(
            onClick = {
                createDocumentLauncher.launch("user card ${System.currentTimeMillis()}.pdf")
            }
        ) {
            Text("Save PDF")
        }

        Button(
            onClick = {
                if (uriValue != null) {
                    openPdf(uriValue!!.toUri(), context)
                } else {
                    createDocumentLauncher.launch("user card ${System.currentTimeMillis()}.pdf")
                }
            }
        ) {
            Text("Show PDF")
        }
    }
}

@Composable
fun CustomOutlinedTextFieldWidget(text: String, onValueChange: (String) -> Unit, label: String, keyboardType: KeyboardType = KeyboardType.Unspecified) {
    OutlinedTextField(
        value = text,
        onValueChange = onValueChange,
        label = {
            Text(label)
        },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType)
    )
}


fun openPdf(uri: Uri, context: Context) {
    val openIntent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, "application/pdf")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    try {
        context.startActivity(openIntent)
    } catch (e: Exception) {
        Log.e("Error", e.toString())
    }
}
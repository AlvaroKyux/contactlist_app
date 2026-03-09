package com.example.contactos_app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.contactos_app.data.entity.Contact
import com.example.contactos_app.ui.theme.*
import com.example.contactos_app.viewmodel.ContactViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactFormScreen(
    contactId: Int?,
    viewModel: ContactViewModel,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val isEditing = contactId != null

    LaunchedEffect(contactId) {
        if (contactId != null) viewModel.loadContact(contactId)
        else viewModel.clearSelectedContact()
    }

    val selectedContact by viewModel.selectedContact.collectAsState()

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }

    var nameError by remember { mutableStateOf("") }
    var phoneError by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf("") }

    // Precargar datos al editar
    LaunchedEffect(selectedContact) {
        if (isEditing && selectedContact != null) {
            name = selectedContact!!.name
            phone = selectedContact!!.phone
            email = selectedContact!!.email
        }
    }

    fun validate(): Boolean {
        var valid = true

        // Nombre: obligatorio, máximo 20 caracteres
        nameError = when {
            name.isBlank()   -> { valid = false; "El nombre es obligatorio" }
            name.length > 20 -> { valid = false; "Máximo 20 caracteres" }
            else             -> ""
        }

        // Teléfono: obligatorio, solo números, máximo 10 dígitos
        phoneError = when {
            phone.isBlank()   -> { valid = false; "El teléfono es obligatorio" }
            phone.length < 10 -> { valid = false; "El teléfono debe tener 10 dígitos" }
            else              -> ""
        }

        // Correo: opcional pero con validación de formato si se ingresó
        emailError = if (email.isNotBlank() &&
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
        ) {
            valid = false; "Correo electrónico no válido"
        } else ""

        return valid
    }

    fun save() {
        if (!validate()) return
        if (isEditing && selectedContact != null) {
            viewModel.updateContact(
                selectedContact!!.copy(
                    name = name.trim(),
                    phone = phone.trim(),
                    email = email.trim()
                )
            )
        } else {
            viewModel.insertContact(
                Contact(name = name.trim(), phone = phone.trim(), email = email.trim())
            )
        }
        onSaved()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEditing) "Editar Contacto" else "Nuevo Contacto",
                        color = OnPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Regresar", tint = OnPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryBlue)
            )
        },
        containerColor = BackgroundLight
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = if (isEditing) "Actualiza los datos del contacto"
                       else "Completa los datos del nuevo contacto",
                color = TextSecondary,
                fontSize = 14.sp
            )

            // ── Campo Nombre (máx. 20 caracteres) ──────────────
            FormField(
                value = name,
                onValueChange = {
                    if (it.length <= 20) { name = it; nameError = "" }
                },
                label = "Nombre completo *",
                icon = Icons.Default.Person,
                errorMessage = nameError,
                supportingText = "${name.length}/20"
            )

            // ── Campo Teléfono (solo números, máx. 10 dígitos) ─
            FormField(
                value = phone,
                onValueChange = {
                    // Solo acepta dígitos y máximo 10
                    val digits = it.filter { c -> c.isDigit() }
                    if (digits.length <= 10) { phone = digits; phoneError = "" }
                },
                label = "Teléfono * (10 dígitos)",
                icon = Icons.Default.Phone,
                keyboardType = KeyboardType.Number,
                errorMessage = phoneError,
                supportingText = "${phone.length}/10"
            )

            // ── Campo Correo electrónico ─────────────────────────
            Column {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; emailError = "" },
                    label = { Text("Correo electrónico") },
                    leadingIcon = {
                        Icon(Icons.Default.Email, contentDescription = null, tint = PrimaryBlue)
                    },
                    isError = emailError.isNotEmpty(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryBlue,
                        unfocusedBorderColor = DividerColor,
                        errorBorderColor = MaterialTheme.colorScheme.error
                    ),
                    singleLine = true
                )
                // Botón de validar correo
                if (email.isNotBlank()) {
                    val isValidEmail = android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 4.dp, top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                emailError = if (isValidEmail) "" else "Correo electrónico no válido"
                            },
                            modifier = Modifier.height(34.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryBlue),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                        ) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Validar correo", fontSize = 12.sp)
                        }
                        if (emailError.isEmpty() && isValidEmail) {
                            Spacer(Modifier.width(8.dp))
                            Text("✓ Correo válido", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
                if (emailError.isNotEmpty()) {
                    Text(
                        text = emailError,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(start = 16.dp, top = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = { save() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Guardar Contacto", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

@Composable
fun FormField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text,
    errorMessage: String = "",
    supportingText: String = ""
) {
    Column {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            leadingIcon = { Icon(icon, contentDescription = null, tint = PrimaryBlue) },
            isError = errorMessage.isNotEmpty(),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PrimaryBlue,
                unfocusedBorderColor = DividerColor,
                errorBorderColor = MaterialTheme.colorScheme.error
            ),
            singleLine = true
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp
            )
            Text(
                text = supportingText,
                color = TextSecondary,
                fontSize = 11.sp
            )
        }
    }
}

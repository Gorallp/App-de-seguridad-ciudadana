package com.app.seguridad

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.app.seguridad.ui.theme.AppSeguridadCiudadanaTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.launch
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import android.annotation.SuppressLint
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.CarCrash
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppSeguridadCiudadanaTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    // Iniciamos el Director de Tránsito en lugar de una pantalla estática
                    AppNavegacion(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

// --- 1. EL DIRECTOR DE TRÁNSITO ---
@Composable
fun AppNavegacion(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    // startDestination = "login" significa que la app SIEMPRE arranca ahí
    NavHost(navController = navController, startDestination = "login", modifier = modifier) {

        composable("login") {
            PantallaLogin(navController = navController)
        }

        composable("dashboard") {
            PantallaDashboard(navController = navController)
        }
        composable("registro") {
            PantallaRegistro(navController = navController)
        }
        composable("historial") {
            PantallaHistorial(navController = navController)
        }
        composable("reporte_ia") {
            PantallaReporteIA(navController = navController)
        }
        composable("admin") {
            PantallaAdmin(navController = navController)
        }
        // Ruta dinámica que recibe el tipo de incidente
        composable("formulario/{tipo}") { backStackEntry ->
            val tipoRecibido = backStackEntry.arguments?.getString("tipo") ?: "general"
            PantallaFormulario(navController = navController, tipoIncidente = tipoRecibido)
        }
    }
}

// --- 2. PANTALLA DE LOGIN ---
@Composable
fun PantallaLogin(navController: NavController, modifier: Modifier = Modifier) {
    val contexto = LocalContext.current
    val auth = Firebase.auth

    var correo by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var contrasenaVisible by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // --- 1. LOGO INSTITUCIONAL DE ALTO SELVA ALEGRE ---
        Image(
            painter = painterResource(id = contexto.resources.getIdentifier("logo_asa", "drawable", contexto.packageName)),
            contentDescription = "Logo Municipalidad ASA",
            modifier = Modifier.fillMaxWidth()
                .height(140.dp)
                .padding(bottom = 16.dp)
        )

        Text(
            text = "Seguridad Ciudadana A.S.A",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF2E7D32) // Verde Seguridad
        )
        Text(
            text = "Central de Seguridad Ciudadana",
            fontSize = 14.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        // --- 2. CAMPO CORREO CON ÍCONO ---
        OutlinedTextField(
            value = correo,
            onValueChange = { correo = it },
            label = { Text("Correo Electrónico") },
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email", tint = Color(0xFF2E7D32)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp) // Bordes curvos modernos
        )

        Spacer(modifier = Modifier.height(16.dp))

        // --- 3. CAMPO CONTRASEÑA CON ÍCONO Y OJO OCULTAR/VER ---
        OutlinedTextField(
            value = contrasena,
            onValueChange = { contrasena = it },
            label = { Text("Contraseña") },
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Password", tint = Color(0xFF2E7D32)) },
            trailingIcon = {
                val imagenOjo = if (contrasenaVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff
                IconButton(onClick = { contrasenaVisible = !contrasenaVisible }) {
                    Icon(imagenOjo, contentDescription = "Cambiar visibilidad", tint = Color.Gray)
                }
            },
            visualTransformation = if (contrasenaVisible) androidx.compose.ui.text.input.VisualTransformation.None else PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        // --- 4. BOTÓN PRINCIPAL ESTILIZADO ---
        Button(
            onClick = {
                if (correo.isNotEmpty() && contrasena.isNotEmpty()) {
                    auth.signInWithEmailAndPassword(correo, contrasena)
                        .addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                Toast.makeText(contexto, "¡Acceso Autorizado!", Toast.LENGTH_SHORT).show()
                                if (correo.lowercase().trim() == "admin@asa.gob.pe") {
                                    navController.navigate("admin") { popUpTo("login") { inclusive = true } }
                                } else {
                                    navController.navigate("dashboard") { popUpTo("login") { inclusive = true } }
                                }
                            } else {
                                Toast.makeText(contexto, "Error: Datos incorrectos", Toast.LENGTH_LONG).show()
                            }
                        }
                } else {
                    Toast.makeText(contexto, "Por favor ingresa tus datos", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Iniciar Sesión", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(24.dp))

        TextButton(onClick = { navController.navigate("registro") }) {
            Text("¿No tienes cuenta? Regístrate aquí", color = Color(0xFF1B5E20), fontWeight = FontWeight.Medium)
        }
    }
}

// --- 3. PANTALLA DEL DASHBOARD (LÓGICA INTACTA + DISEÑO PREMIUM) ---
@Composable
fun PantallaDashboard(navController: NavController, modifier: Modifier = Modifier) {
    val contexto = LocalContext.current
    val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current
    val db = Firebase.firestore

    // 1. Preparamos el motor de GPS de Google (TU LÓGICA ORIGINAL)
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(contexto) }
    var permisosConcedidos by remember { mutableStateOf(false) }

    // 2. Creamos el lanzador de la ventanita de permisos (TU LÓGICA ORIGINAL)
    val lanzadorPermisos = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permisos ->
        permisosConcedidos = permisos[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permisos[Manifest.permission.ACCESS_COARSE_LOCATION] == true
    }

    // 3. Verificamos permisos al iniciar (TU LÓGICA ORIGINAL)
    LaunchedEffect(Unit) {
        val tienePermisoFino = ContextCompat.checkSelfPermission(contexto, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (!tienePermisoFino) {
            lanzadorPermisos.launch(arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ))
        } else {
            permisosConcedidos = true
        }
    }

    // 4. Función de enviar alerta SOS a Firebase con GPS (TU LÓGICA ORIGINAL INTACTA)
    fun enviarAlerta(tipo: String, esSos: Boolean) {
        fun guardarEnFirebase(latitud: Double?, longitud: Double?) {
            val usuarioActual = Firebase.auth.currentUser?.uid ?: "desconocido"

            val incidente = hashMapOf(
                "id_usuario" to usuarioActual,
                "tipo_emergencia" to tipo,
                "es_sos" to esSos,
                "distrito" to "Alto Selva Alegre",
                "estado_atencion" to "pendiente",
                "latitud" to latitud,
                "longitud" to longitud
            )
            db.collection("incidentes")
                .add(incidente)
                .addOnSuccessListener {
                    Toast.makeText(contexto, "Reporte enviado a Serenazgo A.S.A.", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener {
                    Toast.makeText(contexto, "Error de conexión", Toast.LENGTH_SHORT).show()
                }
        }

        if (permisosConcedidos) {
            try {
                fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                    if (location != null) {
                        guardarEnFirebase(location.latitude, location.longitude)
                    } else {
                        guardarEnFirebase(null, null)
                        Toast.makeText(contexto, "GPS buscando... Alerta enviada sin ubicación.", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: SecurityException) {
                guardarEnFirebase(null, null)
            }
        } else {
            guardarEnFirebase(null, null)
            Toast.makeText(contexto, "Alerta enviada (Sin GPS por falta de permisos)", Toast.LENGTH_SHORT).show()
        }
    }

    // --- NUEVA INTERFAZ GRÁFICA (UI PREMIUM) ---
    Column(
        modifier = modifier.fillMaxSize().background(Color(0xFFF5F5F5)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Cabecera institucional
        Row(
            modifier = Modifier.fillMaxWidth().background(Color(0xFF2E7D32)).padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Central de Alertas", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("Vecino Vigilante A.S.A.", color = Color(0xFFA5D6A7), fontSize = 14.sp)
            }
            Row {
                // Conservamos tu botón de MIS REPORTES
                TextButton(onClick = { navController.navigate("historial") }) {
                    Text("MIS REPORTES", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                TextButton(onClick = {
                    Firebase.auth.signOut()
                    navController.navigate("login") { popUpTo("dashboard") { inclusive = true } }
                }) {
                    Text("SALIR", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text("Presione en caso de emergencia extrema", color = Color.Gray, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(16.dp))

        // BOTÓN SOS GIGANTE (Conectado a tu lógica original)
        Button(
            onClick = { enviarAlerta("emergencia_sos", true) },
            modifier = Modifier.size(160.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp, pressedElevation = 2.dp)
        ) {
            Text("SOS", color = Color.White, fontSize = 42.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(32.dp))
        Text("Reportar incidente específico", fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.align(Alignment.Start).padding(start = 24.dp))
        Spacer(modifier = Modifier.height(16.dp))

        // Botón Inteligencia Artificial
        Button(
            onClick = { navController.navigate("reporte_ia") },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).height(55.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
        ) {
            Icon(Icons.Default.SmartToy, contentDescription = "IA", tint = Color.White, modifier = Modifier.padding(end = 8.dp))
            Text("Reporte Detallado con IA", color = Color.White, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Botón DataCrim
        Button(
            onClick = { uriHandler.openUri("https://datacrim.inei.gob.pe/ciudadano/") },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).height(55.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF57C00)),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
        ) {
            Icon(Icons.Default.Map, contentDescription = "Mapa", tint = Color.White, modifier = Modifier.padding(end = 8.dp))
            Text("Ver Zonas de Riesgo", color = Color.White, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // GRID DE TARJETAS PREMIUM
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            CardIncidente("Robo Vehicular", Icons.Default.DirectionsCar, Modifier.weight(1f)) {
                navController.navigate("formulario/robo_vehicular")
            }
            CardIncidente("Incendio", Icons.Default.LocalFireDepartment, Modifier.weight(1f)) {
                navController.navigate("formulario/incendio")
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            CardIncidente("Sospechoso", Icons.Default.Warning, Modifier.weight(1f)) {
                navController.navigate("formulario/actividad_sospechosa")
            }
            CardIncidente("Accidente", Icons.Default.CarCrash, Modifier.weight(1f)) {
                navController.navigate("formulario/accidente_transito")
            }
        }
    }
}

// --- NUEVO COMPONENTE DE DISEÑO: TARJETA DE INCIDENTE ---
// Reemplaza a tu antigua función BotónIncidente
@Composable
fun CardIncidente(titulo: String, icono: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier
            .height(100.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(imageVector = icono, contentDescription = titulo, tint = Color(0xFF1565C0), modifier = Modifier.size(36.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = titulo, fontWeight = FontWeight.Bold, color = Color.DarkGray, fontSize = 13.sp, textAlign = TextAlign.Center)
        }
    }
}
@Composable
fun PantallaRegistro(navController: NavController, modifier: Modifier = Modifier) {
    val contexto = LocalContext.current
    val auth = Firebase.auth
    val db = Firebase.firestore

    var nombre by remember { mutableStateOf("") }
    var dni by remember { mutableStateOf("") }
    var celular by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Registro de Vecino",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF2E7D32)
        )
        Text("Únete a la red de seguridad de A.S.A.", color = Color.Gray)

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre Completo") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(value = dni, onValueChange = { dni = it }, label = { Text("DNI") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(value = celular, onValueChange = { celular = it }, label = { Text("Número de Celular") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(value = correo, onValueChange = { correo = it }, label = { Text("Correo Electrónico") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(value = contrasena, onValueChange = { contrasena = it }, label = { Text("Contraseña (Min. 6 caracteres)") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), singleLine = true)

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (nombre.isNotEmpty() && dni.isNotEmpty() && correo.isNotEmpty() && contrasena.isNotEmpty()) {
                    auth.createUserWithEmailAndPassword(correo, contrasena)
                        .addOnSuccessListener { result ->
                            val userId = result.user?.uid ?: ""
                            val datosUsuario = hashMapOf(
                                "nombre" to nombre,
                                "dni" to dni,
                                "celular" to celular,
                                "correo" to correo
                            )
                            db.collection("usuarios").document(userId)
                                .set(datosUsuario)
                                .addOnSuccessListener {
                                    Toast.makeText(contexto, "¡Registro exitoso!", Toast.LENGTH_SHORT).show()
                                    navController.navigate("dashboard") {
                                        popUpTo("registro") { inclusive = true }
                                        popUpTo("login") { inclusive = true }
                                    }
                                }
                        }
                        .addOnFailureListener {
                            Toast.makeText(contexto, "Error al registrar: ${it.message}", Toast.LENGTH_LONG).show()
                        }
                } else {
                    Toast.makeText(contexto, "Por favor llena todos los campos", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
        ) {
            Text("Crear Cuenta", color = Color.White, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(onClick = { navController.navigate("login") }) {
            Text("¿Ya tienes cuenta? Inicia Sesión")
        }
    }
}
@Composable
fun PantallaHistorial(navController: NavController, modifier: Modifier = Modifier) {
    val db = Firebase.firestore
    val auth = Firebase.auth
    val usuarioActual = auth.currentUser?.uid

    // Lista para guardar los incidentes descargados
    var listaIncidentes by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }

    // Descargar los datos al abrir la pantalla
    LaunchedEffect(Unit) {
        if (usuarioActual != null) {
            db.collection("incidentes")
                .whereEqualTo("id_usuario", usuarioActual)
                .get()
                .addOnSuccessListener { documentos ->
                    val temporales = mutableListOf<Map<String, Any>>()
                    for (doc in documentos) {
                        temporales.add(doc.data)
                    }
                    listaIncidentes = temporales
                }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(16.dp)
    ) {
        // Botón de retroceso y Título
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { navController.popBackStack() }) {
                Text("< Volver", color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "Mis Reportes",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF333333)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (listaIncidentes.isEmpty()) {
            Text("Aún no has reportado ningún incidente.", color = Color.Gray)
        } else {
            // Generar una tarjeta por cada incidente
            listaIncidentes.forEach { incidente ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Tipo: ${incidente["tipo_emergencia"].toString().uppercase()}",
                            fontWeight = FontWeight.Bold
                        )
                        Text(text = "Estado: ${incidente["estado_atencion"]}")
                        Text(
                            text = if (incidente["es_sos"] == true) "Alerta: EMERGENCIA SOS" else "Alerta: Reporte Regular",
                            color = if (incidente["es_sos"] == true) Color.Red else Color.Gray
                        )
                    }
                }
            }
        }
    }
}
// --- 5. PANTALLA DE REPORTE CON INTELIGENCIA ARTIFICIAL ---
@Composable
fun PantallaReporteIA(navController: NavController, modifier: Modifier = Modifier) {
    val contexto = LocalContext.current
    val db = Firebase.firestore
    val auth = Firebase.auth
    val coroutineScope = rememberCoroutineScope() // Para procesos en segundo plano (IA)

    var descripcion by remember { mutableStateOf("") }
    var cargando by remember { mutableStateOf(false) }

    // ¡Aquí configuras a Gemini! Reemplaza con tu clave API real
    val generativeModel = remember {
        GenerativeModel(
            modelName = "gemini-3-flash-preview",
            apiKey = "AQ.Ab8RN6JSRvE5E9mKWpTtpMQ6jA3Med1puVQ9LNEcGgS49Cwt7Q" // <--- PEGA TU CLAVE AQUÍ
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            TextButton(onClick = { navController.popBackStack() }) {
                Text("< Volver", color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
            }
        }

        Text(
            text = "Reporte Inteligente",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF2E7D32)
        )
        Text(
            text = "Describe el incidente detalladamente. Nuestra IA analizará la prioridad automáticamente.",
            color = Color.Gray,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = descripcion,
            onValueChange = { descripcion = it },
            label = { Text("¿Qué está sucediendo?") },
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp),
            maxLines = 5
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (cargando) {
            CircularProgressIndicator(color = Color(0xFF2E7D32))
            Text("La IA está analizando tu reporte...", color = Color.Gray, modifier = Modifier.padding(top = 8.dp))
        } else {
            Button(
                onClick = {
                    if (descripcion.isNotEmpty()) {
                        cargando = true

                        // 1. Llamamos a la Inteligencia Artificial
                        coroutineScope.launch {
                            try {
                                val prompt = "Actúa como un experto en seguridad ciudadana de Serenazgo. Lee el siguiente reporte y clasifica el nivel de urgencia estrictamente como LEVE, MODERADO o GRAVE. Responde ÚNICAMENTE con una de esas tres palabras, sin puntos ni texto adicional. El reporte es: $descripcion"

                                val respuestaIA = generativeModel.generateContent(prompt)
                                val nivelUrgencia = respuestaIA.text?.trim() ?: "DESCONOCIDO"

                                // 2. Guardamos en Firebase junto con la decisión de la IA
                                val usuarioActual = auth.currentUser?.uid ?: "desconocido"
                                val incidente = hashMapOf(
                                    "id_usuario" to usuarioActual,
                                    "tipo_emergencia" to "reporte_ia",
                                    "descripcion" to descripcion,
                                    "nivel_urgencia" to nivelUrgencia, // <-- ¡El cerebro de la IA trabajando!
                                    "estado_atencion" to "pendiente",
                                    "distrito" to "Alto Selva Alegre"
                                )

                                db.collection("incidentes").add(incidente)
                                    .addOnSuccessListener {
                                        cargando = false
                                        Toast.makeText(contexto, "Reporte enviado como: $nivelUrgencia", Toast.LENGTH_LONG).show()
                                        navController.popBackStack() // Regresa al panel
                                    }
                                    .addOnFailureListener {
                                        cargando = false
                                        Toast.makeText(contexto, "Error al guardar", Toast.LENGTH_SHORT).show()
                                    }

                            } catch (e: Exception) {
                                cargando = false
                                // Esto imprimirá el error completo en la consola de abajo
                                println("======== ERROR DE GEMINI ========")
                                println(e.message)
                                println("=================================")
                                Toast.makeText(contexto, "Revisa la pestaña 'Run' o 'Logcat' abajo", Toast.LENGTH_LONG).show()
                            }
                        }
                    } else {
                        Toast.makeText(contexto, "Escribe una descripción primero", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
            ) {
                Text("Analizar y Enviar Reporte", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}
// --- 7. PANTALLA DE ADMINISTRADOR (SERENAZGO) ---
@Composable
fun PantallaAdmin(navController: NavController, modifier: Modifier = Modifier) {
    val db = Firebase.firestore
    val contexto = LocalContext.current
    // Guardaremos el ID del documento y sus datos
    var listaIncidentes by remember { mutableStateOf<List<Pair<String, Map<String, Any>>>>(emptyList()) }

    // Escuchamos la base de datos en tiempo real
    LaunchedEffect(Unit) {
        db.collection("incidentes")
            .addSnapshotListener { snapshots, error ->
                if (error != null || snapshots == null) return@addSnapshotListener

                val temporales = mutableListOf<Pair<String, Map<String, Any>>>()
                for (doc in snapshots) {
                    temporales.add(Pair(doc.id, doc.data))
                }
                listaIncidentes = temporales
            }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFECEFF1))
    ) {
        // Cabecera Admin
        Row(
            modifier = Modifier.fillMaxWidth().background(Color(0xFF37474F)).padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Central de Monitoreo", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("Modo Administrador - Serenazgo", color = Color.LightGray, fontSize = 14.sp)
            }
            TextButton(
                onClick = {
                    Firebase.auth.signOut()
                    navController.navigate("login") { popUpTo("admin") { inclusive = true } }
                }
            ) {
                Text("SALIR", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        // Lista de incidentes (con scroll por si hay muchos)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                // Habilitamos el scroll vertical nativo
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (listaIncidentes.isEmpty()) {
                Text("No hay emergencias reportadas.", color = Color.Gray)
            } else {
                listaIncidentes.forEach { (idDocumento, datos) ->
                    val estado = datos["estado_atencion"].toString()
                    val esUrgente = datos["es_sos"] == true || datos["nivel_urgencia"] == "GRAVE"

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(text = datos["tipo_emergencia"].toString().uppercase(), fontWeight = FontWeight.Bold, color = if (esUrgente) Color.Red else Color.Black)
                                Text(text = estado.uppercase(), color = if (estado == "pendiente") Color(0xFFF57C00) else Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(4.dp))

                            if (datos.containsKey("descripcion")) {
                                Text(text = "Detalle: ${datos["descripcion"]}", fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                            }
                            if (datos.containsKey("nivel_urgencia")) {
                                Text(text = "Clasificación IA: ${datos["nivel_urgencia"]}", fontWeight = FontWeight.Bold)
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Botones de acción para Serenazgo
                            if (estado == "pendiente") {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { db.collection("incidentes").document(idDocumento).update("estado_atencion", "en camino") },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0))
                                    ) { Text("Enviar Unidad") }

                                    Button(
                                        onClick = { db.collection("incidentes").document(idDocumento).update("estado_atencion", "atendido") },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                                    ) { Text("Marcar Atendido") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
// --- 8. PANTALLA DE FORMULARIO CON EVIDENCIA Y GPS ---
@SuppressLint("MissingPermission") // Android Studio pedirá validar permisos, esto le dice que ya los manejamos en el Dashboard
@Composable
fun PantallaFormulario(navController: NavController, tipoIncidente: String, modifier: Modifier = Modifier) {
    val contexto = LocalContext.current
    val db = Firebase.firestore
    val auth = Firebase.auth
    val coroutineScope = rememberCoroutineScope()

    // Motor de GPS de Google
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(contexto) }

    var descripcion by remember { mutableStateOf("") }
    var imagenUri by remember { mutableStateOf<Uri?>(null) }
    var cargando by remember { mutableStateOf(false) }

    // Lanzador para abrir la galería del celular
    val lanzadorGaleria = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        imagenUri = uri
    }

    Column(
        modifier = modifier.fillMaxSize().background(Color(0xFFF5F5F5)).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            TextButton(onClick = { navController.popBackStack() }) {
                Text("< Volver", color = Color(0xFF1565C0), fontWeight = FontWeight.Bold)
            }
        }

        Text(text = "Reportar: ${tipoIncidente.uppercase()}", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF333333))
        Text(text = "Por favor, brinda detalles y adjunta evidencia visual si es posible.", color = Color.Gray, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 8.dp))

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = descripcion,
            onValueChange = { descripcion = it },
            label = { Text("Describe la situación...") },
            modifier = Modifier.fillMaxWidth().height(120.dp),
            maxLines = 4
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Botón para seleccionar imagen
        Button(
            onClick = { lanzadorGaleria.launch("image/*") },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF455A64)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (imagenUri == null) "📷 Adjuntar Foto (Opcional)" else "✅ Foto Seleccionada")
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (cargando) {
            CircularProgressIndicator(color = Color(0xFF1565C0))
            Text("Subiendo evidencia y capturando GPS...", color = Color.Gray, modifier = Modifier.padding(top = 8.dp))
        } else {
            Button(
                onClick = {
                    if (descripcion.isNotEmpty()) {
                        cargando = true

                        // Capturamos la ubicación antes de subir la foto para optimizar tiempo
                        fusedLocationClient.lastLocation.addOnCompleteListener { task ->
                            val localizacion = task.result
                            val latitudCazada = localizacion?.latitude
                            val longitudCazada = localizacion?.longitude

                            coroutineScope.launch {
                                try {
                                    var urlImagenFinal = ""

                                    // Si el usuario seleccionó una imagen, la subimos a ImgBB
                                    if (imagenUri != null) {
                                        urlImagenFinal = withContext(Dispatchers.IO) {
                                            val inputStream = contexto.contentResolver.openInputStream(imagenUri!!)
                                            val bytes = inputStream?.readBytes()
                                            val imagenBase64 = Base64.encodeToString(bytes, Base64.DEFAULT)

                                            val cliente = OkHttpClient()
                                            val formBody = FormBody.Builder()
                                                .add("key", "e2bc983aa8e0831dbbdaf9fefa55e178")
                                                .add("image", imagenBase64)
                                                .build()

                                            val request = Request.Builder()
                                                .url("https://api.imgbb.com/1/upload")
                                                .post(formBody)
                                                .build()

                                            val respuesta = cliente.newCall(request).execute()
                                            if (respuesta.isSuccessful) {
                                                val jsonObject = JSONObject(respuesta.body!!.string())
                                                jsonObject.getJSONObject("data").getString("url")
                                            } else {
                                                ""
                                            }
                                        }
                                    }

                                    // Guardamos todo en Firestore (¡Ahora con Latitud y Longitud reales!)
                                    val usuarioActual = auth.currentUser?.uid ?: "desconocido"
                                    val incidente = hashMapOf(
                                        "id_usuario" to usuarioActual,
                                        "tipo_emergencia" to tipoIncidente,
                                        "descripcion" to descripcion,
                                        "url_evidencia" to urlImagenFinal,
                                        "estado_atencion" to "pendiente",
                                        "es_sos" to false,
                                        "distrito" to "Alto Selva Alegre",
                                        "latitud" to latitudCazada,   // <--- ¡Coordenada Y vinculada!
                                        "longitud" to longitudCazada   // <--- ¡Coordenada X vinculada!
                                    )

                                    db.collection("incidentes").add(incidente)
                                        .addOnSuccessListener {
                                            cargando = false
                                            Toast.makeText(contexto, "Reporte enviado con éxito", Toast.LENGTH_LONG).show()
                                            navController.popBackStack()
                                        }
                                } catch (e: Exception) {
                                    cargando = false
                                    Toast.makeText(contexto, "Error al enviar: ${e.message}", Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    } else {
                        Toast.makeText(contexto, "Escribe una descripción mínima", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0))
            ) {
                Text("Enviar Reporte a Central", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}
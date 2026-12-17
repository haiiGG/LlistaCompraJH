// Punto de entrada de la app: configura el tema y decide si mostrar login o la app principal.
package com.example.llistadelacompraJH

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.exceptions.ClearCredentialException
import com.example.llistadelacompraJH.recipes.ui.RecipesScreen
import com.example.llistadelacompraJH.ui.screens.HomeScreen
import com.example.llistadelacompraJH.ui.screens.LoginScreen
import com.example.llistadelacompraJH.ui.screens.ProfileScreen
import com.example.llistadelacompraJH.ui.screens.ShoppingListScreen
import com.example.llistadelacompraJH.ui.theme.LlistaDeLaCompraJHTheme
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

// Activity principal: habilita edge-to-edge y carga el árbol de Compose.
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LlistaDeLaCompraJHTheme {
                // Mostramos la bienvenida al iniciar la app, sin repetirla al girar el móvil.
                var showWelcome by rememberSaveable { mutableStateOf(savedInstanceState == null) }
                if (showWelcome) {
                    WelcomeScreen()
                    LaunchedEffect(Unit) {
                        delay(1200L)
                        showWelcome = false
                    }
                } else {
                    LlistaDeLaCompraJHApp()
                }
            }
        }
    }
}

// Usamos el mismo logo y nombre que aparecen en el móvil.
@Composable
private fun WelcomeScreen() {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
        ) {
            Image(
                painter = painterResource(R.drawable.app_logo),
                contentDescription = null,
                modifier = Modifier.size(144.dp)
            )
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// Composable raíz: observa la sesión de Firebase y alterna entre login y contenido autenticado.
@Composable
fun LlistaDeLaCompraJHApp() {
    // Estado de autenticación y utilidades necesarias para el cierre de sesión.
    val auth = remember { FirebaseAuth.getInstance() }
    val context = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    var user by remember(auth) { mutableStateOf(auth.currentUser) }

    // Escucha cambios de sesión (login/logout) y actualiza el estado del usuario.
    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { user = it.currentUser }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    // Si no hay usuario, muestra login; si lo hay, muestra la app con navegación.
    val signedInUser = user
    if (signedInUser == null) {
        LoginScreen(auth)
    } else {
        // La clave por UID fuerza reiniciar el estado interno al cambiar de usuario.
        key(signedInUser.uid) {
            ShoppingListsApp(signedInUser.uid, signedInUser.email) {
                // Cierra sesión en Firebase y limpia credenciales guardadas del proveedor.
                auth.signOut()
                scope.launch {
                    try {
                        CredentialManager.create(context)
                            .clearCredentialState(ClearCredentialStateRequest())
                    } catch (error: ClearCredentialException) {
                        Log.w("ShoppingLists", "Could not clear the credential provider state", error)
                    }
                }
            }
        }
    }
}

// Contenedor principal autenticado: gestiona navegación entre secciones y apertura de listas.
@Composable
private fun ShoppingListsApp(userId: String, email: String?, onSignOut: () -> Unit) {
    // Estado de navegación y de la lista seleccionada (persisten ante recreaciones).
    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.HOME) }
    var selectedListId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedListName by rememberSaveable { mutableStateOf("") }

    // Si hay una lista abierta, muestra su detalle y permite volver con el botón atrás.
    val listId = selectedListId
    if (listId != null) {
        val closeList = { selectedListId = null }
        BackHandler(onBack = closeList)
        ShoppingListScreen(listId, selectedListName, userId, onBack = closeList)
        return
    }

    // Barra de navegación adaptativa con los destinos disponibles de la app.
    NavigationSuiteScaffold(
        navigationSuiteItems = {
            AppDestinations.entries.forEach {
                item(
                    icon = {
                        Icon(
                            painterResource(it.icon),
                            contentDescription = it.label
                        )
                    },
                    label = { Text(it.label) },
                    selected = it == currentDestination,
                    onClick = { currentDestination = it }
                )
            }
        }
    ) {
        // Contenido de la pantalla según el destino seleccionado.
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            when (currentDestination) {
                // Inicio: lista de compras y navegación al detalle de una lista.
                AppDestinations.HOME -> HomeScreen(
                    userId = userId,
                    modifier = Modifier.padding(innerPadding),
                    onLlistaClick = { list ->
                        selectedListName = list.nombre
                        selectedListId = list.id
                    }
                )
                // Recetas semanales del usuario.
                AppDestinations.RECIPES -> RecipesScreen(
                    userId = userId,
                    modifier = Modifier.padding(innerPadding)
                )
                // Perfil: foto, apodo, código de usuario y cierre de sesión.
                AppDestinations.PROFILE -> ProfileScreen(
                    userId = userId,
                    email = email,
                    onSignOut = onSignOut,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}

// Destinos de la navegación principal con su etiqueta e icono.
enum class AppDestinations(
    val label: String,
    val icon: Int,
) {
    HOME("Inicio", R.drawable.ic_home),
    RECIPES("Recetas", R.drawable.ic_recipe),
    PROFILE("Perfil", R.drawable.ic_account_box),
}

// Composable simple de marcador usado para pantallas aún no implementadas.
@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Pantalla ",
        modifier = modifier
    )
}

// Vista previa de diseño para el composable Greeting.
@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    LlistaDeLaCompraJHTheme {
        Greeting("Android")
    }
}

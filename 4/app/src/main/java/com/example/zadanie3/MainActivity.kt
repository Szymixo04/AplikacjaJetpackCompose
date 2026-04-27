package com.example.zadanie3

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.zadanie3.ui.theme.Zadanie3Theme
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import java.text.SimpleDateFormat
import java.util.*

data class PostDto(val userId: Int, val id: Int, val title: String, val body: String)

interface ApiService {
    @GET("posts")
    suspend fun getPosts(): List<PostDto>
}

object RetrofitProvider {
    private val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY }
    private val client = OkHttpClient.Builder().addInterceptor(logging).build()
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    val api: ApiService = Retrofit.Builder()
        .baseUrl("https://jsonplaceholder.typicode.com/")
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .client(client)
        .build()
        .create(ApiService::class.java)
}

class PostRepository {
    suspend fun getPosts() = RetrofitProvider.api.getPosts()
}

class PostViewModel : ViewModel() {
    private val repo = PostRepository()
    var loading by mutableStateOf(false)
    var error by mutableStateOf<String?>(null)
    var data by mutableStateOf<List<PostDto>>(emptyList())

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            loading = true
            error = null
            try { data = repo.getPosts() }
            catch (e: Exception) { error = "Błąd: ${e.message}" }
            finally { loading = false }
        }
    }
}

val Context.dataStore by preferencesDataStore("settings")
val DARK_MODE = booleanPreferencesKey("dark_mode")

class MainActivity : ComponentActivity() {
    private val db by lazy { AppDatabase.getDatabase(this) }
    private val repo by lazy { TodoRepository(db.todoDao()) }
    private val vm: TodoViewModel by viewModels {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T = TodoViewModel(repo) as T
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val darkModeFlow = remember { context.dataStore.data.map { it[DARK_MODE] ?: true } }
            val darkMode by darkModeFlow.collectAsState(initial = true)
            Zadanie3Theme(darkTheme = darkMode) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    MainScreen(vm)
                }
            }
        }
    }
}

@Composable
fun MainScreen(vm: TodoViewModel) {
    var selectedIndex by rememberSaveable { mutableIntStateOf(0) }
    val navController = rememberNavController()
    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedIndex == 0,
                    onClick = { selectedIndex = 0; navController.navigate("home") },
                    icon = { Icon(Icons.Default.Home, null) },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = selectedIndex == 1,
                    onClick = { selectedIndex = 1; navController.navigate("list") },
                    icon = { Icon(Icons.AutoMirrored.Filled.List, null) },
                    label = { Text("Lista") }
                )
                NavigationBarItem(
                    selected = selectedIndex == 2,
                    onClick = { selectedIndex = 2; navController.navigate("settings") },
                    icon = { Icon(Icons.Default.Settings, null) },
                    label = { Text("Settings") }
                )
            }
        }
    ) { innerPadding ->
        NavHost(navController = navController, startDestination = "home", modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            composable("home") { HomeScreen() }
            composable("list") { TodoListScreen(vm) }
            composable("settings") { SettingsScreen() }
        }
    }
}

@Composable
fun HomeScreen(postVm: PostViewModel = viewModel()) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Laboratorium 4.1", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Button(onClick = { postVm.refresh() }) { Text("Odśwież") }
        }
        Spacer(modifier = Modifier.height(16.dp))
        if (postVm.loading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else if (postVm.error != null) {
            Text(postVm.error!!, color = MaterialTheme.colorScheme.error)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(postVm.data) { post ->
                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(post.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(post.body, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoListScreen(vm: TodoViewModel) {
    val items by vm.todos.collectAsState(initial = emptyList())
    var showDialog by remember { mutableStateOf(false) }
    Scaffold(
        topBar = { TopAppBar(title = { Text("Laboratorium 3.1", fontWeight = FontWeight.Bold) }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }, shape = RoundedCornerShape(16.dp)) {
                Icon(Icons.Default.Add, null)
            }
        }
    ) { paddingValues ->
        LazyColumn(modifier = Modifier.padding(paddingValues).fillMaxSize().padding(horizontal = 16.dp)) {
            items(items) { todo -> TodoItem(todo) { vm.delete(todo) } }
        }
        if (showDialog) {
            AddTodoDialog(onDismiss = { showDialog = false }, onConfirm = { title -> vm.add(title); showDialog = false })
        }
    }
}

@Composable
fun TodoItem(todo: TodoEntity, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), shape = RoundedCornerShape(16.dp)) {
        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = todo.title, fontSize = 16.sp)
                val time = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(todo.createdAt + (2 * 60 * 60 * 1000)))
                Text(text = time, fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)
            }
            TextButton(onClick = onDelete) { Text("Usuń") }
        }
    }
}

@Composable
fun AddTodoDialog(onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var text by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { Button(onClick = { if (text.isNotBlank()) onConfirm(text) }, shape = RoundedCornerShape(24.dp)) { Text("Dodaj") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Anuluj") } },
        title = { Text("Dodaj element", fontWeight = FontWeight.Bold) },
        text = { OutlinedTextField(value = text, onValueChange = { text = it }, placeholder = { Text("Treść") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp)) }
    )
}

@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val darkModeFlow = remember { context.dataStore.data.map { it[DARK_MODE] ?: true } }
    val darkMode by darkModeFlow.collectAsState(initial = true)
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(text = "Ustawienia", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(24.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Ciemny motyw")
            Switch(checked = darkMode, onCheckedChange = { isChecked -> scope.launch { context.dataStore.edit { it[DARK_MODE] = isChecked } } })
        }
    }

}

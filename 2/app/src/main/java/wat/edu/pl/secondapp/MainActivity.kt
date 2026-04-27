package wat.edu.pl.secondapp


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.benchmark.traceprocessor.Row
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import wat.edu.pl.secondapp.ui.theme.SecondAppTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SecondAppTheme() {
                Surface(color = MaterialTheme.colorScheme.background) {
                    Lab15Screen()
                }
            }
        }
    }
}

@Composable
fun Lab15Screen() {
    val vm: MainViewModel = viewModel()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Lab 15")
        Spacer(modifier = Modifier.height(16.dp))

        Text(text = "Licznik = ${vm.counter}")
        Button(onClick = { vm.incrementCounter() }) {
            Text(text = "Dodaj 1")
        }

        Spacer(modifier = Modifier.height(24.dp))
        Divider()
        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = vm.name,
            onValueChange = { vm.updateName(it) },
            label = { Text(text = "Imię") }
        )
        Spacer(modifier = Modifier.height(12.dp))
        val greeting =
            if (vm.name.isBlank()) "Witaj!" else "Witaj, ${vm.name}!"
        Text(text = greeting)

        Spacer(modifier = Modifier.height(24.dp))
        Divider()
        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = vm.neweItemText,
            onValueChange = { vm.setNewItemText(it) },
            label = { Text(text = "Dodaj element") }
        )
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = { vm.addItem() }) {
            Text(text = "Dodaj do listy")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Column {
            vm.itemsList.forEach { item ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = item,
                        modifier = Modifier.weight(1f)
                    )
                    Button(onClick = { vm.removeItem(item) }) {
                        Text(text = "Usuń")
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

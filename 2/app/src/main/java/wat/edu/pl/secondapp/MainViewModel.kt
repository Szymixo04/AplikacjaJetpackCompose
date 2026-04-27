package wat.edu.pl.secondapp


import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class MainViewModel : ViewModel() {

    var counter by mutableIntStateOf(0)

    fun incrementCounter() {
        counter++
    }

    var name by mutableStateOf("")

    fun updateName(value: String) {
        name = value
    }

    var neweItemText by mutableStateOf("")

    fun setNewItemText(value: String) {
        neweItemText = value
    }

    val itemsList = mutableStateListOf<String>()

    fun addItem() {
        val text = neweItemText.trim()
        if (text.isNotEmpty()) {
            itemsList.add(text)
            neweItemText = ""
        }
    }

    fun removeItem(item: String) {
        itemsList.remove(item)
    }
}

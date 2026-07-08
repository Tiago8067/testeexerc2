package com.example.testeexerc2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.example.testeexerc2.ui.theme.Testeexerc2Theme
import kotlinx.coroutines.launch
import kotlin.toString

class MainActivity : ComponentActivity() {

    private lateinit var userPreferences: UserPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        userPreferences = UserPreferences(this)

        setContent {
            var text1 by remember { mutableStateOf("") }
            var getText by remember { mutableStateOf("") }
            var savedText by remember { mutableStateOf("") }
            var switchOn by remember { mutableStateOf(false) }
            var numberText by remember { mutableStateOf("") } // input do número
            var savedNumberText by remember { mutableStateOf("") }
            var savedInfo by remember { mutableStateOf("") }  // só para mostrar estado

            // Ler do DataStore ao abrir (e ficar a observar mudanças)
            LaunchedEffect(Unit) {
                userPreferences.data.collect { state ->
                    // refletir na UI
                    text1 = state.text1
                    switchOn = state.switchOn
                    numberText = state.number.toString()

                    savedText = text1

                    savedNumberText = numberText

                    savedInfo =
                        "Guardado -> text1='${savedText}', switch=${state.switchOn}, number=${savedNumberText}"
                }
            }

            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                //Text("T1 - Stored text: Waiting value... " + savedText, style = MaterialTheme.typography.bodyMedium)
                Text("T1 - Stored text: Waiting value... " + getText, style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(16.dp))
                BasicTextField(
                    value = text1,
                    onValueChange = { text1 = it },
                    modifier = Modifier
                        .padding(8.dp)
                        .border(1.dp, Color.Green)
                        .padding(8.dp)
                )
                Button(onClick = {
                    lifecycleScope.launch {
                        userPreferences.saveText(text1)
                    }
                }) {
                    Text("B1 - Save")
                }

                Button(onClick = {
                    lifecycleScope.launch {
                        getText = text1
                        /*userPreferences.getText().collect { value ->
                            savedText = value
                        }*/
                    }
                }) {
                    Text("B2 - Read")
                }

                Text("T2 - Stored Number: "+ savedNumberText, style = MaterialTheme.typography.bodyMedium)
                BasicTextField(
                    value = numberText,
                    onValueChange = { numberText = it },
                    modifier = Modifier
                        .padding(8.dp)
                        .border(1.dp, Color.Green)
                        .padding(8.dp)
                )
                Button(onClick = {
                    val number = numberText.toIntOrNull() ?: 0

                    lifecycleScope.launch {
                        userPreferences.saveText2(
                            number = number
                        )
                    }
                }) {
                    Text("B3 Save Number")
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Switch (guardar sempre o estado do switch quando muda)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Gravar no DataStore?")
                    Switch(
                        checked = switchOn,
                        onCheckedChange = { checked ->
                            switchOn = checked
                            lifecycleScope.launch {
                                userPreferences.saveSwitch(checked) // guarda o estado do switch
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(onClick = {
                    // só grava texts + número se switch estiver ON
                    if (!switchOn) return@Button

                    val number = numberText.toIntOrNull() ?: 0

                    lifecycleScope.launch {
                        userPreferences.saveAll(
                            text1 = text1,
                            switchOn = switchOn,
                            number = number
                        )
                    }
                }) {
                    Text("B4 Save All")
                }

                Text("Save All: " + savedInfo, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

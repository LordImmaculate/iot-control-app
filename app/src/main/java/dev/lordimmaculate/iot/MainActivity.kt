package dev.lordimmaculate.iot

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import dev.lordimmaculate.iot.ui.theme.IoTAppTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IoTAppTheme {
                LocalContext.current

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .padding(innerPadding)
                            .fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Header()
                            IoTControlScreen()
                        }
                    }
                }
            }
        }
    }
}

class Device(val name: String, val topic: String) {
    var status by mutableStateOf(false)
}

@Composable
fun Header() {
    Text(
        text = "IoT Control",
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.padding(bottom = 16.dp)
    )
}

@Composable
fun IoTControlScreen() {
    val devices = remember {
        listOf(
            Device("Led 1", "iot/led1"),
            Device("Led 2", "iot/led2")
        )
    }

    val mqttManager = remember { MqttManager() }

    LaunchedEffect(Unit) {
        // Run this in a background thread
        withContext(Dispatchers.IO) {
            try {
                mqttManager.connect("tcp://192.168.1.2:1883", "EmilPixel6a")
                for (device in devices) {
                    mqttManager.subscribe("${device.topic}/status") { newMessage ->
                        device.status = newMessage == "ON"
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }


    for (device in devices) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(text = device.name)
            Switch(
                checked = device.status,
                onCheckedChange = {
                    mqttManager.publish(
                        "${device.topic}/set",
                        if (device.status) "OFF" else "ON"
                    )
                })
        }
    }
}


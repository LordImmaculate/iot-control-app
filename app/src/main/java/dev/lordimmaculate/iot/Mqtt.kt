package dev.lordimmaculate.iot

import org.eclipse.paho.client.mqttv3.MqttClient
import org.eclipse.paho.client.mqttv3.MqttConnectOptions
import org.eclipse.paho.client.mqttv3.MqttMessage

class MqttManager() {
    private var client: MqttClient? = null

    fun connect(serverUri: String, clientId: String) {
        client = MqttClient(serverUri, clientId, null)
        val options = MqttConnectOptions().apply {
            isCleanSession = true
        }

        client?.connect(options)
    }

    fun subscribe(topic: String, onMessageReceived: (String) -> Unit) {
        client?.subscribe(topic) { _, message ->
            val payload = String(message.payload)
            onMessageReceived(payload) // This sends the data back to your UI
        }
    }

    fun publish(topic: String, msg: String) {
        val message = MqttMessage(msg.toByteArray())
        client?.publish(topic, message)
    }
}
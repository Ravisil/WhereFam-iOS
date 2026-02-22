package com.wherefam.android

import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonElement
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import to.holepunch.bare.kit.IPC
import java.nio.charset.Charset

// Data classes
data class IncomingMessage(val action: String, val data: JsonElement)
data class Person(val id: String, val name: String, val latitude: Double, val longitude: Double)

class IPCViewModel {
    private val _publicKey = MutableStateFlow("")
    val publicKey: StateFlow<String> = _publicKey.asStateFlow()

    private val _people = MutableStateFlow<List<Person>>(emptyList())
    val people: StateFlow<List<Person>> = _people.asStateFlow()

    private val gson = Gson()
    private val peopleList = mutableListOf<Person>()

    private var ipc: IPC? = null

    fun configure(ipc: IPC?) {
        this.ipc = ipc
    }

    suspend fun readFromIPC() {
        withContext(Dispatchers.IO) {
            try {
                 val buffer = ByteArray(4096)
                 while (true) {
                     if (ipc == null) break

                     // Read from IPC stream. The method read(buffer) is assumed to be blocking
                     // and return the number of bytes read, or <= 0 on end of stream/error.
                     val bytesRead = ipc!!.read(buffer)
                     if (bytesRead <= 0) break

                     val chunk = String(buffer, 0, bytesRead, Charsets.UTF_8)
                     processIncomingChunks(chunk)
                 }
            } catch (e: Exception) {
                 Log.e("IPCViewModel", "Error reading from IPC: " + e.message, e)
            }
        }
    }

    suspend fun writeToIPC(message: Map<String, Any>) {
        withContext(Dispatchers.IO) {
            try {
                 val json = gson.toJson(message) + "\n"
                 if (ipc != null) {
                     ipc!!.write(json.toByteArray(Charsets.UTF_8))
                 }
            } catch (e: Exception) {
                 Log.e("IPCViewModel", "Error writing to IPC: " + e.message, e)
            }
        }
    }

    private fun processIncomingChunks(chunk: String) {
        val lines = chunk.split("\n")
        for (line in lines) {
            val trimmedLine = line.trim()
            if (trimmedLine.isEmpty()) continue

            try {
                val incomingMessage = gson.fromJson(trimmedLine, IncomingMessage::class.java)
                handleIPCMessage(incomingMessage)
            } catch (e: Exception) {
                Log.e("IPCViewModel", "Error processing line: $trimmedLine", e)
            }
        }
    }

    private fun handleIPCMessage(incomingMessage: IncomingMessage) {
        when (incomingMessage.action) {
            "publicKeyResponse" -> handlePublicKeyRequest(incomingMessage)
            "locationUpdate" -> handleLocationUpdate(incomingMessage)
            "peerDisconnected" -> handlePeerDisconnected(incomingMessage)
            else -> Log.d("IPCViewModel", "Unknown action: ${incomingMessage.action}")
        }
    }

    private fun handlePublicKeyRequest(incomingMessage: IncomingMessage) {
        val data = incomingMessage.data.asJsonObject
        if (data.has("publicKey")) {
            _publicKey.value = data.get("publicKey").asString
        }
    }

    private fun handleLocationUpdate(incomingMessage: IncomingMessage) {
        val data = incomingMessage.data.asJsonObject
        if (data.has("id") && data.has("name") && data.has("latitude") && data.has("longitude")) {
            val person = Person(
                id = data.get("id").asString,
                name = data.get("name").asString,
                latitude = data.get("latitude").asDouble,
                longitude = data.get("longitude").asDouble
            )
            updatePerson(person)
        }
    }

    private fun handlePeerDisconnected(incomingMessage: IncomingMessage) {
        val data = incomingMessage.data.asJsonObject
        if (data.has("peerKey")) {
             val peerKey = data.get("peerKey").asString
             removePerson(peerKey)
        }
    }

    private fun updatePerson(person: Person) {
        val index = peopleList.indexOfFirst { it.id == person.id }
        if (index != -1) {
            peopleList[index] = person
        } else {
            peopleList.add(person)
        }
        _people.value = peopleList.toList()
    }

    private fun removePerson(id: String) {
        peopleList.removeAll { it.id == id }
        _people.value = peopleList.toList()
    }
}

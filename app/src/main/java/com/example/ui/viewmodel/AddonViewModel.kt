package com.example.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.database.AddonEntity
import com.example.data.database.AddonFileEntity
import com.example.data.repository.AddonRepository
import com.example.data.api.GeminiService
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

data class Cube3D(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String,
    val fromX: Float,
    val fromY: Float,
    val fromZ: Float,
    val toX: Float,
    val toY: Float,
    val toZ: Float,
    val color: Color = Color(0xFF4CAF50)
)

class AddonViewModel(application: Application) : AndroidViewModel(application) {

    private val db = androidx.room.Room.databaseBuilder(
        application,
        AppDatabase::class.java, "addoncraft_db"
    ).fallbackToDestructiveMigration().build()

    private val repository = AddonRepository(db.addonDao())

    // UI themes, auth levels
    var isDarkTheme by mutableStateOf(true)
    var isGuestUser by mutableStateOf(false)
    var isLoggedIn by mutableStateOf(false)
    var currentUserEmail by mutableStateOf("")

    // List of addons of user
    val addons: StateFlow<List<AddonEntity>> = repository.allAddons
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Selected Addon details
    var selectedAddonId by mutableStateOf<Int?>(null)
    var selectedAddon by mutableStateOf<AddonEntity?>(null)

    // Files of selected addon
    private val _addonFiles = MutableStateFlow<List<AddonFileEntity>>(emptyList())
    val addonFiles: StateFlow<List<AddonFileEntity>> = _addonFiles.asStateFlow()

    // File selected for Editing
    var selectedFilePath by mutableStateOf<String?>(null)
    var currentFileContent by mutableStateOf("")

    // 3D Model Generator State
    var modelCubes by mutableStateOf<List<Cube3D>>(
        listOf(
            Cube3D("head", "Cabeça", -4f, 8f, -4f, 4f, 16f, 4f, Color(0xFF00E676)),
            Cube3D("body", "Corpo", -6f, -4f, -3f, 6f, 8f, 3f, Color(0xFF00B0FF)),
            Cube3D("right_leg", "Perna Dir", -4f, -16f, -2f, -1f, -4f, 2f, Color(0xFF2E7D32)),
            Cube3D("left_leg", "Perna Esq", 1f, -16f, -2f, 4f, -4f, 2f, Color(0xFF2E7D32))
        )
    )
    var rotateX by mutableStateOf(20f)
    var rotateY by mutableStateOf(45f)
    var rotateZ by mutableStateOf(0f)
    var selectedCubeId by mutableStateOf<String?>(null)

    // Async states: Loading, messages
    var isBusy by mutableStateOf(false)
    var statusMessage by mutableStateOf("")

    init {
        // Pre-create initial sample addon if database is empty
        viewModelScope.launch {
            addons.collectLatest { list ->
                if (list.isEmpty() && selectedAddonId == null) {
                    val id = repository.createAddon(
                        name = "Meu Primeiro Addon",
                        description = "Addon padrão criado com as ferramentas AddonCraft AI",
                        targetVersion = "1.21.0",
                        iconName = "slime"
                    )
                    selectAddon(id)
                }
            }
        }
    }

    fun selectAddon(id: Int) {
        viewModelScope.launch {
            val addon = repository.getAddonById(id)
            selectedAddonId = id
            selectedAddon = addon
            if (addon != null) {
                repository.getFilesForAddon(id).collectLatest { files ->
                    _addonFiles.value = files
                    // Select default file if none selected
                    if (selectedFilePath == null || files.none { it.filePath == selectedFilePath }) {
                        val manifest = files.find { it.filePath == "manifest.json" }
                        if (manifest != null) {
                            selectedFilePath = "manifest.json"
                            currentFileContent = manifest.fileContent
                        } else if (files.isNotEmpty()) {
                            selectedFilePath = files.first().filePath
                            currentFileContent = files.first().fileContent
                        }
                    }
                }
            }
        }
    }

    fun loadFileContent(filePath: String) {
        viewModelScope.launch {
            val content = repository.getFileContent(selectedAddonId ?: return@launch, filePath)
            if (content != null) {
                selectedFilePath = filePath
                currentFileContent = content
            }
        }
    }

    fun saveCurrentFile() {
        val addonId = selectedAddonId ?: return
        val path = selectedFilePath ?: return
        viewModelScope.launch {
            repository.saveFile(addonId, path, currentFileContent)
            statusMessage = "Arquivo '$path' salvo com sucesso!"
        }
    }

    fun createNewFileInAddon(filePath: String, content: String = "") {
        val addonId = selectedAddonId ?: return
        viewModelScope.launch {
            repository.saveFile(addonId, filePath, content)
            selectedFilePath = filePath
            currentFileContent = content
            statusMessage = "Arquivo '$filePath' criado."
        }
    }

    fun renameFile(oldPath: String, newPath: String) {
        val addonId = selectedAddonId ?: return
        viewModelScope.launch {
            val content = repository.getFileContent(addonId, oldPath) ?: ""
            repository.deleteFile(addonId, oldPath)
            repository.saveFile(addonId, newPath, content)
            if (selectedFilePath == oldPath) {
                selectedFilePath = newPath
            }
            statusMessage = "Renomeado para $newPath."
        }
    }

    fun deleteFileFromAddon(filePath: String) {
        val addonId = selectedAddonId ?: return
        viewModelScope.launch {
            repository.deleteFile(addonId, filePath)
            if (selectedFilePath == filePath) {
                selectedFilePath = null
                currentFileContent = ""
            }
            statusMessage = "Arquivo deletado."
        }
    }

    // Java Edition Mod conversion to Bedrock Addon
    fun startJavaModConversion(modName: String, fileExtension: String, targetVersion: String) {
        viewModelScope.launch {
            isBusy = true
            statusMessage = "Analisando Mod Java '$modName'..."
            
            // Invoke Gemini to perform converted structured files
            val files = GeminiService.convertJavaToBedrock(modName, fileExtension, targetVersion)
            
            // Create target addon in Database
            val cleanName = modName.substringBeforeLast(".") + " Bedrock"
            val newAddonId = repository.createAddon(
                name = cleanName,
                description = "Convertido de Java Mod ($modName) com IA do AddonCraft",
                targetVersion = targetVersion,
                iconName = "gold_ingot"
            )

            // Save converted files
            files.forEach { (path, content) ->
                repository.saveFile(newAddonId, path, content)
            }

            selectAddon(newAddonId)
            isBusy = false
            statusMessage = "Mod Java '$modName' convertido com sucesso!"
        }
    }

    // Generate Addon dynamically using Gemini AI from prompts
    fun generateAddonFromAIPrompt(prompt: String, name: String, targetVersion: String) {
        viewModelScope.launch {
            isBusy = true
            statusMessage = "Iniciando geração de addon com IA..."

            val generatedFiles = GeminiService.generateAddonFiles(prompt, name, targetVersion)

            // Save new Addon to Database
            val newAddonId = repository.createAddon(
                name = name,
                description = "Gerado por IA a partir de: $prompt",
                targetVersion = targetVersion,
                iconName = "ender_pearl"
            )

            // Save generated files
            generatedFiles.forEach { (path, content) ->
                repository.saveFile(newAddonId, path, content)
            }

            // Sync 3D model generator if prompt contains modeling hints
            if (prompt.contains("dragao", ignoreCase = true) || prompt.contains("dragon", ignoreCase = true)) {
                modelCubes = listOf(
                    Cube3D("head", "Cabeça", -3f, 4f, -10f, 3f, 10f, -4f, Color(0xFF673AB7)),
                    Cube3D("body", "Corpo", -5f, -2f, -4f, 5f, 6f, 12f, Color(0xFF512DA8)),
                    Cube3D("tail", "Cauda", -2f, 0f, 12f, 2f, 3f, 24f, Color(0xFF311B92)),
                    Cube3D("wing_l", "Asa Esq", -18f, 6f, 0f, -5f, 8f, 6f, Color(0xFF7E57C2)),
                    Cube3D("wing_r", "Asa Dir", 5f, 6f, 0f, 18f, 8f, 6f, Color(0xFF7E57C2))
                )
            } else if (prompt.contains("fruta", ignoreCase = true) || prompt.contains("fruit", ignoreCase = true) || prompt.contains("akuma", ignoreCase = true)) {
                modelCubes = listOf(
                    Cube3D("base", "Fruta Base", -4f, -4f, -4f, 4f, 4f, 4f, Color(0xFFE91E63)),
                    Cube3D("stem", "Cabo", -1f, 4f, -1f, 1f, 9f, 1f, Color(0xFF4CAF50)),
                    Cube3D("swirl", "Aparência", -5f, -2f, -2f, 5f, 2f, 2f, Color(0xFFFF4081))
                )
            }

            selectAddon(newAddonId)
            isBusy = false
            statusMessage = "Addon '$name' gerado com sucesso por IA!"
        }
    }

    // AI correction inside Code Editor
    fun fixCodeWithAI(errorStr: String) {
        val currentCode = currentFileContent
        val fileType = selectedFilePath ?: "json"
        viewModelScope.launch {
            isBusy = true
            statusMessage = "IA corrigindo código..."
            val corrected = GeminiService.debugCode(currentCode, fileType, errorStr)
            currentFileContent = corrected
            saveCurrentFile()
            isBusy = false
            statusMessage = "Código corrigido pela IA!"
        }
    }

    // AI dynamic code insertion inside Code Editor
    fun generateCodeWithAI(prompt: String) {
        val fileType = selectedFilePath?.substringAfterLast(".") ?: "json"
        viewModelScope.launch {
            isBusy = true
            statusMessage = "IA gerando código..."
            val generated = GeminiService.generateCode(prompt, fileType)
            currentFileContent = generated
            saveCurrentFile()
            isBusy = false
            statusMessage = "Código gerado com IA!"
        }
    }

    // Zip and compact exporter simulation
    fun compileAndGetZipBytes(): ByteArray {
        val outputStream = ByteArrayOutputStream()
        val zipStream = ZipOutputStream(outputStream)
        
        _addonFiles.value.forEach { fileEntity ->
            zipStream.putNextEntry(ZipEntry(fileEntity.filePath))
            zipStream.write(fileEntity.fileContent.toByteArray())
            zipStream.closeEntry()
        }
        
        zipStream.close()
        return outputStream.toByteArray()
    }

    // 3D Cubes Actions
    fun createCube(name: String, fX: Float, fY: Float, fZ: Float, tX: Float, tY: Float, tZ: Float, color: Color) {
        val newCube = Cube3D(name = name, fromX = fX, fromY = fY, fromZ = fZ, toX = tX, toY = tY, toZ = tZ, color = color)
        modelCubes = modelCubes + newCube
        selectedCubeId = newCube.id
        statusMessage = "Cubo '$name' adicionado."
    }

    fun updateCube(id: String, name: String, fX: Float, fY: Float, fZ: Float, tX: Float, tY: Float, tZ: Float, color: Color) {
        modelCubes = modelCubes.map {
            if (it.id == id) {
                it.copy(name = name, fromX = fX, fromY = fY, fromZ = fZ, toX = tX, toY = tY, toZ = tZ, color = color)
            } else {
                it
            }
        }
        statusMessage = "Cubo '$name' editado."
    }

    fun deleteCube(id: String) {
        modelCubes = modelCubes.filter { it.id != id }
        if (selectedCubeId == id) {
            selectedCubeId = null
        }
        statusMessage = "Cubo removido."
    }

    fun createAddonDirectly(name: String, desc: String, version: String, icon: String) {
        viewModelScope.launch {
            val newId = repository.createAddon(name, desc, version, icon)
            selectAddon(newId)
            statusMessage = "Addon '$name' criado com sucesso!"
        }
    }

    fun deleteCurrentAddon() {
        val id = selectedAddonId ?: return
        viewModelScope.launch {
            repository.deleteAddon(id)
            selectedAddonId = null
            selectedAddon = null
            selectedFilePath = null
            currentFileContent = ""
            statusMessage = "Addon apagado."
            // Fallback select any other if exists
            val existing = addons.value
            if (existing.isNotEmpty()) {
                selectAddon(existing.first().id)
            }
        }
    }
}

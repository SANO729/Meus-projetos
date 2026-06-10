package com.example.data.repository

import com.example.data.database.AddonDao
import com.example.data.database.AddonEntity
import com.example.data.database.AddonFileEntity
import kotlinx.coroutines.flow.Flow

class AddonRepository(private val addonDao: AddonDao) {
    val allAddons: Flow<List<AddonEntity>> = addonDao.getAllAddons()

    suspend fun getAddonById(id: Int): AddonEntity? {
        return addonDao.getAddonById(id)
    }

    suspend fun createAddon(name: String, description: String, targetVersion: String, iconName: String): Int {
        val addon = AddonEntity(name = name, description = description, targetVersion = targetVersion, iconName = iconName)
        val addonId = addonDao.insertAddon(addon).toInt()
        
        // Let's pre-populate standard files for any new addon
        val manifestContent = """
        {
          "format_version": 2,
          "header": {
            "name": "$name Pack",
            "description": "$description",
            "uuid": "${java.util.UUID.randomUUID()}",
            "version": [1, 0, 0],
            "min_engine_version": [1, 20, 0]
          },
          "modules": [
            {
              "type": "resources",
              "uuid": "${java.util.UUID.randomUUID()}",
              "version": [1, 0, 0]
            }
          ]
        }
        """.trimIndent()
        
        addonDao.insertFile(AddonFileEntity(addonId = addonId, filePath = "manifest.json", fileContent = manifestContent))
        addonDao.insertFile(AddonFileEntity(addonId = addonId, filePath = "texts/pt_BR.lang", fileContent = "pack.name=$name\npack.desc=$description"))
        
        return addonId
    }

    suspend fun updateAddon(addon: AddonEntity) {
        addonDao.updateAddon(addon)
    }

    suspend fun deleteAddon(id: Int) {
        addonDao.deleteAddonById(id)
    }

    fun getFilesForAddon(addonId: Int): Flow<List<AddonFileEntity>> {
        return addonDao.getFilesForAddon(addonId)
    }

    suspend fun getFileContent(addonId: Int, filePath: String): String? {
        return addonDao.getFileByPath(addonId, filePath)?.fileContent
    }

    suspend fun saveFile(addonId: Int, filePath: String, fileContent: String) {
        val existing = addonDao.getFileByPath(addonId, filePath)
        if (existing != null) {
            addonDao.insertFile(existing.copy(fileContent = fileContent))
        } else {
            addonDao.insertFile(AddonFileEntity(addonId = addonId, filePath = filePath, fileContent = fileContent))
        }
    }

    suspend fun deleteFile(addonId: Int, filePath: String) {
        addonDao.deleteFileByPath(addonId, filePath)
    }
}

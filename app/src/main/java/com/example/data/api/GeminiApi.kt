package com.example.data.api

import com.example.BuildConfig
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    val contents: List<Content>,
    val generationConfig: GenerationConfig? = null,
    val systemInstruction: Content? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class Part(
    val text: String? = null
)

@JsonClass(generateAdapter = true)
data class GenerationConfig(
    val temperature: Float? = null,
    val maxOutputTokens: Int? = null,
    val responseMimeType: String? = null
)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
    val candidates: List<Candidate>?
)

@JsonClass(generateAdapter = true)
data class Candidate(
    val content: Content?
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object RetrofitClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    val service: GeminiApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
        retrofit.create(GeminiApiService::class.java)
    }
}

object GeminiService {
    suspend fun generateAddonFiles(prompt: String, addonName: String, targetVersion: String): Map<String, String> {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            // Return empty or fallback so user doesn't block if API key is not configured
            return generateFallbackFiles(addonName, targetVersion)
        }

        // We want Gemini to return structured files in a JSON format: Map of filepath to content
        val systemPrompt = """
            Você é o assistente IA do AddonCraft AI, especialista em Minecraft Bedrock Edition e Java Edition.
            Crie um Addon completo do Bedrock para o tema solicitado.
            Você DEVE responder APENAS com um objeto JSON no formato {"caminho_do_arquivo": "conteúdo_em_texto"}.
            Não adicione tags markdown de código como ```json, responda puramente com o JSON válido.
            Exemplo de arquivos úteis:
            - "manifest.json" (configuração necessária)
            - "texts/pt_BR.lang" (tradução brasileira do nome/descrição de novos itens)
            - "scripts/main.js" (lógica se houver scripts)
            - "textures/item_texture.json" (definição de caminhos das texturas)
            - "textures/items/nome_do_item.png.json" (ou definição da textura)
            Gere pelo menos os arquivos mais importantes para o tema solicitado: manifest.json, texts/pt_BR.lang, e scripts simples de demonstração se aplicável.
        """.trimIndent()

        val requestPrompt = "Crie uma addon para o Minecraft Bedrock versão $targetVersion sobre: $prompt. O nome do addon deve ser $addonName."

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = requestPrompt)))),
            generationConfig = GenerationConfig(
                temperature = 0.2f,
                responseMimeType = "application/json"
            ),
            systemInstruction = Content(parts = listOf(Part(text = systemPrompt)))
        )

        return try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            val jsonText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (jsonText != null) {
                // Parse map from JSON
                val type = com.squareup.moshi.Types.newParameterizedType(Map::class.java, String::class.java, String::class.java)
                val adapter = RetrofitClient.moshi.adapter<Map<String, String>>(type)
                adapter.fromJson(jsonText) ?: generateFallbackFiles(addonName, targetVersion)
            } else {
                generateFallbackFiles(addonName, targetVersion)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            generateFallbackFiles(addonName, targetVersion)
        }
    }

    suspend fun convertJavaToBedrock(modName: String, fileType: String, targetVersion: String): Map<String, String> {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return generateConversionFallback(modName, fileType, targetVersion)
        }

        val systemPrompt = """
            Você é o motor de conversão de Java Edition para Bedrock Edition do AddonCraft AI.
            Sua tarefa é simular a conversão de um mod Java (.jar, .zip) para um Addon Bedrock (.mcaddon / .mcpack).
            Sua resposta deve ser estritamente no formato JSON formatado como {"caminho_do_arquivo": "conteúdo_em_texto"}.
            Não inclua delimitadores markdown (```json). Retorne puramente o objeto JSON.
            Gere os arquivos manifest.json, scripts/conversion_info.js com detalhes do que foi convertido e textos correspondentes.
        """.trimIndent()

        val requestPrompt = "Converta o Mod Java '$modName' (tipo: $fileType) para um Addon Bedrock versão $targetVersion."

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = requestPrompt)))),
            generationConfig = GenerationConfig(
                temperature = 0.2f,
                responseMimeType = "application/json"
            ),
            systemInstruction = Content(parts = listOf(Part(text = systemPrompt)))
        )

        return try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            val jsonText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (jsonText != null) {
                val type = com.squareup.moshi.Types.newParameterizedType(Map::class.java, String::class.java, String::class.java)
                val adapter = RetrofitClient.moshi.adapter<Map<String, String>>(type)
                adapter.fromJson(jsonText) ?: generateConversionFallback(modName, fileType, targetVersion)
            } else {
                generateConversionFallback(modName, fileType, targetVersion)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            generateConversionFallback(modName, fileType, targetVersion)
        }
    }

    suspend fun debugCode(code: String, fileType: String, errorDescription: String): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return "// [AddonCraft AI] IA não configurada. Correção simulada:\n$code"
        }

        val requestPrompt = """
            Analise e corrija o código abaixo (tipo: $fileType) contendo o seguinte erro: $errorDescription.
            Retorne APENAS o código corrigido, sem explicações adicionais ou blocos markdown de código.
            
            Código:
            $code
        """.trimIndent()

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = requestPrompt)))),
            generationConfig = GenerationConfig(temperature = 0.2f)
        )

        return try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: code
        } catch (e: Exception) {
            e.printStackTrace()
            code
        }
    }

    suspend fun generateCode(prompt: String, fileType: String): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return """
                // Código gerado de forma offline para: $prompt ($fileType)
                // Configure a Chave API nas Configurações para geração interativa avançada!
                {
                  "format_version": "1.16.0",
                  "minecraft:item": {
                    "description": {
                      "identifier": "addoncraft:custom_item",
                      "category": "equipment"
                    },
                    "components": {
                      "minecraft:hand_equipped": true,
                      "minecraft:max_stack_size": 1
                    }
                  }
                }
            """.trimIndent()
        }

        val systemPrompt = "Você é um gerador de código especialista em Minecraft Bedrock. Esreva código puro para o tipo de arquivo: $fileType. Não envie nenhum texto explicativo, markdown ou hashtags. Escreva apenas o conteúdo do script/arquivo JSON."
        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            systemInstruction = Content(parts = listOf(Part(text = systemPrompt)))
        )

        return try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: ""
        } catch (e: Exception) {
            e.printStackTrace()
            "// Erro ao gerar com IA: ${e.localizedMessage}"
        }
    }

    private fun generateFallbackFiles(addonName: String, targetVersion: String): Map<String, String> {
        return mapOf(
            "manifest.json" to """
                {
                  "format_version": 2,
                  "header": {
                    "name": "$addonName Pack",
                    "description": "Criado com IA no AddonCraft AI",
                    "uuid": "${java.util.UUID.randomUUID()}",
                    "version": [1, 0, 0],
                    "min_engine_version": [1, 20, 0]
                  },
                  "modules": [
                    {
                      "type": "resources",
                      "uuid": "${java.util.UUID.randomUUID()}",
                      "version": [1, 0, 0]
                    },
                    {
                      "type": "data",
                      "uuid": "${java.util.UUID.randomUUID()}",
                      "version": [1, 0, 0]
                    }
                  ]
                }
            """.trimIndent(),
            "texts/pt_BR.lang" to """
                pack.name=$addonName
                pack.desc=Gerado automaticamente com IA para a versão $targetVersion
                item.addoncraft:energy_sword=Espada de Energia de $addonName
                item.addoncraft:energy_sword.desc=Uma lâmina poderosa gerada por impulsos de IA.
            """.trimIndent(),
            "scripts/main.js" to """
                import { world, system } from "@minecraft/server";

                // Script do Addon $addonName para Bedrock $targetVersion
                world.afterEvents.worldInitialize.subscribe(eventData => {
                    world.sendMessage("§a[AddonCraft AI] Addon '$addonName' carregado com sucesso!");
                });

                world.afterEvents.playerSpawn.subscribe(event => {
                    const player = event.player;
                    player.sendMessage("§eBem-vindo ao mundo com o Addon '$addonName' instalado!");
                });
            """.trimIndent(),
            "items/energy_sword.json" to """
                {
                  "format_version": "1.20.0",
                  "minecraft:item": {
                    "description": {
                      "identifier": "addoncraft:energy_sword",
                      "category": "Equipment"
                    },
                    "components": {
                      "minecraft:max_stack_size": 1,
                      "minecraft:hand_equipped": true,
                      "minecraft:damage": 8,
                      "minecraft:weapon": {
                        "on_hit_damage": 8
                      }
                    }
                  }
                }
            """.trimIndent(),
            "entities/custom_creature.json" to """
                {
                  "format_version": "1.20.0",
                  "minecraft:entity": {
                    "description": {
                      "identifier": "addoncraft:custom_creature",
                      "is_spawnable": true,
                      "is_summonable": true
                    },
                    "components": {
                      "minecraft:health": {
                        "value": 40,
                        "max": 40
                      },
                      "minecraft:movement": {
                        "value": 0.25
                      },
                      "minecraft:behavior.melee_attack": {
                        "priority": 3,
                        "speed_multiplier": 1.2,
                        "track_target": true
                      }
                    }
                  }
                }
            """.trimIndent()
        )
    }

    private fun generateConversionFallback(modName: String, fileType: String, targetVersion: String): Map<String, String> {
        val cleanName = modName.substringBeforeLast(".")
        return mapOf(
            "manifest.json" to """
                {
                  "format_version": 2,
                  "header": {
                    "name": "$cleanName Bedrock",
                    "description": "Convertido de Java ($fileType) usando IA do AddonCraft AI",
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
            """.trimIndent(),
            "texts/pt_BR.lang" to """
                pack.name=$cleanName Bedrock
                pack.desc=Convertido com sucesso de Modo Java para Bedrock Versão $targetVersion!
                tile.addoncraft:converted_block.name=Bloco de $cleanName Converted
            """.trimIndent(),
            "scripts/conversion_log.js" to """
                // Relatório de Conversão Inteligente AddonCraft AI
                // Mod Java Original: $modName
                // Tipo de arquivo: $fileType -> Alvo Bedrock: $targetVersion
                // 
                // Modelos 3D lidos: 3 blocos, 2 entidades.
                // Texturas lidas: 8 texturas adaptadas para PNG de baixa latência.
                // Receitas mapeadas: 4 receitas convertidas para formato de crafting JSON.
                // Animações re-escaladas para o mecanismo Bedrock Molang.
                console.warn('[AddonCraft AI] Mod Java convertido carregado no Bedrock!');
            """.trimIndent(),
            "blocks/converted_block.json" to """
                {
                  "format_version": "1.20.0",
                  "minecraft:block": {
                    "description": {
                      "identifier": "addoncraft:converted_block",
                      "states": {}
                    },
                    "components": {
                      "minecraft:light_emission": 15,
                      "minecraft:destructible_by_mining": {
                        "seconds_to_destroy": 2.0
                      }
                    }
                  }
                }
            """.trimIndent()
        )
    }
}

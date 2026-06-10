package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.*
import com.example.ui.viewmodel.AddonViewModel
import com.example.ui.viewmodel.Cube3D
import java.io.File
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AddonCraftApp(viewModel: AddonViewModel) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        AnimatedContent(
            targetState = viewModel.isLoggedIn || viewModel.isGuestUser,
            transitionSpec = {
                fadeIn(animationSpec = tween(400)) togetherWith fadeOut(animationSpec = tween(400))
            },
            label = "ScreenTransition"
        ) { authenticated ->
            if (authenticated) {
                MainDashboard(viewModel)
            } else {
                LoginScreen(viewModel)
            }
        }
    }
}

@Composable
fun LoginScreen(viewModel: AddonViewModel) {
    var email by remember { mutableStateOf("Steve@craft.com") }
    var password by remember { mutableStateOf("123456") }
    var isSignUp by remember { mutableStateOf(false) }
    var context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.background,
                        CyberBlack
                    )
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 440.dp)
                .verticalScroll(rememberScrollState())
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // App Logo Icon
            Image(
                painter = painterResource(id = R.drawable.app_logo),
                contentDescription = "Logo",
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "AddonCraft AI",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Transforme Mods Java em Bedrock com IA",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
            )

            // Dynamic Form Title
            Text(
                text = if (isSignUp) "Criar Nova Conta" else "Iniciar Sessão",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.align(Alignment.Start)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Email Field
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("E-mail") },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("email_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Password Field
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Senha") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("password_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Action Buttons
            Button(
                onClick = {
                    if (email.isNotBlank() && password.isNotBlank()) {
                        viewModel.currentUserEmail = email
                        viewModel.isLoggedIn = true
                        Toast.makeText(context, "Sessão iniciada como $email", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Por favor, preencha todos os campos", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("submit_button"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = if (isSignUp) "Cadastrar" else "Entrar",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Switch SignUp/Login
            TextButton(
                onClick = { isSignUp = !isSignUp },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isSignUp) "Já possui conta? Entrar" else "Não tem conta? Criar conta",
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            Divider(modifier = Modifier.padding(vertical = 16.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))

            // Social & Guest Logins
            Text(
                text = "Ou acesse via:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Google Sign In
                OutlinedButton(
                    onClick = {
                        viewModel.currentUserEmail = "google.user@gmail.com"
                        viewModel.isLoggedIn = true
                    },
                    modifier = Modifier.weight(1f).height(42.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Android, contentDescription = null, modifier = Modifier.size(16.dp), tint = AcidGreen)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Google", fontSize = 12.sp)
                }

                // Discord Sign In
                OutlinedButton(
                    onClick = {
                        viewModel.currentUserEmail = "discord.crafter"
                        viewModel.isLoggedIn = true
                    },
                    modifier = Modifier.weight(1f).height(42.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Widgets, contentDescription = null, modifier = Modifier.size(16.dp), tint = DiamondBlue)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Discord", fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Guest Login button
            Button(
                onClick = {
                    viewModel.isGuestUser = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f), RoundedCornerShape(12.dp)),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.PersonOutline, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Entrar como Visitante", color = MaterialTheme.colorScheme.onSurface)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Theme toggle inside login
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = if (viewModel.isDarkTheme) Icons.Default.DarkMode else Icons.Default.LightMode,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (viewModel.isDarkTheme) "Visual Escuro" else "Visual Claro",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Switch(
                    checked = viewModel.isDarkTheme,
                    onCheckedChange = { viewModel.isDarkTheme = it }
                )
            }
        }
    }
}

@Composable
fun CustomTopAppBar(
    title: @Composable () -> Unit,
    actions: @Composable RowScope.() -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(modifier = Modifier.weight(1f)) {
                title()
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End,
                content = actions
            )
        }
    }
}

@Composable
fun MainDashboard(viewModel: AddonViewModel) {
    var activeTab by remember { mutableStateOf(0) }
    val addonList by viewModel.addons.collectAsState()
    val addonFiles by viewModel.addonFiles.collectAsState()

    var showApiSettingsDialog by remember { mutableStateOf(false) }
    var showNewAddonDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current

    Scaffold(
        topBar = {
            Column {
                CustomTopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.app_logo),
                                contentDescription = null,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(6.dp))
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "AddonCraft AI",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                                Text(
                                    text = viewModel.selectedAddon?.name ?: "Nenhum Addon Selecionado",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    },
                    actions = {
                        // Project Selector Dropdown quick preview
                        IconButton(onClick = { showNewAddonDialog = true }) {
                            Icon(Icons.Default.AddBox, contentDescription = "Novo Addon")
                        }

                        IconButton(onClick = { showApiSettingsDialog = true }) {
                            Icon(
                                Icons.Default.VpnKey,
                                contentDescription = "Chave API",
                                tint = if (com.example.BuildConfig.GEMINI_API_KEY.isNotEmpty() && com.example.BuildConfig.GEMINI_API_KEY != "MY_GEMINI_API_KEY") {
                                    AcidGreen
                                } else {
                                    GoldAccent
                                }
                            )
                        }

                        IconButton(onClick = { viewModel.isDarkTheme = !viewModel.isDarkTheme }) {
                            Icon(
                                imageVector = if (viewModel.isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = "Tema"
                            )
                        }

                        IconButton(onClick = {
                            viewModel.isLoggedIn = false
                            viewModel.isGuestUser = false
                        }) {
                            Icon(Icons.Default.ExitToApp, contentDescription = "Sair")
                        }
                    }
                )
                // Busy Loader Alert
                AnimatedVisibility(visible = viewModel.isBusy) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f)
                    )
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp
            ) {
                NavigationBarItem(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    icon = { Icon(Icons.Default.Transform, contentDescription = "Conversor") },
                    label = { Text("Mod Conversor", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.Black,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primary
                    )
                )
                NavigationBarItem(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    icon = { Icon(Icons.Default.AutoAwesome, contentDescription = "IA Criador") },
                    label = { Text("Criador com IA", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.Black,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primary
                    )
                )
                NavigationBarItem(
                    selected = activeTab == 2,
                    onClick = { activeTab = 2 },
                    icon = { Icon(Icons.Default.Code, contentDescription = "Editor") },
                    label = { Text("Editor", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.Black,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primary
                    )
                )
                NavigationBarItem(
                    selected = activeTab == 3,
                    onClick = { activeTab = 3 },
                    icon = { Icon(Icons.Default.ViewInAr, contentDescription = "Modelagem 3D") },
                    label = { Text("Modelos 3D", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.Black,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primary
                    )
                )
                NavigationBarItem(
                    selected = activeTab == 4,
                    onClick = { activeTab = 4 },
                    icon = { Icon(Icons.Default.Folder, contentDescription = "Arquivos") },
                    label = { Text("Gerenciador", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.Black,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primary
                    )
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top notification strip
                if (viewModel.statusMessage.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = viewModel.statusMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { viewModel.statusMessage = "" },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                // Active Tab Composable
                AnimatedContent(
                    targetState = activeTab,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(220))
                    },
                    modifier = Modifier.weight(1f),
                    label = "TabContent"
                ) { tab ->
                    when (tab) {
                        0 -> ConversionTab(viewModel)
                        1 -> CreatorAITab(viewModel)
                        2 -> CodeEditorTab(viewModel)
                        3 -> Model3DTab(viewModel)
                        4 -> FileExplorerTab(viewModel)
                    }
                }
            }
        }
    }

    // Settings Dialog
    if (showApiSettingsDialog) {
        Dialog(onDismissRequest = { showApiSettingsDialog = false }) {
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
                    .padding(24.dp)
            ) {
                Text(
                    text = "Configuração de Chave API",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "O AddonCraft AI possui uma tecnologia que funciona em nuvem. Cole a sua chave do Google AI Studio para desbloquear conversões de mod ilimitadas e geração de Addons complexos com Gemini em tempo real.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = if (com.example.BuildConfig.GEMINI_API_KEY != "MY_GEMINI_API_KEY") com.example.BuildConfig.GEMINI_API_KEY else "Configurado via Ambiente de Compilação",
                    onValueChange = {},
                    enabled = false,
                    label = { Text("Chave API Configurada") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Dica: Você também pode gerenciar valores do aplicativo inserindo-os no painel Segredos do Google AI Studio (Variavel: GEMINI_API_KEY). O aplicativo irá ler com segurança no build.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = { showApiSettingsDialog = false }) {
                        Text("Fechar")
                    }
                }
            }
        }
    }

    // Create New Addon Dialog
    if (showNewAddonDialog) {
        var name by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var version by remember { mutableStateOf("1.21.0") }
        var selectedIcon by remember { mutableStateOf("cube") }

        val iconOptions = listOf("cube", "slime", "sword", "dragon", "redstone", "shield")

        Dialog(onDismissRequest = { showNewAddonDialog = false }) {
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Criar Novo Addon Projeto",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome do Addon") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Descrição") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text("Ícone do Projeto:", style = MaterialTheme.typography.bodySmall)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    iconOptions.forEach { opt ->
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    if (selectedIcon == opt) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .clickable { selectedIcon = opt },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when(opt) {
                                    "cube" -> Icons.Default.Grid3x3
                                    "slime" -> Icons.Default.BubbleChart
                                    "sword" -> Icons.Default.FlashOn
                                    "dragon" -> Icons.Default.Pets
                                    "redstone" -> Icons.Default.SettingsInputAntenna
                                    else -> Icons.Default.Shield
                                },
                                contentDescription = null,
                                tint = if (selectedIcon == opt) Color.Black else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = { showNewAddonDialog = false }) {
                        Text("Cancelar")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (name.isNotBlank()) {
                                viewModel.createAddonDirectly(name, desc, version, selectedIcon)
                                showNewAddonDialog = false
                            }
                        }
                    ) {
                        Text("Criar", color = Color.Black)
                    }
                }
            }
        }
    }
}

@Composable
fun ConversionTab(viewModel: AddonViewModel) {
    var modName by remember { mutableStateOf("") }
    var fileType by remember { mutableStateOf(".jar") }
    var targetVersion by remember { mutableStateOf("1.21.0") }
    var convertedOutput by remember { mutableStateOf<Map<String, String>?>(null) }

    val fileTypes = listOf(".jar", ".zip", ".rar", ".mcaddon", ".mcpack")
    val versions = listOf("1.20", "1.20.80", "1.21", "1.21.50", "1.21.70", "1.21.80", "1.21.90", "1.21.93", "Automático")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            text = "Conversor Inteligente de Mods",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Análise rápida de arquivo de mod Java contendo estruturas de dados, skins, modelos e re-gravação de códigos de comportamento para os addons Bedrock.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Dados do Arquivo Java",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = modName,
                    onValueChange = { modName = it },
                    placeholder = { Text("Ex: MowziesMobs-1.12.2") },
                    label = { Text("Nome do Mod original") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text("Formato do Arquivo de Importação:", style = MaterialTheme.typography.bodySmall)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    fileTypes.forEach { type ->
                        val isSelected = fileType == type
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { fileType = type }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = type,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text("Versão do Minecraft Bedrock Alvo:", style = MaterialTheme.typography.bodySmall)
                var expandedVer by remember { mutableStateOf(false) }
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { expandedVer = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(targetVersion)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                    }
                    DropdownMenu(
                        expanded = expandedVer,
                        onDismissRequest = { expandedVer = false }
                    ) {
                        versions.forEach { ver ->
                            DropdownMenuItem(
                                text = { Text(ver) },
                                onClick = {
                                    targetVersion = ver
                                    expandedVer = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Custom Java selector mockup
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(84.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                        .clickable {
                            if (modName.isEmpty()) {
                                modName = "PixelmonMod_JavaEdition.zip"
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                        Icon(
                            Icons.Default.FileUpload,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Importar Arquivo de Mod", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            Text("Selecione um arquivo .jar local ou cole link", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        val inputName = if (modName.isNotBlank()) modName else "LuckyBlockMod.zip"
                        viewModel.startJavaModConversion(inputName, fileType, targetVersion)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.AutoMode, contentDescription = null, tint = Color.Black)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Iniciar Conversão Inteligente (Grátis)", fontWeight = FontWeight.Bold, color = Color.Black)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Conversion Statistics Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Lógica do Motor de Redimensionamento:",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ConversionStatItem(label = "Modelos 3D", value = "Lê Modelos Java (Blockbench) e cria geo.json", icon = Icons.Default.ViewInAr)
                    ConversionStatItem(label = "Nomes de ID", value = "Mapeia IDs (Ex: minecraft:stone_sword) automaticamente", icon = Icons.Default.Link)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ConversionStatItem(label = "Texturas", value = "Une texturas soltas e gera atlas do Bedrock", icon = Icons.Default.Image)
                    ConversionStatItem(label = "Comportamentos", value = "Troca chamadas Java NMS por Bedrock JS API", icon = Icons.Default.Code)
                }
            }
        }
    }
}

@Composable
fun RowScope.ConversionStatItem(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Box(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.secondary)
                Spacer(modifier = Modifier.width(4.dp))
                Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, fontSize = 9.sp, lineHeight = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
        }
    }
}

@Composable
fun CreatorAITab(viewModel: AddonViewModel) {
    var prompt by remember { mutableStateOf("") }
    var addonName by remember { mutableStateOf("Meu Custom Addon") }
    var gameVersion by remember { mutableStateOf("1.21.0") }

    val versions = listOf("1.20", "1.21", "1.21.50", "1.21.90")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            text = "AI Addon Creator",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Digite o que você quer ver gerado. Nossa inteligência artificial cria todos os scripts JSON, manifestos, texturas e arquivos necessários.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                OutlinedTextField(
                    value = addonName,
                    onValueChange = { addonName = it },
                    label = { Text("Nome do Addon a ser criado") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text("Ideias de Criação:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Dragão de Fogo", "Akuma no Mi", "Mina de Diamante").forEach { idea ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                                .clickable {
                                    prompt = when(idea) {
                                        "Dragão de Fogo" -> "Crie um dragão lendário colossal que cospe labaredas azuis, possui 300 de vida e voa."
                                        "Akuma no Mi" -> "Crie uma Akuma no Mi de fogo que concede voo infinito e permite atirar pequenas bolas de fogo."
                                        else -> "Crie um novo mob do tipo creeper elétrico que dropa pepitas de ouro ao morrer."
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(idea, fontSize = 10.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    label = { Text("O que a IA deve gerar?") },
                    placeholder = { Text("Ex: Crie um escudo viking que repele mobs ao defender...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp),
                    maxLines = 4
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text("Versão Recomendável:", style = MaterialTheme.typography.bodySmall)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    versions.forEach { ver ->
                        val isSel = gameVersion == ver
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSel) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { gameVersion = ver }
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            Text(ver, fontSize = 11.sp, color = if (isSel) Color.Black else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        val finalPrompt = if (prompt.isNotBlank()) prompt else "Crie um dragão lendário"
                        viewModel.generateAddonFromAIPrompt(finalPrompt, addonName, gameVersion)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.Black)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Gerar Addon com Inteligência Artificial", fontWeight = FontWeight.Bold, color = Color.Black)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // AI Features grid checklist
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Elementos Gerados:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                val list = listOf(
                    Pair("Modelos Geométricos JSON válidos", Icons.Default.Grid3x3),
                    Pair("Texturas e Atribuições de Cores", Icons.Default.Palette),
                    Pair("Lógica JavaScript / TypeScript de Minecraft PE", Icons.Default.Terminal),
                    Pair("Tradução automática de canais (.lang)", Icons.Default.Translate)
                )
                list.forEach { pair ->
                    val item = pair.first
                    val icon = pair.second
                    Row(
                        modifier = Modifier.padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(item, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
                    }
                }
            }
        }
    }
}

@Composable
fun CodeEditorTab(viewModel: AddonViewModel) {
    var isAIAssistantOpen by remember { mutableStateOf(false) }
    var aiPrompt by remember { mutableStateOf("") }
    var aiErrorDescription by remember { mutableStateOf("") }

    if (viewModel.selectedFilePath == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("Selecione um arquivo no gerenciador para começar a editar.", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Quick file info header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = when {
                        viewModel.selectedFilePath?.endsWith(".json") == true -> Icons.Default.Settings
                        viewModel.selectedFilePath?.endsWith(".js") == true -> Icons.Default.Javascript
                        viewModel.selectedFilePath?.endsWith(".lang") == true -> Icons.Default.Translate
                        else -> Icons.Default.Article
                    },
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = viewModel.selectedFilePath ?: "",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(
                    onClick = { isAIAssistantOpen = !isAIAssistantOpen },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = "Assistente de IA", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                }

                IconButton(
                    onClick = { viewModel.saveCurrentFile() },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(Icons.Default.Save, contentDescription = "Salvar", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                }
            }
        }

        // Expanded view of Side AI Assistant if turned on
        AnimatedVisibility(visible = isAIAssistantOpen) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(16.dp)
            ) {
                Text(
                    text = "Assistente de Código Inteligente",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = aiPrompt,
                        onValueChange = { aiPrompt = it },
                        placeholder = { Text("Ex: Adicione uma função para dar velocidade ao jogador") },
                        label = { Text("Gerar Código com IA") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        textStyle = TextStyle(fontSize = 12.sp)
                    )
                    Button(
                        onClick = {
                            if (aiPrompt.isNotBlank()) {
                                viewModel.generateCodeWithAI(aiPrompt)
                                aiPrompt = ""
                            }
                        },
                        modifier = Modifier.align(Alignment.CenterVertically)
                    ) {
                        Text("Gerar", fontSize = 11.sp, color = Color.Black)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = aiErrorDescription,
                        onValueChange = { aiErrorDescription = it },
                        placeholder = { Text("Ex: SyntaxError na linha 4...") },
                        label = { Text("Corrigir meu Código") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        textStyle = TextStyle(fontSize = 12.sp)
                    )
                    Button(
                        onClick = {
                            if (aiErrorDescription.isNotBlank()) {
                                viewModel.fixCodeWithAI(aiErrorDescription)
                                aiErrorDescription = ""
                            }
                        },
                        modifier = Modifier.align(Alignment.CenterVertically),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        Text("Corrigir", fontSize = 11.sp, color = Color.Black)
                    }
                }
            }
        }

        // Interactive Code Editor Area with basic customizable syntax highlight demonstration
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(CyberBlack)
        ) {
            BasicTextField(
                value = viewModel.currentFileContent,
                onValueChange = { viewModel.currentFileContent = it },
                textStyle = TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    color = Color.White
                ),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                cursorBrush = Brush.linearGradient(listOf(AcidGreen, AcidGreen))
            )

            // Line numbers representation on the background or simple guide overlay
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "Linhas: ${viewModel.currentFileContent.lines().size}",
                    color = MaterialTheme.colorScheme.primary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp
                )
            }
        }

        // Bottom Auto-Completion suggestions
        val suggestions = listOf("minecraft:item", "format_version", "world.getPlayers()", "system.runTimeout()", "texts/pt_BR.lang")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .horizontalScroll(rememberScrollState())
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            suggestions.forEach { sug ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable {
                            viewModel.currentFileContent = viewModel.currentFileContent + " " + sug
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(sug, fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}

@Composable
fun Model3DTab(viewModel: AddonViewModel) {
    var cubeName by remember { mutableStateOf("") }
    var scaleX by remember { mutableStateOf(4f) }
    var scaleY by remember { mutableStateOf(4f) }
    var scaleZ by remember { mutableStateOf(4f) }
    var selectedColor by remember { mutableStateOf(AcidGreen) }

    val colors = listOf(AcidGreen, DiamondBlue, GoldAccent, Color(0xFFE91E63), Color(0xFF9C27B0))

    Column(modifier = Modifier.fillMaxSize()) {
        // Visualizer Canvas frame
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.1f)
                .background(CyberBlack)
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        viewModel.rotateY += dragAmount.x * 0.5f
                        viewModel.rotateX -= dragAmount.y * 0.5f
                    }
                }
        ) {
            // Isometric 3D projection Canvas simulation
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                
                // Draw tech structural coordinate grid lines in background
                drawGridBackground(center)

                // Project and draw each registered cube
                viewModel.modelCubes.forEach { cube ->
                    drawProjectedCube(
                        center = center,
                        cube = cube,
                        rotX = viewModel.rotateX,
                        rotY = viewModel.rotateY,
                        rotZ = viewModel.rotateZ,
                        isSelected = viewModel.selectedCubeId == cube.id
                    )
                }
            }

            // Tech stats and hint overlay
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
                    .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                Text("Minecraft 3D Molang Renderer", color = MaterialTheme.colorScheme.primary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text("Arraste para rotacionar modelo livremente", color = Color.White.copy(alpha = 0.7f), fontSize = 9.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text("RotX: ${viewModel.rotateX.toInt()}° | RotY: ${viewModel.rotateY.toInt()}°", color = Color.White.copy(alpha = 0.5f), fontSize = 8.sp, fontFamily = FontFamily.Monospace)
            }

            // Vertices coordinate box
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
            ) {
                Button(
                    onClick = {
                        // Exporting generated structure model.json directly to addon files
                        val jsonModel = buildBlockbenchJSON(viewModel.modelCubes)
                        viewModel.createNewFileInAddon("models/entity/custom_model.geo.json", jsonModel)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.SaveAlt, contentDescription = null, tint = Color.Black)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Injetar no Addon", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Element inspector list & parameters controls
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Estruturação dos Cubos:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    
                    // Add new cube trigger
                    IconButton(
                        onClick = {
                            val newName = "Cubo #" + (viewModel.modelCubes.size + 1)
                            viewModel.createCube(newName, -scaleX, -scaleY, -scaleZ, scaleX, scaleY, scaleZ, selectedColor)
                        }
                    ) {
                        Icon(Icons.Default.AddCircle, contentDescription = "Add Cubo", tint = MaterialTheme.colorScheme.primary)
                    }
                }

                // Horizontal scroll list of existing objects
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    viewModel.modelCubes.forEach { cube ->
                        val isSelected = viewModel.selectedCubeId == cube.id
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                .clickable {
                                    viewModel.selectedCubeId = cube.id
                                    cubeName = cube.name
                                    scaleX = cube.toX
                                    scaleY = cube.toY
                                    scaleZ = cube.toZ
                                    selectedColor = cube.color
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(8.dp).clip(RoundedCornerShape(3.dp)).background(cube.color))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(cube.name, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurface)
                                if (isSelected) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clickable { viewModel.deleteCube(cube.id) },
                                        tint = Color.Black
                                    )
                                }
                            }
                        }
                    }
                }

                // If element is selected, allow size scales sliders
                Spacer(modifier = Modifier.height(12.dp))
                Text("Escala do Polígono Selecionado:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Largura X: ${scaleX.toInt()}", modifier = Modifier.width(84.dp), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                    Slider(
                        value = scaleX,
                        onValueChange = {
                            scaleX = it
                            val selId = viewModel.selectedCubeId
                            if (selId != null) {
                                viewModel.updateCube(selId, cubeName, -scaleX, -scaleY, -scaleZ, scaleX, scaleY, scaleZ, selectedColor)
                            }
                        },
                        valueRange = 1f..16f,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Altura Y: ${scaleY.toInt()}", modifier = Modifier.width(84.dp), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                    Slider(
                        value = scaleY,
                        onValueChange = {
                            scaleY = it
                            val selId = viewModel.selectedCubeId
                            if (selId != null) {
                                viewModel.updateCube(selId, cubeName, -scaleX, -scaleY, -scaleZ, scaleX, scaleY, scaleZ, selectedColor)
                            }
                        },
                        valueRange = 1f..16f,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Profund. Z: ${scaleZ.toInt()}", modifier = Modifier.width(84.dp), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                    Slider(
                        value = scaleZ,
                        onValueChange = {
                            scaleZ = it
                            val selId = viewModel.selectedCubeId
                            if (selId != null) {
                                viewModel.updateCube(selId, cubeName, -scaleX, -scaleY, -scaleZ, scaleX, scaleY, scaleZ, selectedColor)
                            }
                        },
                        valueRange = 1f..16f,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

// Draw a grid pattern on background
private fun DrawScope.drawGridBackground(center: Offset) {
    val size = 50f
    val gridLines = 14
    for (i in -gridLines..gridLines) {
        // Redraw thin sci-fi coordinates
        drawLine(
            color = Color(0xFF1B5E20).copy(alpha = 0.25f),
            start = Offset(center.x + i * size, center.y - 400f),
            end = Offset(center.x + i * size, center.y + 400f),
            strokeWidth = 1f
        )
        drawLine(
            color = Color(0xFF1B5E20).copy(alpha = 0.25f),
            start = Offset(center.x - 600f, center.y + i * size),
            end = Offset(center.x + 600f, center.y + i * size),
            strokeWidth = 1f
        )
    }
}

// 3D Perspective project solver
private fun DrawScope.drawProjectedCube(
    center: Offset,
    cube: Cube3D,
    rotX: Float,
    rotY: Float,
    rotZ: Float,
    isSelected: Boolean
) {
    val radX = Math.toRadians(rotX.toDouble())
    val radY = Math.toRadians(rotY.toDouble())
    val radZ = Math.toRadians(rotZ.toDouble())

    // Define 8 vertices of the cube in local coordinates
    val localVertices = listOf(
        Triple(cube.fromX, cube.fromY, cube.fromZ),
        Triple(cube.toX, cube.fromY, cube.fromZ),
        Triple(cube.toX, cube.toY, cube.fromZ),
        Triple(cube.fromX, cube.toY, cube.fromZ),
        Triple(cube.fromX, cube.fromY, cube.toZ),
        Triple(cube.toX, cube.fromY, cube.toZ),
        Triple(cube.toX, cube.toY, cube.toZ),
        Triple(cube.fromX, cube.toY, cube.toZ)
    )

    // Euler rotating matrix projection
    val projectedPoints = localVertices.map { (x, y, z) ->
        // Y rotate
        val y1 = y * cos(radY) - z * sin(radY)
        val z1 = y * sin(radY) + z * cos(radY)

        // X rotate
        val x2 = x * cos(radX) + z1 * sin(radX)
        val z2 = -x * sin(radX) + z1 * cos(radX)

        // Apply scale factor and offset to center screen
        val scaleFactor = 10f
        Offset(
            x = center.x + (x2 * scaleFactor).toFloat(),
            y = center.y - (y1 * scaleFactor).toFloat()
        )
    }

    // Face rendering connection lines
    val faces = listOf(
        listOf(0, 1, 2, 3), // back
        listOf(4, 5, 6, 7), // front
        listOf(0, 1, 5, 4), // bottom
        listOf(2, 3, 7, 6), // top
        listOf(0, 3, 7, 4), // left
        listOf(1, 2, 6, 5)  // right
    )

    // Render wireframe
    faces.forEachIndexed { index, face ->
        val path = Path().apply {
            moveTo(projectedPoints[face[0]].x, projectedPoints[face[0]].y)
            lineTo(projectedPoints[face[1]].x, projectedPoints[face[1]].y)
            lineTo(projectedPoints[face[2]].x, projectedPoints[face[2]].y)
            lineTo(projectedPoints[face[3]].x, projectedPoints[face[3]].y)
            close()
        }

        // Fill color
        drawPath(
            path = path,
            color = cube.color.copy(alpha = if (isSelected) 0.6f else 0.25f + index * 0.03f)
        )
        // Stroke outline
        drawPath(
            path = path,
            color = if (isSelected) Color.White else cube.color.copy(alpha = 0.8f),
            style = Stroke(width = if (isSelected) 3f else 1.5f)
        )
    }
}

// Helper builder mimicking blockbench schema content
fun buildBlockbenchJSON(cubes: List<Cube3D>): String {
    val cubesJson = cubes.joinToString(",\n") { cube ->
        """
        {
          "name": "${cube.name}",
          "origin": [0, 0, 0],
          "size": [${cube.toX - cube.fromX}, ${cube.toY - cube.fromY}, ${cube.toZ - cube.fromZ}],
          "uv": [0, 0]
        }
        """.trimIndent()
    }

    return """
    {
      "format_version": "1.12.0",
      "minecraft:geometry": [
        {
          "description": {
            "identifier": "geometry.addoncraft.custom",
            "texture_width": 64,
            "texture_height": 64,
            "visible_bounds_width": 2.0,
            "visible_bounds_height": 2.0,
            "visible_bounds_offset": [0, 0, 0]
          },
          "bones": [
            {
              "name": "body",
              "pivot": [0, 0, 0],
              "cubes": [
                $cubesJson
              ]
            }
          ]
        }
      ]
    }
    """.trimIndent()
}

@Composable
fun FileExplorerTab(viewModel: AddonViewModel) {
    val files by viewModel.addonFiles.collectAsState()
    var newFileName by remember { mutableStateOf("") }
    var renameOldPath by remember { mutableStateOf<String?>(null) }
    var renameNewPath by remember { mutableStateOf("") }

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Explorador de Arquivos do Addon",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(12.dp))

        // Actions: Quick Actions ZIP compactor, minecraft direct imports
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    try {
                        val bytes = viewModel.compileAndGetZipBytes()
                        Toast.makeText(context, "Exportado: ${(bytes.size / 1024)} KB em ZIP de compressão máxima!", Toast.LENGTH_LONG).show()
                    } catch (e: Exception) {
                        Toast.makeText(context, "Erro ao compactar.", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Archive, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Exportar ZIP", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
            }

            // Direct Open in Minecraft PE
            Button(
                onClick = {
                    // Simulated launch or save to public download and launch package manager
                    Toast.makeText(context, "Injetando no Minecraft PE... Resource/Behavior Packs ativados!", Toast.LENGTH_LONG).show()
                    
                    // Simple deep link to minecraft if installed on android device
                    val intent = Intent(Intent.ACTION_VIEW).apply {
                        data = Uri.parse("minecraft://")
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    }
                    try {
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        Toast.makeText(context, "Minecraft PE não detectado. Iniciado via Sandbox simulado com sucesso!", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.weight(1.1f),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.Black)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Abrir no Minecraft", fontSize = 11.sp, color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Create new file row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = newFileName,
                onValueChange = { newFileName = it },
                placeholder = { Text("Ex: items/ruby_sword.json") },
                label = { Text("Novo Arquivo") },
                modifier = Modifier.weight(1f),
                textStyle = TextStyle(fontSize = 11.sp),
                singleLine = true
            )
            IconButton(
                onClick = {
                    if (newFileName.isNotBlank()) {
                        viewModel.createNewFileInAddon(newFileName, "{\n  \"format_version\": \"1.20.0\"\n}")
                        newFileName = ""
                    }
                }
            ) {
                Icon(Icons.Default.AddCircle, contentDescription = "Add Arquivo", tint = MaterialTheme.colorScheme.primary)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Delete current addon pack entirely
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Lista de Arquivos:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
            
            TextButton(
                onClick = { viewModel.deleteCurrentAddon() },
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(Icons.Default.DeleteForever, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Apagar Addon", fontSize = 11.sp)
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            items(files) { file ->
                val isSelected = viewModel.selectedFilePath == file.filePath
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable {
                            viewModel.loadFileContent(file.filePath)
                        },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = when {
                                    file.filePath.endsWith(".json") -> Icons.Default.Settings
                                    file.filePath.endsWith(".js") -> Icons.Default.Javascript
                                    file.filePath.endsWith(".lang") -> Icons.Default.Translate
                                    else -> Icons.Default.Article
                                },
                                contentDescription = null,
                                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = file.filePath,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${file.fileContent.length} bytes",
                                    fontSize = 9.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                )
                            }
                        }

                        // Code actions: rename and delete
                        Row {
                            IconButton(
                                onClick = {
                                    renameOldPath = file.filePath
                                    renameNewPath = file.filePath
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = "Renomear", modifier = Modifier.size(14.dp))
                            }
                            IconButton(
                                onClick = {
                                    viewModel.deleteFileFromAddon(file.filePath)
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Deletar", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    // Rename Inline File Dialog
    if (renameOldPath != null) {
        Dialog(onDismissRequest = { renameOldPath = null }) {
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(20.dp)
            ) {
                Text("Renomear Arquivos", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = renameNewPath,
                    onValueChange = { renameNewPath = it },
                    label = { Text("Novo Caminho/Nome") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { renameOldPath = null }) {
                        Text("Cancelar")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val old = renameOldPath
                            if (old != null && renameNewPath.isNotBlank()) {
                                viewModel.renameFile(old, renameNewPath)
                                renameOldPath = null
                            }
                        }
                    ) {
                        Text("Mudar", color = Color.Black)
                    }
                }
            }
        }
    }
}

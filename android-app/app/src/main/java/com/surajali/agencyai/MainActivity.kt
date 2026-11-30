package com.surajali.agencyai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets

private val Ink = Color(0xFF0B1020)
private val Panel = Color(0xFF151D30)
private val Muted = Color(0xFF9AA8BD)
private val Accent = Color(0xFF8B9CFF)
private val Green = Color(0xFF48D6A0)

private val agentNames = listOf(
    "AI Team",
    "Mobile App Builder",
    "UI Designer",
    "Backend Architect",
    "AI Engineer",
    "DevOps Automator",
    "Code Reviewer",
    "Testing & Evidence"
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AgencyApp() }
    }
}

private enum class Tab(val label: String) {
    CHAT("Chat"), TEAM("AI Team"), GITHUB("GitHub"), APPROVALS("Approvals"), SETTINGS("Settings")
}

private data class ChatResult(val answer: String, val actions: List<ActionProposal>)

@Composable
private fun AgencyApp() {
    val context = LocalContext.current
    val secureStore = remember { SecureStore(context) }
    val actionStore = remember { ActionStore(context) }
    val actions = remember { mutableStateListOf<ActionProposal>().apply { addAll(actionStore.load()) } }
    val scope = rememberCoroutineScope()
    var selected by remember { mutableStateOf(Tab.CHAT) }

    fun persistAction(action: ActionProposal) {
        val index = actions.indexOfFirst { it.id == action.id }
        if (index >= 0) actions[index] = action else actions.add(action)
        actionStore.save(actions.toList())
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Ink,
            surface = Panel,
            primary = Accent,
            secondary = Green,
            onBackground = Color.White,
            onSurface = Color.White
        )
    ) {
        Scaffold(
            containerColor = Ink,
            bottomBar = {
                NavigationBar(containerColor = Panel) {
                    Tab.entries.forEach { tab ->
                        val icon = when (tab) {
                            Tab.CHAT -> Icons.Default.Chat
                            Tab.TEAM -> Icons.Default.Groups
                            Tab.GITHUB -> Icons.Default.Code
                            Tab.APPROVALS -> Icons.Default.VerifiedUser
                            Tab.SETTINGS -> Icons.Default.Settings
                        }
                        NavigationBarItem(
                            selected = selected == tab,
                            onClick = { selected = tab },
                            icon = { Icon(icon, tab.label) },
                            label = { Text(tab.label, fontSize = 9.sp) }
                        )
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp)) {
                Header()
                when (selected) {
                    Tab.CHAT -> ChatScreen(secureStore, onActions = { newActions ->
                        newActions.forEach { persistAction(it) }
                    })
                    Tab.TEAM -> TeamScreen()
                    Tab.GITHUB -> GitHubScreen(secureStore)
                    Tab.APPROVALS -> ApprovalScreen(
                        actions = actions,
                        onReject = { action ->
                            persistAction(action.copy(status = "REJECTED", result = "তুমি এই প্রস্তাবটি বাতিল করেছ।"))
                        },
                        onApprove = { action ->
                            scope.launch {
                                persistAction(action.copy(status = "RUNNING", result = "নতুন branch ও pull request তৈরি হচ্ছে..."))
                                val result = withContext(Dispatchers.IO) {
                                    try {
                                        GitHubApi.applyApprovedProposal(
                                            secureStore.get("github_token"),
                                            secureStore.get("github_repo").ifBlank { "surajali1026/agency-agents" },
                                            action
                                        )
                                    } catch (error: Exception) {
                                        "ব্যর্থ: ${error.message ?: "GitHub error"}"
                                    }
                                }
                                persistAction(action.copy(
                                    status = if (result.startsWith("Pull request created:")) "APPROVED" else "FAILED",
                                    result = result
                                ))
                            }
                        }
                    )
                    Tab.SETTINGS -> SettingsScreen(secureStore)
                }
            }
        }
    }
}

@Composable
private fun Header() {
    Row(
        Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(40.dp).background(Color(0xFF27345B), RoundedCornerShape(13.dp)),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Default.AutoAwesome, null, tint = Accent) }
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text("AGENCY AI TEAM", fontSize = 10.sp, color = Muted, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
            Text("তোমার AI ডেভেলপমেন্ট টিম", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        Surface(color = Color(0xFF26382F), shape = RoundedCornerShape(50)) {
            Text("APPROVAL FIRST", Modifier.padding(horizontal = 9.dp, vertical = 6.dp), color = Green, fontSize = 8.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SectionTitle(title: String, subtitle: String) {
    Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold)
    Text(subtitle, color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp, bottom = 14.dp))
}

@Composable
private fun InfoCard(title: String, body: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Surface(color = Panel, shape = RoundedCornerShape(17.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 11.dp)) {
        Row(Modifier.padding(15.dp), verticalAlignment = Alignment.Top) {
            Icon(icon, null, tint = Accent, modifier = Modifier.size(21.dp))
            Spacer(Modifier.width(11.dp))
            Column {
                Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(body, color = Muted, fontSize = 11.sp, lineHeight = 17.sp, modifier = Modifier.padding(top = 5.dp))
            }
        }
    }
}

@Composable
private fun ChatScreen(secureStore: SecureStore, onActions: (List<ActionProposal>) -> Unit) {
    var prompt by remember { mutableStateOf("") }
    var selectedAgent by remember { mutableStateOf("AI Team") }
    var agentMenu by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val messages = remember { mutableStateListOf("স্বাগতম! এখন Cloud AI সংযোগ করে specialist agent-দের সঙ্গে কাজ করতে পারবে।") }

    Column(Modifier.fillMaxSize()) {
        SectionTitle("AI Workspace", "নির্দেশ দাও। Repository-র পরিবর্তন আগে Approval Center-এ আসবে।")
        Box {
            OutlinedButton(onClick = { agentMenu = true }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.SmartToy, null, tint = Accent)
                Spacer(Modifier.width(8.dp))
                Text("Agent: $selectedAgent")
                Spacer(Modifier.weight(1f))
                Icon(Icons.Default.ExpandMore, null)
            }
            DropdownMenu(expanded = agentMenu, onDismissRequest = { agentMenu = false }) {
                agentNames.forEach { name ->
                    DropdownMenuItem(text = { Text(name) }, onClick = {
                        selectedAgent = name
                        agentMenu = false
                    })
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Surface(color = Panel, shape = RoundedCornerShape(18.dp), modifier = Modifier.weight(1f).fillMaxWidth()) {
            LazyColumn(
                Modifier.fillMaxSize().padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                items(messages) { message ->
                    Surface(color = Color(0xFF202A40), shape = RoundedCornerShape(13.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(message, Modifier.padding(11.dp), fontSize = 12.sp, lineHeight = 18.sp)
                    }
                }
                if (loading) item {
                    Surface(color = Color(0xFF222E4A), shape = RoundedCornerShape(13.dp)) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(Modifier.size(17.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(9.dp))
                            Text("AI Agent কাজ করছে...", color = Muted, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(9.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = prompt,
                onValueChange = { prompt = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("কী তৈরি বা পরিবর্তন করতে চাও?") },
                shape = RoundedCornerShape(15.dp),
                maxLines = 3
            )
            Spacer(Modifier.width(7.dp))
            IconButton(
                enabled = prompt.isNotBlank() && !loading,
                onClick = {
                    val message = prompt.trim()
                    prompt = ""
                    messages.add("তুমি: $message")
                    loading = true
                    scope.launch {
                        val result = withContext(Dispatchers.IO) {
                            try {
                                callCloudChat(
                                    secureStore.get("worker_url"),
                                    secureStore.get("app_access_token"),
                                    message,
                                    selectedAgent
                                )
                            } catch (error: Exception) {
                                ChatResult("Cloud AI error: ${error.message ?: "সংযোগ ব্যর্থ"}", emptyList())
                            }
                        }
                        messages.add("${selectedAgent}: ${result.answer}")
                        if (result.actions.isNotEmpty()) {
                            onActions(result.actions)
                            messages.add("তোমার জন্য ${result.actions.size}টি file change proposal তৈরি হয়েছে। Approval Center-এ দেখে অনুমোদন দাও।")
                        }
                        loading = false
                    }
                }
            ) { Icon(Icons.Default.Send, "Send", tint = Accent) }
        }
        Text("প্রস্তাবিত code নিজে থেকে commit হবে না। তোমার অনুমোদনের পর নতুন branch-এ PR হবে।", color = Muted, fontSize = 9.sp, modifier = Modifier.padding(vertical = 7.dp))
    }
}

private fun callCloudChat(baseUrl: String, token: String, message: String, agent: String): ChatResult {
    require(baseUrl.startsWith("https://")) { "Settings-এ HTTPS Cloud Worker URL দাও।" }
    require(token.isNotBlank()) { "Settings-এ App Access Token যোগ করো।" }
    val connection = (URL("${baseUrl.trimEnd('/')}/api/chat").openConnection() as HttpURLConnection).apply {
        requestMethod = "POST"
        connectTimeout = 15000
        readTimeout = 60000
        doOutput = true
        setRequestProperty("Authorization", "Bearer $token")
        setRequestProperty("Content-Type", "application/json; charset=utf-8")
        setRequestProperty("Accept", "application/json")
    }
    val payload = JSONObject().put("message", message).put("agent", agent)
    connection.outputStream.use { it.write(payload.toString().toByteArray(StandardCharsets.UTF_8)) }
    val code = connection.responseCode
    val stream = if (code in 200..299) connection.inputStream else connection.errorStream
    val text = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
    connection.disconnect()
    val json = try { JSONObject(text) } catch (_: Exception) { JSONObject() }
    if (code !in 200..299) throw IllegalStateException(json.optString("error", "Worker HTTP $code"))
    val answer = json.optString("answer").ifBlank { "AI কোনো উত্তর দেয়নি।" }
    val actionsJson = json.optJSONArray("actions") ?: JSONArray()
    val actions = (0 until actionsJson.length()).mapNotNull { index ->
        val item = actionsJson.optJSONObject(index) ?: return@mapNotNull null
        val path = item.optString("path")
        val content = item.optString("content")
        if (path.isBlank() || content.isBlank()) null
        else ActionProposal(
            path = path,
            content = content,
            commitMessage = item.optString("commitMessage").ifBlank { "AI Team: update $path" }
        )
    }.take(3)
    return ChatResult(answer, actions)
}

@Composable
private fun TeamScreen() {
    val agents = listOf(
        Triple("Mobile App Builder", "Native Android • Kotlin • Jetpack Compose", Icons.Default.PhoneAndroid),
        Triple("UI Designer", "Mobile UX • Design System • Accessibility", Icons.Default.Palette),
        Triple("Backend Architect", "API • Database • Cloud architecture", Icons.Default.Storage),
        Triple("AI Engineer", "LLM integration • Agent prompting", Icons.Default.Psychology),
        Triple("DevOps Automator", "GitHub Actions • CI/CD • Cloud deployment", Icons.Default.Cloud),
        Triple("Code Reviewer", "Security • Code quality • Reliability", Icons.Default.Security),
        Triple("Testing & Evidence", "Build verification • Test reports", Icons.Default.BugReport)
    )
    Column(Modifier.fillMaxSize()) {
        SectionTitle("তোমার AI Team", "Chat থেকে specialist বেছে নিয়ে আলাদা কাজ দিতে পারো।")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            items(agents) { agent ->
                Surface(color = Panel, shape = RoundedCornerShape(15.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(39.dp).background(Color(0xFF27345B), RoundedCornerShape(11.dp)), contentAlignment = Alignment.Center) {
                            Icon(agent.third, null, tint = Accent)
                        }
                        Spacer(Modifier.width(11.dp))
                        Column {
                            Text(agent.first, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text(agent.second, color = Muted, fontSize = 10.sp, modifier = Modifier.padding(top = 3.dp))
                        }
                    }
                }
            }
        }
        Text("নোট: এই পর্যায়ে এগুলো role-specialized AI prompts; আলাদা autonomous runtime agents পরবর্তী পর্যায়ের কাজ।", color = Muted, fontSize = 9.sp, lineHeight = 14.sp, modifier = Modifier.padding(vertical = 8.dp))
    }
}

@Composable
private fun GitHubScreen(secureStore: SecureStore) {
    val scope = rememberCoroutineScope()
    var repo by remember { mutableStateOf(secureStore.get("github_repo").ifBlank { "surajali1026/agency-agents" }) }
    var result by remember { mutableStateOf("GitHub connection পরীক্ষা করো।") }
    var loading by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize()) {
        SectionTitle("GitHub Connect", "Token Settings-এ যোগ করলে private repository-ও দেখা যাবে।")
        OutlinedTextField(repo, { repo = it }, Modifier.fillMaxWidth(), label = { Text("owner/repository") }, singleLine = true)
        Spacer(Modifier.height(9.dp))
        Button(
            onClick = {
                loading = true
                result = "GitHub পরীক্ষা করা হচ্ছে..."
                scope.launch {
                    val token = secureStore.get("github_token")
                    result = withContext(Dispatchers.IO) {
                        try {
                            GitHubApi.repositoryInfo(repo.trim(), token)
                        } catch (error: Exception) {
                            "GitHub error: ${error.message ?: "request failed"}"
                        }
                    }
                    secureStore.put("github_repo", repo.trim())
                    loading = false
                }
            },
            enabled = !loading && repo.contains("/")
        ) {
            if (loading) CircularProgressIndicator(Modifier.size(17.dp), strokeWidth = 2.dp) else Icon(Icons.Default.Sync, null)
            Spacer(Modifier.width(7.dp))
            Text("Repository পরীক্ষা")
        }
        Spacer(Modifier.height(13.dp))
        InfoCard("Repository status", result, Icons.Default.AccountTree)
        InfoCard(
            "Approval-gated GitHub changes",
            "AI file proposal অনুমোদন করলে app default branch না বদলে নতুন branch তৈরি করবে এবং Pull Request খুলবে। Merge তোমাকেই করতে হবে।",
            Icons.Default.Lock
        )
        InfoCard(
            "Credential safety",
            if (secureStore.get("github_token").isNotBlank()) "GitHub token এই Android device-এর Keystore দিয়ে encrypted storage-এ আছে।" else "GitHub token এখনো যোগ করা হয়নি। Settings খুলে fine-grained token সংরক্ষণ করো।",
            Icons.Default.Security
        )
    }
}

@Composable
private fun SettingsScreen(secureStore: SecureStore) {
    var workerUrl by remember { mutableStateOf(secureStore.get("worker_url")) }
    var appToken by remember { mutableStateOf(secureStore.get("app_access_token")) }
    var githubToken by remember { mutableStateOf(secureStore.get("github_token")) }
    var repo by remember { mutableStateOf(secureStore.get("github_repo").ifBlank { "surajali1026/agency-agents" }) }
    var status by remember { mutableStateOf("Credential এই ডিভাইসে encrypted থাকবে।") }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(Modifier.fillMaxSize()) {
        SectionTitle("Settings & Connections", "API key বা GitHub token কখনো chat-এ পাঠিও না।")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
            item {
                Text("Cloudflare Worker", fontWeight = FontWeight.Bold, color = Accent)
                OutlinedTextField(workerUrl, { workerUrl = it }, Modifier.fillMaxWidth(), label = { Text("Worker URL (https://...)") }, singleLine = true)
                OutlinedTextField(appToken, { appToken = it }, Modifier.fillMaxWidth(), label = { Text("App Access Token") }, visualTransformation = PasswordVisualTransformation(), singleLine = true)
            }
            item {
                Spacer(Modifier.height(4.dp))
                Text("GitHub", fontWeight = FontWeight.Bold, color = Accent)
                OutlinedTextField(repo, { repo = it }, Modifier.fillMaxWidth(), label = { Text("owner/repository") }, singleLine = true)
                OutlinedTextField(githubToken, { githubToken = it }, Modifier.fillMaxWidth(), label = { Text("Fine-grained GitHub token") }, visualTransformation = PasswordVisualTransformation(), singleLine = true)
                Text("নিজের repository-তে Contents: Read and write, Pull requests: Read and write, Metadata: Read permission দাও। Token শুধু এই device-এ encrypted থাকবে।", color = Muted, fontSize = 10.sp, lineHeight = 15.sp, modifier = Modifier.padding(top = 5.dp))
            }
            item {
                Button(
                    onClick = {
                        secureStore.put("worker_url", workerUrl.trim().trimEnd('/'))
                        secureStore.put("app_access_token", appToken.trim())
                        secureStore.put("github_token", githubToken.trim())
                        secureStore.put("github_repo", repo.trim())
                        status = "Settings encrypted storage-এ save হয়েছে।"
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Icon(Icons.Default.Save, null); Spacer(Modifier.width(7.dp)); Text("Save securely") }
            }
            item {
                OutlinedButton(
                    onClick = {
                        loading = true
                        status = "Cloud Worker পরীক্ষা করা হচ্ছে..."
                        scope.launch {
                            status = withContext(Dispatchers.IO) {
                                try {
                                    testWorker(workerUrl.trim())
                                } catch (error: Exception) {
                                    "Cloud error: ${error.message ?: "connection failed"}"
                                }
                            }
                            loading = false
                        }
                    },
                    enabled = !loading && workerUrl.startsWith("https://"),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (loading) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp) else Icon(Icons.Default.CloudDone, null)
                    Spacer(Modifier.width(7.dp))
                    Text("Test Cloud Worker")
                }
            }
            item { InfoCard("Connection status", status, Icons.Default.Info) }
            item { InfoCard("Important", "এই app এখনো personal-use prototype। Shared Worker token APK থেকে দক্ষ attacker বের করতে পারে; public distribution-এর আগে proper per-user authentication যোগ করা জরুরি।", Icons.Default.Warning) }
        }
    }
}

private fun testWorker(baseUrl: String): String {
    require(baseUrl.startsWith("https://")) { "HTTPS Worker URL দাও।" }
    val connection = (URL("${baseUrl.trimEnd('/')}/health").openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = 10000
        readTimeout = 15000
    }
    val code = connection.responseCode
    val text = (if (code in 200..299) connection.inputStream else connection.errorStream)?.bufferedReader()?.use { it.readText() }.orEmpty()
    connection.disconnect()
    val json = JSONObject(text)
    if (code !in 200..299) throw IllegalStateException(json.optString("error", "Worker HTTP $code"))
    return "Worker online: ${json.optString("service")} • AI configured: ${json.optBoolean("aiConfigured")}"
}

@Composable
private fun ApprovalScreen(
    actions: List<ActionProposal>,
    onReject: (ActionProposal) -> Unit,
    onApprove: (ActionProposal) -> Unit
) {
    var reviewing by remember { mutableStateOf<ActionProposal?>(null) }
    var reviewedIds by remember { mutableStateOf(setOf<String>()) }
    Column(Modifier.fillMaxSize()) {
        SectionTitle("Approval Center", "প্রতিটি GitHub file change-এর আগে তোমার সিদ্ধান্ত লাগবে।")
        Surface(color = Color(0xFF1B352E), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Shield, null, tint = Green, modifier = Modifier.size(26.dp))
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("Approval-first mode active", color = Green, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Approve করলে নতুন branch + Pull Request হবে; main branch merge হবে না।", color = Color(0xFFC6EBDD), fontSize = 10.sp)
                }
            }
        }
        if (actions.isEmpty()) {
            InfoCard("No pending actions", "Chat-এ AI-কে repository file তৈরি বা পরিবর্তন করতে বললে proposal এখানে আসবে।", Icons.Default.PendingActions)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 18.dp)) {
                items(actions, key = { it.id }) { action ->
                    Surface(color = Panel, shape = RoundedCornerShape(15.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(13.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(action.path, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                val statusColor = when (action.status) {
                                    "APPROVED" -> Green
                                    "FAILED" -> Color(0xFFFF8B8B)
                                    "REJECTED" -> Muted
                                    "RUNNING" -> Accent
                                    else -> Color(0xFFFFD27A)
                                }
                                Text(action.status, color = statusColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                            Text(action.commitMessage, color = Muted, fontSize = 10.sp, modifier = Modifier.padding(top = 5.dp))
                            Text(
                                if (reviewedIds.contains(action.id)) "Full proposal reviewed" else "Full code দেখতে এবং approve করার আগে review করো।",
                                color = if (reviewedIds.contains(action.id)) Green else Muted,
                                fontSize = 9.sp,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                            if (action.result.isNotBlank()) {
                                Text(action.result, color = Muted, fontSize = 10.sp, modifier = Modifier.padding(top = 8.dp))
                            }
                            if (action.status == "PENDING") {
                                OutlinedButton(
                                    onClick = { reviewing = action },
                                    modifier = Modifier.fillMaxWidth().padding(top = 9.dp)
                                ) {
                                    Icon(Icons.Default.Visibility, null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Review full file content")
                                }
                                Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onApprove(action) },
                                        enabled = reviewedIds.contains(action.id),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.Check, null); Spacer(Modifier.width(4.dp)); Text("Approve & PR")
                                    }
                                    OutlinedButton(onClick = { onReject(action) }, modifier = Modifier.weight(1f)) {
                                        Icon(Icons.Default.Close, null); Spacer(Modifier.width(4.dp)); Text("Reject")
                                    }
                                }
                                if (!reviewedIds.contains(action.id)) {
                                    Text("সম্পূর্ণ content না দেখে Approve করা যাবে না।", color = Muted, fontSize = 9.sp, modifier = Modifier.padding(top = 5.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    reviewing?.let { proposal ->
        AlertDialog(
            onDismissRequest = { reviewing = null },
            title = { Text("Review: ${proposal.path}", fontSize = 14.sp) },
            text = {
                Column(
                    Modifier.fillMaxWidth().heightIn(max = 440.dp).verticalScroll(rememberScrollState())
                ) {
                    Text(proposal.commitMessage, color = Muted, fontSize = 11.sp)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        proposal.content,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        lineHeight = 14.sp
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    reviewedIds = reviewedIds + proposal.id
                    reviewing = null
                }) { Text("I reviewed full content") }
            },
            dismissButton = {
                TextButton(onClick = { reviewing = null }) { Text("Close") }
            }
        )
    }
}

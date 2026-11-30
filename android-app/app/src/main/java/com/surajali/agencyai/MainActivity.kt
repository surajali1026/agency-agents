package com.surajali.agencyai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private val Ink = Color(0xFF0B1020)
private val Panel = Color(0xFF151D30)
private val Muted = Color(0xFF9AA8BD)
private val Accent = Color(0xFF8B9CFF)
private val Green = Color(0xFF48D6A0)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AgencyApp() }
    }
}
private enum class Tab(val label: String) { CHAT("Chat"), TEAM("AI Team"), GITHUB("GitHub"), APPROVALS("Approvals") }

@Composable
private fun AgencyApp() {
    var selected by remember { mutableStateOf(Tab.CHAT) }
    MaterialTheme(colorScheme = darkColorScheme(background = Ink, surface = Panel, primary = Accent, secondary = Green, onBackground = Color.White, onSurface = Color.White)) {
        Scaffold(containerColor = Ink, bottomBar = {
            NavigationBar(containerColor = Panel) {
                Tab.entries.forEach { tab ->
                    val icon = when (tab) {
                        Tab.CHAT -> Icons.Default.Chat
                        Tab.TEAM -> Icons.Default.Groups
                        Tab.GITHUB -> Icons.Default.Code
                        Tab.APPROVALS -> Icons.Default.VerifiedUser
                    }
                    NavigationBarItem(selected == tab, { selected = tab }, icon = { Icon(icon, tab.label) }, label = { Text(tab.label, fontSize = 10.sp) })
                }
            }
        }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp)) {
                Header()
                when (selected) {
                    Tab.CHAT -> ChatScreen()
                    Tab.TEAM -> TeamScreen()
                    Tab.GITHUB -> GitHubScreen()
                    Tab.APPROVALS -> ApprovalScreen()
                }
            }
        }
    }
}
@Composable
private fun Header() {
    Row(Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 18.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(42.dp).background(Color(0xFF27345B), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) { Icon(Icons.Default.AutoAwesome, null, tint = Accent) }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("AGENCY AI TEAM", fontSize = 11.sp, color = Muted, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
            Text("তোমার AI ডেভেলপমেন্ট টিম", fontSize = 17.sp, fontWeight = FontWeight.Bold)
        }
        Surface(color = Color(0xFF26382F), shape = RoundedCornerShape(50)) {
            Text("FREE-FIRST", Modifier.padding(horizontal = 10.dp, vertical = 6.dp), color = Green, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }
    }
}
@Composable
private fun SectionTitle(title: String, subtitle: String) {
    Text(title, fontSize = 23.sp, fontWeight = FontWeight.Bold)
    Text(subtitle, color = Muted, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp, bottom = 16.dp))
}
@Composable
private fun InfoCard(title: String, body: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Surface(color = Panel, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            Icon(icon, null, tint = Accent, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, fontWeight = FontWeight.SemiBold)
                Text(body, color = Muted, fontSize = 12.sp, lineHeight = 18.sp, modifier = Modifier.padding(top = 5.dp))
            }
        }
    }
}
@Composable
private fun ChatScreen() {
    var prompt by remember { mutableStateOf("") }
    val messages = remember { mutableStateListOf("স্বাগতম! তোমার AI Development Team প্রস্তুতির প্রথম ধাপ চলছে।") }
    Column(Modifier.fillMaxSize()) {
        SectionTitle("AI Workspace", "বাংলায় নির্দেশ দাও; গুরুত্বপূর্ণ পরিবর্তনের আগে অনুমতি লাগবে।")
        Surface(color = Panel, shape = RoundedCornerShape(18.dp), modifier = Modifier.weight(1f).fillMaxWidth()) {
            LazyColumn(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    Surface(color = Color(0xFF222E4A), shape = RoundedCornerShape(14.dp)) {
                        Text("Cloud AI এখনো সংযুক্ত নয়। এই সংস্করণে Chat UI তৈরি হয়েছে; Cloud backend যুক্ত হলে AI Agent execution চালু হবে।", Modifier.padding(12.dp), color = Color(0xFFD4DCFF), fontSize = 12.sp, lineHeight = 18.sp)
                    }
                }
                items(messages) { message ->
                    Surface(color = Color(0xFF202A40), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(message, Modifier.padding(12.dp), fontSize = 13.sp, lineHeight = 19.sp)
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(prompt, { prompt = it }, Modifier.weight(1f), placeholder = { Text("কী তৈরি করতে চাও?") }, shape = RoundedCornerShape(16.dp), maxLines = 3)
            Spacer(Modifier.width(8.dp))
            IconButton(onClick = {
                if (prompt.isNotBlank()) {
                    messages.add("তোমার নির্দেশ: $prompt")
                    messages.add("নির্দেশটি এই ডিভাইসে রাখা হয়েছে। Cloud AI backend এখনো যুক্ত হয়নি।")
                    prompt = ""
                }
            }, enabled = prompt.isNotBlank()) { Icon(Icons.Default.Send, "Send", tint = Accent) }
        }
        Text("এখনো কোনো AI request পাঠানো হচ্ছে না — backend setup বাকি।", color = Muted, fontSize = 10.sp, modifier = Modifier.padding(vertical = 8.dp))
    }
}
private data class Agent(val name: String, val role: String)
@Composable
private fun TeamScreen() {
    val agents = listOf(
        Agent("Mobile App Builder", "Native Android • Kotlin • Jetpack Compose"),
        Agent("UI Designer", "Mobile UX • Design System • Accessibility"),
        Agent("Backend Architect", "API • Database • Cloud architecture"),
        Agent("AI Engineer", "LLM integration • Agent orchestration"),
        Agent("DevOps Automator", "GitHub Actions • CI/CD • Cloud deployment"),
        Agent("Code Reviewer", "Security • Code quality • Reliability"),
        Agent("Testing & Evidence", "Build verification • Test reports")
    )
    Column(Modifier.fillMaxSize()) {
        SectionTitle("তোমার AI Team", "Agency Agents-এর specialist ভূমিকা।")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(agents) { agent ->
                Surface(color = Panel, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(40.dp).background(Color(0xFF27345B), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) { Icon(Icons.Default.SmartToy, null, tint = Accent) }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(agent.name, fontWeight = FontWeight.SemiBold)
                            Text(agent.role, color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 3.dp))
                        }
                    }
                }
            }
        }
    }
}
@Composable
private fun GitHubScreen() {
    val scope = rememberCoroutineScope()
    var repo by remember { mutableStateOf("surajali1026/agency-agents") }
    var result by remember { mutableStateOf("এখনো Repository পরীক্ষা করা হয়নি।") }
    var loading by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize()) {
        SectionTitle("GitHub Connect", "প্রথম ধাপে Public Repository metadata পরীক্ষা করা যাবে।")
        OutlinedTextField(repo, { repo = it }, Modifier.fillMaxWidth(), label = { Text("owner/repository") }, singleLine = true)
        Spacer(Modifier.height(10.dp))
        Button(onClick = {
            loading = true
            result = "পরীক্ষা করা হচ্ছে..."
            scope.launch {
                result = withContext(Dispatchers.IO) { fetchRepository(repo.trim()) }
                loading = false
            }
        }, enabled = !loading && repo.contains("/")) {
            if (loading) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else Icon(Icons.Default.Sync, null)
            Spacer(Modifier.width(8.dp))
            Text("Repository পরীক্ষা করো")
        }
        Spacer(Modifier.height(14.dp))
        InfoCard("Repository status", result, Icons.Default.AccountTree)
        InfoCard("Write access", "OAuth/PAT এখনো যুক্ত হয়নি। Branch, commit, PR বা file edit-এর আগে secure GitHub authentication লাগবে।", Icons.Default.Lock)
        InfoCard("Approval policy", "কোনো code edit, commit, push বা merge স্বয়ংক্রিয়ভাবে হবে না। প্রতিটি গুরুত্বপূর্ণ কাজের আগে তোমার অনুমতি লাগবে।", Icons.Default.VerifiedUser)
    }
}
private fun fetchRepository(name: String): String = try {
    val parts = name.split("/")
    require(parts.size == 2 && parts.all { it.isNotBlank() }) { "owner/repository ফরম্যাট দাও।" }
    val connection = (URL("https://api.github.com/repos/$name").openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = 10000
        readTimeout = 10000
        setRequestProperty("Accept", "application/vnd.github+json")
        setRequestProperty("User-Agent", "Agency-AI-Team-Android")
    }
    val code = connection.responseCode
    val stream = if (code in 200..299) connection.inputStream else connection.errorStream
    val body = stream.bufferedReader().use { it.readText() }
    connection.disconnect()
    if (code !in 200..299) "GitHub API error ($code): ${JSONObject(body).optString("message", "Unknown error")}"
    else {
        val json = JSONObject(body)
        "Connected: ${json.optString("full_name")}\nDefault branch: ${json.optString("default_branch")}\nStars: ${json.optInt("stargazers_count")}\nVisibility: ${if (json.optBoolean("private")) "Private" else "Public"}"
    }
} catch (e: Exception) { "Repository পরীক্ষা করা যায়নি: ${e.message ?: "Network error"}" }
@Composable
private fun ApprovalScreen() {
    Column(Modifier.fillMaxSize()) {
        SectionTitle("Approval Center", "তোমার নিয়ন্ত্রণই শেষ কথা।")
        Surface(color = Color(0xFF1B352E), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp)) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Shield, null, tint = Green, modifier = Modifier.size(28.dp))
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Approval-first mode", color = Green, fontWeight = FontWeight.Bold)
                    Text("অনুমতি ছাড়া কোনো repository পরিবর্তন নয়।", color = Color(0xFFC6EBDD), fontSize = 12.sp)
                }
            }
        }
        InfoCard("Pending actions", "এখন কোনো action queue নেই। Backend ও GitHub write access যুক্ত হলে প্রতিটি পরিবর্তনের diff এখানে দেখানো হবে।", Icons.Default.PendingActions)
        InfoCard("অনুমতি লাগবে", "File edit • Branch create • Commit • Push • Pull Request • Merge • Cloud deploy", Icons.Default.Rule)
        InfoCard("আগে করা যাবে", "Repository read, build log দেখা এবং plan তৈরি — কোনো পরিবর্তন ছাড়াই।", Icons.Default.Visibility)
    }
}

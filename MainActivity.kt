package com.topone.transformationos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.temporal.ChronoUnit

private val Ink = Color(0xFF0B1220)
private val Panel = Color(0xFF151F31)
private val Mint = Color(0xFF55D6A6)
private val Muted = Color(0xFF9AA9BD)
private val Gold = Color(0xFFF5C76A)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("top1pct_local", MODE_PRIVATE)
        setContent { TopOneApp(prefs) }
    }
}

data class Goal(val title: String, val category: String, val progress: Int)
data class JournalItem(val text: String, val date: String)
data class Habit(val bad: String, val replacement: String, val clean: Boolean)

@Composable
fun TopOneApp(prefs: android.content.SharedPreferences) {
    var tab by remember { mutableIntStateOf(0) }
    var day by remember { mutableStateOf(LocalDate.now().toString()) }
    val tasks = listOf("Five daily prayers", "Deep work session", "Dopamine discipline", "Body movement", "7+ hours sleep")
    val checks = remember { mutableStateMapOf<String, Boolean>().apply {
        tasks.forEach { put(it, prefs.getBoolean("$day:$it", false)) }
    } }
    var focus by remember { mutableIntStateOf(prefs.getInt("focus:$day", 0)) }
    var live by remember { mutableIntStateOf(prefs.getInt("live:$day", 0)) }
    var reflection by remember { mutableStateOf(prefs.getString("reflection:$day", "") ?: "") }
    val goals = remember { mutableStateListOf<Goal>().apply { addAll(loadGoals(prefs)) } }
    val learnings = remember { mutableStateListOf<JournalItem>().apply { addAll(loadJournal(prefs, "learning")) } }
    val achievements = remember { mutableStateListOf<JournalItem>().apply { addAll(loadJournal(prefs, "achievement")) } }
    val habits = remember { mutableStateListOf<Habit>().apply { addAll(loadHabits(prefs)) } }
    val completed = checks.values.count { it }
    val score = (completed * 100 / tasks.size)
    val today = LocalDate.now()

    MaterialTheme(colorScheme = darkColorScheme(primary = Mint, background = Ink, surface = Panel, onSurface = Color.White)) {
        Scaffold(containerColor = Ink, bottomBar = {
            NavigationBar(containerColor = Panel, contentColor = Color.White) {
                listOf("Command", "Analytics", "Goals", "Vault").forEachIndexed { i, label ->
                    NavigationBarItem(selected = tab == i, onClick = { tab = i }, icon = {
                        Icon(when (i) { 0 -> Icons.Default.Bolt; 1 -> Icons.Default.CalendarMonth; 2 -> Icons.Default.TrackChanges; else -> Icons.Default.AutoStories }, label)
                    }, label = { Text(label) }, colors = NavigationBarItemDefaults.colors(selectedIconColor = Mint, indicatorColor = Color(0xFF263C4C), selectedTextColor = Mint, unselectedTextColor = Muted))
                }
            }
        }) { pad ->
            when (tab) {
                0 -> DailyCommand(Modifier.padding(pad), day, { day = it; tasks.forEach { t -> checks[t] = prefs.getBoolean("${it}:$t", false) }; focus = prefs.getInt("focus:$it", 0); live = prefs.getInt("live:$it", 0); reflection = prefs.getString("reflection:$it", "") ?: "" }, tasks, checks, { k, v -> checks[k] = v; prefs.edit().putBoolean("$day:$k", v).apply() }, focus, { focus = it; prefs.edit().putInt("focus:$day", it).apply() }, live, { live = it; prefs.edit().putInt("live:$day", it).apply() }, reflection, { reflection = it; prefs.edit().putString("reflection:$day", it).apply() }, score, completed, learnings, achievements, habits, prefs)
                1 -> AnalyticsScreen(Modifier.padding(pad), prefs, checks, tasks)
                2 -> GoalsScreen(Modifier.padding(pad), goals, { goals.add(it); saveGoals(prefs, goals) }, { index, g -> goals[index] = g; saveGoals(prefs, goals) }, { goals.removeAt(it); saveGoals(prefs, goals) }, habits, { habits.add(it); saveHabits(prefs, habits) }, { i, h -> habits[i] = h; saveHabits(prefs, habits) })
                else -> VaultScreen(Modifier.padding(pad), learnings, achievements, { text -> learnings.add(0, JournalItem(text, today.toString())); saveJournal(prefs, "learning", learnings) }, { text -> achievements.add(0, JournalItem(text, today.toString())); saveJournal(prefs, "achievement", achievements) })
            }
        }
    }
}

@Composable fun Page(modifier: Modifier = Modifier, title: String, subtitle: String? = null, content: @Composable ColumnScope.() -> Unit) {
    LazyColumn(modifier.fillMaxSize().padding(horizontal = 18.dp), contentPadding = PaddingValues(top = 22.dp, bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Column { Text("TOP 1%  /  TRANSFORMATION OS", color = Mint, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold); Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Color.White); if (subtitle != null) Text(subtitle, color = Muted, style = MaterialTheme.typography.bodyMedium) } }
        item { Column(verticalArrangement = Arrangement.spacedBy(14.dp), content = content) }
    }
}
@Composable fun CardBox(content: @Composable ColumnScope.() -> Unit) { Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content) } }
@Composable fun DailyCommand(modifier: Modifier, day: String, setDay: (String)->Unit, tasks: List<String>, checks: MutableMap<String, Boolean>, onCheck: (String,Boolean)->Unit, focus: Int, setFocus:(Int)->Unit, live:Int, setLive:(Int)->Unit, reflection:String, setReflection:(String)->Unit, score:Int, completed:Int, learnings:List<JournalItem>, achievements:List<JournalItem>, habits:List<Habit>, prefs:android.content.SharedPreferences) {
    var showNight by remember { mutableStateOf(false) }
    Page(modifier, "Daily Command", "Small promises. Kept daily.") {
        CardBox {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Column { Text("TODAY'S VERDICT", color = Muted); Text(if (score == 100) "All pillars complete" else if (score >= 60) "Strong progress" else "Build momentum", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }; Box(contentAlignment = Alignment.Center, modifier = Modifier.size(76.dp).background(Color(0xFF203A3A), CircleShape)) { Text("$score%", color = Mint, fontWeight = FontWeight.Bold) } }
            LinearProgressIndicator(progress = { score / 100f }, modifier = Modifier.fillMaxWidth(), color = Mint, trackColor = Color(0xFF334155))
            Text("$completed / ${tasks.size} pillars complete", color = Muted)
        }
        CardBox {
            Text("FOUR PILLARS + RECOVERY", color = Gold, fontWeight = FontWeight.Bold)
            tasks.forEach { task -> Row(Modifier.fillMaxWidth().clickable { onCheck(task, !(checks[task] ?: false)) }, verticalAlignment = Alignment.CenterVertically) { Checkbox(checked = checks[task] ?: false, onCheckedChange = { onCheck(task, it) }, colors = CheckboxDefaults.colors(checkedColor = Mint)); Text(task, color = Color.White, modifier = Modifier.weight(1f)); if (checks[task] == true) Icon(Icons.Default.CheckCircle, null, tint = Mint) } }
            Text("Jummah protocol: prepare early • attend khutbah • send salawat • review the week", color = Muted, style = MaterialTheme.typography.bodySmall)
            Text("Ramadan mode 2027: enable a lighter daytime workload, protect salah, Qur’an and sleep.", color = Muted, style = MaterialTheme.typography.bodySmall)
        }
        CardBox {
            Text("LIVE TIME × FOCUS", color = Gold, fontWeight = FontWeight.Bold)
            Text("Focused minutes", color = Muted); NumberStepper(focus, setFocus, 0, 720, "min")
            Text("Available / live minutes", color = Muted); NumberStepper(live, setLive, 0, 960, "min")
            val ratio = if (live > 0) (focus * 100 / live).coerceAtMost(100) else 0
            Text("Focus efficiency: $ratio%", color = Mint, fontWeight = FontWeight.Bold)
        }
        CardBox { Text("DOPAMINE TRAFFIC LIGHT", color = Gold, fontWeight = FontWeight.Bold); Text("GREEN  •  Prayer, study, exercise, reading, meaningful rest", color = Mint); Text("AMBER  •  Social media with a timer; entertainment after priorities", color = Gold); Text("RED  •  Compulsive scrolling, porn, binge loops, phone during deep work", color = Color(0xFFFF8585)) }
        CardBox {
            Text("QUICK NIGHT SHUTDOWN", color = Gold, fontWeight = FontWeight.Bold)
            OutlinedTextField(reflection, setReflection, modifier = Modifier.fillMaxWidth(), label = { Text("What went well? What changes tomorrow?") }, minLines = 3)
            Button(onClick = { showNight = true }, colors = ButtonDefaults.buttonColors(containerColor = Mint, contentColor = Ink)) { Text("Review tonight") }
            if (showNight) AlertDialog(onDismissRequest = { showNight = false }, confirmButton = { TextButton(onClick = { showNight = false }) { Text("Close") } }, title = { Text("Nightly report") }, text = { Text("Pillars: $completed/${tasks.size}\nLearning logged: ${learnings.size}\nAchievements: ${achievements.size}\nHabit replacements: ${habits.count { it.clean }} clean today\n\n$reflection") })
        }
        Text("Never Miss Twice: if yesterday slipped, make the smallest useful action today.", color = Gold, fontWeight = FontWeight.SemiBold)
    }
}
@Composable fun NumberStepper(value:Int, change:(Int)->Unit, min:Int, max:Int, suffix:String) { Row(verticalAlignment = Alignment.CenterVertically) { IconButton(onClick = { change((value-15).coerceAtLeast(min)) }) { Icon(Icons.Default.Remove, null) }; Text("$value $suffix", color = Color.White, fontWeight = FontWeight.Bold); IconButton(onClick = { change((value+15).coerceAtMost(max)) }) { Icon(Icons.Default.Add, null) } } }

@Composable fun AnalyticsScreen(modifier: Modifier, prefs:android.content.SharedPreferences, checks:Map<String,Boolean>, tasks:List<String>) {
    val start = LocalDate.of(2026,12,1); val days = (0 until 121).map { start.plusDays(it.toLong()) }
    Page(modifier, "121-day Analytics", "December 2026 — March 2027 • local daily records") {
        CardBox { Text("121-DAY CONSISTENCY MAP", color = Gold, fontWeight = FontWeight.Bold); Text("Each square represents a calendar day. Dark = not logged; brighter = more pillars completed.", color = Muted, style = MaterialTheme.typography.bodySmall)
            listOf("DEC 2026" to days.take(31), "JAN 2027" to days.drop(31).take(31), "FEB 2027" to days.drop(62).take(28), "MAR 2027" to days.drop(90).take(31)).forEach { (month, dates) ->
                Text(month, color = Color.White, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) { dates.forEach { d -> val count = tasks.count { prefs.getBoolean("${d}:$it", false) }; val c = when(count) { 0 -> Color(0xFF263244); 1,2 -> Color(0xFF285C54); 3,4 -> Color(0xFF319879); else -> Mint }; Box(Modifier.weight(1f).aspectRatio(1f).background(c, RoundedCornerShape(3.dp))) } }
            }
        }
        CardBox { Text("PILLAR PERFORMANCE", color = Gold, fontWeight = FontWeight.Bold); tasks.forEach { task -> val count = days.count { prefs.getBoolean("${it}:$task", false) }; Column { Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(task, color = Color.White); Text("$count / 121", color = Mint) }; LinearProgressIndicator(progress = { count / 121f }, modifier = Modifier.fillMaxWidth(), color = Mint, trackColor = Color(0xFF334155)) } } }
        CardBox { Text("WEEKLY AUDIT", color = Gold, fontWeight = FontWeight.Bold); Text("Every 7 days: review consistency, identify the biggest friction point, choose one adjustment, and schedule the next week.", color = Muted) }
    }
}

@Composable fun GoalsScreen(modifier:Modifier, goals:MutableList<Goal>, add:(Goal)->Unit, edit:(Int,Goal)->Unit, delete:(Int)->Unit, habits:MutableList<Habit>, addHabit:(Habit)->Unit, editHabit:(Int,Habit)->Unit) {
    var title by remember { mutableStateOf("") }; var category by remember { mutableStateOf("Career / Skills") }; var progress by remember { mutableIntStateOf(0) }
    var bad by remember { mutableStateOf("") }; var good by remember { mutableStateOf("") }
    Page(modifier, "Goals & Habit Change", "Build the system. Measure the inputs.") {
        CardBox { Text("ONE-YEAR GOALS", color = Gold, fontWeight = FontWeight.Bold); OutlinedTextField(title, { title=it }, modifier=Modifier.fillMaxWidth(), label={Text("Add a goal")}); var expanded by remember { mutableStateOf(false) }; Box { OutlinedButton(onClick={expanded=true}) { Text(category) }; DropdownMenu(expanded, {expanded=false}) { listOf("Career / Skills","Education / IELTS / Admission","Fitness","Deen / Mindset").forEach { DropdownMenuItem(text={Text(it)}, onClick={ {category=it;expanded=false} }) } } }; Text("Initial progress: $progress%", color=Muted); Slider(progress.toFloat(), {progress=it.toInt()}, valueRange=0f..100f); Button(onClick={ if(title.isNotBlank()){add(Goal(title.trim(),category,progress));title="";progress=0} }, enabled=title.isNotBlank(), colors=ButtonDefaults.buttonColors(containerColor=Mint,contentColor=Ink)) { Text("Add goal") } }
        goals.forEachIndexed { i,g -> CardBox { Row(verticalAlignment=Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text(g.title,color=Color.White,fontWeight=FontWeight.Bold); Text(g.category,color=Muted,style=MaterialTheme.typography.bodySmall) }; IconButton(onClick={delete(i)}) { Icon(Icons.Default.Delete,null,tint=Color(0xFFFF8585)) } }; Text("${g.progress}%",color=Mint); Slider(g.progress.toFloat(), { edit(i,g.copy(progress=it.toInt())) }, valueRange=0f..100f) } }
        CardBox { Text("MUST-CHANGE HABITS", color=Gold,fontWeight=FontWeight.Bold); OutlinedTextField(bad,{bad=it},modifier=Modifier.fillMaxWidth(),label={Text("Bad habit / trigger")}); OutlinedTextField(good,{good=it},modifier=Modifier.fillMaxWidth(),label={Text("Good replacement action")}); Button(onClick={if(bad.isNotBlank()&&good.isNotBlank()){addHabit(Habit(bad.trim(),good.trim(),false));bad="";good=""}},enabled=bad.isNotBlank()&&good.isNotBlank(),colors=ButtonDefaults.buttonColors(containerColor=Mint,contentColor=Ink)){Text("Add replacement")}; Text("Daily clean check",color=Muted) }
        habits.forEachIndexed { i,h -> CardBox { Text("${h.bad}  →  ${h.replacement}",color=Color.White); Row(verticalAlignment=Alignment.CenterVertically) { Checkbox(h.clean,{editHabit(i,h.copy(clean=it))},colors=CheckboxDefaults.colors(checkedColor=Mint)); Text(if(h.clean) "Clean today" else "Mark clean today",color=if(h.clean)Mint else Muted); Spacer(Modifier.weight(1f)); IconButton(onClick={habits.removeAt(i)}) { Icon(Icons.Default.Delete,null,tint=Color(0xFFFF8585)) } } } }
    }
}

@Composable fun VaultScreen(modifier:Modifier, learning:MutableList<JournalItem>, achievements:MutableList<JournalItem>, addLearning:(String)->Unit, addAchievement:(String)->Unit) {
    var learn by remember { mutableStateOf("") }; var achieve by remember { mutableStateOf("") }; var query by remember { mutableStateOf("") }; var filter by remember { mutableStateOf("All") }
    Page(modifier,"Knowledge & Achievement Vault","A searchable record of evidence and growth.") {
        CardBox { Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) { Column { Text("LEARNED",color=Muted); Text("${learning.size}",color=Mint,style=MaterialTheme.typography.headlineMedium) }; Column { Text("ACHIEVEMENTS",color=Muted); Text("${achievements.size}",color=Gold,style=MaterialTheme.typography.headlineMedium) } } }
        CardBox { Text("LOG NEW LEARNING",color=Gold,fontWeight=FontWeight.Bold); OutlinedTextField(learn,{learn=it},modifier=Modifier.fillMaxWidth(),label={Text("What did you learn today?")}); Button(onClick={if(learn.isNotBlank()){addLearning(learn.trim());learn=""}},enabled=learn.isNotBlank(),colors=ButtonDefaults.buttonColors(containerColor=Mint,contentColor=Ink)){Text("Save learning")}; Divider(color=Color(0xFF334155)); Text("RECORD AN ACHIEVEMENT",color=Gold,fontWeight=FontWeight.Bold); OutlinedTextField(achieve,{achieve=it},modifier=Modifier.fillMaxWidth(),label={Text("What did you complete or achieve?")}); Button(onClick={if(achieve.isNotBlank()){addAchievement(achieve.trim());achieve=""}},enabled=achieve.isNotBlank(),colors=ButtonDefaults.buttonColors(containerColor=Mint,contentColor=Ink)){Text("Save achievement")} }
        CardBox { OutlinedTextField(query,{query=it},modifier=Modifier.fillMaxWidth(),label={Text("Search your vault")}); Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) { listOf("All","Learning","Achievements").forEach { FilterChip(selected=filter==it,onClick={filter=it},label={Text(it)}) } } }
        val entries = buildList { if(filter!="Achievements") learning.forEach { add(Triple("LEARNING",it.text,it.date)) }; if(filter!="Learning") achievements.forEach { add(Triple("ACHIEVEMENT",it.text,it.date)) } }.filter { it.second.contains(query,true) }
        entries.forEach { (kind,text,date) -> CardBox { Text(kind,color=if(kind=="LEARNING")Mint else Gold,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.labelSmall); Text(text,color=Color.White); Text(date,color=Muted,style=MaterialTheme.typography.bodySmall) } }
    }
}

private fun loadGoals(p:android.content.SharedPreferences):List<Goal> = runCatching { val a=JSONArray(p.getString("goals","[]")); (0 until a.length()).map { val o=a.getJSONObject(it); Goal(o.getString("title"),o.getString("category"),o.getInt("progress")) } }.getOrDefault(emptyList())
private fun saveGoals(p:android.content.SharedPreferences, list:List<Goal>) { val a=JSONArray(); list.forEach { a.put(JSONObject().put("title",it.title).put("category",it.category).put("progress",it.progress)) }; p.edit().putString("goals",a.toString()).apply() }
private fun loadJournal(p:android.content.SharedPreferences,key:String):List<JournalItem> = runCatching { val a=JSONArray(p.getString(key,"[]")); (0 until a.length()).map { JournalItem(a.getJSONObject(it).getString("text"),a.getJSONObject(it).getString("date")) } }.getOrDefault(emptyList())
private fun saveJournal(p:android.content.SharedPreferences,key:String,list:List<JournalItem>) { val a=JSONArray(); list.forEach { a.put(JSONObject().put("text",it.text).put("date",it.date)) }; p.edit().putString(key,a.toString()).apply() }
private fun loadHabits(p:android.content.SharedPreferences):List<Habit> = runCatching { val a=JSONArray(p.getString("habits","[]")); (0 until a.length()).map { val o=a.getJSONObject(it); Habit(o.getString("bad"),o.getString("replacement"),o.getBoolean("clean")) } }.getOrDefault(emptyList())
private fun saveHabits(p:android.content.SharedPreferences,list:List<Habit>) { val a=JSONArray(); list.forEach { a.put(JSONObject().put("bad",it.bad).put("replacement",it.replacement).put("clean",it.clean)) }; p.edit().putString("habits",a.toString()).apply() }

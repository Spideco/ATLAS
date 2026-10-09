package com.atlas.academic

import android.Manifest
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.app.AlarmManager
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.atlas.academic.data.*
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.DayOfWeek
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val viewModel by viewModels<MainViewModel>()
    private val notificationPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !getSystemService(AlarmManager::class.java).canScheduleExactAlarms()) {
            startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:$packageName")))
        }
        setContent { AtlasApp(viewModel) }
    }
}

private val AtlasBlue = Color(0xFF004AAD)
private val BrightBlue = Color(0xFF1478E8)
private val Panel = Color(0xFF0B2A4F)
private val Background = Color(0xFF061A33)
private val SecondaryText = Color(0xFFA8BDD8)
private val AtlasFontFamily = FontFamily(Font(R.font.plus_jakarta_sans))
private val FabEndPadding = 24.dp
private val FabBottomPadding = 24.dp
private val AtlasTypography = Typography().let { base ->
    base.copy(
        displayLarge = base.displayLarge.copy(fontFamily = AtlasFontFamily),
        displayMedium = base.displayMedium.copy(fontFamily = AtlasFontFamily),
        displaySmall = base.displaySmall.copy(fontFamily = AtlasFontFamily),
        headlineLarge = base.headlineLarge.copy(fontFamily = AtlasFontFamily),
        headlineMedium = base.headlineMedium.copy(fontFamily = AtlasFontFamily),
        headlineSmall = base.headlineSmall.copy(fontFamily = AtlasFontFamily),
        titleLarge = base.titleLarge.copy(fontFamily = AtlasFontFamily),
        titleMedium = base.titleMedium.copy(fontFamily = AtlasFontFamily),
        titleSmall = base.titleSmall.copy(fontFamily = AtlasFontFamily),
        bodyLarge = base.bodyLarge.copy(fontFamily = AtlasFontFamily),
        bodyMedium = base.bodyMedium.copy(fontFamily = AtlasFontFamily),
        bodySmall = base.bodySmall.copy(fontFamily = AtlasFontFamily),
        labelLarge = base.labelLarge.copy(fontFamily = AtlasFontFamily),
        labelMedium = base.labelMedium.copy(fontFamily = AtlasFontFamily),
        labelSmall = base.labelSmall.copy(fontFamily = AtlasFontFamily)
    )
}

@Composable private fun AtlasApp(vm: MainViewModel) {
    val tasks by vm.tasks.collectAsState(); val subjects by vm.subjects.collectAsState(); val quick by vm.quickReminders.collectAsState()
    var tab by remember { mutableIntStateOf(0) }
    MaterialTheme(
        colorScheme = darkColorScheme(primary = AtlasBlue, onPrimary = Color.White, secondary = Color(0xFF58A6FF), surface = Panel, onSurface = Color(0xFFF5F8FF), onSurfaceVariant = SecondaryText, background = Background, onBackground = Color(0xFFF5F8FF)),
        typography = AtlasTypography
    ) {
        Scaffold(containerColor = Background, bottomBar = {
NavigationBar(containerColor = Color.Transparent, windowInsets = WindowInsets.navigationBars) {
                listOf("InÃ­cio" to Icons.Outlined.Home, "Disciplinas" to Icons.Outlined.Book, "Tarefas" to Icons.Outlined.Assignment, "Lembretes" to Icons.Outlined.Notifications).forEachIndexed { i, (label, icon) ->
                    NavigationBarItem(
                        selected = tab == i,
                        onClick = { tab = i },
                        icon = {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(icon, contentDescription = label)
                                Text(label, style = MaterialTheme.typography.labelSmall)
                                Spacer(Modifier.height(4.dp))
                                Box(Modifier.width(22.dp).height(3.dp).background(if (tab == i) Color.White else Color.Transparent, RoundedCornerShape(50)))
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = Color.White, selectedTextColor = Color.White, unselectedIconColor = Color(0xFFB6D1F2), unselectedTextColor = Color(0xFFB6D1F2), indicatorColor = Color.Transparent)
                    )
                }
            }
        }) { padding -> Box(Modifier.fillMaxSize().padding(padding)) { when(tab) {
            0 -> HomeScreen(tasks, quick, onTaskDone = vm::complete, onOpenTasks = { tab = 2 }, onOpenReminders = { tab = 3 })
            1 -> SubjectsScreen(subjects, vm::saveSubject, vm::deleteSubject)
            2 -> TasksScreen(tasks, subjects, vm::saveTask, vm::deleteTask, vm::complete)
            else -> QuickRemindersScreen(quick, vm::saveQuick, vm::deleteQuick)
        } } }
    }
}

@Composable private fun ScreenTitle(title: String, subtitle: String) = Column(Modifier.padding(24.dp, 20.dp, 24.dp, 12.dp)) { Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold); Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant) }
@Composable private fun GlassCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) = Card(modifier = modifier, shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Panel), border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF174477))) { Column(Modifier.padding(16.dp), content = content) }

@Composable private fun HomeScreen(
    tasks: List<TaskWithSubject>,
    quick: List<QuickReminderEntity>,
    onTaskDone: (TaskWithSubject, Boolean) -> Unit,
    onOpenTasks: () -> Unit,
    onOpenReminders: () -> Unit
) {
    val today = LocalDate.now()
    var selectedDate by remember { mutableStateOf(today) }
    val upcoming = tasks.filter { !it.isCompleted && !it.dueDate.isBefore(today) }.minByOrNull { it.dueDate }
    val dayTasks = tasks.filter { !it.isCompleted && it.dueDate == selectedDate }
    val dateLabel = selectedDate.format(DateTimeFormatter.ofPattern("dd 'de' MMMM", Locale("pt", "BR")))

    LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Row(Modifier.fillMaxWidth().padding(start = 24.dp, end = 16.dp, top = 18.dp, bottom = 22.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(54.dp).background(Color(0xFF0B3564), CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.Person, null, tint = Color(0xFF8EC5FF), modifier = Modifier.size(30.dp))
                }
                Column(Modifier.weight(1f).padding(start = 14.dp)) {
                    Text("Olá 👋", color = SecondaryText, style = MaterialTheme.typography.bodyMedium)
                    Text("Sua rotina de estudos", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
                IconButton(onClick = onOpenReminders, modifier = Modifier.size(52.dp).background(Color(0xFF0A2B52), CircleShape)) {
                    Icon(Icons.Outlined.NotificationsNone, "Abrir lembretes", tint = Color(0xFF69B4FF))
                }
            }
        }
        item { Text("Hoje", style = MaterialTheme.typography.titleLarge, color = Color(0xFFDCEAFF), modifier = Modifier.padding(start = 24.dp, bottom = 14.dp)) }
        item { FeaturedTask(upcoming, onOpenTasks, Modifier.fillMaxWidth().padding(horizontal = 18.dp)) }
        item { DateSelector(today, selectedDate, onSelect = { selectedDate = it }) }
        item {
            Row(Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(if (selectedDate == today) "Agenda de hoje" else "Agenda · $dateLabel", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                Text("${dayTasks.size}", color = SecondaryText, style = MaterialTheme.typography.bodyMedium)
            }
        }
        if (dayTasks.isEmpty()) {
            item { Text(if (selectedDate == today) "Nenhuma tarefa para hoje." else "Nenhuma tarefa nesta data.", modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp), color = SecondaryText) }
        } else {
            item {
                Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp).background(Panel, RoundedCornerShape(18.dp)).border(1.dp, Color(0xFF174477), RoundedCornerShape(18.dp)).padding(horizontal = 16.dp)) {
                    dayTasks.forEachIndexed { index, task ->
                        AgendaTaskRow(task, onTaskDone)
                        if (index < dayTasks.lastIndex) HorizontalDivider(color = Color(0xFF1D4169))
                    }
                }
            }
        }
        if (quick.isNotEmpty()) {
            item { Text("Lembretes", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 22.dp, bottom = 8.dp)) }
            items(quick.take(3), key = { it.id }) { ReminderRow(it) }
        }
    }
}

@Composable private fun FeaturedTask(task: TaskWithSubject?, onOpenTasks: () -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.background(AtlasBlue, RoundedCornerShape(24.dp)).border(1.dp, Color(0xFF3785E6), RoundedCornerShape(24.dp)).padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Event, null, tint = Color(0xFF8CC7FF), modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(7.dp))
                Text(if (task == null) "Seu planejamento" else "Próximo prazo", color = Color(0xFFB9D7FF), style = MaterialTheme.typography.labelMedium)
            }
            Spacer(Modifier.height(12.dp))
            Text(task?.title ?: "Organize seus estudos", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, lineHeight = 29.sp)
            Spacer(Modifier.height(5.dp))
            Text(task?.let { "${it.subjectName ?: "Sem disciplina"} · entrega ${it.dueDate.format(DateTimeFormatter.ofPattern("dd/MM"))}" } ?: "Cadastre uma tarefa para acompanhar seus prazos.", color = Color(0xFFD1E4FF), style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(14.dp))
            TextButton(onClick = onOpenTasks, contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp), colors = ButtonDefaults.textButtonColors(containerColor = BrightBlue, contentColor = Color.White), shape = RoundedCornerShape(10.dp)) {
                Text("Ver tarefas", fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(Modifier.width(8.dp))
        Icon(Icons.Outlined.MenuBook, null, tint = Color(0xFFA9D2FF), modifier = Modifier.size(64.dp))
    }
}

@Composable private fun DateSelector(today: LocalDate, selected: LocalDate, onSelect: (LocalDate) -> Unit) {
    val monday = today.with(DayOfWeek.MONDAY)
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(start = 18.dp, end = 18.dp, top = 22.dp), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
        (0..6).forEach { offset ->
            val day = monday.plusDays(offset.toLong())
            val active = selected == day
            Column(Modifier.width(49.dp).height(78.dp).background(if (active) Color.White else AtlasBlue, RoundedCornerShape(25.dp)).then(if (active) Modifier else Modifier.border(1.dp, Color(0xFF1761B6), RoundedCornerShape(25.dp))).clickable { onSelect(day) }, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text(day.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale("pt", "BR")).uppercase(), color = if (active) AtlasBlue else Color(0xFFBBD7F7), style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.height(3.dp))
                Text(day.dayOfMonth.toString(), color = if (active) Background else Color.White, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable private fun AgendaTaskRow(task: TaskWithSubject, onDone: (TaskWithSubject, Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 76.dp).padding(vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(48.dp).background(Color(0xFF0A3B76), CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Outlined.Alarm, null, tint = Color(0xFF4C9FFF), modifier = Modifier.size(24.dp))
        }
        Column(Modifier.weight(1f).padding(start = 13.dp, end = 6.dp)) {
            Text(task.title, fontWeight = FontWeight.SemiBold, maxLines = 1)
            Text("${task.subjectName ?: "Sem disciplina"} · entrega ${task.dueDate.format(DateTimeFormatter.ofPattern("dd/MM"))}", color = SecondaryText, style = MaterialTheme.typography.bodySmall, maxLines = 1)
        }
        Checkbox(task.isCompleted, { onDone(task, it) }, colors = CheckboxDefaults.colors(checkedColor = BrightBlue, uncheckedColor = Color(0xFF85A6CE)))
    }
}
@Composable private fun Stat(label:String, value:String, modifier:Modifier) = GlassCard(modifier) { Text(value, style=MaterialTheme.typography.headlineMedium, color=AtlasBlue, fontWeight=FontWeight.Bold); Text(label, color=MaterialTheme.colorScheme.onSurfaceVariant) }
@Composable private fun Empty(message:String) = Text(message, modifier=Modifier.padding(horizontal=24.dp, vertical=16.dp), color=MaterialTheme.colorScheme.onSurfaceVariant)
@Composable private fun TaskRow(task:TaskWithSubject, onDone:(TaskWithSubject,Boolean)->Unit) = GlassCard(Modifier.fillMaxWidth().padding(horizontal=24.dp, vertical=5.dp)) { Row(verticalAlignment=Alignment.CenterVertically) { Checkbox(task.isCompleted, {onDone(task,it)}); Column(Modifier.weight(1f)) { Text(task.title, fontWeight=FontWeight.SemiBold); Text("${task.subjectName ?: "Sem disciplina"} · ${task.dueDate.format(DateTimeFormatter.ofPattern("dd/MM"))}", color=MaterialTheme.colorScheme.onSurfaceVariant, style=MaterialTheme.typography.bodySmall) } } }
@Composable private fun ReminderRow(item:QuickReminderEntity) { val whenText=Instant.ofEpochMilli(item.triggerAt).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("dd/MM · HH:mm")); GlassCard(Modifier.fillMaxWidth().padding(horizontal=24.dp,vertical=5.dp)) { Row(verticalAlignment=Alignment.CenterVertically) { Icon(Icons.Outlined.Alarm, null, tint=AtlasBlue); Spacer(Modifier.width(12.dp)); Column { Text(item.title, fontWeight=FontWeight.SemiBold); Text(whenText, color=MaterialTheme.colorScheme.onSurfaceVariant) } } } }

@Composable private fun SubjectsScreen(items: List<SubjectEntity>, save:(SubjectEntity)->Unit, delete:(SubjectEntity)->Unit) {
    var edit by remember { mutableStateOf<SubjectEntity?>(null) }; var creating by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxSize()) { LazyColumn(contentPadding=PaddingValues(bottom=96.dp)) { item { ScreenTitle("Disciplinas", "Organize as matérias do seu semestre.") }; if(items.isEmpty()) item { Empty("Cadastre sua primeira disciplina.") }; items(items, key={it.id}) { s -> GlassCard(Modifier.fillMaxWidth().padding(horizontal=24.dp,vertical=5.dp)) { Row(verticalAlignment=Alignment.CenterVertically) { Box(Modifier.size(12.dp).background(Color(s.color), RoundedCornerShape(50))); Spacer(Modifier.width(12.dp)); Text(s.name, Modifier.weight(1f), fontWeight=FontWeight.SemiBold); IconButton({edit=s}) { Icon(Icons.Outlined.Edit, "Editar") }; IconButton({delete(s)}) { Icon(Icons.Outlined.Delete, "Excluir") } } } } }
        FloatingActionButton({creating=true}, Modifier.align(Alignment.BottomEnd).padding(end = FabEndPadding, bottom = FabBottomPadding), containerColor=AtlasBlue, contentColor=Color.White) { Icon(Icons.Outlined.Add, "Adicionar disciplina") }
    }
    if(creating || edit != null) SubjectDialog(edit, { save(it); creating=false; edit=null }, {creating=false;edit=null})
}
@Composable private fun SubjectDialog(existing:SubjectEntity?, save:(SubjectEntity)->Unit, dismiss:()->Unit) { var name by remember(existing) { mutableStateOf(existing?.name ?: "") }; AlertDialog(onDismissRequest=dismiss, title={Text(if(existing==null) "Nova disciplina" else "Editar disciplina")}, text={OutlinedTextField(name,{name=it},label={Text("Nome da disciplina")},singleLine=true)}, confirmButton={TextButton({if(name.isNotBlank()) save(SubjectEntity(existing?.id?:0,name.trim()))}) {Text("Salvar")}}, dismissButton={TextButton(dismiss){Text("Cancelar")}}) }

@Composable private fun TasksScreen(items:List<TaskWithSubject>, subjects:List<SubjectEntity>, save:(TaskForm)->Unit, delete:(TaskWithSubject)->Unit, done:(TaskWithSubject,Boolean)->Unit) {
    var edit by remember { mutableStateOf<TaskWithSubject?>(null) }; var creating by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxSize()) { LazyColumn(contentPadding=PaddingValues(bottom=96.dp)) { item { ScreenTitle("Tarefas", "Entregas, prazos e notificações.") }; if(items.isEmpty()) item { Empty("Nenhuma tarefa cadastrada.") }; items(items, key={it.id}) { t -> GlassCard(Modifier.fillMaxWidth().padding(horizontal=24.dp,vertical=5.dp)) { Row(verticalAlignment=Alignment.CenterVertically) { Checkbox(t.isCompleted,{done(t,it)}); Column(Modifier.weight(1f)) { Text(t.title, fontWeight=FontWeight.SemiBold); Text("${t.subjectName ?: "Sem disciplina"} · entrega ${t.dueDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))}", style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant) }; IconButton({edit=t}){Icon(Icons.Outlined.Edit,null)}; IconButton({delete(t)}){Icon(Icons.Outlined.Delete,null)} } } } }
        FloatingActionButton({creating=true},Modifier.align(Alignment.BottomEnd).padding(end = FabEndPadding, bottom = FabBottomPadding),containerColor=AtlasBlue,contentColor=Color.White){Icon(Icons.Outlined.Add,"Nova tarefa")}
    }; if(creating || edit!=null) TaskDialog(edit,subjects,{save(it);creating=false;edit=null},{creating=false;edit=null})
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun TaskDialog(existing:TaskWithSubject?, subjects:List<SubjectEntity>, save:(TaskForm)->Unit, dismiss:()->Unit) {
    var title by remember(existing){mutableStateOf(existing?.title?:"")}; var date by remember(existing){mutableStateOf(existing?.dueDate?:LocalDate.now())}; var reminderTime by remember(existing){mutableStateOf(existing?.reminderTime?:LocalTime.of(9, 0))}; var subjectId by remember(existing){mutableStateOf(existing?.subjectId)}; var reminder by remember(existing){mutableStateOf(existing?.reminder?:TaskReminder.NONE)}; var subjectOpen by remember{mutableStateOf(false)}; var reminderOpen by remember{mutableStateOf(false)}; val context=LocalContext.current
    AlertDialog(onDismissRequest=dismiss,title={Text(if(existing==null) "Nova tarefa" else "Editar tarefa")},text={Column(verticalArrangement=Arrangement.spacedBy(8.dp)){OutlinedTextField(title,{title=it},label={Text("Nome da tarefa")},singleLine=true); ExposedDropdownMenuBox(subjectOpen,{subjectOpen=!subjectOpen}) { OutlinedTextField(subjects.find{it.id==subjectId}?.name?:"Sem disciplina",{},readOnly=true,label={Text("Disciplina")},trailingIcon={ExposedDropdownMenuDefaults.TrailingIcon(subjectOpen)},modifier=Modifier.menuAnchor().fillMaxWidth()); ExposedDropdownMenu(subjectOpen,{subjectOpen=false}) { DropdownMenuItem({Text("Sem disciplina")},{subjectId=null;subjectOpen=false});subjects.forEach{s->DropdownMenuItem({Text(s.name)},{subjectId=s.id;subjectOpen=false})} } }; OutlinedButton({ val d=date; DatePickerDialog(context,{_,y,m,day->date=LocalDate.of(y,m+1,day)},d.year,d.monthValue-1,d.dayOfMonth).show()},Modifier.fillMaxWidth()){Text("Entrega: ${date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))}")}; ExposedDropdownMenuBox(reminderOpen,{reminderOpen=!reminderOpen}){OutlinedTextField(reminder.label(),{},readOnly=true,label={Text("Notificar")},trailingIcon={ExposedDropdownMenuDefaults.TrailingIcon(reminderOpen)},modifier=Modifier.menuAnchor().fillMaxWidth());ExposedDropdownMenu(reminderOpen,{reminderOpen=false}){TaskReminder.entries.forEach{r->DropdownMenuItem({Text(r.label())},{reminder=r;reminderOpen=false})}}}; OutlinedButton({TimePickerDialog(context,{_,h,m->reminderTime=LocalTime.of(h,m)},reminderTime.hour,reminderTime.minute,true).show()},Modifier.fillMaxWidth(),enabled=reminder!=TaskReminder.NONE){Text("Horário da notificação: ${reminderTime.format(DateTimeFormatter.ofPattern("HH:mm"))}")} }},confirmButton={TextButton({if(title.isNotBlank())save(TaskForm(existing?.id?:0,title,subjectId,date,reminder,reminderTime))}){Text("Salvar")}},dismissButton={TextButton(dismiss){Text("Cancelar")}})
}
private fun TaskReminder.label() = when(this){TaskReminder.NONE->"Sem lembrete";TaskReminder.ONE_DAY_BEFORE->"1 dia antes";TaskReminder.TWO_DAYS_BEFORE->"2 dias antes";TaskReminder.EVERY_DAY->"Todo dia até entrega"}

@Composable private fun QuickRemindersScreen(items:List<QuickReminderEntity>,save:(QuickReminderForm)->Unit,delete:(QuickReminderEntity)->Unit){var creating by remember{mutableStateOf(false)};Box(Modifier.fillMaxSize()){LazyColumn(contentPadding=PaddingValues(bottom=96.dp)){item{ScreenTitle("Lembretes", "Alarmes rápidos para o seu dia.")};if(items.isEmpty())item{Empty("Nenhum lembrete agendado.")};items(items,key={it.id}){r->GlassCard(Modifier.fillMaxWidth().padding(horizontal=24.dp,vertical=5.dp)){Row(verticalAlignment=Alignment.CenterVertically){Icon(Icons.Outlined.Alarm,null,tint=AtlasBlue);Spacer(Modifier.width(12.dp));Column(Modifier.weight(1f)){Text(r.title,fontWeight=FontWeight.SemiBold);Text(Instant.ofEpochMilli(r.triggerAt).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("dd/MM/yyyy · HH:mm")),color=MaterialTheme.colorScheme.onSurfaceVariant)};IconButton({delete(r)}){Icon(Icons.Outlined.Delete,null)}}}}};FloatingActionButton({creating=true},Modifier.align(Alignment.BottomEnd).padding(end = FabEndPadding, bottom = FabBottomPadding),containerColor=AtlasBlue,contentColor=Color.White){Icon(Icons.Outlined.Add,"Novo lembrete")}};if(creating)QuickDialog({save(it);creating=false},{creating=false})}
@Composable private fun QuickDialog(save:(QuickReminderForm)->Unit,dismiss:()->Unit){var title by remember{mutableStateOf("")};var date by remember{mutableStateOf(LocalDate.now())};var time by remember{mutableStateOf(LocalTime.now().plusMinutes(5).withSecond(0).withNano(0))};val context=LocalContext.current;AlertDialog(onDismissRequest=dismiss,title={Text("Novo lembrete")},text={Column(verticalArrangement=Arrangement.spacedBy(8.dp)){OutlinedTextField(title,{title=it},label={Text("Nome do lembrete")},singleLine=true);OutlinedButton({DatePickerDialog(context,{_,y,m,d->date=LocalDate.of(y,m+1,d)},date.year,date.monthValue-1,date.dayOfMonth).show()},Modifier.fillMaxWidth()){Text("Data: ${date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))}")};OutlinedButton({TimePickerDialog(context,{_,h,m->time=LocalTime.of(h,m)},time.hour,time.minute,true).show()},Modifier.fillMaxWidth()){Text("Horário: ${time.format(DateTimeFormatter.ofPattern("HH:mm"))}")}}},confirmButton={TextButton({if(title.isNotBlank())save(QuickReminderForm(title=title,date=date,time=time))}){Text("Agendar")}},dismissButton={TextButton(dismiss){Text("Cancelar")}})}

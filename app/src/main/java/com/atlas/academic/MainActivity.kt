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
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.atlas.academic.data.*
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class MainActivity : ComponentActivity() {
    private val viewModel by viewModels<MainViewModel>()
    private val notificationPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !getSystemService(AlarmManager::class.java).canScheduleExactAlarms()) {
            startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:$packageName")))
        }
        setContent { AtlasApp(viewModel) }
    }
}

private val AtlasBlue = Color(0xFF75B8FF)
private val Panel = Color(0xFF10233B)
private val Background = Color(0xFF071321)

@Composable private fun AtlasApp(vm: MainViewModel) {
    val tasks by vm.tasks.collectAsState(); val subjects by vm.subjects.collectAsState(); val quick by vm.quickReminders.collectAsState()
    var tab by remember { mutableIntStateOf(0) }
    MaterialTheme(colorScheme = darkColorScheme(primary = AtlasBlue, secondary = Color(0xFF9CCBFF), surface = Panel, background = Background)) {
        Scaffold(containerColor = Background, bottomBar = {
            NavigationBar(containerColor = Color(0xFF0B1B2D)) {
                listOf("Início" to Icons.Outlined.Home, "Disciplinas" to Icons.Outlined.Book, "Tarefas" to Icons.Outlined.Assignment, "Lembretes" to Icons.Outlined.Notifications).forEachIndexed { i, (label, icon) ->
                    NavigationBarItem(selected = tab == i, onClick = { tab = i }, icon = { Icon(icon, null) }, label = { Text(label) })
                }
            }
        }) { padding -> Box(Modifier.padding(padding)) { when(tab) {
            0 -> HomeScreen(tasks, quick, onTaskDone = vm::complete)
            1 -> SubjectsScreen(subjects, vm::saveSubject, vm::deleteSubject)
            2 -> TasksScreen(tasks, subjects, vm::saveTask, vm::deleteTask, vm::complete)
            else -> QuickRemindersScreen(quick, vm::saveQuick, vm::deleteQuick)
        } } }
    }
}

@Composable private fun ScreenTitle(title: String, subtitle: String) = Column(Modifier.padding(24.dp, 20.dp, 24.dp, 12.dp)) { Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold); Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant) }
@Composable private fun GlassCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) = Card(modifier, shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Panel.copy(alpha=.92f))) { Column(Modifier.padding(16.dp), content = content) }

@Composable private fun HomeScreen(tasks: List<TaskWithSubject>, quick: List<QuickReminderEntity>, onTaskDone: (TaskWithSubject, Boolean)->Unit) {
    val today = LocalDate.now(); val upcoming = tasks.filter { !it.isCompleted && !it.dueDate.isBefore(today) }.take(5)
    LazyColumn(contentPadding = PaddingValues(bottom=24.dp)) { item { ScreenTitle("Olá!", "Seu semestre sob controle.") }
        item { Row(Modifier.fillMaxWidth().padding(horizontal=24.dp), horizontalArrangement=Arrangement.spacedBy(12.dp)) { Stat("Pendentes", tasks.count{!it.isCompleted}.toString(), Modifier.weight(1f)); Stat("Hoje", tasks.count{!it.isCompleted && it.dueDate==today}.toString(), Modifier.weight(1f)) } }
        item { Text("Próximas tarefas", style=MaterialTheme.typography.titleLarge, modifier=Modifier.padding(24.dp,24.dp,24.dp,8.dp)) }
        if (upcoming.isEmpty()) item { Empty("Nenhuma tarefa próxima.") } else items(upcoming, key={it.id}) { TaskRow(it, onTaskDone) }
        item { Text("Lembretes agendados", style=MaterialTheme.typography.titleLarge, modifier=Modifier.padding(24.dp,20.dp,24.dp,8.dp)) }
        items(quick.take(3), key={it.id}) { ReminderRow(it) }
    }
}
@Composable private fun Stat(label:String, value:String, modifier:Modifier) = GlassCard(modifier) { Text(value, style=MaterialTheme.typography.headlineMedium, color=AtlasBlue, fontWeight=FontWeight.Bold); Text(label, color=MaterialTheme.colorScheme.onSurfaceVariant) }
@Composable private fun Empty(message:String) = Text(message, modifier=Modifier.padding(horizontal=24.dp, vertical=16.dp), color=MaterialTheme.colorScheme.onSurfaceVariant)
@Composable private fun TaskRow(task:TaskWithSubject, onDone:(TaskWithSubject,Boolean)->Unit) = GlassCard(Modifier.fillMaxWidth().padding(horizontal=24.dp, vertical=5.dp)) { Row(verticalAlignment=Alignment.CenterVertically) { Checkbox(task.isCompleted, {onDone(task,it)}); Column(Modifier.weight(1f)) { Text(task.title, fontWeight=FontWeight.SemiBold); Text("${task.subjectName ?: "Sem disciplina"} · ${task.dueDate.format(DateTimeFormatter.ofPattern("dd/MM"))}", color=MaterialTheme.colorScheme.onSurfaceVariant, style=MaterialTheme.typography.bodySmall) } } }
@Composable private fun ReminderRow(item:QuickReminderEntity) { val whenText=Instant.ofEpochMilli(item.triggerAt).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("dd/MM · HH:mm")); GlassCard(Modifier.fillMaxWidth().padding(horizontal=24.dp,vertical=5.dp)) { Row(verticalAlignment=Alignment.CenterVertically) { Icon(Icons.Outlined.Alarm, null, tint=AtlasBlue); Spacer(Modifier.width(12.dp)); Column { Text(item.title, fontWeight=FontWeight.SemiBold); Text(whenText, color=MaterialTheme.colorScheme.onSurfaceVariant) } } } }

@Composable private fun SubjectsScreen(items: List<SubjectEntity>, save:(SubjectEntity)->Unit, delete:(SubjectEntity)->Unit) {
    var edit by remember { mutableStateOf<SubjectEntity?>(null) }; var creating by remember { mutableStateOf(false) }
    Box { LazyColumn(contentPadding=PaddingValues(bottom=96.dp)) { item { ScreenTitle("Disciplinas", "Organize as matérias do seu semestre.") }; if(items.isEmpty()) item { Empty("Cadastre sua primeira disciplina.") }; items(items, key={it.id}) { s -> GlassCard(Modifier.fillMaxWidth().padding(horizontal=24.dp,vertical=5.dp)) { Row(verticalAlignment=Alignment.CenterVertically) { Box(Modifier.size(12.dp).background(Color(s.color), RoundedCornerShape(50))); Spacer(Modifier.width(12.dp)); Text(s.name, Modifier.weight(1f), fontWeight=FontWeight.SemiBold); IconButton({edit=s}) { Icon(Icons.Outlined.Edit, "Editar") }; IconButton({delete(s)}) { Icon(Icons.Outlined.Delete, "Excluir") } } } } }
        FloatingActionButton({creating=true}, Modifier.align(Alignment.BottomEnd).padding(24.dp), containerColor=AtlasBlue, contentColor=Background) { Icon(Icons.Outlined.Add, "Adicionar disciplina") }
    }
    if(creating || edit != null) SubjectDialog(edit, { save(it); creating=false; edit=null }, {creating=false;edit=null})
}
@Composable private fun SubjectDialog(existing:SubjectEntity?, save:(SubjectEntity)->Unit, dismiss:()->Unit) { var name by remember(existing) { mutableStateOf(existing?.name ?: "") }; AlertDialog(onDismissRequest=dismiss, title={Text(if(existing==null) "Nova disciplina" else "Editar disciplina")}, text={OutlinedTextField(name,{name=it},label={Text("Nome da disciplina")},singleLine=true)}, confirmButton={TextButton({if(name.isNotBlank()) save(SubjectEntity(existing?.id?:0,name.trim()))}) {Text("Salvar")}}, dismissButton={TextButton(dismiss){Text("Cancelar")}}) }

@Composable private fun TasksScreen(items:List<TaskWithSubject>, subjects:List<SubjectEntity>, save:(TaskForm)->Unit, delete:(TaskWithSubject)->Unit, done:(TaskWithSubject,Boolean)->Unit) {
    var edit by remember { mutableStateOf<TaskWithSubject?>(null) }; var creating by remember { mutableStateOf(false) }
    Box { LazyColumn(contentPadding=PaddingValues(bottom=96.dp)) { item { ScreenTitle("Tarefas", "Entregas, prazos e notificações.") }; if(items.isEmpty()) item { Empty("Nenhuma tarefa cadastrada.") }; items(items, key={it.id}) { t -> GlassCard(Modifier.fillMaxWidth().padding(horizontal=24.dp,vertical=5.dp)) { Row(verticalAlignment=Alignment.CenterVertically) { Checkbox(t.isCompleted,{done(t,it)}); Column(Modifier.weight(1f)) { Text(t.title, fontWeight=FontWeight.SemiBold); Text("${t.subjectName ?: "Sem disciplina"} · entrega ${t.dueDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))}", style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant) }; IconButton({edit=t}){Icon(Icons.Outlined.Edit,null)}; IconButton({delete(t)}){Icon(Icons.Outlined.Delete,null)} } } } }
        FloatingActionButton({creating=true},Modifier.align(Alignment.BottomEnd).padding(24.dp),containerColor=AtlasBlue,contentColor=Background){Icon(Icons.Outlined.Add,"Nova tarefa")}
    }; if(creating || edit!=null) TaskDialog(edit,subjects,{save(it);creating=false;edit=null},{creating=false;edit=null})
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun TaskDialog(existing:TaskWithSubject?, subjects:List<SubjectEntity>, save:(TaskForm)->Unit, dismiss:()->Unit) {
    var title by remember(existing){mutableStateOf(existing?.title?:"")}; var date by remember(existing){mutableStateOf(existing?.dueDate?:LocalDate.now())}; var reminderTime by remember(existing){mutableStateOf(existing?.reminderTime?:LocalTime.of(9, 0))}; var subjectId by remember(existing){mutableStateOf(existing?.subjectId)}; var reminder by remember(existing){mutableStateOf(existing?.reminder?:TaskReminder.NONE)}; var subjectOpen by remember{mutableStateOf(false)}; var reminderOpen by remember{mutableStateOf(false)}; val context=LocalContext.current
    AlertDialog(onDismissRequest=dismiss,title={Text(if(existing==null) "Nova tarefa" else "Editar tarefa")},text={Column(verticalArrangement=Arrangement.spacedBy(8.dp)){OutlinedTextField(title,{title=it},label={Text("Nome da tarefa")},singleLine=true); ExposedDropdownMenuBox(subjectOpen,{subjectOpen=!subjectOpen}) { OutlinedTextField(subjects.find{it.id==subjectId}?.name?:"Sem disciplina",{},readOnly=true,label={Text("Disciplina")},trailingIcon={ExposedDropdownMenuDefaults.TrailingIcon(subjectOpen)},modifier=Modifier.menuAnchor().fillMaxWidth()); ExposedDropdownMenu(subjectOpen,{subjectOpen=false}) { DropdownMenuItem({Text("Sem disciplina")},{subjectId=null;subjectOpen=false});subjects.forEach{s->DropdownMenuItem({Text(s.name)},{subjectId=s.id;subjectOpen=false})} } }; OutlinedButton({ val d=date; DatePickerDialog(context,{_,y,m,day->date=LocalDate.of(y,m+1,day)},d.year,d.monthValue-1,d.dayOfMonth).show()},Modifier.fillMaxWidth()){Text("Entrega: ${date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))}")}; ExposedDropdownMenuBox(reminderOpen,{reminderOpen=!reminderOpen}){OutlinedTextField(reminder.label(),{},readOnly=true,label={Text("Notificar")},trailingIcon={ExposedDropdownMenuDefaults.TrailingIcon(reminderOpen)},modifier=Modifier.menuAnchor().fillMaxWidth());ExposedDropdownMenu(reminderOpen,{reminderOpen=false}){TaskReminder.entries.forEach{r->DropdownMenuItem({Text(r.label())},{reminder=r;reminderOpen=false})}}}; OutlinedButton({TimePickerDialog(context,{_,h,m->reminderTime=LocalTime.of(h,m)},reminderTime.hour,reminderTime.minute,true).show()},Modifier.fillMaxWidth(),enabled=reminder!=TaskReminder.NONE){Text("Horário da notificação: ${reminderTime.format(DateTimeFormatter.ofPattern("HH:mm"))}")} }},confirmButton={TextButton({if(title.isNotBlank())save(TaskForm(existing?.id?:0,title,subjectId,date,reminder,reminderTime))}){Text("Salvar")}},dismissButton={TextButton(dismiss){Text("Cancelar")}})
}
private fun TaskReminder.label() = when(this){TaskReminder.NONE->"Sem lembrete";TaskReminder.ONE_DAY_BEFORE->"1 dia antes";TaskReminder.TWO_DAYS_BEFORE->"2 dias antes";TaskReminder.EVERY_DAY->"Todo dia até entrega"}

@Composable private fun QuickRemindersScreen(items:List<QuickReminderEntity>,save:(QuickReminderForm)->Unit,delete:(QuickReminderEntity)->Unit){var creating by remember{mutableStateOf(false)};Box{LazyColumn(contentPadding=PaddingValues(bottom=96.dp)){item{ScreenTitle("Lembretes", "Alarmes rápidos para o seu dia.")};if(items.isEmpty())item{Empty("Nenhum lembrete agendado.")};items(items,key={it.id}){r->GlassCard(Modifier.fillMaxWidth().padding(horizontal=24.dp,vertical=5.dp)){Row(verticalAlignment=Alignment.CenterVertically){Icon(Icons.Outlined.Alarm,null,tint=AtlasBlue);Spacer(Modifier.width(12.dp));Column(Modifier.weight(1f)){Text(r.title,fontWeight=FontWeight.SemiBold);Text(Instant.ofEpochMilli(r.triggerAt).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("dd/MM/yyyy · HH:mm")),color=MaterialTheme.colorScheme.onSurfaceVariant)};IconButton({delete(r)}){Icon(Icons.Outlined.Delete,null)}}}}};FloatingActionButton({creating=true},Modifier.align(Alignment.BottomEnd).padding(24.dp),containerColor=AtlasBlue,contentColor=Background){Icon(Icons.Outlined.Add,"Novo lembrete")}};if(creating)QuickDialog({save(it);creating=false},{creating=false})}
@Composable private fun QuickDialog(save:(QuickReminderForm)->Unit,dismiss:()->Unit){var title by remember{mutableStateOf("")};var date by remember{mutableStateOf(LocalDate.now())};var time by remember{mutableStateOf(LocalTime.now().plusMinutes(5).withSecond(0).withNano(0))};val context=LocalContext.current;AlertDialog(onDismissRequest=dismiss,title={Text("Novo lembrete")},text={Column(verticalArrangement=Arrangement.spacedBy(8.dp)){OutlinedTextField(title,{title=it},label={Text("Nome do lembrete")},singleLine=true);OutlinedButton({DatePickerDialog(context,{_,y,m,d->date=LocalDate.of(y,m+1,d)},date.year,date.monthValue-1,date.dayOfMonth).show()},Modifier.fillMaxWidth()){Text("Data: ${date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))}")};OutlinedButton({TimePickerDialog(context,{_,h,m->time=LocalTime.of(h,m)},time.hour,time.minute,true).show()},Modifier.fillMaxWidth()){Text("Horário: ${time.format(DateTimeFormatter.ofPattern("HH:mm"))}")}}},confirmButton={TextButton({if(title.isNotBlank())save(QuickReminderForm(title=title,date=date,time=time))}){Text("Agendar")}},dismissButton={TextButton(dismiss){Text("Cancelar")}})}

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
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import kotlinx.coroutines.delay
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.text.Collator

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
private val FormCardTop = Color(0xFF0B3C7D)
private val FormCardBottom = Color(0xFF062B5E)
private val FormBorder = Color(0xFF1C6FE3)
private val FieldFill = Color(0xFF05224D)
private val LabelBlue = Color(0xFF7CC2FF)
private val ActionBlue = Color(0xFF0A7BFF)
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
                listOf("Início" to Icons.Outlined.Home, "Disciplinas" to Icons.Outlined.Book, "Tarefas" to Icons.Outlined.Assignment, "Lembretes" to Icons.Outlined.Notifications).forEachIndexed { i, (label, icon) ->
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
    onTaskDone: (TaskWithSubject) -> Unit,
    onOpenTasks: () -> Unit,
    onOpenReminders: () -> Unit
) {
    val today = LocalDate.now()
    var showTasks by rememberSaveable { mutableStateOf(true) }
    val upcoming = tasks.filter { !it.isCompleted && !it.dueDate.isBefore(today) }.minByOrNull { it.dueDate }
    val pendingTasks = tasks.filter { !it.isCompleted }.sortedBy { it.dueDate }
    val now = System.currentTimeMillis()
    val pendingReminders = quick.filter { it.isEnabled && it.triggerAt > now }.sortedBy { it.triggerAt }

    LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 16.dp, top = 18.dp, bottom = 22.dp), verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(R.drawable.logo), "Logo do Atlas", Modifier.size(48.dp).clip(CircleShape), contentScale = ContentScale.Crop)
                Text("Bem vindo(a) ao seu Atlas", Modifier.weight(1f).padding(start = 12.dp, end = 8.dp), fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                IconButton(onClick = onOpenReminders, modifier = Modifier.size(48.dp).background(Color(0xFF0A2B52), CircleShape)) {
                    Icon(Icons.Outlined.NotificationsNone, "Abrir lembretes", tint = Color(0xFF69B4FF))
                }
            }
        }
        item { Text("Hoje", style = MaterialTheme.typography.titleLarge, color = Color(0xFFDCEAFF), modifier = Modifier.padding(start = 24.dp, bottom = 14.dp)) }
        item { FeaturedTask(upcoming, onOpenTasks, Modifier.fillMaxWidth().padding(horizontal = 18.dp)) }
        item {
            Row(Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 22.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HomeToggle("Ver tarefas", Icons.Outlined.Assignment, showTasks, Modifier.weight(1f)) { showTasks = true }
                HomeToggle("Ver lembretes", Icons.Outlined.NotificationsNone, !showTasks, Modifier.weight(1f)) { showTasks = false }
            }
        }
        item {
            Row(Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(if (showTasks) "Tarefas pendentes" else "Próximos lembretes", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                Text("${if (showTasks) pendingTasks.size else pendingReminders.size}", color = SecondaryText, style = MaterialTheme.typography.bodyMedium)
            }
        }
        val count = if (showTasks) pendingTasks.size else pendingReminders.size
        if (count == 0) {
            item { Text(if (showTasks) "Nenhuma tarefa pendente." else "Nenhum lembrete agendado.", modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp), color = SecondaryText) }
        } else {
            item {
                Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp).background(Panel, RoundedCornerShape(18.dp)).border(1.dp, Color(0xFF174477), RoundedCornerShape(18.dp)).padding(horizontal = 16.dp)) {
                    if (showTasks) pendingTasks.forEachIndexed { index, task ->
                        key(task.id) {
                            CompletingTask(task, onTaskDone) { completing, complete ->
                                Column {
                                    if (index > 0) HorizontalDivider(color = Color(0xFF1D4169))
                                    AgendaTaskRow(task, completing, complete)
                                }
                            }
                        }
                    } else pendingReminders.forEachIndexed { index, reminder ->
                        AgendaReminderRow(reminder)
                        if (index < pendingReminders.lastIndex) HorizontalDivider(color = Color(0xFF1D4169))
                    }
                }
            }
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

@Composable private fun HomeToggle(label: String, icon: ImageVector, active: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    Row(modifier.height(52.dp).clip(shape).background(if (active) Color.White else AtlasBlue).then(if (active) Modifier else Modifier.border(1.dp, Color(0xFF1761B6), shape)).clickable(onClick = onClick), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = if (active) AtlasBlue else Color(0xFFBBD7F7), modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(label, color = if (active) AtlasBlue else Color.White, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleSmall)
    }
}

@Composable private fun AgendaTaskRow(task: TaskWithSubject, completing: Boolean, onComplete: () -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 76.dp).padding(vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(48.dp).background(Color(0xFF0A3B76), CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Outlined.Alarm, null, tint = Color(0xFF4C9FFF), modifier = Modifier.size(24.dp))
        }
        Column(Modifier.weight(1f).padding(start = 13.dp, end = 6.dp)) {
            TaskTitle(task.title, completing)
            Text("${task.subjectName ?: "Sem disciplina"} · entrega ${task.dueDate.format(DateTimeFormatter.ofPattern("dd/MM"))}", color = SecondaryText, style = MaterialTheme.typography.bodySmall, maxLines = 1)
        }
        AnimatedCheck(completing, onComplete)
    }
}

/** Pede confirmação, mantém a tarefa visível enquanto o check anima, recolhe a linha e só então a conclui. */
@Composable private fun CompletingTask(task: TaskWithSubject, onDone: (TaskWithSubject) -> Unit, content: @Composable (completing: Boolean, complete: () -> Unit) -> Unit) {
    var asking by remember(task.id) { mutableStateOf(false) }
    var completing by remember(task.id) { mutableStateOf(false) }
    var visible by remember(task.id) { mutableStateOf(true) }
    var saved by remember(task.id) { mutableStateOf(false) }
    LaunchedEffect(completing) { if (completing) { delay(550); visible = false; delay(320); saved = true; onDone(task) } }
    // Se a tela sair no meio da animação, a conclusão não se perde.
    DisposableEffect(task.id) { onDispose { if (completing && !saved) onDone(task) } }
    AnimatedVisibility(visible, enter = EnterTransition.None, exit = fadeOut(tween(280)) + shrinkVertically(tween(320))) { content(completing) { if (!completing) asking = true } }
    if (asking) ConfirmPopup(Icons.Outlined.TaskAlt, "Concluir tarefa?", "\"${task.title}\" será marcada como concluída e removida da sua lista.", "Concluir", destructive = false, onConfirm = { asking = false; completing = true }, onDismiss = { asking = false })
}

@Composable private fun ConfirmPopup(icon: ImageVector, title: String, message: String, confirmLabel: String, destructive: Boolean, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val accent = if (destructive) Color(0xFFFF5A6E) else ActionBlue
    Dialog(onDismiss, DialogProperties(usePlatformDefaultWidth = false)) {
        Column(Modifier.padding(horizontal = 28.dp).fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(Brush.verticalGradient(listOf(FormCardTop, FormCardBottom))).border(1.dp, FormBorder, RoundedCornerShape(28.dp)).padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(60.dp).background(accent.copy(alpha = 0.16f), CircleShape), contentAlignment = Alignment.Center) { Icon(icon, null, tint = accent, modifier = Modifier.size(30.dp)) }
            Text(title, Modifier.padding(top = 14.dp), fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(message, Modifier.padding(top = 8.dp), color = SecondaryText, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
            Row(Modifier.fillMaxWidth().padding(top = 22.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onDismiss, Modifier.weight(1f).height(50.dp), shape = RoundedCornerShape(50), border = androidx.compose.foundation.BorderStroke(1.5.dp, FormBorder), colors = ButtonDefaults.outlinedButtonColors(contentColor = LabelBlue)) { Text("Cancelar", fontWeight = FontWeight.SemiBold) }
                Button(onConfirm, Modifier.weight(1f).height(50.dp), shape = RoundedCornerShape(50), colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White)) { Text(confirmLabel, fontWeight = FontWeight.SemiBold) }
            }
        }
    }
}

@Composable private fun AnimatedCheck(checked: Boolean, onCheck: () -> Unit) {
    val fill by animateFloatAsState(if (checked) 1f else 0f, tween(220), label = "fill")
    val draw by animateFloatAsState(if (checked) 1f else 0f, tween(260, delayMillis = 140), label = "draw")
    val pop = remember { Animatable(1f) }
    LaunchedEffect(checked) { if (checked) { pop.animateTo(1.22f, tween(140)); pop.animateTo(1f, spring(dampingRatio = 0.4f, stiffness = 400f)) } }
    val outline = Color(0xFF85A6CE)
    Canvas(Modifier.size(48.dp).clip(CircleShape).clickable(enabled = !checked, onClickLabel = "Concluir tarefa", onClick = onCheck).padding(12.dp).graphicsLayer { scaleX = pop.value; scaleY = pop.value }) {
        val r = size.minDimension / 2
        drawCircle(lerp(outline, BrightBlue, fill), radius = r - 1.dp.toPx(), style = Stroke(2.dp.toPx()))
        drawCircle(BrightBlue, radius = r * fill)
        if (draw > 0f) {
            val check = Path().apply { moveTo(size.width * 0.27f, size.height * 0.52f); lineTo(size.width * 0.44f, size.height * 0.68f); lineTo(size.width * 0.74f, size.height * 0.36f) }
            val measure = PathMeasure().apply { setPath(check, false) }
            val partial = Path().also { measure.getSegment(0f, measure.length * draw, it, true) }
            drawPath(partial, Color.White, style = Stroke(2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}
@Composable private fun Stat(label:String, value:String, modifier:Modifier) = GlassCard(modifier) { Text(value, style=MaterialTheme.typography.headlineMedium, color=AtlasBlue, fontWeight=FontWeight.Bold); Text(label, color=MaterialTheme.colorScheme.onSurfaceVariant) }
@Composable private fun Empty(message:String) = Text(message, modifier=Modifier.padding(horizontal=24.dp, vertical=16.dp), color=MaterialTheme.colorScheme.onSurfaceVariant)
@Composable private fun TaskTitle(title: String, completing: Boolean) {
    val alpha by animateFloatAsState(if (completing) 0.55f else 1f, tween(250), label = "titleAlpha")
    Text(title, Modifier.graphicsLayer { this.alpha = alpha }, fontWeight = FontWeight.SemiBold, maxLines = 1, textDecoration = if (completing) TextDecoration.LineThrough else null)
}
@Composable private fun AgendaReminderRow(item: QuickReminderEntity) {
    Row(Modifier.fillMaxWidth().heightIn(min = 76.dp).padding(vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(48.dp).background(Color(0xFF0A3B76), CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Outlined.NotificationsNone, null, tint = Color(0xFF4C9FFF), modifier = Modifier.size(24.dp))
        }
        Column(Modifier.weight(1f).padding(start = 13.dp, end = 6.dp)) {
            Text(item.title, fontWeight = FontWeight.SemiBold, maxLines = 1)
            Text(Instant.ofEpochMilli(item.triggerAt).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("dd/MM · HH:mm")), color = SecondaryText, style = MaterialTheme.typography.bodySmall, maxLines = 1)
        }
    }
}

@Composable private fun SubjectsScreen(items: List<SubjectEntity>, save:(SubjectEntity)->Unit, delete:(SubjectEntity)->Unit) {
    var edit by remember { mutableStateOf<SubjectEntity?>(null) }; var creating by remember { mutableStateOf(false) }; var deleting by remember { mutableStateOf<SubjectEntity?>(null) }
    deleting?.let { s -> ConfirmPopup(Icons.Outlined.DeleteOutline, "Excluir disciplina?", "\"${s.name}\" será apagada permanentemente. As tarefas dela não serão excluídas e ficarão como \"Sem disciplina\".", "Excluir", destructive = true, onConfirm = { delete(s); deleting = null }, onDismiss = { deleting = null }) }
    Box(Modifier.fillMaxSize()) { LazyColumn(contentPadding=PaddingValues(bottom=96.dp)) { item { ScreenTitle("Disciplinas", "Organize as matérias do seu semestre.") }; if(items.isEmpty()) item { Empty("Cadastre sua primeira disciplina.") }; items(items, key={it.id}) { s -> GlassCard(Modifier.fillMaxWidth().padding(horizontal=24.dp,vertical=5.dp)) { Row(verticalAlignment=Alignment.CenterVertically) { Box(Modifier.size(12.dp).background(Color(s.color), RoundedCornerShape(50))); Spacer(Modifier.width(12.dp)); Text(s.name, Modifier.weight(1f), fontWeight=FontWeight.SemiBold); IconButton({edit=s}) { Icon(Icons.Outlined.Edit, "Editar") }; IconButton({deleting=s}) { Icon(Icons.Outlined.Delete, "Excluir disciplina") } } } } }
        FloatingActionButton({creating=true}, Modifier.align(Alignment.BottomEnd).padding(end = FabEndPadding, bottom = FabBottomPadding), containerColor=AtlasBlue, contentColor=Color.White) { Icon(Icons.Outlined.Add, "Adicionar disciplina") }
    }
    if(creating || edit != null) SubjectDialog(edit, { save(it); creating=false; edit=null }, {creating=false;edit=null})
}
@Composable private fun SubjectDialog(existing:SubjectEntity?, save:(SubjectEntity)->Unit, dismiss:()->Unit) {
    var name by remember(existing) { mutableStateOf(existing?.name ?: "") }
    FormPopup(if(existing==null) "Nova disciplina" else "Editar disciplina", "Salvar", { if(name.isNotBlank()) save(SubjectEntity(existing?.id?:0,name.trim())) }, dismiss) {
        FormLabel(Icons.Outlined.School, "Nome da disciplina"); FormTextField(name, { name = it }, "Nome da disciplina")
    }
}

@Composable private fun FormPopup(title:String, confirmLabel:String, onConfirm:()->Unit, onDismiss:()->Unit, content:@Composable ColumnScope.()->Unit) {
    Dialog(onDismiss, DialogProperties(usePlatformDefaultWidth = false)) {
        Column(Modifier.padding(horizontal = 20.dp, vertical = 24.dp).fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(Brush.verticalGradient(listOf(FormCardTop, FormCardBottom))).border(1.dp, FormBorder, RoundedCornerShape(28.dp)).verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(title, Modifier.weight(1f), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
                IconButton(onDismiss, Modifier.size(40.dp).background(Color(0xFF0B3F86), CircleShape)) { Icon(Icons.Outlined.Close, "Fechar", tint = LabelBlue, modifier = Modifier.size(22.dp)) }
            }
            content()
            Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                TextButton(onDismiss) { Text("Cancelar", color = ActionBlue, fontSize = 16.sp, fontWeight = FontWeight.SemiBold) }
                Spacer(Modifier.width(12.dp))
                Button(onConfirm, shape = RoundedCornerShape(50), colors = ButtonDefaults.buttonColors(containerColor = ActionBlue, contentColor = Color.White), contentPadding = PaddingValues(horizontal = 32.dp, vertical = 13.dp)) { Text(confirmLabel, fontSize = 16.sp, fontWeight = FontWeight.SemiBold) }
            }
        }
    }
}
@Composable private fun FormLabel(icon:ImageVector, text:String) = Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 4.dp, top = 2.dp)) { Icon(icon, null, tint = LabelBlue, modifier = Modifier.size(24.dp)); Spacer(Modifier.width(12.dp)); Text(text, color = LabelBlue, fontSize = 16.sp, fontWeight = FontWeight.SemiBold) }
@Composable private fun FormTextField(value:String, onChange:(String)->Unit, placeholder:String) = OutlinedTextField(value, onChange, Modifier.fillMaxWidth(), placeholder = { Text(placeholder, fontSize = 17.sp) }, textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 17.sp), singleLine = true, shape = RoundedCornerShape(18.dp), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ActionBlue, unfocusedBorderColor = FormBorder, focusedContainerColor = FieldFill, unfocusedContainerColor = FieldFill, unfocusedPlaceholderColor = SecondaryText, focusedPlaceholderColor = SecondaryText, cursorColor = Color.White))
@Composable private fun FormPill(modifier:Modifier = Modifier, enabled:Boolean = true, onClick:(()->Unit)? = null, content:@Composable RowScope.()->Unit) {
    val shape = RoundedCornerShape(50)
    Row(modifier.fillMaxWidth().heightIn(min = 54.dp).clip(shape).background(FieldFill.copy(alpha = if(enabled) 1f else 0.5f)).border(1.5.dp, FormBorder.copy(alpha = if(enabled) 1f else 0.35f), shape).then(if(onClick != null) Modifier.clickable(enabled, onClick = onClick) else Modifier).padding(horizontal = 22.dp), verticalAlignment = Alignment.CenterVertically, content = content)
}
@Composable private fun FormPickerButton(icon:ImageVector, text:String, enabled:Boolean = true, onClick:()->Unit) = FormPill(enabled = enabled, onClick = onClick) {
    val tint = if(enabled) LabelBlue else SecondaryText.copy(alpha = 0.6f)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) { Icon(icon, null, tint = tint, modifier = Modifier.size(24.dp)); Spacer(Modifier.width(12.dp)); Text(text, color = tint, fontSize = 17.sp, fontWeight = if(enabled) FontWeight.SemiBold else FontWeight.Normal) }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun FormDropdown(selected:String, options:List<Pair<String, ()->Unit>>) {
    var open by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(open, { open = it }) {
        FormPill(Modifier.menuAnchor()) { Text(selected, Modifier.weight(1f), color = Color.White, fontSize = 17.sp); Icon(Icons.Outlined.KeyboardArrowDown, null, tint = LabelBlue, modifier = Modifier.rotate(if(open) 180f else 0f)) }
        ExposedDropdownMenu(open, { open = false }, containerColor = FormCardBottom) { options.forEach { (label, pick) -> DropdownMenuItem({ Text(label) }, { pick(); open = false }) } }
    }
}

@Composable private fun TasksScreen(items:List<TaskWithSubject>, subjects:List<SubjectEntity>, save:(TaskForm)->Unit, delete:(TaskWithSubject)->Unit, done:(TaskWithSubject)->Unit) {
    var edit by remember { mutableStateOf<TaskWithSubject?>(null) }; var creating by remember { mutableStateOf(false) }; var deleting by remember { mutableStateOf<TaskWithSubject?>(null) }
    deleting?.let { t -> ConfirmPopup(Icons.Outlined.DeleteOutline, "Excluir tarefa?", "\"${t.title}\" será apagada permanentemente. Essa ação não pode ser desfeita.", "Excluir", destructive = true, onConfirm = { delete(t); deleting = null }, onDismiss = { deleting = null }) }
    var filter by rememberSaveable { mutableLongStateOf(FILTER_ALL) }; var sort by rememberSaveable { mutableStateOf(TaskSort.DUE_DATE) }
    val collator = remember { Collator.getInstance(Locale("pt", "BR")).apply { strength = Collator.PRIMARY } }
    val pending = items.filter { !it.isCompleted }
    val hasNoSubject = pending.any { it.subjectId == null }
    // Se a disciplina filtrada for excluída (ou a última tarefa sem disciplina sumir), volta para "Todas".
    val activeFilter = if (filter == FILTER_ALL || (filter == FILTER_NONE && hasNoSubject) || subjects.any { it.id == filter }) filter else FILTER_ALL
    val byTitle = Comparator<TaskWithSubject> { a, b -> collator.compare(a.title, b.title) }
    val visible = pending.filter { when (activeFilter) { FILTER_ALL -> true; FILTER_NONE -> it.subjectId == null; else -> it.subjectId == activeFilter } }
        .sortedWith(when (sort) { TaskSort.DUE_DATE -> compareBy<TaskWithSubject> { it.dueDate }.then(byTitle); TaskSort.ALPHABETICAL -> byTitle })
    Box(Modifier.fillMaxSize()) { LazyColumn(contentPadding=PaddingValues(bottom=96.dp)) {
        item { ScreenTitle("Tarefas", "Entregas, prazos e notificações.") }
        item {
            LazyRow(contentPadding = PaddingValues(horizontal = 24.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { FilterPill("Todas", pending.size, null, activeFilter == FILTER_ALL) { filter = FILTER_ALL } }
                items(subjects, key = { it.id }) { s -> FilterPill(s.name, pending.count { it.subjectId == s.id }, Color(s.color), activeFilter == s.id) { filter = s.id } }
                if (hasNoSubject) item { FilterPill("Sem disciplina", pending.count { it.subjectId == null }, null, activeFilter == FILTER_NONE) { filter = FILTER_NONE } }
            }
        }
        item { SortRow(visible.size, sort) { sort = it } }
        if (pending.isEmpty()) item { Empty(if(items.isEmpty()) "Nenhuma tarefa cadastrada." else "Nenhuma tarefa pendente.") }
        else if (visible.isEmpty()) item { Empty("Nenhuma tarefa pendente nesta disciplina.") }
        items(visible, key={it.id}) { t -> Box(Modifier.animateItem()) { CompletingTask(t, done) { completing, complete -> GlassCard(Modifier.fillMaxWidth().padding(horizontal=24.dp,vertical=5.dp)) { Row(verticalAlignment=Alignment.CenterVertically) { AnimatedCheck(completing, complete); Column(Modifier.weight(1f).padding(start=4.dp)) { TaskTitle(t.title, completing); Text("${t.subjectName ?: "Sem disciplina"} · entrega ${t.dueDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))}", style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant) }; IconButton({edit=t}){Icon(Icons.Outlined.Edit,null)}; IconButton({deleting=t}){Icon(Icons.Outlined.Delete,"Excluir tarefa")} } } } } } }
        FloatingActionButton({creating=true},Modifier.align(Alignment.BottomEnd).padding(end = FabEndPadding, bottom = FabBottomPadding),containerColor=AtlasBlue,contentColor=Color.White){Icon(Icons.Outlined.Add,"Nova tarefa")}
    }; if(creating || edit!=null) TaskDialog(edit,subjects,{save(it);creating=false;edit=null},{creating=false;edit=null})
}
private const val FILTER_ALL = -1L
private const val FILTER_NONE = 0L // ids de disciplina começam em 1
private enum class TaskSort(val label: String) { DUE_DATE("Data de entrega"), ALPHABETICAL("Ordem alfabética") }

@Composable private fun FilterPill(label: String, count: Int, dot: Color?, active: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    Row(Modifier.height(40.dp).clip(shape).background(if (active) Color.White else Panel).then(if (active) Modifier else Modifier.border(1.dp, Color(0xFF174477), shape)).clickable(onClick = onClick).padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        if (dot != null) { Box(Modifier.size(8.dp).background(dot, CircleShape)); Spacer(Modifier.width(8.dp)) }
        Text(label, color = if (active) AtlasBlue else Color.White, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelLarge, maxLines = 1)
        Spacer(Modifier.width(6.dp))
        Text("$count", color = if (active) AtlasBlue.copy(alpha = 0.7f) else SecondaryText, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable private fun SortRow(count: Int, sort: TaskSort, onSort: (TaskSort) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth().padding(start = 24.dp, end = 12.dp, top = 10.dp, bottom = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("$count ${if (count == 1) "tarefa" else "tarefas"}", Modifier.weight(1f), color = SecondaryText, style = MaterialTheme.typography.bodyMedium)
        Box {
            TextButton({ open = true }, contentPadding = PaddingValues(horizontal = 12.dp)) {
                Icon(Icons.Outlined.SwapVert, null, tint = LabelBlue, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(6.dp))
                Text("Ordenar: ", color = SecondaryText, style = MaterialTheme.typography.labelLarge)
                Text(sort.label, color = LabelBlue, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelLarge)
                Icon(Icons.Outlined.KeyboardArrowDown, null, tint = LabelBlue, modifier = Modifier.size(18.dp).rotate(if (open) 180f else 0f))
            }
            DropdownMenu(open, { open = false }, containerColor = FormCardBottom) {
                Text("Ordenar por", Modifier.padding(horizontal = 16.dp, vertical = 8.dp), color = SecondaryText, style = MaterialTheme.typography.labelMedium)
                TaskSort.entries.forEach { option ->
                    DropdownMenuItem({ Text(option.label, fontWeight = if (option == sort) FontWeight.SemiBold else FontWeight.Normal) }, { onSort(option); open = false },
                        leadingIcon = { Icon(if (option == TaskSort.DUE_DATE) Icons.Outlined.Event else Icons.Outlined.SortByAlpha, null, tint = LabelBlue) },
                        trailingIcon = { if (option == sort) Icon(Icons.Outlined.Check, null, tint = LabelBlue) })
                }
            }
        }
    }
}

@Composable private fun TaskDialog(existing:TaskWithSubject?, subjects:List<SubjectEntity>, save:(TaskForm)->Unit, dismiss:()->Unit) {
    var title by remember(existing){mutableStateOf(existing?.title?:"")}; var date by remember(existing){mutableStateOf(existing?.dueDate?:LocalDate.now())}; var reminderTime by remember(existing){mutableStateOf(existing?.reminderTime?:LocalTime.of(9, 0))}; var subjectId by remember(existing){mutableStateOf(existing?.subjectId)}; var reminder by remember(existing){mutableStateOf(existing?.reminder?:TaskReminder.NONE)}; val context=LocalContext.current
    FormPopup(if(existing==null) "Nova tarefa" else "Editar tarefa", "Salvar", { if(title.isNotBlank()) save(TaskForm(existing?.id?:0,title,subjectId,date,reminder,reminderTime)) }, dismiss) {
        FormLabel(Icons.Outlined.Assignment, "Nome da tarefa"); FormTextField(title, { title = it }, "Nome da tarefa")
        FormLabel(Icons.Outlined.School, "Disciplina"); FormDropdown(subjects.find{it.id==subjectId}?.name?:"Sem disciplina", listOf<Pair<String, ()->Unit>>("Sem disciplina" to { subjectId = null }) + subjects.map { s -> s.name to { subjectId = s.id } })
        FormPickerButton(Icons.Outlined.CalendarToday, "Entrega: ${date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))}") { val d=date; DatePickerDialog(context,{_,y,m,day->date=LocalDate.of(y,m+1,day)},d.year,d.monthValue-1,d.dayOfMonth).show() }
        FormLabel(Icons.Outlined.Notifications, "Notificar"); FormDropdown(reminder.label(), TaskReminder.entries.map { r -> r.label() to { reminder = r } })
        FormPickerButton(Icons.Outlined.Schedule, "Horário da notificação: ${reminderTime.format(DateTimeFormatter.ofPattern("HH:mm"))}", enabled = reminder != TaskReminder.NONE) { TimePickerDialog(context,{_,h,m->reminderTime=LocalTime.of(h,m)},reminderTime.hour,reminderTime.minute,true).show() }
    }
}
private fun TaskReminder.label() = when(this){TaskReminder.NONE->"Sem lembrete";TaskReminder.ONE_DAY_BEFORE->"1 dia antes";TaskReminder.TWO_DAYS_BEFORE->"2 dias antes";TaskReminder.EVERY_DAY->"Todo dia até entrega"}

@Composable private fun QuickRemindersScreen(items:List<QuickReminderEntity>,save:(QuickReminderForm)->Unit,delete:(QuickReminderEntity)->Unit){var creating by remember{mutableStateOf(false)};var deleting by remember{mutableStateOf<QuickReminderEntity?>(null)}
    deleting?.let { r -> ConfirmPopup(Icons.Outlined.DeleteOutline, "Excluir lembrete?", "\"${r.title}\" será apagado e não vai mais tocar. Essa ação não pode ser desfeita.", "Excluir", destructive = true, onConfirm = { delete(r); deleting = null }, onDismiss = { deleting = null }) }
    Box(Modifier.fillMaxSize()){LazyColumn(contentPadding=PaddingValues(bottom=96.dp)){item{ScreenTitle("Lembretes", "Alarmes rápidos para o seu dia.")};if(items.isEmpty())item{Empty("Nenhum lembrete agendado.")};items(items,key={it.id}){r->GlassCard(Modifier.fillMaxWidth().padding(horizontal=24.dp,vertical=5.dp)){Row(verticalAlignment=Alignment.CenterVertically){Icon(Icons.Outlined.Alarm,null,tint=AtlasBlue);Spacer(Modifier.width(12.dp));Column(Modifier.weight(1f)){Text(r.title,fontWeight=FontWeight.SemiBold);Text(Instant.ofEpochMilli(r.triggerAt).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("dd/MM/yyyy · HH:mm")),color=MaterialTheme.colorScheme.onSurfaceVariant)};IconButton({deleting=r}){Icon(Icons.Outlined.Delete,"Excluir lembrete")}}}}};FloatingActionButton({creating=true},Modifier.align(Alignment.BottomEnd).padding(end = FabEndPadding, bottom = FabBottomPadding),containerColor=AtlasBlue,contentColor=Color.White){Icon(Icons.Outlined.Add,"Novo lembrete")}};if(creating)QuickDialog({save(it);creating=false},{creating=false})}
@Composable private fun QuickDialog(save:(QuickReminderForm)->Unit,dismiss:()->Unit){var title by remember{mutableStateOf("")};var date by remember{mutableStateOf(LocalDate.now())};var time by remember{mutableStateOf(LocalTime.now().plusMinutes(5).withSecond(0).withNano(0))};val context=LocalContext.current
    FormPopup("Novo lembrete", "Agendar", { if(title.isNotBlank()) save(QuickReminderForm(title=title,date=date,time=time)) }, dismiss) {
        FormLabel(Icons.Outlined.Notifications, "Nome do lembrete"); FormTextField(title, { title = it }, "Nome do lembrete")
        FormLabel(Icons.Outlined.Alarm, "Quando")
        FormPickerButton(Icons.Outlined.CalendarToday, "Data: ${date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))}") { DatePickerDialog(context,{_,y,m,d->date=LocalDate.of(y,m+1,d)},date.year,date.monthValue-1,date.dayOfMonth).show() }
        FormPickerButton(Icons.Outlined.Schedule, "Horário: ${time.format(DateTimeFormatter.ofPattern("HH:mm"))}") { TimePickerDialog(context,{_,h,m->time=LocalTime.of(h,m)},time.hour,time.minute,true).show() }
    }
}

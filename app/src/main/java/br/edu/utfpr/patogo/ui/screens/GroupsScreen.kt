package br.edu.utfpr.patogo.ui.screens

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarDuration
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.edu.utfpr.patogo.PatoGoApplication
import br.edu.utfpr.patogo.data.model.Group
import br.edu.utfpr.patogo.data.model.GroupSummary
import br.edu.utfpr.patogo.data.model.User
import br.edu.utfpr.patogo.ui.components.AppCard
import br.edu.utfpr.patogo.ui.components.PrimaryActionButton
import br.edu.utfpr.patogo.ui.theme.AppOnSurface
import br.edu.utfpr.patogo.ui.theme.AppAccent
import br.edu.utfpr.patogo.ui.theme.AppSecondaryUi
import br.edu.utfpr.patogo.ui.theme.AppSurface
import br.edu.utfpr.patogo.ui.theme.AppSurfaceHigh
import br.edu.utfpr.patogo.ui.theme.RankBronze
import br.edu.utfpr.patogo.ui.theme.RankGold
import br.edu.utfpr.patogo.ui.theme.RankSilver
import br.edu.utfpr.patogo.ui.theme.PatoGoTheme
import br.edu.utfpr.patogo.ui.viewmodel.GroupsViewModel
import java.text.NumberFormat
import java.util.Locale

internal fun pointsText(value: Int): String = NumberFormat.getIntegerInstance(Locale.forLanguageTag("pt-BR")).format(value)

@Composable
fun GroupsScreen(
    currentUser: User,
    viewModelStoreOwner: ViewModelStoreOwner,
    rootNavigationRequest: Int = 0
) {
    val app = LocalContext.current.applicationContext as PatoGoApplication
    val groupsViewModel: GroupsViewModel = viewModel(
        viewModelStoreOwner = viewModelStoreOwner,
        key = "groups-${currentUser.id}",
        factory = viewModelFactory {
            initializer { GroupsViewModel(app.appContainer.groupRepository, currentUser) }
        }
    )
    val state by groupsViewModel.uiState.collectAsState()
    var activeDialog by rememberSaveable { mutableStateOf<String?>(null) }
    var groupName by rememberSaveable { mutableStateOf("") }
    var inviteCode by rememberSaveable { mutableStateOf("") }
    var actionGroupId by rememberSaveable { mutableStateOf<String?>(null) }
    var actionGroupName by rememberSaveable { mutableStateOf("") }
    var actionMemberId by rememberSaveable { mutableStateOf<String?>(null) }
    var actionMemberName by rememberSaveable { mutableStateOf("") }
    var goalStepsText by rememberSaveable { mutableStateOf("") }
    var goalMinutesText by rememberSaveable { mutableStateOf("") }

    fun openGroupAction(action: String, group: GroupSummary, memberId: String? = null, memberName: String = "") {
        if (state.isSubmitting) return
        groupsViewModel.clearNotice()
        actionGroupId = group.group.id
        actionGroupName = group.group.name
        actionMemberId = memberId
        actionMemberName = memberName
        groupName = group.group.name
        goalStepsText = group.group.goalSteps?.toString().orEmpty()
        goalMinutesText = group.group.goalMonitoredMinutes?.toString().orEmpty()
        activeDialog = action
    }

    fun closeDialog() {
        activeDialog = null
        actionGroupId = null
        actionMemberId = null
        groupsViewModel.clearNotice()
    }

    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var page by rememberSaveable { mutableStateOf("main") }
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    var previousPage by rememberSaveable { mutableStateOf("main") }
    var observedRootNavigationRequest by rememberSaveable { mutableStateOf(rootNavigationRequest) }

    LaunchedEffect(rootNavigationRequest) {
        if (observedRootNavigationRequest != rootNavigationRequest) {
            observedRootNavigationRequest = rootNavigationRequest
            page = "main"
            selectedId = null
            previousPage = "main"
            activeDialog = null
            actionGroupId = null
            actionGroupName = ""
            actionMemberId = null
            actionMemberName = ""
        }
    }

    fun openDetails(id: String) {
        previousPage = page
        selectedId = id
        page = "details"
    }
    fun goBack() {
        page = if (page == "details") previousPage else "main"
        selectedId = null
    }
    BackHandler(enabled = page != "main" && activeDialog == null) { goBack() }
    val myGroups = state.groups.filter { currentUser.id in it.group.memberIds }

    LaunchedEffect(state.successCount) {
        if (state.successCount > 0 && state.notice != null && activeDialog != null) {
            val completedAction = activeDialog
            val message = state.notice.orEmpty()
            closeDialog()
            groupName = ""
            inviteCode = ""
            if (completedAction == "delete" || completedAction == "leave") goBack()
            snackbar.showSnackbar(message, duration = SnackbarDuration.Short)
        }
    }

    Box(Modifier.fillMaxSize()) {
        when (page) {
            "mine", "ranking" -> GroupListScreen(
                title = if (page == "mine") "Meus grupos" else "Classificação completa",
                groups = if (page == "mine") myGroups else state.groups,
                allGroups = state.groups,
                currentUserId = currentUser.id,
                onBack = { goBack() },
                onOpen = { openDetails(it) }
            )
            "details" -> {
                val selected = state.groups.firstOrNull { it.group.id == selectedId }
                if (selected != null) {
                    GroupDetailsScreen(
                        summary = selected,
                        position = state.groups.indexOf(selected) + 1,
                        currentUser = currentUser,
                        rankingRepository = app.appContainer.rankingRepository,
                        userProfileRepository = app.appContainer.userProfileRepository,
                        onBack = { goBack() },
                        onNotice = { message -> scope.launch { snackbar.showSnackbar(message, duration = SnackbarDuration.Short) } },
                        onRename = { openGroupAction("rename", selected) },
                        onEditGoals = { openGroupAction("goals", selected) },
                        onDelete = { openGroupAction("delete", selected) },
                        onLeave = { openGroupAction("leave", selected) },
                        onRemove = { id, name -> openGroupAction("remove", selected, id, name) },
                        actionsEnabled = !state.isSubmitting
                    )
                } else {
                    Column(Modifier.padding(16.dp)) {
                        GroupPageHeader("Detalhes do grupo") { goBack() }
                        Text(if (state.isLoading) "Carregando..." else "Grupo indisponível", color = AppOnSurface)
                    }
                }
            }
            else -> Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 72.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("Classificação por Grupos", style = MaterialTheme.typography.headlineMedium, color = AppOnSurface)
                Text(
                    "Conquiste o pódio somando energia com sua equipe, empresa ou comunidade.",
                    color = AppOnSurface.copy(alpha = 0.75f),
                    style = MaterialTheme.typography.bodyMedium
                )

                PrimaryActionButton(text = "+ Criar Novo Grupo", onClick = {
                    groupsViewModel.clearNotice()
                    groupName = ""
                    activeDialog = "create"
                })
                OutlinedButton(
                    onClick = {
                        groupsViewModel.clearNotice()
                        inviteCode = ""
                        activeDialog = "join"
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = CircleShape,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AppOnSurface)
                ) {
                    Icon(Icons.Default.GroupAdd, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Entrar com Código", style = MaterialTheme.typography.titleMedium)
                }

                if (state.isLoading) {
                    Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = AppAccent)
                    }
                } else if (state.errorMessage != null) {
                    AppCard(color = AppSurface) {
                        Text(state.errorMessage ?: "Erro ao carregar grupos", color = AppOnSurface)
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Meus grupos", color = AppOnSurface, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                        if (myGroups.isNotEmpty()) TextButton(onClick = { page = "mine" }) {
                            Text("Ver todos (${myGroups.size})", color = AppAccent)
                        }
                    }
                    if (myGroups.isEmpty()) {
                        AppCard(color = AppSurface) {
                            Text("Você ainda não participa de nenhum grupo. Crie um grupo ou entre com um código de convite.", color = AppOnSurface)
                        }
                    } else {
                        myGroups.take(3).forEach { group ->
                            CompactGroupCard(group, state.groups.indexOf(group) + 1, true) { openDetails(group.group.id) }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = AppAccent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Top 5 equipes", color = AppOnSurface, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                        TextButton(onClick = { page = "ranking" }) { Text("Ver ranking", color = AppAccent) }
                    }

                    if (state.groups.isEmpty()) {
                        AppCard(color = AppSurface) {
                            Text("Nenhum grupo cadastrado ainda.", color = AppOnSurface)
                        }
                    } else {
                        state.groups.take(5).forEachIndexed { index, team ->
                            CompactGroupCard(team, index + 1, currentUser.id in team.group.memberIds) { openDetails(team.group.id) }
                        }
                    }

                    AppCard(color = AppSurface) {
                        Text(
                            "Classificação pela média de pontos de todos os integrantes, incluindo participantes que ainda não pontuaram.",
                            color = AppOnSurface.copy(alpha = 0.72f),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

        }
        SnackbarHost(hostState = snackbar, modifier = Modifier.align(Alignment.BottomCenter).padding(12.dp))
    }

    when (activeDialog) {
        "create" -> GroupInputDialog(
            title = "Criar novo grupo",
            fieldLabel = "Nome do grupo",
            value = groupName,
            onValueChange = { groupName = it },
            submitting = state.isSubmitting,
            errorMessage = state.notice.takeIf { state.noticeIsError },
            onDismiss = { activeDialog = null; groupsViewModel.clearNotice() },
            onConfirm = { groupsViewModel.createGroup(groupName) }
        )
        "join" -> GroupInputDialog(
            title = "Entrar com código",
            fieldLabel = "Código de convite",
            value = inviteCode,
            onValueChange = { inviteCode = it },
            submitting = state.isSubmitting,
            errorMessage = state.notice.takeIf { state.noticeIsError },
            onDismiss = { activeDialog = null; groupsViewModel.clearNotice() },
            onConfirm = { groupsViewModel.joinGroup(inviteCode) }
        )
        "rename" -> GroupInputDialog(
            title = "Editar nome do grupo",
            fieldLabel = "Nome do grupo",
            value = groupName,
            onValueChange = { groupName = it },
            submitting = state.isSubmitting,
            errorMessage = state.notice.takeIf { state.noticeIsError },
            onDismiss = { closeDialog() },
            onConfirm = { actionGroupId?.let { groupsViewModel.renameGroup(it, groupName) } },
            confirmLabel = "Salvar"
        )
        "goals" -> GroupGoalsDialog(
            groupName = actionGroupName,
            steps = goalStepsText,
            onStepsChange = { goalStepsText = it },
            minutes = goalMinutesText,
            onMinutesChange = { goalMinutesText = it },
            submitting = state.isSubmitting,
            errorMessage = state.notice.takeIf { state.noticeIsError },
            onDismiss = { closeDialog() },
            onConfirm = {
                val steps = goalStepsText.takeIf { it.isNotBlank() }?.toIntOrNull()
                val minutes = goalMinutesText.takeIf { it.isNotBlank() }?.toIntOrNull()
                if ((goalStepsText.isBlank() || steps != null) && (goalMinutesText.isBlank() || minutes != null)) {
                    actionGroupId?.let { groupsViewModel.updateGroupGoals(it, steps, minutes) }
                }
            }
        )
        "delete" -> GroupConfirmationDialog(
            title = "Excluir grupo?",
            message = "Tem certeza de que deseja excluir o grupo $actionGroupName? Essa ação não poderá ser desfeita.",
            confirmLabel = "Excluir",
            submitting = state.isSubmitting,
            errorMessage = state.notice.takeIf { state.noticeIsError },
            onDismiss = { closeDialog() },
            onConfirm = { actionGroupId?.let { groupsViewModel.deleteGroup(it) } }
        )
        "leave" -> GroupConfirmationDialog(
            title = "Sair do grupo?",
            message = "Tem certeza de que deseja sair do grupo $actionGroupName?",
            confirmLabel = "Sair",
            submitting = state.isSubmitting,
            errorMessage = state.notice.takeIf { state.noticeIsError },
            onDismiss = { closeDialog() },
            onConfirm = { actionGroupId?.let { groupsViewModel.leaveGroup(it) } }
        )
        "remove" -> GroupConfirmationDialog(
            title = "Remover integrante?",
            message = "Tem certeza de que deseja remover $actionMemberName do grupo $actionGroupName?",
            confirmLabel = "Remover",
            submitting = state.isSubmitting,
            errorMessage = state.notice.takeIf { state.noticeIsError },
            onDismiss = { closeDialog() },
            onConfirm = {
                val id = actionGroupId
                val memberId = actionMemberId
                if (id != null && memberId != null) groupsViewModel.removeMember(id, memberId)
            }
        )
    }
}

@Composable
private fun GroupGoalsDialog(
    groupName: String,
    steps: String,
    onStepsChange: (String) -> Unit,
    minutes: String,
    onMinutesChange: (String) -> Unit,
    submitting: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Metas de $groupName") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Defina uma ou as duas metas diárias. Deixe em branco para não usar aquela métrica.")
                OutlinedTextField(
                    value = steps,
                    onValueChange = onStepsChange,
                    label = { Text("Meta diária de passos") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = minutes,
                    onValueChange = onMinutesChange,
                    label = { Text("Tempo monitorado (minutos/dia)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                if (errorMessage != null) Text(errorMessage, color = MaterialTheme.colorScheme.error)
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = !submitting) {
                Text(if (submitting) "Salvando…" else "Salvar", color = AppAccent)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !submitting) { Text("Cancelar") } }
    )
}

@Composable
private fun GroupInputDialog(
    title: String,
    fieldLabel: String,
    value: String,
    onValueChange: (String) -> Unit,
    submitting: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    confirmLabel: String = "Confirmar"
) {
    AlertDialog(
        onDismissRequest = { if (!submitting) onDismiss() },
        title = { Text(title) },
        text = {
            Column {
                OutlinedTextField(
                    value = value,
                    onValueChange = onValueChange,
                    label = { Text(fieldLabel) },
                    singleLine = true,
                    enabled = !submitting,
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(errorMessage, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = value.isNotBlank() && !submitting) {
                Text(if (submitting) "Salvando..." else confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !submitting) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
private fun GroupConfirmationDialog(
    title: String,
    message: String,
    confirmLabel: String,
    submitting: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!submitting) onDismiss() },
        title = { Text(title) },
        text = {
            Column {
                Text(message)
                if (errorMessage != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(errorMessage, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = !submitting) {
                Text(if (submitting) "Salvando..." else confirmLabel, color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !submitting) { Text("Cancelar") }
        }
    )
}

@Composable
internal fun CompactGroupCard(team: GroupSummary, position: Int, isMember: Boolean, onClick: () -> Unit) {
    val positionColor = when (position) {
        1 -> RankGold
        2 -> RankSilver
        3 -> RankBronze
        else -> AppOnSurface.copy(alpha = 0.8f)
    }
    Surface(onClick = onClick, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = if (isMember) AppSurfaceHigh else AppSurface) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("${position}º", color = positionColor, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.width(28.dp))
            GroupLogo(team.group.name.take(2).uppercase(), positionColor, Modifier.size(44.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(team.group.name, color = AppOnSurface, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text("${team.memberCount} integrantes", color = AppSecondaryUi, fontSize = 10.sp)
            }
            Spacer(modifier = Modifier.width(6.dp))
            Box(modifier = Modifier.width(62.dp), contentAlignment = Alignment.Center) {
                if (isMember) {
                    Text("MEMBRO", color = AppAccent, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(pointsText(team.averageScore), color = if (isMember) AppAccent else AppOnSurface, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                Text("MÉDIA PTS", color = AppOnSurface.copy(alpha = 0.7f), fontSize = 9.sp)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = AppOnSurface.copy(alpha = 0.65f), modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun GroupLogo(initials: String, accent: Color, modifier: Modifier = Modifier) {
    Box(modifier = modifier.clip(CircleShape).background(accent.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) {
        Text(initials, color = accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Preview(name = "Card de grupo", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CompactGroupCardPreview() {
    PatoGoTheme {
        CompactGroupCard(
            team = GroupSummary(
                group = Group(
                    id = "preview-group",
                    name = "PatoGo Runners",
                    code = "RUN123",
                    ownerId = "preview-user",
                    memberIds = listOf("preview-user", "user-2")
                ),
                memberCount = 28,
                averageScore = 8920,
                totalScore = 249760
            ),
            position = 1,
            isMember = true,
            onClick = {}
        )
    }
}

@Preview(name = "Definição de metas", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun GroupGoalsDialogPreview() {
    PatoGoTheme {
        GroupGoalsDialog(
            groupName = "PatoGo Runners",
            steps = "8000",
            onStepsChange = {},
            minutes = "30",
            onMinutesChange = {},
            submitting = false,
            errorMessage = null,
            onDismiss = {},
            onConfirm = {}
        )
    }
}

@Preview(name = "Entrada de grupo", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun GroupInputDialogPreview() {
    PatoGoTheme {
        GroupInputDialog(
            title = "Entrar em um grupo",
            fieldLabel = "Código do grupo",
            value = "RUN123",
            onValueChange = {},
            submitting = false,
            errorMessage = null,
            onDismiss = {},
            onConfirm = {},
            confirmLabel = "Entrar"
        )
    }
}

@Preview(name = "Confirmação de ação", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun GroupConfirmationDialogPreview() {
    PatoGoTheme {
        GroupConfirmationDialog(
            title = "Sair do grupo?",
            message = "Tem certeza de que deseja sair deste grupo?",
            confirmLabel = "Sair",
            submitting = false,
            errorMessage = null,
            onDismiss = {},
            onConfirm = {}
        )
    }
}

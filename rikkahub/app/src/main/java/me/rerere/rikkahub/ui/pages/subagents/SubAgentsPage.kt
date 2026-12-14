package me.rerere.rikkahub.ui.pages.subagents

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import me.rerere.ai.provider.ModelType
import me.rerere.hugeicons.HugeIcons
import me.rerere.hugeicons.stroke.Add01
import me.rerere.hugeicons.stroke.Cancel01
import me.rerere.hugeicons.stroke.Delete01
import me.rerere.hugeicons.stroke.Search01
import me.rerere.hugeicons.stroke.Settings03
import me.rerere.rikkahub.data.model.SubAgentProfile
import me.rerere.rikkahub.data.repository.WorkspaceRepository
import me.rerere.rikkahub.Screen
import me.rerere.rikkahub.ui.context.LocalNavController
import me.rerere.rikkahub.ui.components.ai.ModelField
import me.rerere.rikkahub.ui.components.ai.ModelListSheet
import me.rerere.rikkahub.ui.components.ai.ReasoningButton
import me.rerere.rikkahub.ui.components.ai.rememberModelListState
import me.rerere.rikkahub.ui.components.nav.BackButton
import me.rerere.rikkahub.ui.components.ui.CardGroup
import me.rerere.rikkahub.ui.components.ui.ItemAction
import me.rerere.rikkahub.ui.components.ui.ItemActionMenu
import me.rerere.rikkahub.ui.components.ui.TextArea
import me.rerere.rikkahub.ui.components.ui.UIAvatar
import me.rerere.rikkahub.ui.components.ui.switchItem
import me.rerere.rikkahub.ui.pages.setting.SettingVM
import me.rerere.rikkahub.ui.theme.CustomColors
import me.rerere.rikkahub.utils.plus
import me.rerere.ui.components.RikkaConfirmDialog
import me.rerere.ui.components.Select
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject
import kotlin.uuid.Uuid

/**
 * The global sub-agent library (Settings > Sub Agents): every sub-agent definition
 * lives here once - avatar, name, worker model, thinking, step budget, return shape,
 * sub prompt, sub-agent-only MCP servers, auto-approve, web search, workspaces.
 * Assistants toggle which of these they may dispatch on their own Sub Agent page (the
 * MCP pattern: define globally, grant per assistant). Definitions ride in Settings, so
 * whatever the backup feature covers for settings covers them too.
 *
 * The list mirrors the Assistants page: same card shape, avatar size, name style and
 * the same round search field on top. Editor opens with a slide matching the app's
 * nav push/pop; it keys on the edited ID so field edits never re-run the transition.
 *
 * NOTE ROWS: CardGroup's formItem only renders supporting text inside a headline row
 * (which needs headline/leading/trailing set) - a headline-less formItem with empty
 * content renders an EMPTY CARD (the phantom row the operator reported). Note rows
 * here use item(headlineContent = {}, supportingContent = ...) which renders the text
 * through ListItem properly.
 */
@Composable
fun SubAgentsPage(vm: SettingVM = koinViewModel()) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val workspaceRepository: WorkspaceRepository = koinInject()
    val workspaces by workspaceRepository.listFlow().collectAsStateWithLifecycle(initialValue = emptyList())
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    var searchQuery by remember { mutableStateOf("") }
    // null = the list view; non-null = the id being edited. The draft profile is held
    // beside the id so the editor keeps its own working copy and the AnimatedContent
    // target stays stable while fields change.
    var editingId by remember { mutableStateOf<Uuid?>(null) }
    var draft by remember { mutableStateOf<SubAgentProfile?>(null) }
    var deleteTarget by remember { mutableStateOf<SubAgentProfile?>(null) }
    val navController = LocalNavController.current

    fun openEditor(profile: SubAgentProfile) {
        draft = profile
        editingId = profile.id
    }

    fun upsert(profile: SubAgentProfile) {
        vm.updateSettings { current ->
            val existing = current.subAgents.firstOrNull { it.id == profile.id }
            current.copy(
                subAgents = if (existing == null) {
                    current.subAgents + profile
                } else {
                    current.subAgents.map { if (it.id == profile.id) profile else it }
                }
            )
        }
    }

    Scaffold(
        topBar = {
            LargeFlexibleTopAppBar(
                title = {
                    Text("Sub Assistants")
                },
                navigationIcon = {
                    BackButton()
                },
                actions = {
                    IconButton(
                        onClick = {
                            val created = SubAgentProfile()
                            vm.updateSettings { current ->
                                current.copy(subAgents = current.subAgents + created)
                            }
                            navController.navigate(Screen.SubAgentDetail(created.id.toString()))
                        },
                    ) {
                        Icon(HugeIcons.Add01, null)
                    }
                },
                scrollBehavior = scrollBehavior,
                colors = CustomColors.topBarColors,
            )
        },
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = CustomColors.topBarColors.containerColor,
    ) { innerPadding ->
        AnimatedContent(
            targetState = editingId,
            transitionSpec = {
                if (targetState != null) {
                    (slideInHorizontally { it } + fadeIn()) togetherWith
                        (slideOutHorizontally { -it / 3 } + fadeOut())
                } else {
                    (slideInHorizontally { -it / 3 } + fadeIn()) togetherWith
                        (slideOutHorizontally { it } + fadeOut())
                }
            },
            label = "SubAgentsListEditor",
        ) { id ->
            val edited = draft?.takeIf { it.id == id }
            if (edited == null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(top = 8.dp)
                        .consumeWindowInsets(innerPadding),
                ) {
                    TextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        placeholder = { Text("Search sub-assistants") },
                        leadingIcon = { Icon(HugeIcons.Search01, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(HugeIcons.Cancel01, contentDescription = null)
                                }
                            }
                        },
                        singleLine = true,
                        shape = CircleShape,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceBright,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceBright,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                        ),
                    )
                    val filtered = if (searchQuery.isBlank()) {
                        settings.subAgents
                    } else {
                        settings.subAgents.filter { definition ->
                            definition.name.contains(searchQuery, ignoreCase = true)
                        }
                    }
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp, top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (filtered.isEmpty()) {
                            item {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    if (settings.subAgents.isEmpty()) {
                                        Text("No sub-assistants defined")
                                        Text(
                                            "Add one with the + above, then toggle it on for the assistants that should use it.",
                                            style = MaterialTheme.typography.bodySmall,
                                        )
                                    } else {
                                        Text("No sub-assistants match your search")
                                    }
                                }
                            }
                        }
                        items(filtered, key = { it.id }) { definition ->
                            var showDeleteDialog by remember { mutableStateOf(false) }
                            Card(
                                onClick = { navController.navigate(Screen.SubAgentDetail(definition.id.toString())) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .animateItem(),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = CustomColors.listItemColors.containerColor,
                                ),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 16.dp, top = 12.dp, end = 4.dp, bottom = 12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    UIAvatar(
                                        name = definition.name.ifBlank { "?" },
                                        value = definition.avatar,
                                        modifier = Modifier.size(48.dp),
                                    )
                                    Text(
                                        text = definition.name.ifBlank { "Unnamed sub-assistant" },
                                        style = MaterialTheme.typography.titleMediumEmphasized,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    ItemActionMenu(
                                        actions = listOf(
                                            ItemAction(
                                                text = "Edit",
                                                icon = HugeIcons.Settings03,
                                                onClick = { openEditor(definition) },
                                            ),
                                            ItemAction(
                                                text = "Delete",
                                                icon = HugeIcons.Delete01,
                                                destructive = true,
                                                onClick = { deleteTarget = definition },
                                            ),
                                        )
                                    )
                                }
                            }

                            if (showDeleteDialog) {
                                RikkaConfirmDialog(
                                    show = true,
                                    title = "Delete sub-assistant",
                                    confirmText = "Delete",
                                    dismissText = "Cancel",
                                    onConfirm = {
                                        showDeleteDialog = false
                                        vm.updateSettings { current ->
                                            current.copy(subAgents = current.subAgents - definition)
                                        }
                                    },
                                    onDismiss = { showDeleteDialog = false },
                                ) {
                                    Text("Delete \"${definition.name}\"? Dispatches naming it will fail until it is re-created.")
                                }
                            }
                        }
                    }
                }
            } else {
                // Editor. Keyed on the definition id so every remembered state (model
                // picker, prompt field) is fresh when switching between definitions.
                key(edited.id) {
                    val workerListState = rememberModelListState(
                        modelId = edited.modelId,
                        providers = settings.providers,
                        type = ModelType.CHAT,
                    )
                    val promptState = remember {
                        TextFieldState(initialText = edited.systemPrompt ?: "")
                    }
                    ModelListSheet(
                        state = workerListState,
                        onSelect = { model ->
                            draft = edited.copy(modelId = model.id)
                        },
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CardGroup {
                            formItem {
                                UIAvatar(
                                    name = edited.name.ifBlank { "?" },
                                    value = edited.avatar,
                                    onUpdate = { avatar ->
                                        draft = edited.copy(avatar = avatar)
                                    },
                                )
                            }
                            formItem {
                                OutlinedTextField(
                                    value = edited.name,
                                    onValueChange = { name -> draft = edited.copy(name = name) },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    label = { Text("Name") },
                                )
                            }
                            formItem {
                                ModelField(
                                    model = workerListState.currentModel,
                                    onClick = { workerListState.open() },
                                )
                            }
                            formItem {
                                ReasoningButton(
                                    reasoningLevel = edited.reasoning,
                                    onUpdateReasoningLevel = { level ->
                                        draft = edited.copy(reasoning = level)
                                    }
                                )
                            }
                            formItem {
                                var stepsInput by remember { mutableStateOf(edited.maxSteps.toString()) }
                                OutlinedTextField(
                                    value = stepsInput,
                                    onValueChange = { input ->
                                        stepsInput = input
                                        input.toIntOrNull()?.let { steps ->
                                            if (steps in 1..256) draft = edited.copy(maxSteps = steps)
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    label = { Text("Max steps") },
                                )
                            }
                            formItem {
                                Select(
                                    options = listOf("write", "answer", "verbatim", "full"),
                                    selectedOption = edited.returnShape,
                                    onOptionSelected = { shape ->
                                        draft = edited.copy(returnShape = shape)
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    optionToString = { shape ->
                                        when (shape) {
                                            "write" -> "Write"
                                            "full" -> "Full"
                                            "verbatim" -> "Verbatim"
                                            else -> "Answer"
                                        }
                                    },
                                )
                            }
                            formItem {
                                TextArea(
                                    state = promptState,
                                    label = "Sub prompt",
                                    minLines = 3,
                                    maxLines = 10,
                                )
                            }
                            switchItem(
                                checked = edited.autoApprove,
                                onCheckedChange = { checked ->
                                    draft = edited.copy(autoApprove = checked)
                                },
                                supportingContent = { Text("Dispatches naming this sub-agent run without approval.") },
                                headlineContent = { Text("Auto-approve") },
                            )
                            switchItem(
                                checked = edited.enableWebSearch,
                                onCheckedChange = { checked ->
                                    draft = edited.copy(enableWebSearch = checked)
                                },
                                supportingContent = { Text("Lets this sub-agent search the web while working.") },
                                headlineContent = { Text("Web search") },
                            )
                        }

                        CardGroup(title = { Text("Sub-agent MCP servers") }) {
                            formItem {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    val enabledServers = settings.mcpServers.filter { it.commonOptions.enable }
                                    if (enabledServers.isEmpty()) {
                                        Text(
                                            text = "No MCP servers configured.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    enabledServers.forEach { server ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Text(
                                                text = server.commonOptions.name,
                                                modifier = Modifier.weight(1f),
                                            )
                                            Switch(
                                                checked = server.id in edited.mcpServers,
                                                onCheckedChange = { checked ->
                                                    val newServers = edited.mcpServers.toMutableSet()
                                                    if (checked) newServers.add(server.id) else newServers.remove(server.id)
                                                    draft = edited.copy(mcpServers = newServers.toSet())
                                                },
                                            )
                                        }
                                    }
                                }
                            }
                            item(
                                headlineContent = {},
                                supportingContent = { Text("Hidden from the main model; only this sub-agent gets them.") },
                            )
                        }

                        CardGroup(title = { Text("Workspaces") }) {
                            formItem {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    if (workspaces.isEmpty()) {
                                        Text(
                                            text = "No workspaces configured.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    workspaces.forEach { workspace ->
                                        val wsId = Uuid.parse(workspace.id)
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = workspace.name,
                                                    style = MaterialTheme.typography.titleMedium,
                                                )
                                                Text(
                                                    text = (if (workspace.isSsh()) "SSH" else "Local") + " · " + when (workspace.shellStatus) {
                                                        "READY" -> "ready"
                                                        "INSTALLING" -> "installing"
                                                        "BROKEN" -> "broken"
                                                        else -> "not ready"
                                                    },
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                            Switch(
                                                checked = wsId in edited.workspaceIds,
                                                onCheckedChange = { checked ->
                                                    draft = edited.copy(
                                                        workspaceIds = if (checked) edited.workspaceIds + wsId else edited.workspaceIds - wsId,
                                                    )
                                                },
                                            )
                                        }
                                    }
                                }
                            }
                            item(
                                headlineContent = {},
                                supportingContent = { Text("Only this sub-agent gets these - the assistant's workspaces are never inherited.") },
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                        ) {
                            TextButton(onClick = { editingId = null }) {
                                Text("Cancel")
                            }
                            Button(
                                onClick = {
                                    upsert(
                                        edited.copy(
                                            name = edited.name.trim(),
                                            systemPrompt = promptState.text.toString().ifBlank { null },
                                        )
                                    )
                                    editingId = null
                                },
                                enabled = edited.name.isNotBlank(),
                            ) {
                                Text("Save sub-agent")
                            }
                        }
                    }
                }
            }
        }
    }

    deleteTarget?.let { target ->
        RikkaConfirmDialog(
            show = true,
            title = "Delete sub-assistant",
            confirmText = "Delete",
            dismissText = "Cancel",
            onConfirm = {
                deleteTarget = null
                vm.updateSettings { current ->
                    current.copy(subAgents = current.subAgents - target)
                }
            },
            onDismiss = { deleteTarget = null },
        ) {
            Text("Delete \"${target.name}\"? Dispatches naming it will fail until it is re-created.")
        }
    }
}

package me.rerere.rikkahub.ui.pages.subagents

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import me.rerere.ai.provider.ModelType
import me.rerere.rikkahub.R
import me.rerere.rikkahub.data.model.SubAgentProfile
import me.rerere.rikkahub.ui.components.ai.ModelField
import me.rerere.rikkahub.ui.components.ai.ModelListSheet
import me.rerere.rikkahub.ui.components.ai.ReasoningButton
import me.rerere.rikkahub.ui.components.ai.rememberModelListState
import me.rerere.rikkahub.ui.components.nav.BackButton
import me.rerere.rikkahub.ui.components.ui.CardGroup
import me.rerere.rikkahub.ui.components.ui.UIAvatar
import me.rerere.rikkahub.ui.components.ui.switchItem
import me.rerere.rikkahub.ui.pages.setting.SettingVM
import me.rerere.rikkahub.ui.theme.CustomColors
import me.rerere.ui.components.Select
import org.koin.androidx.compose.koinViewModel

/**
 * Basic Settings tab of a Sub Assistant (V2-BACKLOG item 4): avatar, name, worker model,
 * thinking level, step budget, return shape, auto-approve, web search. Live updates -
 * every change writes straight through the settings store, like the assistant pages;
 * the old draft + Save flow is gone with the inline editor.
 */
@Composable
fun SubAgentBasicPage(id: String) {
    val vm: SettingVM = koinViewModel()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val profile = settings.subAgents.firstOrNull { it.id.toString() == id }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        topBar = {
            LargeFlexibleTopAppBar(
                title = {
                    Text("Basic Settings")
                },
                navigationIcon = {
                    BackButton()
                },
                scrollBehavior = scrollBehavior,
                colors = CustomColors.topBarColors,
            )
        },
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = CustomColors.topBarColors.containerColor,
    ) { innerPadding ->
        if (profile == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                Text("Sub-assistant not found - it may have been deleted.")
            }
            return@Scaffold
        }

        fun update(transform: (SubAgentProfile) -> SubAgentProfile) {
            vm.updateSettings { current ->
                current.copy(
                    subAgents = current.subAgents.map {
                        if (it.id == profile.id) transform(it) else it
                    }
                )
            }
        }

        val workerListState = rememberModelListState(
            modelId = profile.modelId,
            providers = settings.providers,
            type = ModelType.CHAT,
        )
        ModelListSheet(
            state = workerListState,
            onSelect = { model ->
                update { it.copy(modelId = model.id) }
            },
        )
        val fallbackListState = rememberModelListState(
            modelId = profile.fallbackModelId,
            providers = settings.providers,
            type = ModelType.CHAT,
        )
        ModelListSheet(
            state = fallbackListState,
            onSelect = { model ->
                update { it.copy(fallbackModelId = model.id) }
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
                        name = profile.name.ifBlank { "?" },
                        value = profile.avatar,
                        onUpdate = { avatar ->
                            update { it.copy(avatar = avatar) }
                        },
                    )
                }
                formItem {
                    OutlinedTextField(
                        value = profile.name,
                        onValueChange = { name ->
                            update { it.copy(name = name) }
                        },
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
                switchItem(
                    checked = profile.fallbackEnabled,
                    onCheckedChange = { checked ->
                        update { it.copy(fallbackEnabled = checked) }
                    },
                    supportingContent = { Text(stringResource(R.string.assistant_page_fallback_enable_desc)) },
                    headlineContent = { Text(stringResource(R.string.assistant_page_fallback_enable)) },
                )
                if (profile.fallbackEnabled) {
                    formItem(
                        headlineContent = { Text(stringResource(R.string.assistant_page_fallback_model)) },
                        supportingContent = { Text(stringResource(R.string.assistant_page_fallback_model_desc)) },
                    ) {
                        ModelField(
                            model = fallbackListState.currentModel,
                            onClick = { fallbackListState.open() },
                        )
                    }
                }
                formItem {
                    ReasoningButton(
                        reasoningLevel = profile.reasoning,
                        onUpdateReasoningLevel = { level ->
                            update { it.copy(reasoning = level) }
                        },
                    )
                }
                formItem {
                    var stepsInput by remember(profile.id) { mutableStateOf(profile.maxSteps.toString()) }
                    OutlinedTextField(
                        value = stepsInput,
                        onValueChange = { input ->
                            stepsInput = input
                            input.toIntOrNull()?.let { steps ->
                                if (steps in 1..256) update { it.copy(maxSteps = steps) }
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
                        selectedOption = profile.returnShape,
                        onOptionSelected = { shape ->
                            update { it.copy(returnShape = shape) }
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
                switchItem(
                    checked = profile.autoApprove,
                    onCheckedChange = { checked ->
                        update { it.copy(autoApprove = checked) }
                    },
                    supportingContent = { Text("Dispatches naming this sub-assistant run without approval.") },
                    headlineContent = { Text("Auto-approve") },
                )
                switchItem(
                    checked = profile.enableWebSearch,
                    onCheckedChange = { checked ->
                        update { it.copy(enableWebSearch = checked) }
                    },
                    supportingContent = { Text("Lets this sub-assistant search the web while working.") },
                    headlineContent = { Text("Web search") },
                )
            }
        }
    }
}

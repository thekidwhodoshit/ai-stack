package me.rerere.rikkahub.ui.pages.subagents

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LargeFlexibleTopAppBar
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
import me.rerere.rikkahub.ui.hooks.heroAnimation
import me.rerere.rikkahub.ui.pages.setting.SettingVM
import me.rerere.rikkahub.ui.theme.CustomColors
import me.rerere.ui.components.Select
import org.koin.androidx.compose.koinViewModel

/**
 * Basic Settings tab of a Sub Assistant (V2-BACKLOG item 4): avatar, name, worker model,
 * thinking level, step budget, return shape, auto-approve, web search. Live updates -
 * every change writes straight through the settings store, like the assistant pages;
 * the layout mirrors the assistant Basic Settings page (centered avatar above the cards,
 * separated CardGroups: identity, model/parameters, fallback, capabilities).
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
                    Text(stringResource(R.string.assistant_page_tab_basic))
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
                Text(stringResource(R.string.subagents_not_found))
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
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                UIAvatar(
                    value = profile.avatar,
                    name = profile.name.ifBlank { stringResource(R.string.subagents_default_name) },
                    onUpdate = { avatar ->
                        update { it.copy(avatar = avatar) }
                    },
                    modifier = Modifier
                        .size(104.dp)
                        .heroAnimation("subagent_${profile.id}"),
                )
            }

            CardGroup {
                formItem(
                    headlineContent = { Text(stringResource(R.string.subagents_name)) },
                ) {
                    OutlinedTextField(
                        value = profile.name,
                        onValueChange = { name ->
                            update { it.copy(name = name) }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                }
            }

            CardGroup {
                formItem(
                    headlineContent = { Text(stringResource(R.string.subagents_model)) },
                    supportingContent = { Text(stringResource(R.string.subagents_model_desc)) },
                ) {
                    ModelField(
                        model = workerListState.currentModel,
                        onClick = { workerListState.open() },
                    )
                }
                item(
                    headlineContent = { Text(stringResource(R.string.assistant_page_thinking_budget)) },
                    trailingContent = {
                        ReasoningButton(
                            reasoningLevel = profile.reasoning,
                            onUpdateReasoningLevel = { level ->
                                update { it.copy(reasoning = level) }
                            },
                        )
                    },
                )
                formItem(
                    headlineContent = { Text(stringResource(R.string.subagents_max_steps)) },
                    supportingContent = { Text(stringResource(R.string.subagents_max_steps_desc)) },
                ) {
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
                    )
                }
                formItem(
                    headlineContent = { Text(stringResource(R.string.subagents_return_shape)) },
                    supportingContent = { Text(stringResource(R.string.subagents_return_shape_desc)) },
                ) {
                    Select(
                        options = listOf("write", "answer", "verbatim", "full"),
                        selectedOption = profile.returnShape,
                        onOptionSelected = { shape ->
                            update { it.copy(returnShape = shape) }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        optionToString = { shape ->
                            when (shape) {
                                "write" -> stringResource(R.string.subagents_return_write)
                                "full" -> stringResource(R.string.subagents_return_full)
                                "verbatim" -> stringResource(R.string.subagents_return_verbatim)
                                else -> stringResource(R.string.subagents_return_answer)
                            }
                        },
                    )
                }
            }

            CardGroup {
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
            }

            CardGroup {
                switchItem(
                    checked = profile.autoApprove,
                    onCheckedChange = { checked ->
                        update { it.copy(autoApprove = checked) }
                    },
                    supportingContent = { Text(stringResource(R.string.subagents_auto_approve_desc)) },
                    headlineContent = { Text(stringResource(R.string.subagents_auto_approve)) },
                )
                switchItem(
                    checked = profile.enableWebSearch,
                    onCheckedChange = { checked ->
                        update { it.copy(enableWebSearch = checked) }
                    },
                    supportingContent = { Text(stringResource(R.string.subagents_web_search_desc)) },
                    headlineContent = { Text(stringResource(R.string.subagents_web_search)) },
                )
            }
        }
    }
}

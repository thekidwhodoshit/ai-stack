package me.rerere.rikkahub.ui.pages.subagents

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import me.rerere.ai.provider.ModelType
import me.rerere.rikkahub.R
import me.rerere.rikkahub.data.datastore.cleanupUnusedTags
import me.rerere.rikkahub.data.model.SubAgentProfile
import me.rerere.rikkahub.ui.components.ai.ModelField
import me.rerere.rikkahub.ui.components.ai.ModelListSheet
import me.rerere.rikkahub.ui.components.ai.ReasoningButton
import me.rerere.rikkahub.ui.components.ai.rememberModelListState
import me.rerere.rikkahub.ui.components.nav.BackButton
import me.rerere.rikkahub.ui.components.ui.CardGroup
import me.rerere.rikkahub.ui.components.ui.TagsInput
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
                formItem(
                    headlineContent = { Text(stringResource(R.string.assistant_page_tags)) },
                ) {
                    TagsInput(
                        value = profile.tags.toList(),
                        tags = settings.assistantTags,
                        onValueChange = { tagIds, tags ->
                            vm.updateSettings { current ->
                                current
                                    .copy(
                                        assistantTags = tags,
                                        subAgents = current.subAgents.map {
                                            if (it.id == profile.id) it.copy(tags = tagIds.toSet()) else it
                                        },
                                    )
                                    .cleanupUnusedTags()
                            }
                        },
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
                formItem(
                    headlineContent = { Text(stringResource(R.string.assistant_page_temperature)) },
                    supportingContent = { Text(stringResource(R.string.assistant_page_temperature_warning)) },
                    trailingContent = {
                        Switch(
                            checked = profile.temperature != null,
                            onCheckedChange = { enabled ->
                                update { it.copy(temperature = if (enabled) 1.0f else null) }
                            },
                        )
                    },
                ) {
                    AnimatedVisibility(visible = profile.temperature != null) {
                        var temperatureInput by remember(profile.id) {
                            mutableStateOf(profile.temperature.toString())
                        }
                        val temperatureValue = temperatureInput.toFloatOrNull()
                        OutlinedTextField(
                            value = temperatureInput,
                            onValueChange = { value ->
                                temperatureInput = value
                                value.toFloatOrNull()?.takeIf { it in 0f..2f }?.let { temperature ->
                                    update { it.copy(temperature = temperature) }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            isError = temperatureValue == null || temperatureValue !in 0f..2f,
                            supportingText = {
                                Text("0 - 2")
                            },
                        )
                    }
                }
                formItem(
                    headlineContent = { Text(stringResource(R.string.assistant_page_top_p)) },
                    supportingContent = { Text(stringResource(R.string.assistant_page_top_p_warning)) },
                    trailingContent = {
                        Switch(
                            checked = profile.topP != null,
                            onCheckedChange = { enabled ->
                                update { it.copy(topP = if (enabled) 1.0f else null) }
                            },
                        )
                    },
                ) {
                    AnimatedVisibility(visible = profile.topP != null) {
                        var topPInput by remember(profile.id) {
                            mutableStateOf(profile.topP.toString())
                        }
                        val topPValue = topPInput.toFloatOrNull()
                        OutlinedTextField(
                            value = topPInput,
                            onValueChange = { value ->
                                topPInput = value
                                value.toFloatOrNull()?.takeIf { it in 0f..1f }?.let { nextTopP ->
                                    update { it.copy(topP = nextTopP) }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            isError = topPValue == null || topPValue !in 0f..1f,
                            supportingText = {
                                Text("0 - 1")
                            },
                        )
                    }
                }
                formItem(
                    headlineContent = { Text(stringResource(R.string.assistant_page_max_tokens)) },
                    supportingContent = { Text(stringResource(R.string.assistant_page_max_tokens_desc)) },
                ) {
                    OutlinedTextField(
                        value = profile.maxTokens?.toString() ?: "",
                        onValueChange = { text ->
                            val tokens = if (text.isBlank()) {
                                null
                            } else {
                                text.toIntOrNull()?.takeIf { it > 0 }
                            }
                            update { it.copy(maxTokens = tokens) }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(stringResource(R.string.assistant_page_max_tokens_no_limit))
                        },
                        supportingText = {
                            if (profile.maxTokens != null) {
                                Text(stringResource(R.string.assistant_page_max_tokens_limit, profile.maxTokens))
                            } else {
                                Text(stringResource(R.string.assistant_page_max_tokens_no_token_limit))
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

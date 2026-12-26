package me.rerere.rikkahub.ui.pages.assistant.detail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import me.rerere.rikkahub.R
import me.rerere.rikkahub.data.datastore.SettingsStore
import me.rerere.rikkahub.ui.components.nav.BackButton
import me.rerere.rikkahub.ui.components.ui.CardGroup
import me.rerere.rikkahub.ui.components.ui.UIAvatar
import me.rerere.rikkahub.ui.components.ui.switchItem
import me.rerere.rikkahub.ui.theme.CustomColors
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject
import org.koin.core.parameter.parametersOf

/**
 * The per-assistant Sub Assistant surface, PURE MODE (V2 item 1 v2): this page only
 * toggles which of the globally defined sub-assistants (Settings > Sub Assistants)
 * this assistant may dispatch, plus the kill switch and the restrict toggle. There
 * is no per-assistant fallback configuration - a dispatch MUST name a toggled
 * sub-assistant. The MCP pattern: define globally, grant per assistant. Rows are the
 * app's switchItem list items with each definition's UIAvatar as the leading icon so
 * toggled workers are recognizable at a glance. The sections below the kill switch
 * expand/collapse (AnimatedVisibility) instead of popping in when it flips.
 */
@Composable
fun SubAgentPage(id: String) {
    val vm: AssistantDetailVM = koinViewModel(
        parameters = {
            parametersOf(id)
        }
    )
    val settingsStore: SettingsStore = koinInject()
    val settings by settingsStore.settingsFlow.collectAsStateWithLifecycle()
    val assistant by vm.assistant.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(R.string.subagents_page_title))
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
                switchItem(
                    checked = assistant.subAgentEnabled,
                    onCheckedChange = { checked ->
                        vm.update(assistant.copy(subAgentEnabled = checked))
                    },
                    supportingContent = { Text(stringResource(R.string.subagents_assistant_enable_desc)) },
                    headlineContent = { Text(stringResource(R.string.subagents_page_title)) },
                )
            }

            AnimatedVisibility(
                visible = assistant.subAgentEnabled,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    CardGroup(title = { Text(stringResource(R.string.subagents_page_title)) }) {
                        if (settings.subAgents.isEmpty()) {
                            item(
                                headlineContent = { Text(stringResource(R.string.subagents_empty)) },
                                supportingContent = { Text(stringResource(R.string.subagents_empty_settings)) },
                            )
                        } else {
                            settings.subAgents.forEach { definition ->
                                switchItem(
                                    checked = definition.id in assistant.subAgentIds,
                                    onCheckedChange = { checked ->
                                        val toggled = assistant.subAgentIds.toMutableSet()
                                        if (checked) toggled.add(definition.id) else toggled.remove(definition.id)
                                        vm.update(assistant.copy(subAgentIds = toggled.toSet()))
                                    },
                                    leadingContent = {
                                        UIAvatar(
                                            name = definition.name.ifBlank { "?" },
                                            value = definition.avatar,
                                            modifier = Modifier.size(40.dp),
                                        )
                                    },
                                    supportingContent = { Text(stringResource(R.string.subagents_steps, definition.maxSteps)) },
                                    headlineContent = {
                                        Text(definition.name.ifBlank { stringResource(R.string.subagents_unnamed) })
                                    },
                                )
                            }
                        }
                    }

                    CardGroup {
                        switchItem(
                            checked = assistant.subAgentRestrictToProfiles,
                            onCheckedChange = { checked ->
                                vm.update(assistant.copy(subAgentRestrictToProfiles = checked))
                            },
                            supportingContent = { Text(stringResource(R.string.subagents_restricted_desc)) },
                            headlineContent = { Text(stringResource(R.string.subagents_restricted)) },
                        )
                    }
                }
            }
        }
    }
}

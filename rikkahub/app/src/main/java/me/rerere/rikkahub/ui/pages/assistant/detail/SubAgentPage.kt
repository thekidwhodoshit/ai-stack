package me.rerere.rikkahub.ui.pages.assistant.detail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
 * sub-assistant. The MCP pattern: define globally, grant per assistant. Rows show
 * each definition's UIAvatar (emoji / image / procedural fallback) so toggled
 * workers are recognizable at a glance. The sections below the kill switch
 * expand/collapse (AnimatedVisibility) instead of popping in when it flips. Text
 * follows upstream's Local Tools voice: one short sentence per row, what the user
 * gets, no mechanism.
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
                    Text("Sub Assistants")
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
                    supportingContent = { Text("Delegate jobs to the sub-assistants you define in Settings > Sub Assistants.") },
                    headlineContent = { Text("Sub Assistants") },
                )
            }

            AnimatedVisibility(
                visible = assistant.subAgentEnabled,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    CardGroup(title = { Text("Sub-assistants") }) {
                        formItem {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                if (settings.subAgents.isEmpty()) {
                                    Text(
                                        text = "No sub-assistants defined yet. Define them in Settings > Sub Assistants.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                settings.subAgents.forEach { definition ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        UIAvatar(
                                            name = definition.name.ifBlank { "?" },
                                            value = definition.avatar,
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = definition.name,
                                                style = MaterialTheme.typography.titleMedium,
                                            )
                                            Text(
                                                text = definition.reasoning.effort + " · " + definition.maxSteps + " steps",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                        Switch(
                                            checked = definition.id in assistant.subAgentIds,
                                            onCheckedChange = { checked ->
                                                val toggled = assistant.subAgentIds.toMutableSet()
                                                if (checked) toggled.add(definition.id) else toggled.remove(definition.id)
                                                vm.update(assistant.copy(subAgentIds = toggled.toSet()))
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }

                    CardGroup {
                        switchItem(
                            checked = assistant.subAgentRestrictToProfiles,
                            onCheckedChange = { checked ->
                                vm.update(assistant.copy(subAgentRestrictToProfiles = checked))
                            },
                            supportingContent = { Text("Dispatches carry just a name and a brief - the model cannot override the worker model, the reply style, or run itself.") },
                            headlineContent = { Text("Restricted mode") },
                        )
                    }
                }
            }
        }
    }
}

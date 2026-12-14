package me.rerere.rikkahub.ui.pages.subagents

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import me.rerere.rikkahub.ui.components.nav.BackButton
import me.rerere.rikkahub.ui.components.ui.CardGroup
import me.rerere.rikkahub.ui.pages.setting.SettingVM
import me.rerere.rikkahub.ui.theme.CustomColors
import org.koin.androidx.compose.koinViewModel

/**
 * MCP tab of a Sub Assistant (V2-BACKLOG item 4): the sub-agent-only pool.
 * These servers are hidden from the main model - a dispatch is the only path through
 * which a child can receive them (V2-BACKLOG item 2).
 */
@Composable
fun SubAgentMcpPage(id: String) {
    val vm: SettingVM = koinViewModel()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val profile = settings.subAgents.firstOrNull { it.id.toString() == id }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        topBar = {
            LargeFlexibleTopAppBar(
                title = {
                    Text("MCP")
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

        val enabledServers = settings.mcpServers.filter { it.commonOptions.enable }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CardGroup(title = { Text("Sub-assistant MCP servers") }) {
                formItem {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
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
                                    checked = server.id in profile.mcpServers,
                                    onCheckedChange = { checked ->
                                        vm.updateSettings { current ->
                                            current.copy(
                                                subAgents = current.subAgents.map {
                                                    if (it.id == profile.id) {
                                                        it.copy(
                                                            mcpServers = if (checked) {
                                                                it.mcpServers + server.id
                                                            } else {
                                                                it.mcpServers - server.id
                                                            }
                                                        )
                                                    } else {
                                                        it
                                                    }
                                                }
                                            )
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
                item(
                    headlineContent = {},
                    supportingContent = {
                        Text("Hidden from the main model; only this sub-assistant gets them, granted per dispatch.")
                    },
                )
            }
        }
    }
}

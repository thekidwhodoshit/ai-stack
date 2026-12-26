package me.rerere.rikkahub.ui.pages.subagents

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import me.rerere.hugeicons.HugeIcons
import me.rerere.hugeicons.stroke.McpServer
import me.rerere.rikkahub.R
import me.rerere.rikkahub.Screen
import me.rerere.rikkahub.ui.components.ai.ExtensionEmptyState
import me.rerere.rikkahub.ui.components.nav.BackButton
import me.rerere.rikkahub.ui.components.ui.CardGroup
import me.rerere.rikkahub.ui.components.ui.switchItem
import me.rerere.rikkahub.ui.context.LocalNavController
import me.rerere.rikkahub.ui.pages.setting.SettingVM
import me.rerere.rikkahub.ui.theme.CustomColors
import org.koin.androidx.compose.koinViewModel

/**
 * MCP tab of a Sub Assistant (V2-BACKLOG item 4): the sub-agent-only pool.
 * These servers are hidden from the main model - a dispatch is the only path through
 * which a child can receive them (V2-BACKLOG item 2). Rows are the app's switchItem
 * list items; the empty state matches the assistant MCP page.
 */
@Composable
fun SubAgentMcpPage(id: String) {
    val vm: SettingVM = koinViewModel()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val profile = settings.subAgents.firstOrNull { it.id.toString() == id }
    val navController = LocalNavController.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        topBar = {
            LargeFlexibleTopAppBar(
                title = {
                    Text(stringResource(R.string.assistant_page_tab_mcp))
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

        val enabledServers = settings.mcpServers.filter { it.commonOptions.enable }
        if (enabledServers.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                ExtensionEmptyState(
                    message = stringResource(R.string.setting_mcp_page_no_mcp_servers_found),
                    buttonText = stringResource(R.string.mcp_picker_title),
                    onAction = { navController.navigate(Screen.SettingMcp) },
                    icon = HugeIcons.McpServer,
                )
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CardGroup(title = { Text(stringResource(R.string.subagents_mcp_title)) }) {
                enabledServers.forEach { server ->
                    switchItem(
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
                        headlineContent = { Text(server.commonOptions.name) },
                    )
                }
            }
            Text(
                text = stringResource(R.string.subagents_mcp_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
    }
}

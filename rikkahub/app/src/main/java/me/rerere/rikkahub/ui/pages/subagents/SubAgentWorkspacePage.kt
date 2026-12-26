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
import me.rerere.hugeicons.stroke.FolderCode
import me.rerere.rikkahub.R
import me.rerere.rikkahub.data.repository.WorkspaceRepository
import me.rerere.rikkahub.ui.components.ai.ExtensionEmptyState
import me.rerere.rikkahub.ui.components.nav.BackButton
import me.rerere.rikkahub.ui.components.ui.CardGroup
import me.rerere.rikkahub.ui.components.ui.switchItem
import me.rerere.rikkahub.ui.pages.extensions.workspace.statusLabel
import me.rerere.rikkahub.ui.pages.setting.SettingVM
import me.rerere.rikkahub.ui.theme.CustomColors
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject
import kotlin.uuid.Uuid

/**
 * Workspaces tab of a Sub Assistant (V2-BACKLOG item 4): the per-definition workspace
 * grant. Rows are the app's switchItem list items carrying the workspace name and its
 * type/status label; the empty state matches the workspace list page. Grants are
 * definition-driven: the assistant's own workspaces are never inherited by a dispatch.
 */
@Composable
fun SubAgentWorkspacePage(id: String) {
    val vm: SettingVM = koinViewModel()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val workspaceRepository: WorkspaceRepository = koinInject()
    val workspaces by workspaceRepository.listFlow().collectAsStateWithLifecycle(initialValue = emptyList())
    val profile = settings.subAgents.firstOrNull { it.id.toString() == id }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        topBar = {
            LargeFlexibleTopAppBar(
                title = {
                    Text(stringResource(R.string.workspaces_title))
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

        if (workspaces.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                ExtensionEmptyState(
                    message = stringResource(R.string.workspace_page_empty),
                    icon = HugeIcons.FolderCode,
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
            CardGroup(title = { Text(stringResource(R.string.workspaces_title)) }) {
                workspaces.forEach { workspace ->
                    val wsId = Uuid.parse(workspace.id)
                    switchItem(
                        checked = wsId in profile.workspaceIds,
                        onCheckedChange = { checked ->
                            vm.updateSettings { current ->
                                current.copy(
                                    subAgents = current.subAgents.map {
                                        if (it.id == profile.id) {
                                            it.copy(
                                                workspaceIds = if (checked) {
                                                    it.workspaceIds + wsId
                                                } else {
                                                    it.workspaceIds - wsId
                                                }
                                            )
                                        } else {
                                            it
                                        }
                                    }
                                )
                            }
                        },
                        supportingContent = { Text(workspace.statusLabel()) },
                        headlineContent = { Text(workspace.name) },
                    )
                }
            }
            Text(
                text = stringResource(R.string.workspaces_note_subagent),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
    }
}

package me.rerere.rikkahub.ui.pages.assistant.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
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
import me.rerere.hugeicons.HugeIcons
import me.rerere.hugeicons.stroke.CloudServer
import me.rerere.hugeicons.stroke.SmartPhone01
import me.rerere.rikkahub.R
import me.rerere.rikkahub.ui.components.nav.BackButton
import me.rerere.rikkahub.ui.components.ui.CardGroup
import me.rerere.rikkahub.ui.components.ui.CardGroupIcon
import me.rerere.rikkahub.ui.components.ui.switchItem
import me.rerere.rikkahub.ui.pages.extensions.workspace.statusLabel
import me.rerere.rikkahub.ui.theme.CustomColors
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import kotlin.uuid.Uuid

/**
 * The per-assistant workspace grants (apply-compat.sh edit 11): toggle which of the
 * configured workspaces this assistant may touch. Each toggled workspace contributes
 * its own tool set, named wsp_<workspace>_<tool>, so several workspaces can be
 * granted side by side and the model (and the approval prompt) can tell them apart.
 * Workspaces with a shell that is not READY contribute nothing, matching upstream's
 * own gating in ChatToolFactory. Sub-agents NEVER inherit this list: a dispatched
 * child only gets the workspaces granted on its definition, never the dispatching
 * assistant's. Rows are the app's switchItem list items with a type icon (cloud for
 * SSH, phone for local) tinted by toggle state; the note under the card uses the
 * same small footnote style as the provider pages.
 */
@Composable
fun AssistantWorkspacePage(id: String) {
    val vm: AssistantDetailVM = koinViewModel(
        parameters = {
            parametersOf(id)
        }
    )
    val assistant by vm.assistant.collectAsStateWithLifecycle()
    val workspaces by vm.workspaces.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        topBar = {
            TopAppBar(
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
                if (workspaces.isEmpty()) {
                    item(
                        headlineContent = {
                            Text(
                                text = stringResource(R.string.workspace_page_empty),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        },
                    )
                } else {
                    workspaces.forEach { workspace ->
                        val wsId = Uuid.parse(workspace.id)
                        val checked = wsId in assistant.workspaceIds
                        switchItem(
                            checked = checked,
                            onCheckedChange = { on ->
                                val next = if (on) assistant.workspaceIds + wsId else assistant.workspaceIds - wsId
                                vm.update(assistant.copy(workspaceIds = next))
                            },
                            leadingContent = {
                                CardGroupIcon(
                                    icon = if (workspace.isSsh()) HugeIcons.CloudServer else HugeIcons.SmartPhone01,
                                    containerColor = if (checked) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerHigh
                                    },
                                    contentColor = if (checked) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                )
                            },
                            supportingContent = { Text(workspace.statusLabel()) },
                            headlineContent = { Text(workspace.name) },
                        )
                    }
                }
            }
            Text(
                text = stringResource(R.string.workspaces_note_assistant),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
    }
}

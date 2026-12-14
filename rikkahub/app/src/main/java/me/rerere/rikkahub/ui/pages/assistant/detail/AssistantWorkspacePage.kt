package me.rerere.rikkahub.ui.pages.assistant.detail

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
import me.rerere.hugeicons.HugeIcons
import me.rerere.hugeicons.stroke.CloudServer
import me.rerere.hugeicons.stroke.SmartPhone01
import me.rerere.rikkahub.ui.components.nav.BackButton
import me.rerere.rikkahub.ui.components.ui.CardGroup
import me.rerere.rikkahub.ui.components.ui.CardGroupIcon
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
 * assistant's. Rows carry a type icon (cloud for SSH, phone for local) tinted by
 * toggle state, mirroring upstream's Local Tools rows; text follows that page's
 * voice - short, user-facing, no mechanism.
 *
 * NOTE ROW: CardGroup's formItem only renders supporting text inside a headline row
 * (which needs headline/leading/trailing set) - a headline-less formItem with empty
 * content renders an EMPTY CARD (the phantom row the operator reported). The note
 * here uses item(headlineContent = {}, supportingContent = ...) which renders the
 * text through ListItem properly.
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
                    Text("Workspaces")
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
                formItem {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        if (workspaces.isEmpty()) {
                            Text(
                                text = "No workspaces configured. Create one in Extensions > Workspaces.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        workspaces.forEach { workspace ->
                            val wsId = Uuid.parse(workspace.id)
                            val checked = wsId in assistant.workspaceIds
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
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
                                    checked = checked,
                                    onCheckedChange = { on ->
                                        val next = if (on) assistant.workspaceIds + wsId else assistant.workspaceIds - wsId
                                        vm.update(assistant.copy(workspaceIds = next))
                                    },
                                )
                            }
                        }
                    }
                }
                item(
                    headlineContent = {},
                    supportingContent = { Text("Only ready workspaces contribute tools. Sub-agents are granted workspaces on their own definition.") },
                )
            }
        }
    }
}

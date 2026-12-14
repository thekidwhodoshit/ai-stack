package me.rerere.rikkahub.ui.pages.subagents

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import me.rerere.rikkahub.ui.components.nav.BackButton
import me.rerere.rikkahub.ui.components.ui.CardGroup
import me.rerere.rikkahub.ui.components.ui.TextArea
import me.rerere.rikkahub.ui.pages.setting.SettingVM
import me.rerere.rikkahub.ui.theme.CustomColors
import org.koin.androidx.compose.koinViewModel

/**
 * Prompts tab of a Sub Assistant (V2-BACKLOG item 4). Same persistence pattern as
 * AssistantPromptPage: a plain TextFieldState (NOT rememberTextFieldState - it would
 * put the whole prompt into saved state and TransactionTooLargeException on
 * background) whose changes write straight through the settings store.
 */
@Composable
fun SubAgentPromptPage(id: String) {
    val vm: SettingVM = koinViewModel()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val profile = settings.subAgents.firstOrNull { it.id.toString() == id }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        topBar = {
            LargeFlexibleTopAppBar(
                title = {
                    Text("Prompts")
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
                    val promptState = remember(profile.id) {
                        TextFieldState(initialText = profile.systemPrompt ?: "")
                    }
                    LaunchedEffect(profile.id) {
                        snapshotFlow { promptState.text }.collect { text ->
                            vm.updateSettings { current ->
                                current.copy(
                                    subAgents = current.subAgents.map {
                                        if (it.id == profile.id) {
                                            it.copy(systemPrompt = text.toString().ifBlank { null })
                                        } else {
                                            it
                                        }
                                    }
                                )
                            }
                        }
                    }

                    TextArea(
                        state = promptState,
                        label = "Sub prompt",
                        minLines = 5,
                        maxLines = 12,
                    )
                }
                item(
                    headlineContent = {},
                    supportingContent = {
                        Text(
                            "Empty = the built-in one-job playbook for the dispatch's return shape. " +
                                "A custom prompt replaces it entirely."
                        )
                    },
                )
            }
        }
    }
}

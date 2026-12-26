package me.rerere.rikkahub.ui.pages.subagents

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import me.rerere.hugeicons.HugeIcons
import me.rerere.hugeicons.stroke.Add01
import me.rerere.hugeicons.stroke.Cancel01
import me.rerere.hugeicons.stroke.Delete01
import me.rerere.hugeicons.stroke.Search01
import me.rerere.rikkahub.R
import me.rerere.rikkahub.Screen
import me.rerere.rikkahub.data.datastore.cleanupUnusedTags
import me.rerere.rikkahub.data.model.SubAgentProfile
import me.rerere.rikkahub.data.model.Tag
import me.rerere.rikkahub.ui.components.nav.BackButton
import me.rerere.rikkahub.ui.components.ui.ItemAction
import me.rerere.rikkahub.ui.components.ui.ItemActionMenu
import me.rerere.rikkahub.ui.components.ui.TagsFilterRow
import me.rerere.rikkahub.ui.components.ui.UIAvatar
import me.rerere.rikkahub.ui.context.LocalNavController
import me.rerere.rikkahub.ui.hooks.heroAnimation
import me.rerere.rikkahub.ui.pages.setting.SettingVM
import me.rerere.rikkahub.ui.theme.CustomColors
import me.rerere.ui.components.RikkaConfirmDialog
import org.koin.androidx.compose.koinViewModel
import kotlin.uuid.Uuid

/**
 * The global sub-agent library (Settings > Sub Assistants): every sub-assistant definition
 * lives here once - avatar, name, tags, worker model, thinking, step budget, return shape,
 * sub prompt, sub-assistant-only MCP servers, auto-approve, web search, workspaces.
 * Assistants toggle which of these they may dispatch on their own Sub Assistants page (the
 * MCP pattern: define globally, grant per assistant). Definitions ride in Settings, so
 * whatever the backup feature covers for settings covers them too.
 *
 * The list mirrors the Assistants page: same card shape (20dp, listItem container), avatar
 * size, name style and the same round search field on top. Editing lives in the detail hub:
 * tapping a card navigates to Screen.SubAgentDetail, where every field writes through as it
 * changes.
 */
@Composable
fun SubAgentsPage(vm: SettingVM = koinViewModel()) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    var searchQuery by remember { mutableStateOf("") }
    var selectedTagIds by remember { mutableStateOf(emptySet<Uuid>()) }
    var deleteTarget by remember { mutableStateOf<SubAgentProfile?>(null) }
    val navController = LocalNavController.current

    Scaffold(
        topBar = {
            LargeFlexibleTopAppBar(
                title = {
                    Text(stringResource(R.string.subagents_page_title))
                },
                navigationIcon = {
                    BackButton()
                },
                actions = {
                    IconButton(
                        onClick = {
                            val created = SubAgentProfile()
                            vm.updateSettings { current ->
                                current.copy(subAgents = current.subAgents + created)
                            }
                            navController.navigate(Screen.SubAgentDetail(created.id.toString()))
                        },
                    ) {
                        Icon(HugeIcons.Add01, contentDescription = stringResource(R.string.assistant_page_add))
                    }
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
                .padding(top = 8.dp)
                .consumeWindowInsets(innerPadding),
        ) {
            TextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                placeholder = { Text(stringResource(R.string.subagents_search)) },
                leadingIcon = { Icon(HugeIcons.Search01, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(HugeIcons.Cancel01, contentDescription = null)
                        }
                    }
                },
                singleLine = true,
                shape = CircleShape,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceBright,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceBright,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                ),
            )
            TagsFilterRow(
                tags = settings.assistantTags,
                selectedTagIds = selectedTagIds,
                onSelectedTagIdsChange = { ids ->
                    selectedTagIds = ids
                },
                onReorder = { newTags ->
                    vm.updateSettings { it.copy(assistantTags = newTags) }
                },
                modifier = Modifier.padding(top = 8.dp),
            )
            val filtered = if (searchQuery.isBlank() && selectedTagIds.isEmpty()) {
                settings.subAgents
            } else {
                settings.subAgents.filter { definition ->
                    val matchesSearch = searchQuery.isBlank() ||
                        definition.name.contains(searchQuery, ignoreCase = true)
                    val matchesTags = selectedTagIds.isEmpty() ||
                        definition.tags.any { tagId -> tagId in selectedTagIds }
                    matchesSearch && matchesTags
                }
            }
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp, top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (filtered.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 48.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            if (settings.subAgents.isEmpty()) {
                                Text(stringResource(R.string.subagents_empty))
                                Text(
                                    text = stringResource(R.string.subagents_empty_add),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            } else {
                                Text(stringResource(R.string.subagents_no_match))
                            }
                        }
                    }
                }
                items(filtered, key = { it.id }) { definition ->
                    SubAgentItem(
                        definition = definition,
                        tags = definition.tags.mapNotNull { tagId ->
                            settings.assistantTags.find { it.id == tagId }
                        },
                        modifier = Modifier.animateItem(),
                        onOpen = { navController.navigate(Screen.SubAgentDetail(definition.id.toString())) },
                        onDelete = { deleteTarget = definition },
                    )
                }
            }
        }
    }

    deleteTarget?.let { target ->
        val targetName = target.name.ifBlank { stringResource(R.string.subagents_unnamed) }
        RikkaConfirmDialog(
            show = true,
            title = stringResource(R.string.subagents_delete_title),
            confirmText = stringResource(R.string.common_delete),
            dismissText = stringResource(R.string.common_cancel),
            onConfirm = {
                deleteTarget = null
                vm.updateSettings { current ->
                    current.copy(subAgents = current.subAgents - target).cleanupUnusedTags()
                }
            },
            onDismiss = { deleteTarget = null },
        ) {
            Text(stringResource(R.string.subagents_delete_message, targetName))
        }
    }
}

@Composable
private fun SubAgentItem(
    definition: SubAgentProfile,
    tags: List<Tag>,
    onOpen: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onOpen,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = CustomColors.listItemColors.containerColor,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 12.dp, end = 4.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            UIAvatar(
                name = definition.name.ifBlank { stringResource(R.string.subagents_default_name) },
                value = definition.avatar,
                modifier = Modifier
                    .size(48.dp)
                    .heroAnimation("subagent_${definition.id}"),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = definition.name.ifBlank { stringResource(R.string.subagents_unnamed) },
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (tags.isNotEmpty()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        tags.take(2).forEach { tag ->
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                            ) {
                                Text(
                                    text = tag.name,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                        }
                        if (tags.size > 2) {
                            Text(
                                text = "+${tags.size - 2}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
            ItemActionMenu(
                actions = listOf(
                    ItemAction(
                        text = stringResource(R.string.common_delete),
                        icon = HugeIcons.Delete01,
                        destructive = true,
                        onClick = onDelete,
                    ),
                ),
            )
        }
    }
}

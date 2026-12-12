package pl.michal_cyran.math_tools.resource

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun ResourceSearchRoot(
    viewModel: ResourceSearchViewModel,
    regularContent: @Composable () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ResourceSearchScreen(
        regularContent = regularContent,
        state = state,
        onAction = viewModel::onAction,
    )
}

@Composable
fun ResourceSearchScreen(
    state: ResourceSearchState,
    onAction: (ResourceSearchAction) -> Unit,
    regularContent: @Composable () -> Unit,
) {
//    // Only composed while visible -> focus request runs on every open
    if (!state.isVisible) {
        regularContent()
        return
    }

    val focusRequester = remember { FocusRequester() }
    val listState = rememberLazyListState()

    LaunchedEffect(Unit) { focusRequester.requestFocus() }
    LaunchedEffect(state.selectedIndex) {
        if (state.results.isNotEmpty()) listState.scrollToItem(state.selectedIndex)
    }

    Box(Modifier.fillMaxSize()) {
        // Scrim: click outside to dismiss
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.35f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { onAction(ResourceSearchAction.OnDismiss) }
        ) {
//            regularContent()
        }

        Surface(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 80.dp)
                .width(560.dp),
            shape = RoundedCornerShape(12.dp),
            tonalElevation = 6.dp,
            shadowElevation = 12.dp,
        ) {
            Column(Modifier.padding(12.dp)) {
                OutlinedTextField(
                    value = state.query,
                    onValueChange = { onAction(ResourceSearchAction.OnQueryChange(it)) },
                    placeholder = { Text("Search resources…") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .onPreviewKeyEvent { event ->
                            if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                            when (event.key) {
                                Key.Escape -> onAction(ResourceSearchAction.OnDismiss)
                                Key.DirectionDown -> onAction(ResourceSearchAction.OnMoveSelection(+1))
                                Key.DirectionUp -> onAction(ResourceSearchAction.OnMoveSelection(-1))
                                Key.Enter, Key.NumPadEnter ->
                                    onAction(ResourceSearchAction.OnConfirmSelected)
                                else -> return@onPreviewKeyEvent false
                            }
                            true
                        },
                )

                state.error?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }

                if (state.results.isEmpty()) {
                    Text(
                        text = "No resources found",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp),
                    )
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .heightIn(max = 360.dp),
                    ) {
                        items(
                            items = state.results,
                            key = { it.fileName },
                        ) { entry ->
                            val isSelected = state.results.indexOf(entry) == state.selectedIndex
                            ResourceRow(
                                entry = entry,
                                isSelected = isSelected,
                                onClick = { onAction(ResourceSearchAction.OnResourceClick(entry)) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ResourceRow(
    entry: ResourceEntry,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val background = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
    Column(
        Modifier
            .fillMaxWidth()
            .background(background, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(entry.name, style = MaterialTheme.typography.bodyLarge)
        Text(
            entry.fileName,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

package pl.michal_cyran.math_tools.resource

import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import pl.michal_cyran.math_tools.utils.copyImageToClipboard
import java.awt.image.BufferedImage

@Stable
data class ResourceSearchState(
    val isVisible: Boolean = false,
    val query: String = "",
    val results: List<ResourceEntry> = emptyList(),
    val selectedIndex: Int = 0,
    val error: String? = null,
)

sealed interface ResourceSearchAction {
    data object OnToggle : ResourceSearchAction
    data object OnDismiss : ResourceSearchAction
    data class OnQueryChange(val query: String) : ResourceSearchAction
    data class OnMoveSelection(val delta: Int) : ResourceSearchAction
    data object OnConfirmSelected : ResourceSearchAction
    data class OnResourceClick(val entry: ResourceEntry) : ResourceSearchAction
}

class ResourceSearchViewModel(
    private val repository: ResourceRepository,
    private val copyImage: (BufferedImage) -> Unit = ::copyImageToClipboard,
) : ViewModel() {

    private val allResources = repository.getAll()

    private val _state = MutableStateFlow(ResourceSearchState(results = allResources))
    val state = _state.asStateFlow()

    fun onAction(action: ResourceSearchAction) {
        when (action) {
            ResourceSearchAction.OnToggle -> _state.update {
                if (it.isVisible) it.copy(isVisible = false)
                else ResourceSearchState(isVisible = true, results = allResources)
            }

            ResourceSearchAction.OnDismiss -> _state.update { it.copy(isVisible = false) }

            is ResourceSearchAction.OnQueryChange -> _state.update {
                it.copy(
                    query = action.query,
                    results = filter(action.query),
                    selectedIndex = 0,
                    error = null,
                )
            }

            is ResourceSearchAction.OnMoveSelection -> _state.update {
                if (it.results.isEmpty()) it
                else it.copy(
                    selectedIndex = (it.selectedIndex + action.delta)
                        .coerceIn(0, it.results.lastIndex)
                )
            }

            ResourceSearchAction.OnConfirmSelected -> {
                val s = state.value
                s.results.getOrNull(s.selectedIndex)?.let(::copyResource)
            }

            is ResourceSearchAction.OnResourceClick -> copyResource(action.entry)
        }
    }

    // Every whitespace-separated token must appear in the name (case-insensitive)
    private fun filter(query: String): List<ResourceEntry> {
        val tokens = query.trim().lowercase().split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (tokens.isEmpty()) return allResources
        return allResources.filter { entry ->
            val haystack = "${entry.name} ${entry.fileName}".lowercase()
            tokens.all { it in haystack }
        }
    }

    private fun copyResource(entry: ResourceEntry) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { copyImage(repository.loadImage(entry)) }
            }
            result
                .onSuccess { _state.update { it.copy(isVisible = false) } }
                .onFailure { e ->
                    _state.update { it.copy(error = e.message ?: "Failed to copy image") }
                }
        }
    }
}

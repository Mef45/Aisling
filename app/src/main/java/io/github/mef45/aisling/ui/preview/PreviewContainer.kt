package io.github.mef45.aisling.ui.preview

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import io.github.mef45.aisling.ui.theme.AislingTheme

abstract class NamedPreviewParameterProvider<T>(
    private val names: List<String> = listOf(
        "Loading",
        "Empty",
        "Content",
    ),
) : PreviewParameterProvider<T> {
    override fun getDisplayName(index: Int): String? = names.getOrNull(index)?.let { "${index + 1}: $it" }
}

@Composable
fun PreviewContainer(content: @Composable (() -> Unit)) {
    AislingTheme {
        Surface {
            content()
        }
    }
}

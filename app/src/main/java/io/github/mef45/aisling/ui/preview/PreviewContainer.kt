package io.github.mef45.aisling.ui.preview

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import io.github.mef45.aisling.ui.theme.AislingTheme

@Composable
fun PreviewContainer(content: @Composable (() -> Unit)) {
    AislingTheme {
        Surface {
            content()
        }
    }
}

package co.bitfuse.spendwise.core.designsystem.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import co.bitfuse.spendwise.core.designsystem.theme.SpendWiseTheme

@Preview(showBackground = true)
annotation class SpendWiseLightPreview

@Preview(showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
annotation class SpendWiseDarkPreview

@Composable
fun SpendWisePreviewContainer(content: @Composable () -> Unit) {
    SpendWiseTheme(content = content)
}

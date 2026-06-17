package com.example.spendwise.feature.settings

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Code
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.spendwise.core.designsystem.component.SpendWisePlaceholderScreen
import com.example.spendwise.core.designsystem.component.SummaryCard

@Composable
fun AboutScreen(modifier: Modifier = Modifier) {
    SpendWisePlaceholderScreen(
        title = "About SpendWise",
        description = "An open-source Android personal finance tracker built for a clean portfolio codebase.",
        highlights = listOf(
            "Kotlin, Compose, Material 3, Hilt, Coroutines, and Flow",
            "Offline-first Room storage in Phase 2",
            "Production-style testing and documentation in later phases",
        ),
        modifier = modifier,
        leadingContent = {
            SummaryCard(
                title = "Project status",
                value = "Phase 1",
                subtitle = "Foundation complete",
                icon = Icons.Outlined.Code,
            )
        },
    )
}

package com.betafy.feature.profile.presentation.profileEdit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.betafy.betafyapp.core.uikit.theme.BetafySizes
import com.betafy.feature.profile.presentation.ProfileKind

@Composable
fun DeleteProfileSection(
    kind: ProfileKind,
    isDeleting: Boolean,
    enabled: Boolean,
    onConfirm: () -> Unit
) {
    var confirming by rememberSaveable { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    val who = if (kind == ProfileKind.READER) "ридера" else "писателя"

    OutlinedButton(
        onClick = { confirming = true },
        enabled = enabled,
        shape = CircleShape,
        border = BorderStroke(BetafySizes.borderThin, colors.error),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.error),
        modifier = Modifier
            .fillMaxWidth()
            .height(BetafySizes.buttonHeight)
    ) {
        if (isDeleting) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = colors.error
            )
        } else {
            Text(
                text = "Удалить профиль $who",
                style = MaterialTheme.typography.titleMedium
            )
        }
    }

    if (confirming) {
        AlertDialog(
            onDismissRequest = { confirming = false },
            shape = MaterialTheme.shapes.extraLarge,
            containerColor = colors.surfaceContainerHigh,
            title = {
                Text(
                    text = "Удалить профиль $who?",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = "Анкета будет безвозвратно удалена из базы. Это действие нельзя отменить.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirming = false
                        onConfirm()
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.error,
                        contentColor = colors.onError
                    )
                ) {
                    Text("Да")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirming = false }) {
                    Text("Нет")
                }
            }
        )
    }
}
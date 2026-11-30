package com.dinofit.app.feature.workout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.dinofit.app.core.designsystem.DinoColors
import com.dinofit.app.core.designsystem.DinoType
import com.dinofit.app.core.designsystem.PillButton
import com.dinofit.app.core.designsystem.PillStyle
import com.dinofit.app.core.model.Exercise
import com.dinofit.app.core.model.MuscleGroup

/**
 * Créer un exercice perso, ou modifier / supprimer un exercice perso existant ([editing] non null).
 * [onSave] reçoit le nom, le groupe et « au poids du corps ».
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ExerciseFormDialog(
    initialName: String = "",
    initialGroup: MuscleGroup? = null,
    editing: Exercise? = null,
    existingNames: Set<String>,
    addsToSession: Boolean,
    onSave: (String, MuscleGroup, Boolean) -> Unit,
    onDelete: (() -> Unit)? = null,
    onDismiss: () -> Unit,
) {
    var name by remember { mutableStateOf(editing?.name ?: initialName) }
    var group by remember { mutableStateOf(editing?.group ?: initialGroup ?: MuscleGroup.CUSTOM) }
    var bodyweight by remember { mutableStateOf(editing?.bodyweight ?: false) }
    var confirmDelete by remember { mutableStateOf(false) }
    val clean = name.trim()
    val duplicate = clean.isNotEmpty() &&
        clean.lowercase() in existingNames &&
        !clean.equals(editing?.name ?: "", ignoreCase = true)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DinoColors.Bg,
        title = { Text(if (editing == null) "Nouvel exercice" else "Modifier l'exercice", style = DinoType.Title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name, onValueChange = { name = it.take(50) },
                    label = { Text("Nom (ex. Hip thrust, Rowing T-bar)") }, singleLine = true,
                    isError = duplicate,
                    supportingText = if (duplicate) { { Text("Cet exercice existe déjà dans la liste") } } else null,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = DinoColors.Amber, cursorColor = DinoColors.Amber),
                    modifier = Modifier.fillMaxWidth(),
                )
                Text("Groupe musculaire", style = DinoType.Label, color = DinoColors.InkFaint)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MuscleGroup.entries.forEach { g ->
                        FilterChip(
                            selected = group == g,
                            onClick = { group = g },
                            label = { Text(if (g == MuscleGroup.CUSTOM) "Autre" else g.label, style = DinoType.Small) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = DinoColors.Card, labelColor = DinoColors.InkDim,
                                selectedContainerColor = DinoColors.Ink, selectedLabelColor = DinoColors.Bg,
                            ),
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f).padding(end = 12.dp)) {
                        Text("Au poids du corps", style = DinoType.BodyBold, color = DinoColors.Ink)
                        Text(
                            "Comme les tractions ou les dips : ton poids compte dans le tonnage, tu notes seulement le lest.",
                            style = DinoType.Small, color = DinoColors.InkDim,
                        )
                    }
                    Switch(
                        checked = bodyweight, onCheckedChange = { bodyweight = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = DinoColors.Amber, checkedThumbColor = DinoColors.Bg),
                    )
                }
                if (editing != null && onDelete != null) {
                    TextButton(onClick = { if (confirmDelete) onDelete() else confirmDelete = true }) {
                        Text(
                            if (confirmDelete) "Confirmer la suppression" else "Supprimer cet exercice",
                            color = DinoColors.Lava,
                        )
                    }
                }
            }
        },
        confirmButton = {
            PillButton(
                when {
                    editing != null -> "Enregistrer"
                    addsToSession -> "Créer et ajouter"
                    else -> "Créer"
                },
                onClick = { onSave(clean, group, bodyweight) },
                style = PillStyle.Primary,
                enabled = clean.isNotEmpty() && !duplicate,
            )
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } },
    )
}

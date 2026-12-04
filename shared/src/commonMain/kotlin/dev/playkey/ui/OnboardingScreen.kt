package dev.playkey.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.playkey.model.AppLanguage
import dev.playkey.model.Avatar
import dev.playkey.model.Grades

/** First run: language, then the child's name, age and school year. */
@Composable
fun OnboardingScreen(controller: AppController, adding: Boolean = false) {
    val strings = controller.strings
    var step by remember { mutableIntStateOf(if (adding) 1 else 0) }
    var name by remember { mutableStateOf("") }
    var age by remember { mutableIntStateOf(8) }
    var grade by remember { mutableIntStateOf(Grades.forAge(8)) }

    ScreenColumn {
        Mascot(Avatar(), Mood.HAPPY, size = 120.dp, modifier = Modifier.padding(top = 12.dp), description = strings.mascotName)
        if (step == 0) {
            Title(strings.welcomeTitle)
            Subtitle(strings.welcomeBody)
            Text(strings.languageLabel, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppLanguage.entries.forEach { language ->
                    FilterChip(
                        selected = controller.data.language == language,
                        onClick = { controller.setLanguage(language) },
                        label = { Text(if (language == AppLanguage.ENGLISH) "English" else "Español") },
                    )
                }
            }
            BigButton(strings.next, onClick = { step = 1 })
        } else {
            Title(strings.childTitle)
            Subtitle(strings.childBody)
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(20) },
                label = { Text(strings.childNameLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            ChildLevelControls(
                strings = strings,
                age = age,
                grade = grade,
                onAgeChange = {
                    age = it
                    grade = Grades.forAge(it)
                },
                onGradeChange = { grade = it },
            )
            CurriculumPreview(strings, grade, controller.data.language)
            BigButton(
                strings.start,
                onClick = { controller.completeOnboarding(name, age, grade) },
                enabled = name.isNotBlank(),
            )
            TextButton(onClick = { if (adding) controller.cancelOnboarding() else step = 0 }) { Text(strings.back) }
        }
    }
}

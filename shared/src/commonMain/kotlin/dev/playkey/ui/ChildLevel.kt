package dev.playkey.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.playkey.content.Curriculum
import dev.playkey.i18n.Strings
import dev.playkey.model.AppLanguage
import dev.playkey.model.Grades
import dev.playkey.model.Subject

/** Age and school-year steppers, shared by onboarding and the parent area. */
@Composable
fun ChildLevelControls(
    strings: Strings,
    age: Int,
    grade: Int,
    onAgeChange: (Int) -> Unit,
    onGradeChange: (Int) -> Unit,
) {
    Stepper("${strings.childAgeLabel}: ${strings.years(age)}", age, Grades.MIN_AGE..Grades.MAX_AGE, onChange = onAgeChange)
    Stepper("${strings.gradeLabel}: ${strings.gradeName(grade)}", grade, Grades.MIN..Grades.MAX, onChange = onGradeChange)
}

/** Lists what the child will practise in each subject for the selected school year. */
@Composable
fun CurriculumPreview(strings: Strings, grade: Int, language: AppLanguage, subjects: Set<Subject> = Subject.entries.toSet()) {
    SectionCard(color = MaterialTheme.colorScheme.surfaceVariant) {
        Text(strings.curriculumTitle(strings.gradeName(grade)), fontWeight = FontWeight.Bold)
        Subject.entries.filter { it in subjects }.forEach { subject ->
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(strings.subjectName(subject), color = PlayKeyColors.forSubject(subject), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(Curriculum.topics(grade, subject, language).joinToString(" · "), fontSize = 13.sp)
            }
        }
        if (grade == 0) {
            Text(strings.readAloudTip, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

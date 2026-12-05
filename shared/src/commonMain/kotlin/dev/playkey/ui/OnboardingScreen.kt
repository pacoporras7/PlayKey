package dev.playkey.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.playkey.i18n.Strings
import dev.playkey.model.AppLanguage
import dev.playkey.model.Avatar
import dev.playkey.model.Buddy
import dev.playkey.model.Grades

private const val STEP_LANGUAGE = 0
private const val STEP_TOUR = 1
private const val STEP_CHILD = 2

/** First run: language, a short tour of how PlayKey works (only once), then the child's name, age and school year. */
@Composable
fun OnboardingScreen(controller: AppController, adding: Boolean = false) {
    val strings = controller.strings
    var step by remember { mutableIntStateOf(if (adding) STEP_CHILD else STEP_LANGUAGE) }
    var name by remember { mutableStateOf("") }
    var age by remember { mutableIntStateOf(8) }
    var grade by remember { mutableIntStateOf(Grades.forAge(8)) }

    if (step == STEP_TOUR) {
        HowItWorksTour(strings) {
            controller.markTourSeen()
            step = STEP_CHILD
        }
        return
    }

    ScreenColumn {
        Mascot(Avatar(), Mood.HAPPY, size = 120.dp, modifier = Modifier.padding(top = 12.dp), description = strings.mascotName(controller.buddyName))
        if (step == STEP_LANGUAGE) {
            Title(strings.welcomeTitle)
            Subtitle(strings.welcomeBody)
            LanguagePicker(controller)
            BigButton(strings.next, onClick = { step = if (controller.family.tourSeen) STEP_CHILD else STEP_TOUR })
            TextButton(onClick = controller::openDemo, modifier = Modifier.fillMaxWidth()) { Text(strings.demoButton, fontWeight = FontWeight.Bold) }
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
            TextButton(onClick = { if (adding) controller.cancelOnboarding() else step = STEP_LANGUAGE }) { Text(strings.back) }
        }
    }
}

/** The language chips, plus the languages that are on the way. Used on first run and in the parent settings. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LanguagePicker(controller: AppController, showLabel: Boolean = true) {
    val strings = controller.strings
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (showLabel) Text(strings.languageLabel, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppLanguage.entries.forEach { language ->
                FilterChip(
                    selected = controller.data.language == language,
                    onClick = { controller.setLanguage(language) },
                    label = { Text(if (language == AppLanguage.ENGLISH) "English" else "Español") },
                )
            }
        }
        Text(strings.comingSoonLanguagesTitle, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = palette.ink)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            strings.comingSoonLanguages.forEach { Pill(it, palette.muted) }
        }
    }
}

private class TourPage(val color: Color, val icon: ImageVector?)

/** A few friendly pages that explain how PlayKey works. [onDone] runs when finished or skipped. */
@Composable
private fun HowItWorksTour(strings: Strings, onDone: () -> Unit) {
    val pages = listOf(
        TourPage(PlayKeyColors.Green, Icons.Default.PlayArrow),
        TourPage(PlayKeyColors.Pink, null), // Bip himself
        TourPage(PlayKeyColors.Indigo, Icons.Default.Lock),
        TourPage(PlayKeyColors.Orange, Icons.Default.Notifications),
        TourPage(PlayKeyColors.Sky, Icons.Default.ThumbUp),
    ).take(minOf(strings.tourTitles.size, strings.tourBodies.size))
    var index by remember { mutableIntStateOf(0) }
    val last = index == pages.lastIndex

    ScreenColumn {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onDone, enabled = !last) { Text(if (last) "" else strings.tourSkip) }
        }
        AnimatedContent(
            targetState = index,
            transitionSpec = {
                val direction = if (targetState > initialState) 1 else -1
                (slideInHorizontally(tween(300)) { direction * it / 3 } + fadeIn(tween(300))) togetherWith
                    (slideOutHorizontally(tween(200)) { -direction * it / 3 } + fadeOut(tween(200)))
            },
        ) { page ->
            Column(
                Modifier.fillMaxWidth().heightIn(min = 360.dp).popIn(page),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                val tour = pages[page]
                Box(
                    Modifier.size(150.dp).clip(CircleShape).background(tour.color.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center,
                ) {
                    if (tour.icon == null) {
                        Mascot(Avatar(), Mood.HAPPY, size = 120.dp, description = strings.mascotName(Buddy.BIP.displayName))
                    } else {
                        Box(Modifier.size(96.dp).clip(CircleShape).background(tour.color), contentAlignment = Alignment.Center) {
                            Icon(tour.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(52.dp))
                        }
                    }
                }
                Text(
                    strings.tourTitles[page],
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    color = palette.ink,
                )
                Text(
                    strings.tourBodies[page],
                    fontSize = 17.sp,
                    textAlign = TextAlign.Center,
                    color = palette.muted,
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
            }
        }
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            pages.forEachIndexed { i, page ->
                val width by animateDpAsState(if (i == index) 26.dp else 10.dp)
                Box(
                    Modifier.height(10.dp).width(width).clip(RoundedCornerShape(50))
                        .background(if (i == index) page.color else palette.muted.copy(alpha = 0.3f)),
                )
            }
        }
        BigButton(
            if (last) strings.tourDone else strings.next,
            onClick = { if (last) onDone() else index++ },
            color = pages[index].color,
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            TextButton(onClick = { if (index > 0) index-- }, enabled = index > 0) { Text(if (index > 0) strings.back else "") }
        }
    }
}

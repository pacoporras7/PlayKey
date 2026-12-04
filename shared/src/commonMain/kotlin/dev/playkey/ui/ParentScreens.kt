package dev.playkey.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.playkey.data.platformName
import dev.playkey.engine.FamilyGoals
import dev.playkey.engine.MistakeCoach
import dev.playkey.engine.ParentReport
import dev.playkey.engine.SkillInsight
import dev.playkey.gate.DeviceGate
import dev.playkey.gate.GateMode
import dev.playkey.i18n.Strings
import dev.playkey.model.AppLanguage
import dev.playkey.model.MistakeFix
import dev.playkey.model.Family
import dev.playkey.model.Subject
import dev.playkey.model.TextSize
import dev.playkey.model.ThemeMode
import dev.playkey.sound.Sound
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlin.time.Instant

/** Parent dashboard: progress insights and the rules for earning play time. */
@Composable
fun ParentScreen(controller: AppController) {
    val strings = controller.strings
    var tab by remember { mutableIntStateOf(0) }
    var tourStep by remember { mutableIntStateOf(0) }
    val touring = !controller.family.parentTourSeen
    // Starting (or replaying) the guide shows the tab its first step talks about.
    LaunchedEffect(touring) { if (touring) tab = PARENT_TOUR_TABS[tourStep] }

    Box(Modifier.fillMaxSize()) {
    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
            Title("${strings.parentArea} · ${controller.data.child?.name.orEmpty()}", Modifier.weight(1f))
            OutlinedButton(onClick = controller::goHome) { Text(strings.exitParent) }
        }
        PrimaryTabRow(selectedTabIndex = tab, containerColor = Color.Transparent) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text(strings.progressTab) })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text(strings.settingsTab) })
            Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text(strings.familyTab) })
            Tab(selected = tab == 3, onClick = { tab = 3 }, text = { Text(strings.suggestionsTab) })
        }
        when (tab) {
            0 -> ProgressTab(controller)
            1 -> SettingsTab(controller)
            2 -> FamilyTab(controller)
            else -> SuggestionsTab(controller)
        }
    }
    if (touring) {
        ParentTourCard(
            strings = strings,
            step = tourStep,
            onNext = {
                if (tourStep >= PARENT_TOUR_TABS.lastIndex) {
                    controller.markParentTourSeen()
                    tourStep = 0
                } else {
                    tourStep++
                    tab = PARENT_TOUR_TABS[tourStep]
                }
            },
            onSkip = {
                controller.markParentTourSeen()
                tourStep = 0
            },
            modifier = Modifier.align(Alignment.BottomCenter).padding(12.dp),
        )
    }
    }
}

@Composable
private fun ProgressTab(controller: AppController) {
    val strings = controller.strings
    val report = remember(controller.data) { controller.report() }
    val weekly = remember(controller.data) { controller.weeklySummary() }

    ScreenColumn(maxWidth = 760.dp) {
        WeeklyReportCard(strings, controller.data.child?.name.orEmpty(), weekly)

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            StatTile(strings.minutesToday, report.minutesToday.toString(), PlayKeyColors.Indigo, Modifier.weight(1f))
            StatTile(strings.streak, report.streakDays.toString(), PlayKeyColors.Orange, Modifier.weight(1f))
            StatTile(strings.sessionsThisWeek, report.sessionsThisWeek.toString(), PlayKeyColors.Green, Modifier.weight(1f))
        }

        ActivityCard(controller)

        FollowedChildren(controller)

        SectionCard {
            Text(strings.lastSevenDays, fontWeight = FontWeight.Bold)
            WeekChart(report)
        }

        if (report.needsHelp.isNotEmpty()) {
            SectionCard {
                Text(strings.needsHelpTitle, fontWeight = FontWeight.Bold, color = palette.wrong)
                report.needsHelp.forEach { SkillRow(strings, it) }
            }
        }

        SectionCard {
            Text(strings.mistakesTitle, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Subtitle(strings.mistakesBody)
            if (report.mistakes.isEmpty()) {
                Text(strings.noMistakes, color = palette.correct)
            }
            report.mistakes.take(5).forEach { pattern ->
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(strings.mistakeName(pattern.kind), fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Pill(strings.times(pattern.count), palette.wrong)
                    }
                    Text(strings.skillName(pattern.skill), fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(strings.mistakeTip(pattern.kind), fontSize = 14.sp)
                    report.fixFor(pattern)?.let { fix -> FixStatus(strings, fix) }
                }
            }
            if (report.pendingReviews > 0) {
                Text(strings.reviewsPending(report.pendingReviews), fontSize = 14.sp, color = PlayKeyColors.Orange)
            }
        }

        if (report.fixedMistakes.isNotEmpty()) {
            SectionCard {
                Text(strings.fixedTitle, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = palette.correct)
                Subtitle(strings.fixedBody)
                report.fixedMistakes.forEach { fix ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(strings.mistakeName(fix.kind), fontWeight = FontWeight.Bold)
                            Text(strings.skillName(fix.skill), fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        FixStatus(strings, fix)
                    }
                }
            }
        }

        if (report.strengths.isNotEmpty()) {
            SectionCard {
                Text(strings.strengthsTitle, fontWeight = FontWeight.Bold, color = palette.correct)
                report.strengths.forEach { SkillRow(strings, it) }
            }
        }

        SectionCard {
            Text(strings.skillsTitle, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Subject.entries.filter { it in controller.data.settings.enabledSubjects }.forEach { subject ->
                val skills = report.skills.filter { it.skill.subject == subject }
                if (skills.isNotEmpty()) {
                    Text(strings.subjectName(subject), color = PlayKeyColors.forSubject(subject), fontWeight = FontWeight.Bold)
                    skills.forEach { SkillRow(strings, it) }
                }
            }
        }
        Subtitle(strings.runningOn(platformName))
    }
}

@Composable
private fun FixStatus(strings: Strings, fix: MistakeFix) {
    val fixedAt = fix.fixedAtMillis
    if (fixedAt != null) {
        val date = Instant.fromEpochMilliseconds(fixedAt).toLocalDateTime(TimeZone.currentSystemDefault()).date
        Pill(strings.fixedOn(date.day, date.month.number), palette.correct)
    } else {
        Pill(strings.fixInProgress(fix.streak, MistakeCoach.STREAK_TO_FIX), PlayKeyColors.Orange)
    }
}

@Composable
private fun StatTile(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(14.dp),
    ) {
        Text(value, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = color)
        Text(label, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun WeekChart(report: ParentReport) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom,
        modifier = Modifier.fillMaxWidth().height(120.dp),
    ) {
        report.dailyAccuracy.forEach { day ->
            Column(Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
                    val fraction = if (day.answered == 0) 0.02f else day.accuracy.toFloat().coerceAtLeast(0.05f)
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(fraction)
                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                            .background(if (day.answered == 0) palette.muted.copy(alpha = 0.3f) else PlayKeyColors.Indigo),
                    )
                }
                Text(
                    if (day.answered == 0) "–" else "${(day.accuracy * 100).roundToInt()}%",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(day.date.day.toString(), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun SkillRow(strings: Strings, insight: SkillInsight) {
    val color = PlayKeyColors.forSubject(insight.skill.subject)
    val practised = insight.answered > 0 || insight.accuracy != null || insight.level > 1
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(strings.skillName(insight.skill), modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
            val trend = strings.trendWord(insight.trend)
            if (trend.isNotEmpty()) {
                val trendColor = when {
                    (insight.trend ?: 0.0) > 0.05 -> palette.correct
                    (insight.trend ?: 0.0) < -0.05 -> palette.wrong
                    else -> palette.muted
                }
                Text(trend, color = trendColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            if (practised) {
                Text(strings.levelOf(insight.level, 5), fontSize = 13.sp, color = palette.muted)
                LevelStars(insight.level, size = 12.dp)
            } else {
                Text(strings.notPractised, fontSize = 13.sp, color = palette.muted)
            }
        }
        MeterBar(insight.level / 5f, color)
    }
}

@Composable
private fun SettingsTab(controller: AppController) {
    val strings = controller.strings
    val data = controller.data
    val settings = data.settings
    val gate = controller.gate

    ScreenColumn {
        val child = data.child
        if (child != null) {
            SectionCard {
                Text(strings.childSectionTitle, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Subtitle(strings.childSettingsBody)
                var name by remember { mutableStateOf(child.name) }
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it.take(20)
                        if (name.isNotBlank()) controller.updateChildName(name.trim())
                    },
                    label = { Text(strings.childNameLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                ChildLevelControls(
                    strings = strings,
                    age = child.age,
                    grade = child.grade,
                    onAgeChange = controller::updateAge,
                    onGradeChange = controller::updateGrade,
                )
            }
            CurriculumPreview(strings, child.grade, data.language, settings.enabledSubjects)
        }

        SectionCard {
            Stepper(strings.exercisesPerSession, settings.exercisesPerSession, 3..15) { value ->
                controller.updateSettings { it.copy(exercisesPerSession = value) }
            }
            Stepper(strings.minutesPerCorrect, settings.minutesPerCorrect, 1..10) { value ->
                controller.updateSettings { it.copy(minutesPerCorrect = value) }
            }
            Stepper(strings.maxGrowthBonus, settings.maxGrowthBonus, 0..30) { value ->
                controller.updateSettings { it.copy(maxGrowthBonus = value) }
            }
            Stepper(strings.dailyCap, settings.dailyCapMinutes, 10..240, step = 10) { value ->
                controller.updateSettings { it.copy(dailyCapMinutes = value) }
            }
            Stepper(strings.passPercent, settings.passPercent, 0..100, step = 10) { value ->
                controller.updateSettings { it.copy(passPercent = value) }
            }
            SwitchRow(strings.typeAnswersSwitch, settings.typeAnswers) { on -> controller.updateSettings { it.copy(typeAnswers = on) } }
            Subtitle(strings.typeAnswersBody(controller.canReadAloud))
        }

        SectionCard {
            Text(strings.subjectsTitle, fontWeight = FontWeight.Bold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Subject.entries.forEach { subject ->
                    val selected = subject in settings.enabledSubjects
                    FilterChip(
                        selected = selected,
                        onClick = {
                            controller.updateSettings {
                                val subjects = if (selected) it.enabledSubjects - subject else it.enabledSubjects + subject
                                it.copy(enabledSubjects = subjects.ifEmpty { setOf(subject) })
                            }
                        },
                        label = { Text(strings.subjectName(subject)) },
                    )
                }
            }
            ComingSoonSubjects(strings)
            LanguagePicker(controller)
        }

        SectionCard {
            Text(strings.deviceLockTitle, fontWeight = FontWeight.Bold)
            Subtitle(strings.deviceLockBody(gate.mode))
            if (gate.mode != GateMode.IN_APP) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(strings.deviceLockSwitch, modifier = Modifier.weight(1f))
                    Switch(
                        checked = settings.deviceLockEnabled,
                        onCheckedChange = { enabled -> controller.updateSettings { it.copy(deviceLockEnabled = enabled) } },
                    )
                }
                if (gate.mode == GateMode.SYSTEM_WIDE || gate.mode == GateMode.SCREEN_TIME) {
                    // The permission and the picker are answered outside the app, so re-read them now and then.
                    var tick by remember { mutableIntStateOf(0) }
                    LaunchedEffect(Unit) {
                        while (true) {
                            delay(1_500)
                            tick++
                        }
                    }
                    val ready = remember(tick) { gate.isReady() }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Pill(
                            if (ready) strings.permissionReady else strings.permissionMissing,
                            if (ready) palette.correct else palette.wrong,
                        )
                        Box(Modifier.weight(1f))
                        TextButton(onClick = { gate.openSetup() }) { Text(strings.grantPermission) }
                    }
                    var picking by remember { mutableStateOf(false) }
                    val blocked = remember(tick, picking) { gate.blockedCount() }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            if (blocked > 0) strings.appsBlocked(blocked) else strings.nothingBlocked,
                            fontSize = 13.sp,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedButton(onClick = {
                            if (gate.hasSystemPicker) gate.openSystemPicker() else picking = true
                        }) { Text(strings.chooseApps) }
                    }
                    if (picking) AppPickerDialog(gate, strings) { picking = false }
                    if (gate.supportsGroupLimits) {
                        Text(strings.groupLimitsTitle, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
                        Subtitle(strings.groupLimitsBody)
                        dev.playkey.model.AppGroup.entries.forEach { group ->
                            val used = remember(tick) { gate.usedTodayMinutes(group.name) }
                            Stepper(
                                strings.groupLimitLabel(group, settings.groupLimits[group] ?: 0, used),
                                settings.groupLimits[group] ?: 0,
                                0..240,
                                step = 15,
                            ) { minutes -> controller.setGroupLimit(group, minutes) }
                        }
                    }
                }
            }
            // A short confirmation, so the parent knows the button worked.
            var done by remember { mutableStateOf<Pair<String, String>?>(null) }
            val childName = data.child?.name.orEmpty()
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = {
                    controller.grantMinutes(15)
                    done = strings.grantedTitle to strings.grantedBody(childName, 15)
                }) { Text(strings.unlockFifteen) }
                OutlinedButton(onClick = {
                    controller.lockNow()
                    done = strings.lockedNowTitle to strings.lockedNowBody(childName)
                }) { Text(strings.lockNow) }
            }
            done?.let { (title, body) -> ParentActionDialog(title, body, strings.gotIt) { done = null } }
        }

        ParentNotificationsCard(controller)

        val bedtime = settings.bedtime
        SectionCard {
            Text(strings.bedtimeTitle, fontWeight = FontWeight.Bold)
            Subtitle(strings.bedtimeBody)
            SwitchRow(strings.bedtimeSwitch, bedtime.enabled) { enabled -> controller.updateBedtime { it.copy(enabled = enabled) } }
            if (bedtime.enabled) {
                Stepper(strings.bedtimeFrom, bedtime.startHour, 0..23) { hour ->
                    controller.updateBedtime { it.copy(startHour = hour) }
                }
                Stepper(strings.bedtimeTo, bedtime.endHour, 0..23) { hour ->
                    controller.updateBedtime { it.copy(endHour = hour) }
                }
            }
        }

        val school = settings.schoolTime
        SectionCard {
            Text(strings.schoolTimeTitle, fontWeight = FontWeight.Bold)
            Subtitle(strings.schoolTimeBody)
            SwitchRow(strings.schoolTimeSwitch, school.enabled) { enabled -> controller.updateSchoolTime { it.copy(enabled = enabled) } }
            if (school.enabled) {
                Stepper(strings.bedtimeFrom, school.startHour, 0..22) { hour ->
                    controller.updateSchoolTime { it.copy(startHour = hour, endHour = maxOf(it.endHour, hour + 1)) }
                }
                Stepper(strings.bedtimeTo, school.endHour, 1..23) { hour ->
                    controller.updateSchoolTime { it.copy(endHour = hour, startHour = minOf(it.startHour, hour - 1)) }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (1..7).forEach { day ->
                        FilterChip(
                            selected = day in school.days,
                            onClick = { controller.updateSchoolTime { it.copy(days = if (day in it.days) it.days - day else it.days + day) } },
                            label = { Text(strings.weekdayShort(day)) },
                        )
                    }
                }
            }
        }

        GoalsEditor(controller)
    }
}

/** Other adults who open the parent area with their own PIN. */
@Composable
private fun GuardiansEditor(controller: AppController) {
    val strings = controller.strings
    val family = controller.family
    var name by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    Text(strings.guardiansTitle, fontWeight = FontWeight.Bold)
    Subtitle(strings.guardiansBody)
    controller.guardianName?.let { Pill(strings.guardianSignedIn(it), PlayKeyColors.Sky) }
    family.guardians.forEach { guardian ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(guardian.name, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            TextButton(onClick = { controller.removeGuardian(guardian.id) }) { Text(strings.goalDelete) }
        }
    }
    if (family.guardians.size < Family.MAX_GUARDIANS) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it.take(20) },
            label = { Text(strings.guardianNameLabel) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = pin,
            onValueChange = { value -> pin = value.filter { it.isDigit() }.take(4) },
            label = { Text(strings.guardianPinLabel) },
            singleLine = true,
            visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.NumberPassword),
            modifier = Modifier.fillMaxWidth(),
        )
        if (error) Text(strings.guardianError, color = palette.wrong, fontSize = 13.sp)
        OutlinedButton(
            onClick = {
                error = !controller.addGuardian(name, pin)
                if (!error) {
                    name = ""
                    pin = ""
                }
            },
            enabled = name.isNotBlank() && pin.length == 4,
        ) { Text(strings.guardianAdd) }
    }
}

/** The parent adds real rewards, paid in stars, and removes them once given. */
@Composable
private fun GoalsEditor(controller: AppController) {
    val strings = controller.strings
    val data = controller.data
    var title by remember { mutableStateOf("") }
    var stars by remember { mutableStateOf(FamilyGoals.STAR_CHOICES[1]) }
    SectionCard {
        Text(strings.goalsParentTitle, fontWeight = FontWeight.Bold)
        Subtitle(strings.goalsParentBody)
        data.goals.forEach { goal ->
            val progress = FamilyGoals.progress(goal, data)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.weight(1f)) {
                    Text(goal.title, fontWeight = FontWeight.Bold)
                    Text(strings.goalProgress(progress, goal.stars), fontSize = 13.sp, color = if (goal.isReached) palette.correct else palette.muted)
                    if (goal.isRequested) Pill(strings.goalRequestedParent(data.child?.name.orEmpty()), PlayKeyColors.Pink)
                }
                TextButton(onClick = { if (goal.isReached) controller.giveGoal(goal.id) else controller.removeGoal(goal.id) }) {
                    Text(if (goal.isReached) strings.goalGiven else strings.goalDelete)
                }
            }
        }
        if (data.goals.size < FamilyGoals.MAX) {
            Text(strings.goalIdeasTitle, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                strings.goalIdeas.forEach { (idea, cost) ->
                    FilterChip(
                        selected = title == idea,
                        onClick = {
                            title = idea
                            stars = cost
                        },
                        label = { Text(idea) },
                    )
                }
            }
            OutlinedTextField(
                value = title,
                onValueChange = { title = it.take(40) },
                label = { Text(strings.goalNameLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(strings.goalStarsLabel, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FamilyGoals.STAR_CHOICES.forEach { choice ->
                    FilterChip(selected = stars == choice, onClick = { stars = choice }, label = { Text(choice.toString()) })
                }
            }
            OutlinedButton(
                onClick = {
                    controller.addGoal(title, stars)
                    title = ""
                },
                enabled = title.isNotBlank(),
            ) { Text(strings.goalAdd) }
        } else {
            Subtitle(strings.goalsMax(FamilyGoals.MAX))
        }
        if (data.rewardsGiven.isNotEmpty()) {
            Text(strings.rewardsHistoryTitle, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            data.rewardsGiven.asReversed().take(5).forEach {
                Text("• " + strings.rewardGivenLine(it.title, it.stars), fontSize = 13.sp, color = palette.muted)
            }
        }
    }
}

/** Children, the parent PIN, and how the app looks and sounds. */
@Composable
private fun FamilyTab(controller: AppController) {
    val strings = controller.strings
    val family = controller.family
    val appearance = controller.appearance
    var removing by remember { mutableStateOf<Int?>(null) }

    ScreenColumn {
        SectionCard {
            Text(strings.childrenTitle, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Subtitle(strings.childrenBody)
            family.children.forEachIndexed { index, child ->
                val profile = child.child ?: return@forEachIndexed
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Mascot(profile.avatar, Mood.IDLE, size = 44.dp, animate = false)
                    Column(Modifier.weight(1f)) {
                        Text(profile.name, fontWeight = FontWeight.Bold)
                        Text(strings.gradeName(profile.grade), fontSize = 13.sp, color = palette.muted)
                    }
                    if (index == family.activeChild) {
                        Pill(strings.playingNow, palette.correct)
                    } else {
                        TextButton(onClick = { controller.selectChild(index) }) { Text(strings.switchChild) }
                    }
                    if (family.children.size > 1) {
                        TextButton(onClick = { removing = index }) { Text(strings.removeChild, color = palette.wrong) }
                    }
                }
                if (removing == index) {
                    Column(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(palette.wrong.copy(alpha = 0.12f)).padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(strings.removeChildConfirm(profile.name), fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(onClick = { removing = null }) { Text(strings.cancel) }
                            OutlinedButton(onClick = {
                                removing = null
                                controller.removeChild(index)
                            }) { Text(strings.confirm, color = palette.wrong) }
                        }
                    }
                }
            }
            if (family.children.size < Family.MAX_CHILDREN) {
                OutlinedButton(onClick = controller::startAddingChild) { Text("+ ${strings.addChild}") }
            }
        }

        SectionCard {
            Text(strings.pinSectionTitle, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            val hasPin = family.parentLock.hasPin
            Pill(if (hasPin) strings.pinOn else strings.pinOff, if (hasPin) palette.correct else PlayKeyColors.Orange)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = controller::changePin) { Text(if (hasPin) strings.pinChange else strings.pinCreate) }
                if (hasPin) OutlinedButton(onClick = controller::removePin) { Text(strings.pinRemove) }
            }
            if (hasPin) GuardiansEditor(controller)
            TextButton(onClick = controller::replayParentTour) { Text(strings.parentTourAgain) }
            TextButton(onClick = controller::openDemo) { Text(strings.demoButton) }
        }

        OtherPhoneCard(controller)

        BackupCard(controller)

        SectionCard {
            Text(strings.appearanceTitle, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(strings.themeLabel, fontWeight = FontWeight.SemiBold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemeMode.entries.forEach { mode ->
                    FilterChip(
                        selected = appearance.theme == mode,
                        onClick = { controller.updateAppearance { it.copy(theme = mode) } },
                        label = { Text(strings.themeName(mode)) },
                    )
                }
            }
            Text(strings.textSizeLabel, fontWeight = FontWeight.SemiBold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextSize.entries.forEach { size ->
                    FilterChip(
                        selected = appearance.textSize == size,
                        onClick = { controller.updateAppearance { it.copy(textSize = size) } },
                        label = { Text(strings.textSizeName(size)) },
                    )
                }
            }
            SwitchRow(strings.colorBlindSwitch, appearance.colorBlind) { on -> controller.updateAppearance { it.copy(colorBlind = on) } }
            Subtitle(strings.colorBlindBody)
            SwitchRow(strings.highContrastSwitch, appearance.highContrast) { on -> controller.updateAppearance { it.copy(highContrast = on) } }
            SwitchRow(strings.reduceMotionSwitch, appearance.reduceMotion) { on -> controller.updateAppearance { it.copy(reduceMotion = on) } }
            Subtitle(strings.reduceMotionBody)
            SwitchRow(strings.soundsSwitch, appearance.sounds) { on ->
                controller.updateAppearance { it.copy(sounds = on) }
                if (on) controller.play(Sound.CORRECT)
            }
            SwitchRow(strings.vibrationSwitch, appearance.vibration) { on -> controller.updateAppearance { it.copy(vibration = on) } }
            if (controller.canReadAloud) {
                SwitchRow(strings.readAloudSwitch, appearance.readAloud) { on -> controller.updateAppearance { it.copy(readAloud = on) } }
                Subtitle(strings.readAloudBody)
            }
        }
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

/** Android: the parent ticks the installed apps to block. Games, social networks and video apps come ticked. */
@Composable
private fun AppPickerDialog(gate: DeviceGate, strings: Strings, onClose: () -> Unit) {
    val apps = remember { gate.installedApps() }
    val chosen = remember { mutableStateListOf<String>().apply { addAll(gate.blockedApps()) } }
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(strings.chooseAppsTitle) },
        text = {
            Column {
                Text(strings.chooseAppsBody, fontSize = 13.sp)
                LazyColumn(Modifier.heightIn(max = 380.dp).padding(top = 8.dp)) {
                    items(apps, key = { it.id }) { app ->
                        val ticked = app.id in chosen
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().clickable { if (ticked) chosen.remove(app.id) else chosen.add(app.id) },
                        ) {
                            Checkbox(checked = ticked, onCheckedChange = { if (it) chosen.add(app.id) else chosen.remove(app.id) })
                            Text(app.name, modifier = Modifier.weight(1f))
                            if (app.suggested) Text(strings.suggestedApp, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                gate.setBlockedApps(chosen.toSet())
                onClose()
            }) { Text(strings.save) }
        },
        dismissButton = { TextButton(onClick = onClose) { Text(strings.cancel) } },
    )
}

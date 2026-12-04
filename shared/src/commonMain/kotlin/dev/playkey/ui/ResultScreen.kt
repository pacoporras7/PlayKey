package dev.playkey.ui

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.playkey.engine.MistakeCoach
import dev.playkey.engine.SessionOutcome
import dev.playkey.engine.SpacedReview
import dev.playkey.model.Avatar

/** Session summary: score, levels climbed, stickers won and how the minutes were earned. */
@Composable
fun ResultScreen(controller: AppController, outcome: SessionOutcome) {
    val strings = controller.strings
    val reward = outcome.reward
    val color = PlayKeyColors.forSubject(outcome.subject)
    val avatar = controller.data.child?.avatar ?: Avatar()

    Box(Modifier.fillMaxSize()) {
        AdaptiveColumns(
            header = {
                MascotSays(
                    avatar = avatar,
                    mood = if (reward.passed) Mood.PARTY else Mood.CHEER,
                    text = if (reward.passed) strings.resultPassedTitle else strings.resultFailedTitle,
                    size = 104.dp,
                    description = strings.mascotName,
                    modifier = Modifier.padding(top = 20.dp),
                )
            },
            first = {
                SectionCard(color = color) {
                    Text(strings.subjectName(outcome.subject), color = Color.White.copy(alpha = 0.9f), fontWeight = FontWeight.Bold)
                    Text(
                        strings.correctCount(outcome.correct, outcome.answered),
                        color = Color.White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StarIcon(size = 22.dp)
                        Text("+${outcome.correct}", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    if (outcome.perfect) Text(strings.perfectSession, color = Color.White, fontWeight = FontWeight.Bold)
                }

                if (outcome.levelUps.isNotEmpty() || outcome.secondChancesWon > 0) {
                    SectionCard(Modifier.popIn("levels")) {
                        if (outcome.levelUps.isNotEmpty()) {
                            Text(strings.levelUpsTitle, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = PlayKeyColors.Purple)
                            outcome.levelUps.groupBy { it.skill }.forEach { (skill, ups) ->
                                val level = ups.maxOf { it.level }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(strings.levelUpLine(skill, level), modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
                                    LevelStars(level)
                                }
                            }
                        }
                        if (outcome.secondChancesWon > 0) {
                            Text(strings.secondChancesLine(outcome.secondChancesWon), color = PlayKeyColors.Sky, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (outcome.newMedals.isNotEmpty()) {
                    SectionCard(Modifier.popIn("medals")) {
                        outcome.newMedals.forEach { (kind, tier) ->
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                MedalBadge(kind, tier, 56.dp)
                                Text(strings.newMedalLine(kind, tier), fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = medalColor(tier), modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                if (outcome.bossBeaten) {
                    SectionCard(Modifier.popIn("boss"), color = PlayKeyColors.Purple) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            BossMonster(Modifier.size(56.dp))
                            Text(" " + strings.bossBeatenTitle, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = Color.White)
                        }
                        Text(strings.bossBeatenLine(dev.playkey.engine.WeeklyBoss.STARS), fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
                outcome.newZone?.let { zone ->
                    SectionCard(Modifier.popIn("zone"), color = zoneColor(zone)) {
                        Text(strings.adventureNewZone(strings.zoneName(zone)), fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = Color.White)
                        BigButton(strings.adventureButton, onClick = controller::openAdventure, color = PlayKeyColors.Ink)
                    }
                }
                if (outcome.dailyChallenge) {
                    SectionCard(Modifier.popIn("daily"), color = PlayKeyColors.Yellow) {
                        Text(strings.dailyDoneTitle, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = Color(0xFF3D2C00))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            StarIcon(size = 18.dp)
                            Text(" ${strings.dailyDoneLine(dev.playkey.engine.DailyChallenge.STARS)}", fontWeight = FontWeight.ExtraBold, color = Color(0xFF3D2C00))
                        }
                    }
                }

                val missions = outcome.missions
                if (missions != null || outcome.tickets > 0 || outcome.shieldsUsed > 0 || outcome.shieldEarned || outcome.goalsReached.isNotEmpty()) {
                    SectionCard(Modifier.popIn("extras")) {
                        if (missions != null) {
                            Text(strings.missionsDoneTitle, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = PlayKeyColors.Orange)
                            missions.completed.forEach { Text(strings.missionText(it), fontWeight = FontWeight.Bold) }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                StarIcon(size = 18.dp)
                                Text(" ${strings.missionsStarsLine(missions.stars)}", fontWeight = FontWeight.ExtraBold, color = PlayKeyColors.Orange)
                            }
                        }
                        outcome.goalsReached.forEach {
                            Text(strings.goalReachedLine(it.title), fontWeight = FontWeight.ExtraBold, color = PlayKeyColors.Pink)
                        }
                        if (outcome.tickets > 0) Text(strings.ticketLine(outcome.tickets), fontWeight = FontWeight.Bold, color = PlayKeyColors.Purple)
                        if (outcome.shieldsUsed > 0) Text(strings.shieldsUsedLine(outcome.shieldsUsed), fontWeight = FontWeight.Bold, color = PlayKeyColors.Sky)
                        if (outcome.shieldEarned) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                ShieldIcon(size = 20.dp)
                                Text(" ${strings.shieldEarnedLine}", fontWeight = FontWeight.Bold, color = PlayKeyColors.Sky)
                            }
                        }
                    }
                }

                outcome.levelUps.firstOrNull { it.level >= dev.playkey.model.Difficulty.MAX }?.let { top ->
                    SectionCard(Modifier.popIn("diploma"), color = Color(0xFFFFF6E0)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ScrollIcon(30.dp)
                            Text(" ${strings.diplomaNew}", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = Color(0xFF6B4A12))
                        }
                        BigButton(strings.diplomaOpen, onClick = { controller.openDiploma(top.skill) }, color = PlayKeyColors.Purple)
                    }
                }

                if (outcome.islandItems.isNotEmpty()) {
                    SectionCard(Modifier.popIn("island")) {
                        Text(strings.islandNewTitle, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = PlayKeyColors.Green)
                        Text(outcome.islandItems.joinToString(", ") { strings.islandItemName(it) }, fontWeight = FontWeight.Bold)
                        BigButton(strings.islandButton, onClick = controller::openIsland, color = PlayKeyColors.Green)
                    }
                }

                if (outcome.newStickers.isNotEmpty()) {
                    SectionCard(Modifier.popIn("stickers")) {
                        Text(strings.newStickersTitle, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = PlayKeyColors.Orange)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            outcome.newStickers.forEach { sticker ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(96.dp)) {
                                    StickerBadge(sticker, owned = true, size = 76.dp)
                                    Text(strings.stickerName(sticker), fontSize = 13.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                                }
                            }
                        }
                    }
                }
            },
            second = {
                if (reward.passed) {
                    SectionCard {
                        RewardLine(strings.baseMinutes, "+${strings.minutes(reward.baseMinutes)}")
                        RewardLine(strings.growthBonus, "+${strings.minutes(reward.growthBonus)}", highlight = reward.growthBonus > 0)
                        if (reward.growthBonus > 0) {
                            Text(strings.growthExplained, color = palette.correct, fontSize = 14.sp)
                        }
                        if (outcome.recoveredReviews > 0) {
                            RewardLine(
                                "${strings.reviewBonus} (${outcome.recoveredReviews})",
                                "+${strings.minutes(outcome.recoveredReviews * SpacedReview.RECOVERY_BONUS_MINUTES)}",
                                highlight = true,
                            )
                        }
                        outcome.fixedMistake?.let { kind ->
                            RewardLine(
                                "${strings.fixBonus}: ${strings.mistakeName(kind)}",
                                "+${strings.minutes(MistakeCoach.FIX_BONUS_MINUTES)}",
                                highlight = true,
                            )
                        }
                        HorizontalDivider()
                        RewardLine(strings.totalUnlocked, strings.minutes(reward.grantedMinutes), bold = true)
                        if (reward.limitedByDailyCap) {
                            Text(strings.dailyCapReached, color = palette.wrong, fontSize = 14.sp)
                        }
                    }
                } else {
                    SectionCard {
                        Text(strings.resultFailedBody(controller.data.settings.passPercent))
                    }
                    BigButton(strings.tryAgain, onClick = { controller.startPractice(outcome.subject) }, color = color)
                }
                if (outcome.newStickers.isNotEmpty()) {
                    BigButton(strings.albumButton, onClick = controller::openStickers, color = PlayKeyColors.Orange)
                }
                BigButton(strings.backHome, onClick = controller::goHome, color = PlayKeyColors.Indigo)
            },
        )
        ConfettiBurst(if (reward.passed) 1 else 0, pieces = 140)
    }
}

@Composable
private fun RewardLine(label: String, value: String, highlight: Boolean = false, bold: Boolean = false) {
    Row(Modifier.fillMaxWidth()) {
        Text(label, modifier = Modifier.weight(1f), fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal)
        Text(
            value,
            fontWeight = FontWeight.Bold,
            fontSize = if (bold) 20.sp else 16.sp,
            color = if (highlight) palette.correct else Color.Unspecified,
        )
    }
}

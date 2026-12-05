package dev.playkey.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.playkey.engine.AvatarShop
import dev.playkey.engine.Sticker
import dev.playkey.engine.Stickers
import dev.playkey.model.Accessory
import dev.playkey.model.Avatar
import dev.playkey.model.Buddy
import dev.playkey.model.Hat
import dev.playkey.model.Skin

/** The sticker album: won stickers in colour, the rest locked with how to win them. */
@Composable
fun StickersScreen(controller: AppController) {
    val strings = controller.strings
    val data = controller.data
    val owned = Stickers.owned(data).toSet()
    ScreenColumn(maxWidth = 900.dp) {
        BackHeader(strings.stickersTitle, controller::goHome, strings.back)
        MedalsSection(controller)
        DiplomasSection(controller)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Pill(strings.stickersCount(owned.size, Sticker.entries.size), PlayKeyColors.Orange)
            AnimatedMeter(owned.size.toFloat() / Sticker.entries.size, PlayKeyColors.Orange, Modifier.weight(1f))
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Sticker.entries.forEach { sticker ->
                val has = sticker in owned
                SectionCard(
                    fillHeight = true,
                    modifier = Modifier
                        .width(150.dp)
                        .height(206.dp)
                        .semantics(mergeDescendants = true) {
                            contentDescription = "${strings.stickerName(sticker)}. ${strings.stickerHow(sticker)}"
                        },
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        StickerBadge(sticker, has, size = 80.dp)
                        Text(
                            strings.stickerName(sticker),
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            color = if (has) palette.ink else palette.muted,
                        )
                        Text(strings.stickerHow(sticker), fontSize = 12.sp, textAlign = TextAlign.Center, color = palette.muted, lineHeight = 15.sp)
                    }
                }
            }
        }
    }
}

/** Choose a buddy (Bip, Bop or Bup) and dress it up: colours, hats, accessories and costumes unlock with stars. */
@Composable
fun AvatarScreen(controller: AppController) {
    val strings = controller.strings
    val data = controller.data
    val avatar = controller.avatar
    val stars = controller.stars()
    AdaptiveColumns(
        header = { BackHeader(strings.avatarTitle(controller.buddyName), controller::goHome, strings.back) },
        first = {
            SectionCard {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Mascot(avatar, Mood.HAPPY, size = 180.dp, description = strings.mascotName(controller.buddyName))
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    StarIcon(size = 24.dp)
                    CardTitle(" ${strings.starsCount(stars)}")
                }
                Subtitle(strings.avatarBody)
            }
        },
        second = {
            SectionCard {
                Text(strings.buddiesTitle, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                Subtitle(strings.buddiesBody)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Buddy.entries.forEach { buddy ->
                        val chosen = avatar.buddy == buddy
                        Chunky(
                            color = if (chosen) PlayKeyColors.tint(PlayKeyColors.Indigo, if (palette.isDark) 0.2f else 0.8f) else palette.surface,
                            borderColor = if (chosen) PlayKeyColors.Indigo else palette.surfaceAlt,
                            onClick = { controller.setAvatar(avatar.copy(buddy = buddy)) },
                            corner = 18.dp,
                            depth = 4.dp,
                            modifier = Modifier.weight(1f).semantics { selected = chosen },
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth().padding(8.dp),
                            ) {
                                Mascot(avatar.copy(buddy = buddy), if (chosen) Mood.HAPPY else Mood.IDLE, size = 72.dp, animate = chosen)
                                Text(buddy.displayName, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = palette.ink)
                            }
                        }
                    }
                }
            }
            SectionCard {
                Text(strings.colorsTitle, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PlayKeyColors.Avatar.forEachIndexed { index, color ->
                        val unlocked = AvatarShop.isColorUnlocked(data, index)
                        val needed = AvatarShop.COLOR_STARS[index]
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Chunky(
                                color = if (unlocked) color else color.copy(alpha = 0.3f),
                                onClick = { if (unlocked) controller.setAvatar(avatar.copy(color = index)) },
                                corner = 28.dp,
                                depth = 4.dp,
                                fillHeight = true,
                                borderColor = if (avatar.color == index) palette.ink else null,
                                modifier = Modifier
                                    .size(56.dp)
                                    .semantics {
                                        selected = avatar.color == index
                                        if (!unlocked) contentDescription = strings.starsNeeded(needed)
                                    },
                            ) {
                                if (!unlocked) Icon(Icons.Default.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                            }
                            if (!unlocked) LockedPrice(needed)
                        }
                    }
                }
            }
            SectionCard {
                Text(strings.hatsTitle, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Hat.entries.forEach { hat ->
                        val unlocked = AvatarShop.isHatUnlocked(data, hat.ordinal)
                        val needed = AvatarShop.HAT_STARS[hat.ordinal]
                        val chosen = avatar.hat == hat
                        Chunky(
                            color = if (chosen) PlayKeyColors.tint(PlayKeyColors.Indigo, if (palette.isDark) 0.2f else 0.8f) else palette.surface,
                            borderColor = if (chosen) PlayKeyColors.Indigo else palette.surfaceAlt,
                            onClick = { if (unlocked) controller.setAvatar(avatar.copy(hat = hat)) },
                            corner = 18.dp,
                            depth = 4.dp,
                            enabled = unlocked,
                            modifier = Modifier.width(96.dp).semantics { selected = chosen },
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(8.dp)) {
                                Mascot(avatar.copy(hat = hat), Mood.IDLE, size = 56.dp, animate = false)
                                Text(strings.hatName(hat), fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, color = palette.ink)
                                if (!unlocked) LockedPrice(needed)
                            }
                        }
                    }
                }
            }
            SectionCard {
                Text(strings.accessoriesTitle, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Accessory.entries.forEach { accessory ->
                        val unlocked = AvatarShop.isAccessoryUnlocked(data, accessory.ordinal)
                        val needed = AvatarShop.ACCESSORY_STARS[accessory.ordinal]
                        val chosen = avatar.accessory == accessory
                        Chunky(
                            color = if (chosen) PlayKeyColors.tint(PlayKeyColors.Indigo, if (palette.isDark) 0.2f else 0.8f) else palette.surface,
                            borderColor = if (chosen) PlayKeyColors.Indigo else palette.surfaceAlt,
                            onClick = { if (unlocked) controller.setAvatar(avatar.copy(accessory = accessory)) },
                            corner = 18.dp,
                            depth = 4.dp,
                            enabled = unlocked,
                            modifier = Modifier.width(96.dp).semantics { selected = chosen },
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(8.dp)) {
                                Mascot(avatar.copy(accessory = accessory), Mood.IDLE, size = 56.dp, animate = false)
                                Text(strings.accessoryName(accessory), fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, color = palette.ink)
                                if (!unlocked) LockedPrice(needed)
                            }
                        }
                    }
                }
            }
            SectionCard {
                Text(strings.skinsTitle, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Skin.entries.forEach { skin ->
                        val unlocked = AvatarShop.isSkinUnlocked(data, skin.ordinal)
                        val needed = AvatarShop.SKIN_STARS[skin.ordinal]
                        val chosen = avatar.skin == skin
                        Chunky(
                            color = if (chosen) PlayKeyColors.tint(PlayKeyColors.Indigo, if (palette.isDark) 0.2f else 0.8f) else palette.surface,
                            borderColor = if (chosen) PlayKeyColors.Indigo else palette.surfaceAlt,
                            onClick = { if (unlocked) controller.setAvatar(avatar.copy(skin = skin)) },
                            corner = 18.dp,
                            depth = 4.dp,
                            enabled = unlocked,
                            modifier = Modifier.width(96.dp).semantics { selected = chosen },
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(8.dp)) {
                                Mascot(avatar.copy(skin = skin), Mood.IDLE, size = 56.dp, animate = false)
                                Text(strings.skinName(skin), fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, color = palette.ink)
                                if (!unlocked) LockedPrice(needed)
                            }
                        }
                    }
                }
            }
        },
    )
}

@Composable
private fun LockedPrice(stars: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        StarIcon(size = 12.dp)
        Text(" $stars", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = palette.muted)
    }
}

/** "Who's playing?" when the family has more than one child. */
@Composable
fun ChildPickerScreen(controller: AppController) {
    val strings = controller.strings
    ScreenColumn(maxWidth = 900.dp) {
        Title(strings.whoPlays, Modifier.padding(top = 24.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            controller.family.children.forEachIndexed { index, child ->
                val profile = child.child ?: return@forEachIndexed
                Chunky(
                    color = palette.surface,
                    borderColor = PlayKeyColors.Avatar.getOrElse(profile.avatar.color) { PlayKeyColors.Indigo },
                    onClick = { controller.selectChild(index) },
                    corner = 28.dp,
                    modifier = Modifier.width(180.dp),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp)) {
                        Mascot(profile.avatar, Mood.HAPPY, size = 100.dp)
                        Text(profile.name, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = palette.ink)
                        Text(strings.gradeName(profile.grade), fontSize = 13.sp, color = palette.muted, textAlign = TextAlign.Center)
                    }
                }
            }
        }
        BigButton(strings.parentArea, onClick = controller::openParentArea, color = PlayKeyColors.Ink)
    }
}

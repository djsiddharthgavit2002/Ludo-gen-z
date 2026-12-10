package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.game.PlayerColor
import com.example.ui.theme.NightBorder
import com.example.ui.theme.NightSurface
import com.example.ui.theme.NightSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun PlayerRollDock(
    player: PlayerColor,
    playerName: String,
    finishedCount: Int,
    isCurrentTurn: Boolean,
    diceValue: Int,
    isDiceRolling: Boolean,
    hasRolled: Boolean,
    isTokenAnimating: Boolean,
    description: String,
    activeVoiceLabel: String?,
    voiceEnabled: Boolean,
    onTestVoice: () -> Unit,
    onToggleVoice: () -> Unit,
    onRollDice: () -> Unit,
    modifier: Modifier = Modifier
) {
    val canRoll = isCurrentTurn && !hasRolled && !isDiceRolling && !isTokenAnimating
    val bgColor by animateColorAsState(
        targetValue = if (isCurrentTurn) player.softColor.copy(alpha = 0.88f) else NightSurface,
        animationSpec = tween(220),
        label = "dockBg_${player.name}"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isCurrentTurn) player.primaryColor else NightBorder,
        animationSpec = tween(220),
        label = "dockBorder_${player.name}"
    )
    val diceRotation by animateFloatAsState(
        targetValue = if (isCurrentTurn && isDiceRolling) 360f else 0f,
        animationSpec = spring(stiffness = 280f, dampingRatio = 0.55f),
        label = "diceRotation_${player.name}"
    )
    val diceScale by animateFloatAsState(
        targetValue = if (isCurrentTurn && isDiceRolling) 1.12f else 1f,
        animationSpec = spring(stiffness = 380f, dampingRatio = 0.6f),
        label = "diceScale_${player.name}"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("player_panel_${player.name.lowercase()}"),
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        border = BorderStroke(if (isCurrentTurn) 2.dp else 1.dp, borderColor),
        tonalElevation = if (isCurrentTurn) 6.dp else 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Top bar: Player identity, turn badge, 4 finished pips, voice test & quick mute
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(player.primaryColor)
                            .border(1.5.dp, Color.White, CircleShape)
                    )
                    Text(
                        text = playerName,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (isCurrentTurn) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = player.primaryColor
                        ) {
                            Text(
                                text = "TURN",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (player == PlayerColor.YELLOW || player == PlayerColor.GREEN) {
                                    Color(0xFF0A101A)
                                } else {
                                    Color.White
                                },
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    } else {
                        Text(
                            text = "$finishedCount/4",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(end = 4.dp)
                    ) {
                        repeat(4) { idx ->
                            val done = idx < finishedCount
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(if (done) player.primaryColor else NightSurfaceElevated)
                                    .border(
                                        width = 1.dp,
                                        color = if (done) Color.White else NightBorder,
                                        shape = CircleShape
                                    )
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onTestVoice)
                            .testTag("quick_voice_${player.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(NightSurfaceElevated)
                                .border(1.dp, NightBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VolumeUp,
                                contentDescription = "Test $playerName voice",
                                tint = player.primaryColor,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    if (isCurrentTurn) {
                        IconButton(
                            onClick = onToggleVoice,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("voice_quick_toggle")
                        ) {
                            Icon(
                                imageVector = if (voiceEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                                contentDescription = if (voiceEnabled) "Mute voices" else "Enable voices",
                                tint = if (voiceEnabled) PlayerColor.GREEN.primaryColor else TextSecondary
                            )
                        }
                    }
                }
            }

            // Roll + Dice + Roll Description
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                DiceFaceCard(
                    faceValue = diceValue,
                    accentColor = if (isCurrentTurn) player.primaryColor else NightBorder,
                    modifier = Modifier
                        .size(54.dp)
                        .alpha(if (isCurrentTurn) 1f else 0.72f)
                        .scale(diceScale)
                        .rotate(diceRotation)
                        .testTag(if (isCurrentTurn) "dice_face" else "dice_face_${player.name.lowercase()}")
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Button(
                        onClick = onRollDice,
                        enabled = canRoll,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = player.primaryColor,
                            contentColor = if (player == PlayerColor.YELLOW || player == PlayerColor.GREEN) {
                                Color(0xFF0A101A)
                            } else {
                                Color.White
                            },
                            disabledContainerColor = NightSurfaceElevated,
                            disabledContentColor = TextSecondary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag(
                                if (isCurrentTurn) {
                                    "roll_dice_button"
                                } else {
                                    "roll_dice_button_${player.name.lowercase()}"
                                }
                            )
                    ) {
                        Icon(
                            imageVector = if (isCurrentTurn && hasRolled) Icons.Rounded.TouchApp else Icons.Rounded.Casino,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = when {
                                !isCurrentTurn -> "$playerName • Wait Turn"
                                isDiceRolling -> "Rolling..."
                                isTokenAnimating -> "Moving..."
                                hasRolled -> "Tap Highlighted Token"
                                else -> "Roll Dice ($playerName)"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = description,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isCurrentTurn) TextPrimary else TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .testTag(
                                    if (isCurrentTurn) {
                                        "activity_message_text"
                                    } else {
                                        "activity_message_${player.name.lowercase()}"
                                    }
                                )
                        )
                        if (isCurrentTurn && activeVoiceLabel != null && voiceEnabled) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = NightSurfaceElevated,
                                border = BorderStroke(1.dp, NightBorder)
                            ) {
                                Text(
                                    text = activeVoiceLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RollHistoryStrip(
    messages: List<String>,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = NightSurface.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, NightBorder)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable(onClick = onToggleExpand)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .testTag("roll_history_toggle"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = messages.firstOrNull() ?: "Roll history",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                    contentDescription = if (expanded) "Collapse roll descriptions" else "Expand roll descriptions",
                    tint = TextSecondary
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    messages.forEachIndexed { idx, msg ->
                        Text(
                            text = "${idx + 1}. $msg",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (idx == 0) TextPrimary else TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DiceFaceCard(
    faceValue: Int,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .shadow(6.dp, RoundedCornerShape(14.dp))
            .background(Color(0xFFFDFEFF), RoundedCornerShape(14.dp))
            .border(2.5.dp, accentColor, RoundedCornerShape(14.dp))
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(38.dp)) {
            val w = size.width
            val h = size.height
            val r = w * 0.115f
            val pipColor = Color(0xFF12182B)

            val tl = Offset(w * 0.22f, h * 0.22f)
            val tr = Offset(w * 0.78f, h * 0.22f)
            val ml = Offset(w * 0.22f, h * 0.50f)
            val center = Offset(w * 0.50f, h * 0.50f)
            val mr = Offset(w * 0.78f, h * 0.50f)
            val bl = Offset(w * 0.22f, h * 0.78f)
            val br = Offset(w * 0.78f, h * 0.78f)

            val pips = when (faceValue.coerceIn(1, 6)) {
                1 -> listOf(center)
                2 -> listOf(tl, br)
                3 -> listOf(tl, center, br)
                4 -> listOf(tl, tr, bl, br)
                5 -> listOf(tl, tr, center, bl, br)
                else -> listOf(tl, tr, ml, mr, bl, br)
            }
            pips.forEach { pt ->
                drawCircle(color = pipColor, radius = r, center = pt)
            }
        }
    }
}

package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.ReelEntity
import com.example.viewmodel.CipherViewModel
import kotlinx.coroutines.delay
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReelsScreen(
    viewModel: CipherViewModel,
    modifier: Modifier = Modifier
) {
    val reels by viewModel.reels.collectAsState()
    var isNewReelDrawerOpen by remember { mutableStateOf(false) }
    var reelToShare by remember { mutableStateOf<ReelEntity?>(null) }
    
    // Create new Reel parameters
    var reelTextDraft by remember { mutableStateOf("") }
    var selectedPresetVideo by remember { mutableStateOf("reel_video_lasers") }
    var selectedPresetBeat by remember { mutableStateOf("Cipher Beats High Entropy") }

    val context = LocalContext.current

    if (reelToShare != null) {
        ShareDialog(
            contentType = "reel",
            contentId = reelToShare!!.id,
            authorName = reelToShare!!.authorName,
            contentSummary = reelToShare!!.content,
            viewModel = viewModel,
            onDismiss = { reelToShare = null }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // App Header specifically tuned to correspond with cybersecurity theme
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "QUANTUM REELS",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "High-speed encrypted security video feeds",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Create circular floating-style FAB inside header
            Surface(
                onClick = { isNewReelDrawerOpen = true },
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .size(40.dp)
                    .testTag("open_reel_creator_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.AddPhotoAlternate,
                        contentDescription = "Upload new reel",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Expanded Bottom Sheet Creator
        AnimatedVisibility(
            visible = isNewReelDrawerOpen,
            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut()
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
                tonalElevation = 6.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "RECORD SECURE QUANTUM LOOP",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    OutlinedTextField(
                        value = reelTextDraft,
                        onValueChange = { reelTextDraft = it },
                        placeholder = { Text("What is the security update?", fontSize = 13.sp) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reel_text_input"),
                        textStyle = MaterialTheme.typography.bodyMedium,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.background,
                            unfocusedContainerColor = MaterialTheme.colorScheme.background
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "CHOOSE SIMU-FEED CORE",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listOf(
                            "reel_video_lasers" to "Laser Oscilloscope",
                            "reel_video_obfuscation" to "AES Matrix",
                            "reel_video_rf_carrier" to "RF Waves"
                        ).forEach { (preset, label) ->
                            val isSelected = selectedPresetVideo == preset
                            Surface(
                                onClick = { selectedPresetVideo = preset },
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "CHOOSE SOUND BEAT DETECTOR",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listOf(
                            "Symmetric Beat x64" to "Beat x64",
                            "Diffie-Harmonix Loop" to "Diffie-Harmon",
                            "RF Electromagnetic Noise" to "RF Static"
                        ).forEach { (preset, label) ->
                            val isSelected = selectedPresetBeat == preset
                            Surface(
                                onClick = { selectedPresetBeat = preset },
                                color = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TextButton(
                            onClick = { isNewReelDrawerOpen = false },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancel", color = MaterialTheme.colorScheme.error)
                        }

                        Button(
                            onClick = {
                                if (reelTextDraft.isNotBlank()) {
                                    viewModel.publishReel(
                                        content = reelTextDraft,
                                        videoPresetId = selectedPresetVideo,
                                        audioTrackName = "$selectedPresetBeat (Alex Mercer Synth)"
                                    )
                                    reelTextDraft = ""
                                    isNewReelDrawerOpen = false
                                    Toast.makeText(context, "Encrypted secure Reel loop published to mesh feed!", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, "Please draft telemetry content first!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier
                                .weight(1.5f)
                                .testTag("publish_reel_button")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Publish Loop", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        if (reels.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Direct Secure Storage contains no active video segments. Tap + to broadcast.",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(32.dp)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("reels_scroll_column"),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(reels, key = { it.id }) { reel ->
                    ReelCardItem(
                        reel = reel,
                        viewModel = viewModel,
                        onLikeClicked = { viewModel.likeReel(reel.id) },
                        onShareClicked = { reelToShare = reel },
                        onDeleteClicked = if (reel.authorId == "me") { { viewModel.deleteReel(reel.id) } } else null
                    )
                }
            }
        }
    }
}

@Composable
fun ReelCardItem(
    reel: ReelEntity,
    viewModel: CipherViewModel,
    onLikeClicked: () -> Unit,
    onShareClicked: () -> Unit,
    onDeleteClicked: (() -> Unit)? = null
) {
    var isPlaying by remember { mutableStateOf(true) }
    var areCommentsExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("reel_card_${reel.id}"),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Black) // Screen look is dark neon!
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header: Author details
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val avatarColors = com.example.ui.theme.getAvatarColors(reel.authorId)
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(avatarColors.first),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = reel.authorName.take(2).uppercase(),
                        color = avatarColors.second,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = reel.authorName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = reel.authorHeadline,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.LightGray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (onDeleteClicked != null) {
                    IconButton(
                        onClick = onDeleteClicked,
                        modifier = Modifier.testTag("delete_reel_${reel.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete secure loop",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
						)
                    }
                }
            }

            // Visualizer Screen (Simulated video player)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF0F2027),
                                Color(0xFF203A43),
                                Color(0xFF2C5364)
                            )
                        )
                    )
                    .clickable { isPlaying = !isPlaying }
                    .testTag("reel_video_box_${reel.id}"),
                contentAlignment = Alignment.Center
            ) {
                // Interactive Oscilloscope Wave Generator
                LiveWaveVisualizer(
                    isPlaying = isPlaying,
                    presetId = reel.videoPresetId,
                    modifier = Modifier.fillMaxSize()
                )

                // Overlap Controls
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(48.dp)
                        .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                // Security overlay tag
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .background(Color(0xFFE040FB), RoundedCornerShape(4.dp))
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "ENCRYPTED TRANSMISSION",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontFamily = FontFamily.Monospace
                    )
                }

                // Preset identifier indicator
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .background(Color(0xff2196F3).copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = reel.videoPresetId.replace("reel_video_", "").uppercase(),
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontFamily = FontFamily.Monospace
                    )
                }

                // Floating Action Layer (Overlay Right-Aligned inside Video block)
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                        .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Like action
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { onLikeClicked() }
                            .testTag("reel_like_button_${reel.id}")
                    ) {
                        Icon(
                            imageVector = if (reel.hasLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Like reel",
                            tint = if (reel.hasLiked) Color.Red else Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "${reel.likesCount}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    // Comments toggle
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { areCommentsExpanded = !areCommentsExpanded }
                            .testTag("reel_comments_toggle_${reel.id}")
                    ) {
                        Icon(
                            imageVector = if (areCommentsExpanded) Icons.Filled.ChatBubble else Icons.Outlined.ChatBubbleOutline,
                            contentDescription = "Decrypt replies",
                            tint = if (areCommentsExpanded) Color(0xFF00FFCC) else Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "${reel.commentCount}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    // Share option
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { onShareClicked() }
                            .testTag("reel_share_trigger_${reel.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Broadcast loop",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Share",
                            fontSize = 9.sp,
                            color = Color.White
                        )
                    }
                }
            }

            // Description and Audio title display
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                Text(
                    text = reel.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Rotating / Animated audio track banner
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White.copy(alpha = 0.1f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    // Simple infinite rotating animation for musical icon
                    var currentRotation by remember { mutableStateOf(0f) }
                    LaunchedEffect(isPlaying) {
                        if (isPlaying) {
                            while (true) {
                                currentRotation += 2f
                                delay(16)
                            }
                        }
                    }

                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = "Audio track",
                        tint = Color(0xFF00FFCC),
                        modifier = Modifier
                            .size(16.dp)
                            .rotate(currentRotation)
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        text = reel.audioTrackName,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Expanded comments subdrawer
            AnimatedVisibility(
                visible = areCommentsExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                var newCommentBodyText by remember { mutableStateOf("") }
                val commentsList by viewModel.getCommentsForReel(reel.id).collectAsState(initial = emptyList())

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF121212))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "DECRYPTED NODE REPLIES",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00FFCC),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    if (commentsList.isEmpty()) {
                        Text(
                            text = "No transmissions broadcasted to this secure reel loops yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.LightGray,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    } else {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .padding(bottom = 12.dp)
                                .heightIn(max = 160.dp)
                                .fillMaxWidth()
                        ) {
                            commentsList.forEach { comment ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    val cColors = com.example.ui.theme.getAvatarColors(comment.authorId)
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(cColors.first),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = comment.authorName.take(2).uppercase(),
                                            color = cColors.second,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.sp
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = comment.authorName,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "(Verified Node)",
                                                fontSize = 8.sp,
                                                fontFamily = FontFamily.Monospace,
                                                color = Color(0xFF00FFCC)
                                            )
                                        }
                                        Text(
                                            text = comment.content,
                                            fontSize = 11.sp,
                                            color = Color.LightGray
                                        )
                                    }

                                    if (comment.authorId == "me") {
                                        IconButton(
                                            onClick = { viewModel.deleteCommentFromReel(comment.id, reel.id) },
                                            modifier = Modifier.size(20.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Delete comment",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Comment draft text row field
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newCommentBodyText,
                            onValueChange = { newCommentBodyText = it },
                            placeholder = { Text("Broadcast decrypted comment...", fontSize = 11.sp, color = Color.Gray) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("reel_comment_input_${reel.id}"),
                            textStyle = MaterialTheme.typography.bodySmall.copy(color = Color.White),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.Black,
                                unfocusedContainerColor = Color.Black,
                                focusedBorderColor = Color(0xFF00FFCC),
                                unfocusedBorderColor = Color.DarkGray
                            )
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        IconButton(
                            onClick = {
                                if (newCommentBodyText.isNotBlank()) {
                                    viewModel.addCommentToReel(reel.id, newCommentBodyText)
                                    newCommentBodyText = ""
                                }
                            },
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color(0xFF00FFCC), CircleShape)
                                .testTag("reel_send_comment_${reel.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Send,
                                contentDescription = "Publish reply",
                                tint = Color.Black,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LiveWaveVisualizer(
    isPlaying: Boolean,
    presetId: String,
    modifier: Modifier = Modifier
) {
    var animationState by remember { mutableStateOf(0f) }

    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            while (true) {
                animationState += 0.08f
                delay(16) // ~60fps smooth physics loop
            }
        }
    }

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val centerY = height / 2f

        when (presetId) {
            "reel_video_obfuscation" -> {
                // Draws moving digital matrix blocks or cascading logic codes
                val step = 40f
                val verticalSpans = (height / step).toInt()
                val horizontalSpans = (width / step).toInt()
                for (i in 0..horizontalSpans) {
                    val x = i * step
                    val phase = animationState * 20f + (i * 10f)
                    val offsetIndex = (phase / step).toInt() % verticalSpans
                    val y = offsetIndex * step
                    drawCircle(
                        color = Color(0xFF00FF41).copy(alpha = 0.4f),
                        radius = 4f + (sin(animationState + i) * 2f),
                        center = Offset(x, y)
                    )
                }

                // Mathematical matrix sine string loops
                val pathPoints = mutableListOf<Offset>()
                for (x in 0..width.toInt() step 5) {
                    val sine = sin(x * 0.02f + animationState) * 40f
                    pathPoints.add(Offset(x.toFloat(), centerY + sine))
                }
                for (idx in 0 until pathPoints.size - 1) {
                    drawLine(
                        color = Color(0xFF00FFCC),
                        start = pathPoints[idx],
                        end = pathPoints[idx + 1],
                        strokeWidth = 3f
                    )
                }
            }
            "reel_video_rf_carrier" -> {
                // Draws modulated electromagnetic frequency bands (AM/FM overlap)
                val path1 = mutableListOf<Offset>()
                val path2 = mutableListOf<Offset>()

                for (x in 0..width.toInt() step 4) {
                    val mod = sin(x * 0.005f + animationState * 0.5f) // slow modulation envelope
                    val carrier1 = sin(x * 0.08f + animationState * 3f) * 35f * mod
                    val carrier2 = sin(x * 0.14f - animationState * 4f) * 15f * mod
                    path1.add(Offset(x.toFloat(), centerY + carrier1))
                    path2.add(Offset(x.toFloat(), centerY - 25f + carrier2))
                }

                for (idx in 0 until path1.size - 1) {
                    drawLine(
                        color = Color(0xFFE040FB), // Magenta band
                        start = path1[idx],
                        end = path1[idx + 1],
                        strokeWidth = 2.5f
                    )
                    drawLine(
                        color = Color(0xFF00D28A), // Emerald RF band
                        start = path2[idx],
                        end = path2[idx + 1],
                        strokeWidth = 1.5f
                    )
                }
            }
            else -> {
                // Defaults to laser oscilloscope lasers
                val pathPoints = mutableListOf<Offset>()
                for (x in 0..width.toInt() step 3) {
                    // Overlapped harmonics loops representing high-frequency laser scanner
                    val f1 = sin(x * 0.04f + animationState * 2f) * 50f
                    val f2 = sin(x * 0.015f + animationState) * 30f
                    pathPoints.add(Offset(x.toFloat(), centerY + f1 + f2))
                }

                for (idx in 0 until pathPoints.size - 1) {
                    drawLine(
                        color = Color(0xFFFFCC00), // Vibrant Orange Laser
                        start = pathPoints[idx],
                        end = pathPoints[idx + 1],
                        strokeWidth = 4f
                    )
                }
            }
        }
    }
}

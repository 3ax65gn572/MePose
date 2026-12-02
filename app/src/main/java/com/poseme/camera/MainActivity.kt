package com.poseme.camera

import android.Manifest
import android.content.ContentValues
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Matrix
import android.os.Bundle
import android.provider.MediaStore
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.Executor

private val Ink = Color(0xFF09090D)
private val Panel = Color(0xFF17171F)
private val Violet = Color(0xFFB49AFF)
private val Muted = Color(0xFF9694A3)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { PoseMeApp() }
    }
}

data class Pose(val name: String, val group: String, val asset: String, val note: String) {
    val style: String
        get() = if (asset.startsWith("pak_") || asset.startsWith("new_pak_")) "Traditional" else "Aesthetic"
}

private val poses = listOf(
    Pose("Street lean", "Boys", "boy_pose_01", "Relax your shoulders and lean naturally"),
    Pose("Mirror fit", "Boys", "boy_pose_02", "Angle your phone and keep your stance relaxed"),
    Pose("Clean casual", "Boys", "boy_pose_03", "Keep one hand in your pocket"),
    Pose("Hand behind head", "Boys", "boy_pose_04", "Turn slightly toward the camera"),
    Pose("Seated low", "Boys", "boy_pose_05", "Sit comfortably and look away"),
    Pose("Headphones", "Boys", "boy_pose_06", "Keep your posture relaxed"),
    Pose("Soft layers", "Boys", "boy_pose_07", "Look down for a candid frame"),
    Pose("Mirror portrait", "Boys", "boy_pose_08", "Hold the phone naturally"),
    Pose("Seated profile", "Boys", "boy_pose_09", "Turn your shoulders slightly"),
    Pose("Back view", "Boys", "boy_pose_10", "Let the outfit lead the frame"),
    Pose("Casual lean", "Boys", "boy_pose_11", "Rest one arm and relax"),
    Pose("Low angle", "Boys", "boy_pose_12", "Try a slightly lower camera angle"),
    Pose("Classic stance", "Boys", "boy_pose_13", "Stand naturally with a soft turn"),
    Pose("Phone candid", "Boys", "boy_pose_14", "Look at your phone, not the lens"),
    Pose("Layered look", "Boys", "boy_pose_15", "Keep your feet comfortably apart"),
    Pose("Arms crossed", "Boys", "boy_pose_16", "Keep the shoulders loose"),
    Pose("Side glance", "Boys", "boy_pose_17", "Look just past the camera"),
    Pose("Mirror fit 2", "Boys", "boy_pose_18", "Frame the full outfit"),
    Pose("Black kurta stance", "Boys", "pak_boy_pose_01", "Stand relaxed with one hand in your pocket"),
    Pose("White kurta candid", "Boys", "pak_boy_pose_02", "Look slightly away from the lens"),
    Pose("Navy kurta arms-crossed", "Boys", "pak_boy_pose_03", "Keep your shoulders relaxed"),
    Pose("Seated black kurta", "Boys", "pak_boy_pose_04", "Sit naturally and look to the side"),
    Pose("Cream kurta lean", "Boys", "pak_boy_pose_05", "Shift your weight gently"),
    Pose("Olive kurta pose", "Boys", "pak_boy_pose_06", "Keep your stance easy"),
    Pose("Classic black kurta", "Boys", "pak_boy_pose_07", "Angle your body slightly"),
    Pose("White kurta seated", "Boys", "pak_boy_pose_08", "Rest your arm comfortably"),
    Pose("Brown kurta profile", "Boys", "pak_boy_pose_09", "Turn into a soft side profile"),
    Pose("Green kurta casual", "Boys", "pak_boy_pose_10", "Keep one foot slightly forward"),
    Pose("Blue kurta clean", "Boys", "pak_boy_pose_11", "Cross your arms loosely"),
    Pose("Beige kurta seated", "Boys", "pak_boy_pose_12", "Try a relaxed seated frame"),
    Pose("Black embroidered suit", "Girls", "pak_girl_pose_01", "Hold your dupatta naturally"),
    Pose("Maroon shawl pose", "Girls", "pak_girl_pose_02", "Turn gently toward the light"),
    Pose("Ivory traditional", "Girls", "pak_girl_pose_03", "Keep the pose soft and relaxed"),
    Pose("Black dupatta look", "Girls", "pak_girl_pose_04", "Look slightly away from camera"),
    Pose("Olive embroidered", "Girls", "pak_girl_pose_05", "Rest one hand near your dupatta"),
    Pose("Lavender seated", "Girls", "pak_girl_pose_06", "Sit at a gentle angle"),
    Pose("Black classic suit", "Girls", "pak_girl_pose_07", "Frame the outfit from head to toe"),
    Pose("Pink festive pose", "Girls", "pak_girl_pose_08", "Keep your hands relaxed"),
    Pose("Navy side pose", "Girls", "pak_girl_pose_09", "Turn slightly over your shoulder"),
    Pose("Lavender dupatta", "Girls", "pak_girl_pose_10", "Let the dupatta fall naturally"),
    Pose("Mirror selfie", "Girls", "girl_pose_01", "Angle your phone and relax your shoulders"),
    Pose("Side profile", "Girls", "girl_pose_02", "Turn gently toward the light"),
    Pose("Soft portrait", "Girls", "girl_pose_03", "Look slightly away from the lens"),
    Pose("Mirror casual", "Girls", "girl_pose_04", "Keep the pose natural"),
    Pose("Denim look", "Girls", "girl_pose_05", "Shift your weight comfortably"),
    Pose("Soft mirror", "Girls", "girl_pose_06", "Keep your phone hand relaxed"),
    Pose("Back view", "Girls", "girl_pose_07", "Turn your head slightly"),
    Pose("Window light", "Girls", "girl_pose_08", "Face toward soft natural light"),
    Pose("Seated casual", "Girls", "girl_pose_09", "Sit comfortably at a slight angle"),
    Pose("Knee-up seated", "Girls", "girl_pose_10", "Keep the frame uncluttered"),
    Pose("Candid seated", "Girls", "girl_pose_11", "Look away for a candid feel"),
    Pose("White shirt", "Girls", "girl_pose_12", "Keep your posture easy"),
    Pose("Headphones", "Girls", "girl_pose_13", "Try a relaxed, thoughtful pose"),
    Pose("Mirror outfit", "Girls", "girl_pose_14", "Leave space around the full outfit"),
    Pose("Cozy portrait", "Girls", "girl_pose_15", "Turn slightly toward the camera"),
    Pose("Over shoulder", "Girls", "girl_pose_16", "Look back softly over your shoulder"),
    Pose("Street stance 1", "Boys", "new_boy_pose_01", "Keep the pose relaxed and natural"),
    Pose("Mirror frame 2", "Boys", "new_boy_pose_02", "Keep the pose relaxed and natural"),
    Pose("Clean layers 3", "Boys", "new_boy_pose_03", "Keep the pose relaxed and natural"),
    Pose("Relaxed pose 4", "Boys", "new_boy_pose_04", "Keep the pose relaxed and natural"),
    Pose("Seated look 5", "Boys", "new_boy_pose_05", "Keep the pose relaxed and natural"),
    Pose("Casual fit 6", "Boys", "new_boy_pose_06", "Keep the pose relaxed and natural"),
    Pose("Soft profile 7", "Boys", "new_boy_pose_07", "Keep the pose relaxed and natural"),
    Pose("Phone candid 8", "Boys", "new_boy_pose_08", "Keep the pose relaxed and natural"),
    Pose("Urban lean 9", "Boys", "new_boy_pose_09", "Keep the pose relaxed and natural"),
    Pose("Back view 10", "Boys", "new_boy_pose_10", "Keep the pose relaxed and natural"),
    Pose("Sunglasses pose 11", "Boys", "new_boy_pose_11", "Keep the pose relaxed and natural"),
    Pose("Seated portrait 12", "Boys", "new_boy_pose_12", "Keep the pose relaxed and natural"),
    Pose("Classic stance 13", "Boys", "new_boy_pose_13", "Keep the pose relaxed and natural"),
    Pose("Side walk 14", "Boys", "new_boy_pose_14", "Keep the pose relaxed and natural"),
    Pose("Layered outfit 15", "Boys", "new_boy_pose_15", "Keep the pose relaxed and natural"),
    Pose("Crossed arms 16", "Boys", "new_boy_pose_16", "Keep the pose relaxed and natural"),
    Pose("Hand in hair 17", "Boys", "new_boy_pose_17", "Keep the pose relaxed and natural"),
    Pose("Mirror outfit 18", "Boys", "new_boy_pose_18", "Keep the pose relaxed and natural"),
    Pose("Seated thoughtful 19", "Boys", "new_boy_pose_19", "Keep the pose relaxed and natural"),
    Pose("Open stance 20", "Boys", "new_boy_pose_20", "Keep the pose relaxed and natural"),
    Pose("Mirror selfie 1", "Girls", "new_girl_pose_01", "Keep the pose relaxed and natural"),
    Pose("Side profile 2", "Girls", "new_girl_pose_02", "Keep the pose relaxed and natural"),
    Pose("Soft portrait 3", "Girls", "new_girl_pose_03", "Keep the pose relaxed and natural"),
    Pose("Cozy fit 4", "Girls", "new_girl_pose_04", "Keep the pose relaxed and natural"),
    Pose("Black outfit 5", "Girls", "new_girl_pose_05", "Keep the pose relaxed and natural"),
    Pose("Light layers 6", "Girls", "new_girl_pose_06", "Keep the pose relaxed and natural"),
    Pose("Back view 7", "Girls", "new_girl_pose_07", "Keep the pose relaxed and natural"),
    Pose("Candid pose 8", "Girls", "new_girl_pose_08", "Keep the pose relaxed and natural"),
    Pose("Headphones 9", "Girls", "new_girl_pose_09", "Keep the pose relaxed and natural"),
    Pose("Seated look 10", "Girls", "new_girl_pose_10", "Keep the pose relaxed and natural"),
    Pose("Relaxed seat 11", "Girls", "new_girl_pose_11", "Keep the pose relaxed and natural"),
    Pose("Side glance 12", "Girls", "new_girl_pose_12", "Keep the pose relaxed and natural"),
    Pose("White outfit 13", "Girls", "new_girl_pose_13", "Keep the pose relaxed and natural"),
    Pose("Urban pose 14", "Girls", "new_girl_pose_14", "Keep the pose relaxed and natural"),
    Pose("Mirror frame 15", "Girls", "new_girl_pose_15", "Keep the pose relaxed and natural"),
    Pose("Casual stance 16", "Girls", "new_girl_pose_16", "Keep the pose relaxed and natural"),
    Pose("Seated portrait 17", "Girls", "new_girl_pose_17", "Keep the pose relaxed and natural"),
    Pose("Over shoulder 18", "Girls", "new_girl_pose_18", "Keep the pose relaxed and natural"),
    Pose("Soft smile 19", "Girls", "new_girl_pose_19", "Keep the pose relaxed and natural"),
    Pose("Traditional style 20", "Girls", "new_girl_pose_20", "Keep the pose relaxed and natural"),
    Pose("Black kurta stance 1", "Boys", "new_pak_boy_pose_01", "Stand comfortably and let the outfit frame the pose"),
    Pose("White shalwar kameez 2", "Boys", "new_pak_boy_pose_02", "Stand comfortably and let the outfit frame the pose"),
    Pose("Navy traditional 3", "Boys", "new_pak_boy_pose_03", "Stand comfortably and let the outfit frame the pose"),
    Pose("Seated kurta 4", "Boys", "new_pak_boy_pose_04", "Stand comfortably and let the outfit frame the pose"),
    Pose("Cream outfit 5", "Boys", "new_pak_boy_pose_05", "Stand comfortably and let the outfit frame the pose"),
    Pose("Olive kurta 6", "Boys", "new_pak_boy_pose_06", "Stand comfortably and let the outfit frame the pose"),
    Pose("Classic black kurta 7", "Boys", "new_pak_boy_pose_07", "Stand comfortably and let the outfit frame the pose"),
    Pose("White seated pose 8", "Boys", "new_pak_boy_pose_08", "Stand comfortably and let the outfit frame the pose"),
    Pose("Maroon traditional 1", "Girls", "new_pak_girl_pose_01", "Keep the dupatta and outfit naturally arranged"),
    Pose("Navy embroidered 2", "Girls", "new_pak_girl_pose_02", "Keep the dupatta and outfit naturally arranged")
)

@Composable
fun PoseMeApp() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasPermission by remember { mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) }
    var selectedGroup by remember { mutableStateOf("Boys") }
    var selectedStyle by remember { mutableStateOf("All") }
    var selectedPose by remember { mutableStateOf(poses.first()) }
    var opacity by remember { mutableFloatStateOf(0.42f) }
    var overlayVisible by remember { mutableStateOf(true) }
    var frontCamera by remember { mutableStateOf(false) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var previewView by remember { mutableStateOf<PreviewView?>(null) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { hasPermission = it }

    LaunchedEffect(Unit) { if (!hasPermission) permissionLauncher.launch(Manifest.permission.CAMERA) }

    MaterialTheme(colorScheme = darkColorScheme(background = Ink, surface = Panel, primary = Violet)) {
        Column(Modifier.fillMaxSize().background(Ink).statusBarsPadding().navigationBarsPadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("MePose", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-1).sp)
                    Text("FIND YOUR POSE. FRAME YOUR SHOT.", color = Muted, fontSize = 9.sp, letterSpacing = 1.5.sp)
                }
                Text("OFFLINE", color = Violet, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.border(1.dp, Violet.copy(alpha = .45f), CircleShape).padding(horizontal = 12.dp, vertical = 7.dp))
            }

            Box(Modifier.weight(2.15f).fillMaxWidth().padding(horizontal = 12.dp).clip(RoundedCornerShape(26.dp)).background(Color(0xFF22212A))) {
                if (hasPermission) {
                    AndroidView(factory = { ctx ->
                        PreviewView(ctx).apply {
                            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                            scaleType = PreviewView.ScaleType.FILL_CENTER
                            previewView = this
                            val providerFuture = ProcessCameraProvider.getInstance(ctx)
                            providerFuture.addListener({
                                val provider = providerFuture.get()
                                val preview = Preview.Builder().build().also { it.setSurfaceProvider(surfaceProvider) }
                                val capture = ImageCapture.Builder().setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY).build()
                                imageCapture = capture
                                try {
                                    provider.unbindAll()
                                    provider.bindToLifecycle(lifecycleOwner, if (frontCamera) CameraSelector.DEFAULT_FRONT_CAMERA else CameraSelector.DEFAULT_BACK_CAMERA, preview, capture)
                                } catch (_: Exception) { Toast.makeText(ctx, "Camera unavailable", Toast.LENGTH_SHORT).show() }
                            }, ContextCompat.getMainExecutor(ctx))
                        }
                    }, modifier = Modifier.fillMaxSize(), update = {})
                    if (overlayVisible) {
                        PoseGuide(selectedPose = selectedPose, alpha = opacity, context = context, modifier = Modifier.align(Alignment.Center))
                    }
                    Column(Modifier.align(Alignment.TopStart).padding(14.dp)) {
                        Text("LIVE PREVIEW", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp, modifier = Modifier.background(Color.Black.copy(.45f), RoundedCornerShape(30.dp)).padding(horizontal = 10.dp, vertical = 7.dp))
                    }
                    Text(selectedPose.note, color = Color.White, fontSize = 11.sp, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 14.dp).background(Color.Black.copy(.55f), RoundedCornerShape(30.dp)).padding(horizontal = 13.dp, vertical = 8.dp))
                } else {
                    Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Camera permission needed", color = Color.White, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) { Text("Enable camera") }
                    }
                }
            }

            Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("POSE LIBRARY", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp, modifier = Modifier.weight(1f))
                    TextButton(onClick = { overlayVisible = !overlayVisible }) { Text(if (overlayVisible) "Hide guide" else "Show guide", color = Violet, fontSize = 12.sp) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 8.dp)) {
                    listOf("Boys", "Girls", "All").forEach { group ->
                        val active = selectedGroup == group
                        Box(Modifier.clip(CircleShape).background(if (active) Violet else Panel).clickable {
                            selectedGroup = group
                            poses.firstOrNull { (it.group == group || group == "All") && (it.style == selectedStyle || selectedStyle == "All") }?.let { selectedPose = it }
                        }.padding(horizontal = 17.dp, vertical = 9.dp)) {
                            Text(group, color = if (active) Ink else Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 10.dp)) {
                    listOf("All", "Aesthetic", "Traditional").forEach { style ->
                        val active = selectedStyle == style
                        Box(Modifier.clip(CircleShape).background(if (active) Violet else Panel).clickable {
                            selectedStyle = style
                            poses.firstOrNull { (it.group == selectedGroup || selectedGroup == "All") && (it.style == style || style == "All") }?.let { selectedPose = it }
                        }.padding(horizontal = 14.dp, vertical = 8.dp)) {
                            Text(style, color = if (active) Ink else Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                val visiblePoses = poses.filter {
                    (it.group == selectedGroup || selectedGroup == "All") &&
                    (it.style == selectedStyle || selectedStyle == "All")
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    items(visiblePoses) { pose ->
                        val active = pose == selectedPose
                        Column(Modifier.width(94.dp).clip(RoundedCornerShape(16.dp)).background(if (active) Color(0xFF30283F) else Panel).border(if (active) 1.dp else 0.dp, Violet, RoundedCornerShape(16.dp)).clickable { selectedPose = pose }.padding(10.dp)) {
                            val thumbId = remember(pose.asset) { context.resources.getIdentifier(pose.asset, "drawable", context.packageName) }
                            Box(Modifier.fillMaxWidth().height(76.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFF292633)), contentAlignment = Alignment.Center) {
                                if (thumbId != 0) Image(painter = painterResource(thumbId), contentDescription = pose.name, modifier = Modifier.fillMaxSize().padding(3.dp), contentScale = ContentScale.Fit)
                            }
                            Spacer(Modifier.height(7.dp))
                            Text(pose.name, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            Text("${pose.group} • ${pose.style}", color = Muted, fontSize = 8.sp)
                        }
                    }
                }
                Spacer(Modifier.height(9.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("OVERLAY", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Slider(value = opacity, onValueChange = { opacity = it }, modifier = Modifier.weight(1f).padding(horizontal = 12.dp), colors = SliderDefaults.colors(thumbColor = Violet, activeTrackColor = Violet))
                    Text("${(opacity * 100).toInt()}%", color = Color.White, fontSize = 10.sp)
                }
                Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    IconButton(onClick = { frontCamera = !frontCamera; previewView?.let { view ->
                        val providerFuture = ProcessCameraProvider.getInstance(context)
                        providerFuture.addListener({
                            val provider = providerFuture.get(); val preview = Preview.Builder().build().also { it.setSurfaceProvider(view.surfaceProvider) }
                            val capture = ImageCapture.Builder().setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY).build(); imageCapture = capture
                            try { provider.unbindAll(); provider.bindToLifecycle(lifecycleOwner, if (frontCamera) CameraSelector.DEFAULT_FRONT_CAMERA else CameraSelector.DEFAULT_BACK_CAMERA, preview, capture) } catch (_: Exception) {}
                        }, ContextCompat.getMainExecutor(context))
                    } }) { Text("↻", color = Color.White, fontSize = 25.sp) }
                    Button(onClick = {
                        val capture = imageCapture
                        if (capture != null) {
                            val name = "MePose_" + SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(System.currentTimeMillis()) + ".jpg"
                            val values = ContentValues().apply { put(MediaStore.MediaColumns.DISPLAY_NAME, name); put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg"); put(MediaStore.Images.Media.RELATIVE_PATH, "DCIM/MePose") }
                            val options = ImageCapture.OutputFileOptions.Builder(context.contentResolver, MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values).build()
                            capture.takePicture(options, ContextCompat.getMainExecutor(context), object : ImageCapture.OnImageSavedCallback {
                                override fun onImageSaved(output: ImageCapture.OutputFileResults) { Toast.makeText(context, "Saved to Pictures/MePose", Toast.LENGTH_SHORT).show() }
                                override fun onError(exception: ImageCaptureException) { Toast.makeText(context, "Couldn't save photo", Toast.LENGTH_SHORT).show() }
                            })
                        }
                    }, shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = Violet), contentPadding = PaddingValues(0.dp), modifier = Modifier.size(66.dp).border(4.dp, Color.White.copy(.18f), CircleShape)) { Box(Modifier.size(52.dp).background(Violet, CircleShape), contentAlignment = Alignment.Center) { Box(Modifier.size(42.dp).border(2.dp, Ink.copy(.8f), CircleShape)) } }
                    IconButton(onClick = { overlayVisible = !overlayVisible }) { Text("◉", color = Color.White, fontSize = 22.sp) }
                }
            }
        }
    }
}

@Composable
private fun PoseGuide(selectedPose: Pose, alpha: Float, context: android.content.Context, modifier: Modifier = Modifier) {
    val imageId = remember(selectedPose.asset) { context.resources.getIdentifier(selectedPose.asset, "drawable", context.packageName) }
    var scale by remember(selectedPose.asset) { mutableFloatStateOf(1f) }
    var panX by remember(selectedPose.asset) { mutableFloatStateOf(0f) }
    var panY by remember(selectedPose.asset) { mutableFloatStateOf(0f) }
    if (imageId != 0) {
        Image(
            painter = painterResource(imageId),
            contentDescription = "Pose reference: ${selectedPose.name}. Pinch to zoom and drag to reposition.",
            modifier = modifier.fillMaxHeight(.92f).width(270.dp)
                .pointerInput(selectedPose.asset) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        scale = (scale * zoom).coerceIn(0.65f, 3.5f)
                        panX += pan.x
                        panY += pan.y
                    }
                }
                .graphicsLayer {
                    this.alpha = alpha
                    scaleX = scale
                    scaleY = scale
                    translationX = panX
                    translationY = panY
                },
            contentScale = ContentScale.Fit
        )
    }
}

package com.example.hydrotrack.presentation.home

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.hydrotrack.presentation.viewmodel.WaterTrackerViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID

data class WaterDropAnim(val id: String, val amount: Int)

@Composable
fun HomeScreen(viewModel: WaterTrackerViewModel) {
    val consumedWater by viewModel.consumedWaterMl.collectAsState()
    val dailyGoal by viewModel.dailyGoalMl.collectAsState()
    val notificationsEnabled by viewModel.notificationsEnabled.collectAsState()
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            viewModel.toggleNotifications(true)
        }
    }

    val progress = if (dailyGoal > 0) {
        (consumedWater.toFloat() / dailyGoal.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
        label = "progressAnimation"
    )

    // Improved Premium UI Colors
    val primaryBlue = Color(0xFF1E88E5)
    val lightBlue = Color(0xFFE3F2FD)
    val textDark = Color(0xFF0D47A1)
    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(Color(0xFFF4F9FF), Color(0xFFFFFFFF))
    )

    // State for Floating Water Drops
    val waterDrops = remember { mutableStateListOf<WaterDropAnim>() }

    fun handleAddWater(amount: Int) {
        viewModel.addWater(amount)
        waterDrops.add(WaterDropAnim(UUID.randomUUID().toString(), amount))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundGradient)
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Header Section
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "HydroTrack",
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color = textDark
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Reminders", color = primaryBlue, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Switch(
                    checked = notificationsEnabled,
                    onCheckedChange = { enable ->
                        if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                viewModel.toggleNotifications(true)
                            }
                        } else {
                            viewModel.toggleNotifications(enable)
                        }
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = primaryBlue, 
                        checkedTrackColor = lightBlue,
                        uncheckedThumbColor = Color.LightGray,
                        uncheckedTrackColor = Color.White
                    )
                )
            }
        }

        // Center Content (Circle Progress + Floating Drop Animation)
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.weight(1f)
        ) {
            // Main Progress Circle
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(340.dp)
            ) {
                Canvas(modifier = Modifier.size(280.dp)) {
                    // Background Track
                    drawArc(
                        color = lightBlue,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 28.dp.toPx(), cap = StrokeCap.Round)
                    )
                    // Animated Fill
                    drawArc(
                        color = primaryBlue,
                        startAngle = -90f,
                        sweepAngle = animatedProgress * 360f,
                        useCenter = false,
                        style = Stroke(width = 28.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                
                // Inner Circle Content
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Consumed",
                        fontSize = 16.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "$consumedWater",
                        fontSize = 56.sp,
                        fontWeight = FontWeight.Black,
                        color = textDark
                    )
                    Text(
                        text = "out of $dailyGoal ml",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = primaryBlue.copy(alpha = 0.8f)
                    )
                }
            }

            // Render Floating Water Drops
            waterDrops.forEach { drop ->
                key(drop.id) {
                    val offsetY = remember { Animatable(0f) }
                    val alpha = remember { Animatable(1f) }

                    LaunchedEffect(Unit) {
                        launch {
                            offsetY.animateTo(
                                targetValue = -160f,
                                animationSpec = tween(900, easing = FastOutSlowInEasing)
                            )
                        }
                        launch {
                            delay(500)
                            alpha.animateTo(
                                targetValue = 0f,
                                animationSpec = tween(400, easing = LinearEasing)
                            )
                            waterDrops.remove(drop)
                        }
                    }

                    Text(
                        text = "+${drop.amount}ml 💧",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryBlue.copy(alpha = alpha.value),
                        modifier = Modifier.offset(y = offsetY.value.dp)
                    )
                }
            }
        }

        // Bottom Action Buttons
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Quick Log",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = textDark,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                AnimatedWaterButton(
                    amount = "+ 250 ml",
                    containerColor = lightBlue,
                    textColor = textDark,
                    onClick = { handleAddWater(250) }
                )
                AnimatedWaterButton(
                    amount = "+ 500 ml",
                    containerColor = primaryBlue,
                    textColor = Color.White,
                    onClick = { handleAddWater(500) }
                )
            }
        }
    }
}

@Composable
fun AnimatedWaterButton(amount: String, containerColor: Color, textColor: Color, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = containerColor),
        shape = RoundedCornerShape(24.dp),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 4.dp,
            pressedElevation = 0.dp
        ),
        modifier = Modifier
            .width(150.dp)
            .height(72.dp)
    ) {
        Text(
            text = amount,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}

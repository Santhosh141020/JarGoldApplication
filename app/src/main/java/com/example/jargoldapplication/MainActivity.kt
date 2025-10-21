package com.example.jargoldapplication

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.toColorInt
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.jargoldapplication.data.model.EducationCardData
import com.example.jargoldapplication.ui.theme.JarGoldApplicationTheme
import com.example.jargoldapplication.ui.viewmodel.OnBoardingViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    val viewModel: OnBoardingViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JarGoldApplicationTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
//                    Greeting(
//                        name = "Android",
//                        modifier = Modifier.padding(innerPadding)
//                    )
                    Sample(viewModel, modifier = Modifier.padding(innerPadding))

                }
            }
        }
    }
}

@Composable
fun Sample(viewModel: OnBoardingViewModel, modifier: Modifier = Modifier) {
    val response = viewModel.jsonString.collectAsStateWithLifecycle()
    Log.d("MainTAG", "String received is ${response.value}")
    val onboardingData = response.value.getOrNull()
    val list = onboardingData?.data?.manualBuyEducationData?.educationCardList ?: listOf()
    val bottomToCenterTranslationInterval =
        onboardingData?.data?.manualBuyEducationData?.bottomToCenterTranslationInterval ?: 1000
    val expandCardStayInterval =
        onboardingData?.data?.manualBuyEducationData?.expandCardStayInterval ?: 1000
    if (response.value.isSuccess) {
        SequentialImageAnimation(
            modifier = modifier,
            list,
            bottomToCenterTranslationInterval,
            expandCardStayInterval
        )
    } else {
        Text("API Failed Try again")
    }

}

@Composable
fun SequentialImageAnimation(
    modifier: Modifier = Modifier,
    educationCardDataList: List<EducationCardData>,
    bottomToCenterTranslationInterval: Long,
    expandCardStayInterval: Long
) {
    if (educationCardDataList.isEmpty()) {
        Log.d("SequentialImageAnimation", "List is empty")
        return
    }

    var imageIndex by remember { mutableStateOf<Int?>(null) }
    var backgroundIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(key1 = educationCardDataList) {
        // Start with a null state
        imageIndex = null
        delay(1000) // Small delay before first animation

        educationCardDataList.indices.forEach { index ->
            backgroundIndex = index // Update background first
            imageIndex = index      // Trigger animation
            delay(expandCardStayInterval) // Wait for the specified duration
            imageIndex = null       // Animate out
            delay(1000) // Wait for exit animation to finish
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .background(Color(educationCardDataList[backgroundIndex].backGroundColor.toColorInt()))
            .drawBehind {
                drawRect(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(educationCardDataList[backgroundIndex].startGradient.toColorInt()),
                            Color(educationCardDataList[backgroundIndex].backGroundColor.toColorInt())
                        )
                    )
                )
            },
    ) {
        HeaderTextWithArrow(educationCardDataList[backgroundIndex].collapsedStateText, {})

        AnimatedContent(
            targetState = imageIndex,
            label = "SequentialImageAnimation",
            transitionSpec = {
                val enter = slideInVertically(
                    animationSpec = tween(durationMillis = bottomToCenterTranslationInterval.toInt())
                ) { fullHeight -> fullHeight }

                val exit = slideOutVertically(
                    animationSpec = tween(durationMillis = 1000)
                ) { fullHeight -> -fullHeight } + shrinkVertically(
                    animationSpec = tween(durationMillis = 1000)
                )


                enter togetherWith exit

            }
        ) { index ->
            if (index != null) {
                AsyncImage(
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .fillMaxHeight(0.5f)
                        .clip(RoundedCornerShape(16.dp))
                        .border(
                            2.dp, Brush.linearGradient(
                                colors = listOf(
                                    Color(educationCardDataList[backgroundIndex].strokeStartColor.toColorInt()),
                                    Color(educationCardDataList[backgroundIndex].strokeEndColor.toColorInt())
                                )
                            ), RoundedCornerShape(16.dp)
                        ),
                    model = educationCardDataList[index].imageUrl,
                    contentDescription = "Animated Image ${index + 1}",
                    contentScale = ContentScale.Crop,

                    )
            } else {
                // Empty box for the null state
                Box(modifier = Modifier.fillMaxSize())
            }
        }
    }

}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    JarGoldApplicationTheme {
        Greeting("Android")
    }
}
@Composable
fun HeaderTextWithArrow(
    text: String = "Buy gold anytime, anywhere",
    onArrowClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = text,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            modifier = Modifier.weight(1f)
        )

        Icon(
            imageVector = Icons.Default.KeyboardArrowDown,
            contentDescription = "Expand",
            tint = Color.White,
            modifier = Modifier
                .size(24.dp)
                .clickable { onArrowClick() }
        )
    }
}

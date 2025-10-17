package com.example.jargoldapplication

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.jargoldapplication.data.model.EducationCardData
import com.example.jargoldapplication.ui.theme.JarGoldApplicationTheme
import com.example.jargoldapplication.ui.viewmodel.OnBoardingViewModel
import kotlinx.coroutines.delay
import androidx.core.graphics.toColorInt

class MainActivity : ComponentActivity() {
    val TAG = "MainActivity"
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


    val currentImageIndex = remember { mutableIntStateOf(0) }
    val isExpandVisible = remember { mutableStateOf(false) }
    val backgroundColor = remember { mutableStateOf("#000FFF") }

    LaunchedEffect(key1 = educationCardDataList) {
        delay(100)
        educationCardDataList.indices.forEach { index ->
            currentImageIndex.intValue = index
            backgroundColor.value = educationCardDataList[index].backGroundColor
            isExpandVisible.value = true
            delay(expandCardStayInterval)

            isExpandVisible.value = false
            delay(1000)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .background(Color(backgroundColor.value.toColorInt())),
        contentAlignment = Alignment.Center

    ) {
        AnimatedVisibility(
            visible = isExpandVisible.value,
            enter = slideInVertically(
                animationSpec = tween(durationMillis = bottomToCenterTranslationInterval.toInt())
            ) { fullHeight ->
                fullHeight
            },
            exit = slideOutVertically(
                animationSpec = tween(durationMillis = 1000)
            ) { fullHeight ->
                -fullHeight
            } + shrinkVertically(
                animationSpec = tween(durationMillis = 1000)
            )

        ) {
            AsyncImage(
                model = educationCardDataList[currentImageIndex.intValue].imageUrl, // Pass the URL string
                contentDescription = "Animated Image ${currentImageIndex.intValue + 1}",
                contentScale = ContentScale.Crop, // Or ContentScale.Fit
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .fillMaxHeight(0.5f)

            )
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
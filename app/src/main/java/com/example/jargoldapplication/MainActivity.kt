package com.example.jargoldapplication

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.graphics.graphicsLayer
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
import com.example.jargoldapplication.data.model.SaveButtonData
import com.example.jargoldapplication.ui.theme.JarGoldApplicationTheme
import com.example.jargoldapplication.ui.viewmodel.OnBoardingViewModel
import kotlinx.coroutines.delay
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavHostController
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    val viewModel: OnBoardingViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JarGoldApplicationTheme {
                val navController = rememberNavController()
                AppNavHost(navController = navController, viewModel = viewModel)
            }
        }
    }
}

private const val ROUTE_SCREEN_A = "screen_a"
private const val ROUTE_SCREEN_B = "screen_b"

@Composable
fun AppNavHost(navController: NavHostController, viewModel: OnBoardingViewModel) {
    NavHost(navController = navController, startDestination = ROUTE_SCREEN_A) {
        composable(ROUTE_SCREEN_A) {
            ScreenA(viewModel = viewModel, onCompleteNavigate = {
                navController.navigate(ROUTE_SCREEN_B)
            })
        }
        composable(ROUTE_SCREEN_B) {
            ScreenB(onBack = { navController.popBackStack() })
        }
    }
}

@Composable
fun ScreenA(viewModel: OnBoardingViewModel, onCompleteNavigate: () -> Unit, modifier: Modifier = Modifier) {
    val response = viewModel.jsonString.collectAsStateWithLifecycle()
    Log.d("MainTAG", "String received is ${response.value}")
    val onboardingData = response.value.getOrNull()
    val list = onboardingData?.data?.manualBuyEducationData?.educationCardList ?: listOf()
    val bottomToCenterTranslationInterval =
        onboardingData?.data?.manualBuyEducationData?.bottomToCenterTranslationInterval ?: 1000
    val expandCardStayInterval =
        onboardingData?.data?.manualBuyEducationData?.expandCardStayInterval ?: 1000
    val collapseCardTiltInterval =
        onboardingData?.data?.manualBuyEducationData?.collapseCardTiltInterval ?: 1000
    val saveButtonData: SaveButtonData = onboardingData?.data?.manualBuyEducationData?.saveButtonData ?: SaveButtonData()

    Scaffold() { innerPadding ->
        if (response.value.isSuccess) {
            SequentialImageAnimation(
                educationCardDataList = list,
                bottomToCenterTranslationInterval = bottomToCenterTranslationInterval,
                expandCardStayInterval = expandCardStayInterval,
                collapseCardTiltInterval = collapseCardTiltInterval,
                saveButtonData = saveButtonData,
                onCompleted = onCompleteNavigate,
                modifier = modifier.padding(innerPadding)
            )
        } else {
            Text("API Failed Try again", modifier = Modifier.padding(innerPadding))
        }
    }
}

@Composable
fun SequentialImageAnimation(
    educationCardDataList: List<EducationCardData>,
    bottomToCenterTranslationInterval: Long,
    expandCardStayInterval: Long,
    collapseCardTiltInterval: Long,
    saveButtonData: SaveButtonData,
    onCompleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (educationCardDataList.isEmpty()) {
        Log.d("SequentialImageAnimation", "List is empty")
        return
    }

    var imageIndex by remember { mutableStateOf<Int?>(null) }
    var backgroundIndex by remember { mutableIntStateOf(0) }
    var showStart by remember { mutableStateOf(true) }
    var showSave by remember { mutableStateOf(false) }
    val tilt = remember { Animatable(0f) }
    val collapseScale = remember { Animatable(1f) }
    var lastCollapsedIndex by remember { mutableStateOf(-1) }
    var currentCollapsingIndex by remember { mutableStateOf<Int?>(null) }
    var isImageCollapsing by remember { mutableStateOf(false) }
    var expandedFromCollapsed by remember { mutableStateOf<Int?>(null) }
    var tutorialCompleted by remember { mutableStateOf(false) }
    var expandedCardIndex by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(key1 = educationCardDataList) {
        if (!tutorialCompleted) {
            showStart = true
            imageIndex = null
            lastCollapsedIndex = -1
            currentCollapsingIndex = null
            delay(1000)
            showStart = false

            educationCardDataList.indices.forEach { index ->
                backgroundIndex = index
                // Expand phase: slide in from bottom and stay
                imageIndex = index
                delay(expandCardStayInterval)

                // Start image collapse phase: hide image, show collapsing card at bottom of list
                isImageCollapsing = true
                currentCollapsingIndex = index
                tilt.snapTo(0f)
                collapseScale.snapTo(0.9f)
                // Animate tilt and scale in parallel
                val tiltJob = launch {
                    tilt.animateTo(
                        targetValue = 6f,
                        animationSpec = tween(durationMillis = collapseCardTiltInterval.toInt(), easing = EaseInOut)
                    )
                    tilt.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(durationMillis = (collapseCardTiltInterval * 3 / 5).toInt(), easing = EaseInOut)
                    )
                }
                val scaleJob = launch {
                    collapseScale.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = collapseCardTiltInterval.toInt(), easing = EaseInOut)
                    )
                }
                tiltJob.join(); scaleJob.join()

                lastCollapsedIndex = index
                currentCollapsingIndex = null
                isImageCollapsing = false
                imageIndex = null
                delay(200)
            }
            showSave = true
            tutorialCompleted = true
        } else {
            // Tutorial completed, just show all collapsed cards
            lastCollapsedIndex = educationCardDataList.size - 1
            showSave = true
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
        if (showStart) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Start tutorial", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }

        //HeaderTextWithArrow(educationCardDataList[backgroundIndex].collapsedStateText, {})

        // Main content column
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(start = 16.dp, end = 16.dp, top = 48.dp)
        ) {
            // Collapsed list
            if (lastCollapsedIndex >= 0) {
                for (i in 0..lastCollapsedIndex) {
                    CollapsedCard(
                        data = educationCardDataList[i],
                        tiltDegrees = 0f,
                        isExpanded = expandedCardIndex == i,
                        onExpand = { 
                            expandedCardIndex = if (expandedCardIndex == i) null else i
                        },
                        currentBackgroundGradient = Pair(
                            educationCardDataList[backgroundIndex].startGradient,
                            educationCardDataList[backgroundIndex].endGradient
                        ),
                        currentBorderGradient = Pair(
                            educationCardDataList[backgroundIndex].strokeStartColor,
                            educationCardDataList[backgroundIndex].strokeEndColor
                        ),
                        modifier = Modifier
                            .padding(bottom = 8.dp)
                    )
                }
            }
            // Current collapsing item with tilt and scale at the BOTTOM of the list
            currentCollapsingIndex?.let { idx ->
                CollapsedCard(
                    data = educationCardDataList[idx],
                    tiltDegrees = tilt.value,
                    isExpanded = expandedCardIndex == idx,
                    onExpand = { 
                        expandedCardIndex = if (expandedCardIndex == idx) null else idx
                    },
                    currentBackgroundGradient = Pair(
                        educationCardDataList[backgroundIndex].startGradient,
                        educationCardDataList[backgroundIndex].endGradient
                    ),
                    currentBorderGradient = Pair(
                        educationCardDataList[backgroundIndex].strokeStartColor,
                        educationCardDataList[backgroundIndex].strokeEndColor
                    ),
                    modifier = Modifier
                        .padding(bottom = 8.dp)
                        .graphicsLayer { scaleX = collapseScale.value; scaleY = collapseScale.value }
                )
            }

            // Animation content - positioned directly below the collapsed list
            AnimatedContent(
                targetState = Triple(imageIndex, isImageCollapsing, expandedFromCollapsed),
                label = "SequentialImageAnimation",
                transitionSpec = {
                    val enter = slideInVertically(
                        animationSpec = tween(durationMillis = bottomToCenterTranslationInterval.toInt())
                    ) { fullHeight -> fullHeight }
                    val exit = if (isImageCollapsing) {
                        fadeOut(animationSpec = tween(durationMillis = 200))
                    } else {
                        fadeOut(animationSpec = tween(durationMillis = 200))
                    }
                    enter togetherWith exit
                }
            ) { (index, collapsing, expanded) ->
                val displayIndex = expanded ?: index
                if (displayIndex != null && !collapsing) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color(educationCardDataList[backgroundIndex].startGradient.toColorInt()),
                                        Color(educationCardDataList[backgroundIndex].endGradient.toColorInt())
                                    )
                                )
                            )
                            .border(
                                2.dp, Brush.linearGradient(
                                    colors = listOf(
                                        Color(educationCardDataList[backgroundIndex].strokeStartColor.toColorInt()),
                                        Color(educationCardDataList[backgroundIndex].strokeEndColor.toColorInt())
                                    )
                                ), RoundedCornerShape(16.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            AsyncImage(
                                modifier = Modifier
                                    .height(400.dp)
                                    .padding(10.dp)
                                    .clip(RoundedCornerShape(16.dp)),
                                model = educationCardDataList[displayIndex].imageUrl,
                                contentDescription = "Animated Image ${displayIndex + 1}",
                                contentScale = ContentScale.Crop,
                            )
                            Text(
                                modifier = Modifier.padding(0.dp, 0.dp, 0.dp,10.dp),
                                text = educationCardDataList[displayIndex].expandStateText,
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        if (showSave) {
            Column(
                modifier = Modifier.align(Alignment.BottomCenter),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = onCompleted,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(saveButtonData.backgroundColor.toColorInt()),
                        contentColor = Color(saveButtonData.textColor.toColorInt())
                    ),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text(saveButtonData.text)
                }
            }
        }
    }
}

@Composable
fun CollapsedCard(
    data: EducationCardData,
    tiltDegrees: Float,
    isExpanded: Boolean = false,
    onExpand: () -> Unit,
    currentBackgroundGradient: Pair<String, String>,
    currentBorderGradient : Pair<String, String>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        if (!isExpanded) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(currentBackgroundGradient.first.toColorInt()),
                                Color(currentBackgroundGradient.second.toColorInt())
                            )
                        )
                    )
                    .border(
                        2.dp, Brush.linearGradient(
                            colors = listOf(
                                Color(currentBorderGradient.first.toColorInt()),
                                Color(currentBorderGradient.second.toColorInt())
                            )
                        ), RoundedCornerShape(16.dp)
                    )
                    .padding(10.dp)
                    .graphicsLayer { rotationZ = tiltDegrees }
                    .clickable { onExpand() },
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = data.imageUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .border(
                            1.dp, Brush.linearGradient(
                                colors = listOf(
                                    Color(data.strokeStartColor.toColorInt()),
                                    Color(data.strokeEndColor.toColorInt())
                                )
                            ), CircleShape
                        )
                )
                Text(
                    text = data.collapsedStateText,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .padding(start = 12.dp)
                        .weight(1f)
                )
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Expand",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        
        if (isExpanded) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(currentBackgroundGradient.first.toColorInt()),
                                Color(currentBackgroundGradient.second.toColorInt())
                            )
                        )
                    )
                    .border(
                        2.dp, Brush.linearGradient(
                            colors = listOf(
                                Color(currentBorderGradient.first.toColorInt()),
                                Color(currentBorderGradient.second.toColorInt())
                            )
                        ), RoundedCornerShape(16.dp)
                    )
                    .clickable { onExpand() },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    AsyncImage(
                        modifier = Modifier
                            .height(300.dp)
                            .padding(10.dp)
                            .clip(RoundedCornerShape(16.dp)),
                        model = data.imageUrl,
                        contentDescription = "Expanded Image",
                        contentScale = ContentScale.Crop,
                    )
                    Text(
                        text = data.expandStateText,
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(bottom = 10.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenB(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                modifier = Modifier.background(Color.DarkGray),
                title = { Text(text = "Landing Page") },
                navigationIcon = {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .clickable { onBack() }
                    )
                }
            )
        }
    ) { inner ->
        Box(modifier = Modifier
            .padding(inner)
            .background(Color.DarkGray)
            .fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Landing Page")
        }
    }
}

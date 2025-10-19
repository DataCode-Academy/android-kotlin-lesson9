package com.example.androidkotlinlesson9

import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlin.math.sqrt

@Composable
fun SideEffectsAndPerformanceLesson(modifier: Modifier = Modifier) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(modifier = modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("LaunchedEffect") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("DisposableEffect") }
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("derivedStateOf") }
            )
            Tab(
                selected = selectedTab == 3,
                onClick = { selectedTab = 3 },
                text = { Text("snapshotFlow") }
            )
            Tab(
                selected = selectedTab == 4,
                onClick = { selectedTab = 4 },
                text = { Text("Performance") }
            )
        }

        when (selectedTab) {
            0 -> LaunchedEffectDemo()
            1 -> DisposableEffectDemo()
            2 -> DerivedStateOfDemo()
            3 -> SnapshotFlowDemo()
            4 -> PerformanceDemo()
        }
    }
}

// Demo 1: LaunchedEffect
@Composable
fun LaunchedEffectDemo() {
    var timerValue by remember { mutableIntStateOf(0) }
    var key by remember { mutableStateOf("A") }
    var isTimerRunning by remember { mutableStateOf(true) }

    // LaunchedEffect with key - restarts when key changes
    LaunchedEffect(key) {
        Log.d("LaunchedEffect", "Started with key: $key")
        timerValue = 0
        while (isTimerRunning) {
            delay(1000)
            timerValue++
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "LaunchedEffect Demo",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "What is LaunchedEffect?",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "• Launches a coroutine in the composition scope\n" +
                        "• Cancels when composition exits\n" +
                        "• Restarts when keys change\n" +
                        "• Use for: API calls, timers, animations",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Timer with Key: $key",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        "Time: $timerValue seconds",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Timer resets when key changes!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { key = "A" },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Key A")
                }
                Button(
                    onClick = { key = "B" },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Key B")
                }
                Button(
                    onClick = { key = "C" },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Key C")
                }
            }
        }

        item {
            Button(
                onClick = { isTimerRunning = !isTimerRunning },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isTimerRunning) "Pause Timer" else "Resume Timer")
            }
        }
    }
}

// Demo 2: DisposableEffect
@Composable
fun DisposableEffectDemo() {
    var showObserver by remember { mutableStateOf(true) }
    var lifecycleEvents by remember { mutableStateOf(listOf<String>()) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "DisposableEffect Demo",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "What is DisposableEffect?",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "• Side effect that requires cleanup\n" +
                        "• onDispose{} is called when effect leaves composition\n" +
                        "• Restarts when keys change\n" +
                        "• Use for: Listeners, observers, resources",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        item {
            Button(
                onClick = { showObserver = !showObserver },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (showObserver) "Remove Lifecycle Observer" else "Add Lifecycle Observer")
            }
        }

        item {
            AnimatedVisibility(visible = showObserver) {
                LifecycleObserverComposable { event ->
                    lifecycleEvents = lifecycleEvents + "Event: $event at ${System.currentTimeMillis() % 10000}"
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Lifecycle Events Log:",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (lifecycleEvents.isEmpty()) {
                        Text(
                            "No events yet. Toggle the observer to see events.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    } else {
                        lifecycleEvents.takeLast(10).forEach { event ->
                            Text(
                                "• $event",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }

        item {
            Button(
                onClick = { lifecycleEvents = emptyList() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Clear Log")
            }
        }
    }
}

@Composable
fun LifecycleObserverComposable(onEvent: (Lifecycle.Event) -> Unit) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            onEvent(event)
            Log.d("DisposableEffect", "Lifecycle event: $event")
        }
        lifecycle.addObserver(observer)
        Log.d("DisposableEffect", "Observer added")

        onDispose {
            lifecycle.removeObserver(observer)
            Log.d("DisposableEffect", "Observer removed (cleanup)")
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
    ) {
        Text(
            "✓ Lifecycle Observer Active",
            modifier = Modifier.padding(16.dp),
            style = MaterialTheme.typography.titleMedium
        )
    }
}

// Demo 3: derivedStateOf
@Composable
fun DerivedStateOfDemo() {
    var firstName by remember { mutableStateOf("John") }
    var lastName by remember { mutableStateOf("Doe") }
    var age by remember { mutableIntStateOf(25) }

    // With derivedStateOf - only recomposes when the derived value changes
    val fullName by remember { derivedStateOf { "$firstName $lastName" } }
    val isAdult by remember { derivedStateOf { age >= 18 } }
    val ageCategory by remember {
        derivedStateOf {
            when {
                age < 13 -> "Child"
                age < 20 -> "Teenager"
                age < 60 -> "Adult"
                else -> "Senior"
            }
        }
    }

    var recompositionCount by remember { mutableIntStateOf(0) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "derivedStateOf Demo",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "What is derivedStateOf?",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "• Optimizes derived calculations\n" +
                        "• Only triggers recomposition when result changes\n" +
                        "• Not when source states change\n" +
                        "• Use for: Computed properties, expensive calculations",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = firstName,
                onValueChange = { firstName = it },
                label = { Text("First Name") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = lastName,
                onValueChange = { lastName = it },
                label = { Text("Last Name") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Age: $age", modifier = Modifier.weight(1f))
                Button(onClick = { if (age > 0) age-- }) {
                    Text("-")
                }
                Button(onClick = { if (age < 120) age++ }) {
                    Text("+")
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Derived Values:",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    DerivedValueDisplay(fullName, isAdult, ageCategory) {
                        recompositionCount++
                    }
                    Text(
                        "This card recomposed: $recompositionCount times",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }
    }
}

@Composable
fun DerivedValueDisplay(
    fullName: String,
    isAdult: Boolean,
    ageCategory: String,
    onRecompose: () -> Unit
) {
    SideEffect {
        onRecompose()
    }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("• Full Name: $fullName")
        Text("• Is Adult: ${if (isAdult) "Yes" else "No"}")
        Text("• Category: $ageCategory")
    }
}

// Demo 4: snapshotFlow
@Composable
fun SnapshotFlowDemo() {
    val listState = rememberLazyListState()
    var scrollEvents by remember { mutableStateOf(listOf<String>()) }
    var isAtTop by remember { mutableStateOf(true) }
    val coroutineScope = rememberCoroutineScope()

    // snapshotFlow converts State to Flow
    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemIndex }
            .distinctUntilChanged()
            .collect { index ->
                isAtTop = index == 0
                scrollEvents = scrollEvents + "Scrolled to item: $index"
                Log.d("snapshotFlow", "First visible item: $index")
            }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    "snapshotFlow Demo",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "What is snapshotFlow?",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "• Converts Compose State to Flow\n" +
                            "• Emits when state changes\n" +
                            "• Can use Flow operators (map, filter, etc.)\n" +
                            "• Use for: Analytics, scroll tracking, complex state logic",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Scroll Status:",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text("• At Top: ${if (isAtTop) "Yes ✓" else "No"}")
                        Text("• Current Item: ${listState.firstVisibleItemIndex}")
                        Text("• Offset: ${listState.firstVisibleItemScrollOffset}px")
                    }
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Recent Scroll Events:",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        scrollEvents.takeLast(5).forEach { event ->
                            Text("• $event", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            items(50) { index ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (index % 2 == 0)
                            MaterialTheme.colorScheme.surfaceVariant
                        else
                            MaterialTheme.colorScheme.surface
                    )
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Item #$index",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = !isAtTop,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            FloatingActionButton(
                onClick = {
                    coroutineScope.launch {
                        listState.animateScrollToItem(0)
                    }
                }
            ) {
                Text("↑", style = MaterialTheme.typography.headlineMedium)
            }
        }
    }
}

// Demo 5: Performance & Avoiding Recomposition
@Composable
fun PerformanceDemo() {
    var counter by remember { mutableIntStateOf(0) }
    var heavyComputationInput by remember { mutableIntStateOf(100) }
    var recompositionCounts by remember { mutableStateOf(mapOf<String, Int>()) }

    // Bad: Recalculates every recomposition
    val badCalculation = expensiveCalculation(heavyComputationInput)

    // Good: Only recalculates when input changes
    val goodCalculation = remember(heavyComputationInput) {
        expensiveCalculation(heavyComputationInput)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "Performance Optimization",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Optimization Techniques:",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "• Use remember{} for expensive calculations\n" +
                        "• Use derivedStateOf{} for derived values\n" +
                        "• Pass stable parameters\n" +
                        "• Use keys in remember\n" +
                        "• Avoid lambda allocations in loops",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Trigger Recomposition:",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Counter: $counter", style = MaterialTheme.typography.bodyLarge)
                    Button(
                        onClick = { counter++ },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Increment (Causes Recomposition)")
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Input: $heavyComputationInput", modifier = Modifier.weight(1f))
                Button(onClick = { if (heavyComputationInput > 10) heavyComputationInput -= 10 }) {
                    Text("-")
                }
                Button(onClick = { if (heavyComputationInput < 1000) heavyComputationInput += 10 }) {
                    Text("+")
                }
            }
        }

        item {
            PerformanceCard(
                title = "❌ Bad: No Optimization",
                result = badCalculation,
                explanation = "Recalculates on EVERY recomposition",
                color = MaterialTheme.colorScheme.errorContainer,
                id = "bad"
            ) { id, count ->
                recompositionCounts = recompositionCounts + (id to count)
            }
        }

        item {
            PerformanceCard(
                title = "✓ Good: remember with key",
                result = goodCalculation,
                explanation = "Only recalculates when input changes",
                color = MaterialTheme.colorScheme.secondaryContainer,
                id = "good"
            ) { id, count ->
                recompositionCounts = recompositionCounts + (id to count)
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Recomposition Summary:",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    recompositionCounts.forEach { (id, count) ->
                        Text("• $id: $count times")
                    }
                    Text(
                        "\nClick increment to see the difference!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }
    }
}

@Composable
fun PerformanceCard(
    title: String,
    result: Double,
    explanation: String,
    color: Color,
    id: String,
    onRecompose: (String, Int) -> Unit
) {
    var localCount by remember { mutableIntStateOf(0) }

    SideEffect {
        localCount++
        onRecompose(id, localCount)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = color)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text("Result: ${String.format("%.2f", result)}")
            Text(
                explanation,
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                "Recomposed: $localCount times",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

fun expensiveCalculation(input: Int): Double {
    var result = 0.0
    repeat(1000) {
        result += sqrt(input.toDouble() * it)
    }
    return result
}

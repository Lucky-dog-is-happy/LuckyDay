package com.example.epcalendar.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.epcalendar.ui.theme.Green40
import com.example.epcalendar.ui.theme.Orange40
import com.example.epcalendar.ui.theme.Red40
import com.example.epcalendar.viewmodel.LearningViewModel
import java.time.LocalDate
import java.time.YearMonth
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut

enum class DayStatus { NONE, LEARNING, REVIEW, OVERDUE }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    navController: NavController,
    viewModel: LearningViewModel = hiltViewModel()
) {
    val currentDate by viewModel.currentDate.collectAsState()
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var showDetail by remember { mutableStateOf(false) }

    val today = LocalDate.now()
    val yearMonth = YearMonth.from(currentDate)
    val totalDays = yearMonth.lengthOfMonth()

    // 预加载相邻月份数据
    LaunchedEffect(currentDate) {
        viewModel.preloadAdjacentMonths(currentDate)
    }

    // 只收集 2 个 Flow
    val monthEntries by viewModel.monthEntries.collectAsState()
    val monthReviews by viewModel.monthReviews.collectAsState()
    val isMonthDataLoading by viewModel.isMonthDataLoading.collectAsState()

    // 纯 Kotlin 计算每天状态 - 即使未完全加载也使用现有数据，避免闪烁
    val dayStatuses = remember(monthEntries, monthReviews, currentDate) {
        (1..totalDays).associateWith { day ->
            val date = yearMonth.atDay(day)
            val hasEntries = monthEntries.any { it.createdAt == date }
            val dayReviews = monthReviews.filter { it.reviewDay == date }
            val hasPending = dayReviews.any { it.status == 0 }
            val hasOverdue = dayReviews.any { it.status == 0 && it.reviewDay.isBefore(today) }
            when {
                hasOverdue -> DayStatus.OVERDUE
                hasPending -> DayStatus.REVIEW
                hasEntries -> DayStatus.LEARNING
                else -> DayStatus.NONE
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("日历") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { _, dragAmount ->
                        if (dragAmount > 50) {
                            viewModel.setCurrentDate(currentDate.minusMonths(1))
                        } else if (dragAmount < -50) {
                            viewModel.setCurrentDate(currentDate.plusMonths(1))
                        }
                    }
                }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    viewModel.setCurrentDate(currentDate.minusMonths(1))
                }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "上个月")
                }

                Text(
                    text = "${currentDate.year}年${currentDate.monthValue}月",
                    style = MaterialTheme.typography.headlineSmall
                )

                IconButton(onClick = {
                    viewModel.setCurrentDate(currentDate.plusMonths(1))
                }) {
                    Icon(Icons.Default.ArrowForward, contentDescription = "下个月")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("一", "二", "三", "四", "五", "六", "日").forEach { day ->
                    Text(
                        text = day,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Box(modifier = Modifier.fillMaxWidth()) {
                if (isMonthDataLoading && monthEntries.isEmpty() && monthReviews.isEmpty()) {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    CalendarGrid(
                        yearMonth = yearMonth,
                        selectedDate = selectedDate,
                        today = today,
                        dayStatuses = dayStatuses,
                        onDateSelected = { date ->
                            selectedDate = date
                            showDetail = true
                        }
                    )
                }
            }
        }
    }

    if (showDetail) {
        AnimatedVisibility(
            visible = showDetail,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            CalendarDetailDialog(
                date = selectedDate,
                onDismiss = { showDetail = false },
                viewModel = viewModel
            )
        }
    }
}

@Composable
fun CalendarGrid(
    yearMonth: YearMonth,
    selectedDate: LocalDate,
    today: LocalDate,
    dayStatuses: Map<Int, DayStatus>,
    onDateSelected: (LocalDate) -> Unit
) {
    val firstDayOfWeek = yearMonth.atDay(1).dayOfWeek.value
    val totalDays = yearMonth.lengthOfMonth()

    LazyVerticalGrid(
        columns = GridCells.Fixed(7),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items(firstDayOfWeek - 1) {
            Box(modifier = Modifier.aspectRatio(1f))
        }

        items(totalDays) { index ->
            val day = index + 1
            val date = yearMonth.atDay(day)
            val isSelected = date == selectedDate
            val isToday = date == today
            val status = dayStatuses[day] ?: DayStatus.NONE
            var isPressed by remember { mutableStateOf(false) }

            val dotColor = when (status) {
                DayStatus.OVERDUE -> Red40
                DayStatus.REVIEW -> Orange40
                DayStatus.LEARNING -> Green40
                DayStatus.NONE -> null
            }

            Box(
                modifier = Modifier
                    .aspectRatio(1f)
                    .minimumInteractiveComponentSize()
                    .scale(if (isPressed) 0.95f else 1f)
                    .clip(CircleShape)
                    .then(
                        if (isSelected) Modifier.background(MaterialTheme.colorScheme.primary)
                        else if (isToday) Modifier.background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
                        else Modifier
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        onDateSelected(date)
                    }
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures { _, _ ->
                            isPressed = false
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .padding(4.dp)
                        .semantics { contentDescription = "日期 $day" }
                ) {
                    Text(
                        text = "$day",
                        color = when {
                            isSelected -> MaterialTheme.colorScheme.onPrimary
                            isToday -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.onSurface
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (dotColor != null) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarDetailDialog(
    date: LocalDate,
    onDismiss: () -> Unit,
    viewModel: LearningViewModel
) {
    val entries by viewModel.getEntriesByDate(date).collectAsState()
    val reviews by viewModel.getAllReviewsByDate(date).collectAsState()
    val allEntries by viewModel.allEntries.collectAsState()
    
    // 预加载数据，确保 allEntries 在显示前已经可用
    LaunchedEffect(date) {
        viewModel.getEntriesByDate(date)
        viewModel.getAllReviewsByDate(date)
    }
    
    val entryTitleMap = remember(allEntries) {
        allEntries.associate { it.id to it.title }
    }
    val pendingReviews = remember(reviews) {
        reviews.filter { it.status == 0 }
    }
    val completedReviews = remember(reviews) {
        reviews.filter { it.status == 1 }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { 
            Text(
                "${date.year}年${date.monthValue}月${date.dayOfMonth}日",
                modifier = Modifier.semantics { contentDescription = "日期详情" }
            ) 
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 400.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text(
                        text = "学习记录 (${entries.size}项)",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                if (entries.isEmpty()) {
                    item {
                        Text(
                            text = "这一天没有学习记录",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                } else {
                    items(entries.size) { index ->
                        LearningEntryItem(entries[index])
                    }
                }

                item {
                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                }

                item {
                    Text(
                        text = "待复习 (${pendingReviews.size}项)",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                if (pendingReviews.isEmpty()) {
                    item {
                        Text(
                            text = "这一天没有待复习内容",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                } else {
                    items(pendingReviews.size) { index ->
                        ReviewItem(
                            review = pendingReviews[index],
                            title = entryTitleMap[pendingReviews[index].entryId] ?: "未知条目",
                            isCompleted = false
                        )
                    }
                }

                if (completedReviews.isNotEmpty()) {
                    item {
                        Divider(modifier = Modifier.padding(vertical = 8.dp))
                    }

                    item {
                        Text(
                            text = "已完成 (${completedReviews.size}项)",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }

                    items(completedReviews.size) { index ->
                        ReviewItem(
                            review = completedReviews[index],
                            title = entryTitleMap[completedReviews[index].entryId] ?: "未知条目",
                            isCompleted = true
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .size(width = 100.dp, height = 61.dp)
                    .padding(8.dp),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(
                    "关闭",
                    modifier = Modifier.semantics { contentDescription = "关闭日期详情对话框" }
                )
            }
        }
    )
}

@Composable
fun LearningEntryItem(entry: com.example.epcalendar.data.entity.LearningEntry) {
    Text(
        text = "• ${entry.title}",
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        maxLines = 2
    )
}

@Composable
fun ReviewItem(
    review: com.example.epcalendar.data.entity.ReviewSchedule,
    title: String,
    isCompleted: Boolean
) {
    Text(
        text = buildString {
            append("• ")
            append(title)
            append(" - 第")
            append(review.reviewRound)
            append("次复习")
            if (isCompleted) append(" ✓")
        },
        style = MaterialTheme.typography.bodyMedium,
        color = if (isCompleted) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        maxLines = 2
    )
}

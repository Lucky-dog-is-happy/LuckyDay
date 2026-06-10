package com.example.epcalendar.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.epcalendar.data.entity.LearningEntry
import com.example.epcalendar.data.entity.ReviewSchedule
import com.example.epcalendar.data.repository.LearningEntryRepository
import com.example.epcalendar.data.repository.ReviewScheduleRepository
import com.example.epcalendar.engine.ReviewEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import java.util.concurrent.ConcurrentHashMap

@HiltViewModel
class LearningViewModel @Inject constructor(
    private val learningEntryRepository: LearningEntryRepository,
    private val reviewScheduleRepository: ReviewScheduleRepository,
    private val reviewEngine: ReviewEngine
) : ViewModel() {

    private val _currentDate = MutableStateFlow(LocalDate.now())
    val currentDate: StateFlow<LocalDate> = _currentDate.asStateFlow()

    val allEntries: StateFlow<List<LearningEntry>> = learningEntryRepository.getAllEntries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayEntries: StateFlow<List<LearningEntry>> = learningEntryRepository.getEntriesByDate(LocalDate.now())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayPendingReviews: StateFlow<List<ReviewSchedule>> = reviewScheduleRepository.getPendingReviewsByDate(LocalDate.now())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val monthEntries: StateFlow<List<LearningEntry>> = currentDate.flatMapLatest { date ->
        val ym = YearMonth.from(date)
        learningEntryRepository.getEntriesByDateRange(ym.atDay(1), ym.atEndOfMonth())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val monthReviews: StateFlow<List<ReviewSchedule>> = currentDate.flatMapLatest { date ->
        val ym = YearMonth.from(date)
        reviewScheduleRepository.getReviewsByDateRange(ym.atDay(1), ym.atEndOfMonth())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _monthEntriesReady = MutableStateFlow(false)
    private val _monthReviewsReady = MutableStateFlow(false)
    private val _isMonthDataLoading = MutableStateFlow(true)

    val isMonthDataLoaded: StateFlow<Boolean> = 
        combine(_monthEntriesReady, _monthReviewsReady) { entries, reviews ->
            entries && reviews
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val isMonthDataLoading: StateFlow<Boolean> = _isMonthDataLoading.asStateFlow()

    init {
        viewModelScope.launch {
            monthEntries.collect {
                _monthEntriesReady.value = true
                _isMonthDataLoading.value = false
            }
        }
        viewModelScope.launch {
            monthReviews.collect {
                _monthReviewsReady.value = true
                _isMonthDataLoading.value = false
            }
        }
    }

    // 缓存日期相关的 StateFlow，防止重复创建导致闪烁
    private val _entriesByDateCache = ConcurrentHashMap<LocalDate, StateFlow<List<LearningEntry>>>()
    private val _reviewsByDateCache = ConcurrentHashMap<LocalDate, StateFlow<List<ReviewSchedule>>>()
    
    // 清理缓存：删除2个月前的缓存
    private fun cleanupOldCache() {
        val twoMonthsAgo = LocalDate.now().minusMonths(2)
        _entriesByDateCache.entries.removeIf { it.key < twoMonthsAgo }
        _reviewsByDateCache.entries.removeIf { it.key < twoMonthsAgo }
    }
    
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val searchResults: StateFlow<List<LearningEntry>> = _searchQuery.flatMapLatest { query ->
        if (query.isBlank()) {
            learningEntryRepository.getAllEntries()
        } else {
            learningEntryRepository.searchEntries(query)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _completedReviewCount = MutableStateFlow(0)
    val completedReviewCount: StateFlow<Int> = _completedReviewCount.asStateFlow()

    private val _overdueReviewCount = MutableStateFlow(0)
    val overdueReviewCount: StateFlow<Int> = _overdueReviewCount.asStateFlow()

    private val reviewMutex = Mutex()

    fun createLearningEntry(
        title: String,
        content: String?,
        category: String?,
        date: LocalDate
    ) {
        viewModelScope.launch {
            val entry = LearningEntry(
                title = title,
                content = content,
                category = category,
                createdAt = date
            )
            val entryId = learningEntryRepository.insertEntry(entry)
            val reviewSchedules = reviewEngine.generateReviewSchedule(entryId, date)
            reviewScheduleRepository.insertReviewSchedules(reviewSchedules)
        }
    }

    fun updateLearningEntry(entry: LearningEntry) {
        viewModelScope.launch {
            learningEntryRepository.updateEntry(entry)
        }
    }

    fun deleteLearningEntry(entry: LearningEntry) {
        viewModelScope.launch {
            learningEntryRepository.deleteEntry(entry)
        }
    }

    fun getEntryById(id: Long): StateFlow<LearningEntry?> {
        return learningEntryRepository.getEntryByIdFlow(id)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    }

    fun getReviewsForEntry(entryId: Long): StateFlow<List<ReviewSchedule>> {
        return reviewScheduleRepository.getReviewSchedulesByEntryId(entryId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    fun completeReview(
        reviewSchedule: ReviewSchedule,
        feedback: String
    ) {
        viewModelScope.launch {
            reviewMutex.withLock {
                val schedulesList = reviewScheduleRepository
                    .getReviewSchedulesByEntryId(reviewSchedule.entryId)
                    .first()

                val adjustmentResult = reviewEngine.adjustReviewSchedule(
                    currentSchedule = reviewSchedule,
                    feedback = feedback,
                    allSchedules = schedulesList
                )

                val regeneratedSchedules = if (adjustmentResult.resetEntry) {
                    val entry = learningEntryRepository.getEntryById(reviewSchedule.entryId)
                    entry?.let {
                        reviewEngine.generateReviewSchedule(it.id, it.createdAt)
                    }
                } else null

                reviewScheduleRepository.completeReviewTransaction(
                    reviewId = reviewSchedule.id,
                    status = if (adjustmentResult.updateCurrent) 1 else reviewSchedule.status,
                    feedback = feedback,
                    completedAt = if (adjustmentResult.updateCurrent) LocalDate.now() else null,
                    newSchedules = adjustmentResult.newSchedules,
                    resetEntry = adjustmentResult.resetEntry,
                    entryId = reviewSchedule.entryId,
                    regeneratedSchedules = regeneratedSchedules
                )
            }
        }
    }

    fun setCurrentDate(date: LocalDate) {
        _monthEntriesReady.value = false
        _monthReviewsReady.value = false
        _isMonthDataLoading.value = true
        _currentDate.value = date
    }

    fun preloadAdjacentMonths(date: LocalDate) {
        viewModelScope.launch {
            try {
                val prevMonth = YearMonth.from(date).minusMonths(1)
                val nextMonth = YearMonth.from(date).plusMonths(1)
                
                learningEntryRepository.getEntriesByDateRange(
                    prevMonth.atDay(1),
                    nextMonth.atEndOfMonth()
                ).first()
                
                reviewScheduleRepository.getReviewsByDateRange(
                    prevMonth.atDay(1),
                    nextMonth.atEndOfMonth()
                ).first()
                
                // 每次预加载时清理过期缓存
                cleanupOldCache()
            } catch (e: Exception) {
                // 错误处理
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun getEntriesByDate(date: LocalDate): StateFlow<List<LearningEntry>> {
        return _entriesByDateCache.getOrPut(date) {
            learningEntryRepository.getEntriesByDate(date)
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        }
    }

    fun getPendingReviewsByDate(date: LocalDate): StateFlow<List<ReviewSchedule>> {
        return reviewScheduleRepository.getPendingReviewsByDate(date)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    fun getAllReviewsByDate(date: LocalDate): StateFlow<List<ReviewSchedule>> {
        return _reviewsByDateCache.getOrPut(date) {
            reviewScheduleRepository.getReviewsByDate(date)
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        }
    }

    suspend fun getPendingReviewCountByDate(date: LocalDate): Int {
        return reviewScheduleRepository.getPendingReviewCountByDate(date)
    }
}

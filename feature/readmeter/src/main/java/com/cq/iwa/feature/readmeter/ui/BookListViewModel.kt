package com.cq.iwa.feature.readmeter.ui

import com.cq.iwa.core.common.di.IoDispatcher
import com.cq.iwa.core.common.model.UiState
import com.cq.iwa.core.database.entity.MeterBookEntity
import com.cq.iwa.core.network.ApiExceptionHandler
import com.cq.iwa.core.ui.base.BaseViewModel
import com.cq.iwa.feature.readmeter.MeterPlatform
import com.cq.iwa.feature.readmeter.data.MeterRepository
import com.cq.iwa.feature.readmeter.sync.MeterSyncEngine
import com.cq.iwa.feature.readmeter.sync.SyncProgress
import com.cq.iwa.feature.readmeter.sync.SyncRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.coroutines.cancellation.CancellationException
import javax.inject.Inject

@HiltViewModel
class BookListViewModel @Inject constructor(
    private val repository: MeterRepository,
    private val syncEngine: MeterSyncEngine,
    @IoDispatcher ioDispatcher: CoroutineDispatcher,
) : BaseViewModel(ioDispatcher) {

    private val _uiState = MutableStateFlow<UiState<BookListUi>>(UiState.Idle)
    val uiState: StateFlow<UiState<BookListUi>> = _uiState.asStateFlow()

    private val _progress = MutableStateFlow(SyncProgress())
    val progress: StateFlow<SyncProgress> = _progress.asStateFlow()

    private var current = BookListUi(
        platform = MeterPlatform.EDC.key,
        isBcp = false,
        selecting = false,
        includeNetMeter = false,
        books = emptyList(),
    )
    private var sourceBooks = emptyList<BookItemUi>()

    fun load(selectMode: Boolean? = null) {
        launchUiState(_uiState, isEmpty = { it.books.isEmpty() && !it.canEnterSelect }) {
            val platform = repository.platform()
            val selecting = selectMode ?: current.selecting
            sourceBooks = repository.queryBooks().map { entity ->
                val selected = selecting && sourceBooks.any { it.taskId == entity.taskId && it.selected }
                entity.toUi().copy(selected = selected)
            }
            publish(platform, selecting)
            current
        }
    }

    fun toggleSelectMode(enabled: Boolean) {
        val data = (_uiState.value as? UiState.Success)?.data ?: return
        if (!enabled) {
            sourceBooks = sourceBooks.map { it.copy(selected = false) }
        }
        publish(MeterPlatform.fromConfig(data.platform), enabled && data.canEnterSelect)
        _uiState.value = UiState.Success(current)
    }

    fun toggleBook(taskId: String) {
        if ((_uiState.value as? UiState.Success)?.data == null) return
        sourceBooks = sourceBooks.map {
            if (it.taskId == taskId) it.copy(selected = !it.selected) else it
        }
        publish(MeterPlatform.fromConfig(current.platform), current.selecting)
        _uiState.value = UiState.Success(current)
    }

    fun toggleAll() {
        val data = (_uiState.value as? UiState.Success)?.data ?: return
        val visibleIds = data.books.map { it.taskId }.toSet()
        val allSelected = data.books.isNotEmpty() && data.books.all { it.selected }
        sourceBooks = sourceBooks.map {
            if (it.taskId in visibleIds) it.copy(selected = !allSelected) else it
        }
        publish(MeterPlatform.fromConfig(data.platform), data.selecting)
        _uiState.value = UiState.Success(current)
    }

    fun setIncludeNetMeter(checked: Boolean) {
        val data = (_uiState.value as? UiState.Success)?.data ?: return
        current = data.copy(includeNetMeter = checked)
        _uiState.value = UiState.Success(current)
    }

    fun syncSelected() {
        val data = (_uiState.value as? UiState.Success)?.data
        val ids = data?.books?.filter { it.selected }?.map { it.taskId }.orEmpty()
        if (ids.isEmpty()) {
            showToast("请选择表册后再同步")
            return
        }
        startSync(ids, data?.includeNetMeter ?: current.includeNetMeter)
    }

    fun refreshCatalog() {
        viewModelScope.launch {
            try {
                val result = withContext(ioDispatcher) {
                    syncEngine.refreshCatalog { snapshot ->
                        _progress.value = snapshot
                    }
                }
                load(selectMode = result.finished)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                emitFailedOnce(e)
            }
        }
    }

    private fun startSync(taskIds: List<String>, includeNetMeter: Boolean) {
        viewModelScope.launch {
            try {
                withContext(ioDispatcher) {
                    syncEngine.sync(SyncRequest(taskIds, includeNetMeter)) { snapshot ->
                        _progress.value = snapshot
                    }
                }
                load(selectMode = false)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                emitFailedOnce(e)
            }
        }
    }

    private fun emitFailedOnce(e: Exception) {
        if (_progress.value.finished) return
        _progress.value = SyncProgress(
            running = false,
            finished = true,
            errors = listOf(ApiExceptionHandler.userMessage(e)),
        )
    }

    fun consumeProgress() {
        _progress.value = SyncProgress()
    }

    fun search(keyword: String, onResult: (List<MeterItemUi>, Boolean) -> Unit) {
        viewModelScope.launch {
            val result = withContext(ioDispatcher) {
                val showClientCode = repository.configYes("ReaderListDisplayClientCode")
                val list = repository.search(keyword).map { meter ->
                    MeterItemUi(
                        tableId = meter.tableId,
                        meterCode = meter.meterCode.orEmpty(),
                        clientCode = meter.clientCode.orEmpty(),
                        clientName = meter.clientName.orEmpty(),
                        address = meter.address.orEmpty(),
                        state = meter.state,
                        sort = meter.sort,
                        reading = meter.reading.orEmpty(),
                    )
                }
                list to showClientCode
            }
            onResult(result.first, result.second)
        }
    }

    private fun publish(platform: MeterPlatform, selecting: Boolean) {
        val isBcp = platform == MeterPlatform.BCP
        val visible = if (isBcp) {
            sourceBooks
        } else {
            sourceBooks.filter { it.taskState != 1 && (selecting || it.total > 0) }
        }
        val canEnterSelect = if (isBcp) sourceBooks.isNotEmpty() else sourceBooks.any { it.taskState != 1 }
        current = current.copy(
            platform = platform.key,
            isBcp = isBcp,
            selecting = selecting && canEnterSelect,
            includeNetMeter = current.includeNetMeter,
            books = visible,
            canEnterSelect = canEnterSelect,
            tick = current.tick + 1,
        )
    }

    private suspend fun MeterBookEntity.toUi(): BookItemUi {
        val counts = repository.bookCounts(taskId)
        return BookItemUi(
            taskId = taskId,
            taskName = taskName,
            lastUpdateTime = lastUpdateTime,
            taskState = taskState,
            total = counts.total,
            unread = counts.unread,
            read = counts.read,
            uploaded = counts.uploaded,
            downloaded = downloadTime > 0 || counts.total > 0,
        )
    }
}

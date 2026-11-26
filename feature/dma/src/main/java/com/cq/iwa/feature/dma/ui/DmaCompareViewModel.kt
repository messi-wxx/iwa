package com.cq.iwa.feature.dma.ui

import androidx.lifecycle.viewModelScope
import com.cq.iwa.core.common.model.ApiResult
import com.cq.iwa.core.ui.base.BaseViewModel
import com.cq.iwa.feature.dma.data.DmaRepository
import com.cq.iwa.feature.dma.network.DmaContrastDetailDto
import com.cq.iwa.feature.dma.network.DmaContrastTrendDto
import dagger.hilt.android.lifecycle.HiltViewModel
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@HiltViewModel
class DmaCompareViewModel @Inject constructor(
    private val dmaRepository: DmaRepository,
) : BaseViewModel() {

    private val pageSize = 20
    private val amountFormat = DecimalFormat("#,##0.##")
    private var requestToken = 0
    private var requestJob: Job? = null
    private var detailPage = 1
    private var detailReady = false

    private val _ui = MutableStateFlow(DmaCompareUi())
    val ui: StateFlow<DmaCompareUi> = _ui.asStateFlow()

    fun load() {
        if (_ui.value.start.isNotBlank()) return
        val year = Calendar.getInstance().get(Calendar.YEAR)
        val (start, end) = recentDays(7)
        _ui.value = _ui.value.copy(
            start = start,
            end = end,
            compareStart = shift(start, -7),
            compareEnd = shift(end, -7),
            days = 7,
            years = listOf(year - 2, year - 1, year),
            year = year,
            yearA = year,
            yearB = year - 1,
        )
        viewModelScope.launch {
            showLoading()
            val result = withContext(ioDispatcher) { dmaRepository.options() }
            hideLoading()
            when (result) {
                is ApiResult.Success -> {
                    val options = result.data.map { DmaCompareOption(it.value, it.label) }.filter { it.name.isNotBlank() }
                    _ui.value = _ui.value.copy(
                        options = options,
                        leftId = options.getOrNull(0)?.id ?: 0,
                        leftName = options.getOrNull(0)?.name.orEmpty(),
                        rightId = options.getOrNull(1)?.id ?: 0,
                        rightName = options.getOrNull(1)?.name.orEmpty(),
                    )
                    reload()
                }
                is ApiResult.Error -> showToast(result.message.ifBlank { "加载失败" })
            }
        }
    }

    fun setMode(mode: DmaCompareMode) {
        if (_ui.value.mode == mode) return
        var next = _ui.value.copy(mode = mode)
        val days = next.days
        if (mode == DmaCompareMode.YOY && days != null && !next.yearly()) {
            val (start, end) = recentDays(days)
            next = next.copy(
                start = start,
                end = end,
                compareStart = shift(start, -days),
                compareEnd = shift(end, -days),
            )
        }
        _ui.value = next
        reload()
    }

    fun setMetric(metric: DmaMetric) {
        if (_ui.value.metric == metric) return
        _ui.value = _ui.value.copy(metric = metric)
        reload()
    }

    fun setDays(days: Int) {
        val (start, end) = recentDays(days)
        _ui.value = _ui.value.copy(days = days, start = start, end = end)
        reload()
    }

    fun showCustom() {
        if (_ui.value.days == null) return
        _ui.value = _ui.value.copy(days = null)
    }

    fun setRange(start: String, end: String) {
        val clipped = clip(start, end) ?: return
        _ui.value = _ui.value.copy(days = null, start = clipped.first, end = clipped.second)
        reload()
    }

    fun setCompareRange(start: String, end: String) {
        val clipped = clip(start, end) ?: return
        _ui.value = _ui.value.copy(compareStart = clipped.first, compareEnd = clipped.second)
        reload()
    }

    fun setYoyPreset(days: Int) {
        val (start, end) = recentDays(days)
        _ui.value = _ui.value.copy(
            days = days,
            start = start,
            end = end,
            compareStart = shift(start, -days),
            compareEnd = shift(end, -days),
        )
        reload()
    }

    fun setYear(year: Int) {
        if (_ui.value.year == year) return
        _ui.value = _ui.value.copy(year = year)
        reload()
    }

    fun setYearA(year: Int) {
        if (_ui.value.yearA == year) return
        _ui.value = _ui.value.copy(yearA = year)
        reload()
    }

    fun setYearB(year: Int) {
        if (_ui.value.yearB == year) return
        _ui.value = _ui.value.copy(yearB = year)
        reload()
    }

    fun setShowChart(showChart: Boolean) {
        if (_ui.value.showChart == showChart) return
        _ui.value = _ui.value.copy(showChart = showChart)
        if (!showChart && !detailReady) loadDetailOnly()
    }

    fun selectOption(left: Boolean, option: DmaCompareOption) {
        val ui = _ui.value
        if (ui.mode == DmaCompareMode.COMPARE) {
            val other = if (left) ui.rightId else ui.leftId
            if (other != 0L && option.id == other) {
                showToast("请选择两个不同的分区")
                return
            }
        }
        _ui.value = if (left) {
            ui.copy(leftId = option.id, leftName = option.name)
        } else {
            ui.copy(rightId = option.id, rightName = option.name)
        }
        reload()
    }

    fun loadMore() {
        if (_ui.value.showChart || !_ui.value.listHasMore || _ui.value.yearly()) return
        detailPage += 1
        loadDetailOnly(append = true)
    }

    private fun reload() {
        detailPage = 1
        detailReady = false
        val token = ++requestToken
        requestJob?.cancel()
        if (!canQuery()) {
            _ui.value = _ui.value.copy(
                caption = "",
                chartLabels = emptyList(),
                lineA = emptyList(),
                lineB = emptyList(),
                rows = emptyList(),
                listHasMore = false,
            )
            return
        }
        val includeDetail = !_ui.value.showChart
        if (!includeDetail) {
            _ui.value = _ui.value.copy(rows = emptyList(), listHasMore = false)
        }
        showLoading()
        requestJob = viewModelScope.launch {
            try {
                loadTrend(token)
                if (includeDetail) loadDetail(token, append = false)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (token == requestToken) showToast(e.message ?: "加载失败")
            } finally {
                if (token == requestToken) hideLoading()
            }
        }
    }

    private fun loadDetailOnly(append: Boolean = false) {
        if (!append) detailPage = 1
        val token = ++requestToken
        requestJob?.cancel()
        if (!canQuery()) return
        showLoading()
        requestJob = viewModelScope.launch {
            try {
                loadDetail(token, append)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (token == requestToken) showToast(e.message ?: "加载失败")
            } finally {
                if (token == requestToken) hideLoading()
            }
        }
    }

    private fun canQuery(): Boolean {
        val ui = _ui.value
        if (ui.leftId == 0L) return false
        if (ui.mode == DmaCompareMode.COMPARE && (ui.rightId == 0L || ui.rightId == ui.leftId)) return false
        return true
    }

    private suspend fun loadTrend(token: Int) {
        when (val result = withContext(ioDispatcher) { requestTrend() }) {
            is ApiResult.Success -> if (token == requestToken) publishTrend(result.data)
            is ApiResult.Error -> if (token == requestToken) showToast(result.message.ifBlank { "加载失败" })
        }
    }

    private suspend fun loadDetail(token: Int, append: Boolean) {
        when (val result = withContext(ioDispatcher) { requestDetail() }) {
            is ApiResult.Success -> if (token == requestToken) {
                publishDetail(result.data, append)
                detailReady = true
            }
            is ApiResult.Error -> if (token == requestToken) showToast(result.message.ifBlank { "加载失败" })
        }
    }

    private suspend fun requestTrend(): ApiResult<DmaContrastTrendDto> {
        val ui = _ui.value
        return if (ui.mode == DmaCompareMode.YOY) {
            when (ui.metric) {
                DmaMetric.SUPPLY -> dmaRepository.yoyFlowTrend(ui.leftId, ui.start, ui.end, ui.compareStart, ui.compareEnd)
                DmaMetric.NIGHT -> dmaRepository.yoyNightFlowTrend(ui.leftId, ui.start, ui.end, ui.compareStart, ui.compareEnd)
                DmaMetric.MNF -> dmaRepository.yoyMinNightFlowTrend(ui.leftId, ui.start, ui.end, ui.compareStart, ui.compareEnd)
                DmaMetric.NIGHT_RATIO -> dmaRepository.yoyNightFlowRateTrend(ui.leftId, ui.start, ui.end, ui.compareStart, ui.compareEnd)
                DmaMetric.KL -> dmaRepository.yoyKlRateTrend(ui.leftId, ui.start, ui.end, ui.compareStart, ui.compareEnd)
                DmaMetric.EST_LEAK -> dmaRepository.yoyElFlowTrend(ui.leftId, ui.start, ui.end, ui.compareStart, ui.compareEnd)
                DmaMetric.LEAK -> dmaRepository.yoyLeakageRateTrend(ui.leftId, ui.yearA, ui.yearB)
                DmaMetric.NRW -> dmaRepository.yoyNrwRateTrend(ui.leftId, ui.yearA, ui.yearB)
            }
        } else {
            when (ui.metric) {
                DmaMetric.SUPPLY -> dmaRepository.contrastFlowTrend(ui.leftId, ui.rightId, ui.start, ui.end)
                DmaMetric.NIGHT -> dmaRepository.contrastNightFlowTrend(ui.leftId, ui.rightId, ui.start, ui.end)
                DmaMetric.MNF -> dmaRepository.contrastMinNightFlowTrend(ui.leftId, ui.rightId, ui.start, ui.end)
                DmaMetric.NIGHT_RATIO -> dmaRepository.contrastNightFlowRateTrend(ui.leftId, ui.rightId, ui.start, ui.end)
                DmaMetric.KL -> dmaRepository.contrastKlRateTrend(ui.leftId, ui.rightId, ui.start, ui.end)
                DmaMetric.EST_LEAK -> dmaRepository.contrastElFlowTrend(ui.leftId, ui.rightId, ui.start, ui.end)
                DmaMetric.LEAK -> dmaRepository.contrastLeakageRateTrend(ui.leftId, ui.rightId, ui.year)
                DmaMetric.NRW -> dmaRepository.contrastNrwRateTrend(ui.leftId, ui.rightId, ui.year)
            }
        }
    }

    private suspend fun requestDetail(): ApiResult<DmaContrastDetailDto> {
        val ui = _ui.value
        val page = detailPage
        return if (ui.mode == DmaCompareMode.YOY) {
            when (ui.metric) {
                DmaMetric.SUPPLY -> dmaRepository.yoyFlowDetail(ui.leftId, ui.start, ui.end, ui.compareStart, ui.compareEnd, pageSize, page)
                DmaMetric.NIGHT -> dmaRepository.yoyNightFlowDetail(ui.leftId, ui.start, ui.end, ui.compareStart, ui.compareEnd, pageSize, page)
                DmaMetric.MNF -> dmaRepository.yoyMinNightFlowDetail(ui.leftId, ui.start, ui.end, ui.compareStart, ui.compareEnd, pageSize, page)
                DmaMetric.NIGHT_RATIO -> dmaRepository.yoyNightFlowRateDetail(ui.leftId, ui.start, ui.end, ui.compareStart, ui.compareEnd, pageSize, page)
                DmaMetric.KL -> dmaRepository.yoyKlRateDetail(ui.leftId, ui.start, ui.end, ui.compareStart, ui.compareEnd, pageSize, page)
                DmaMetric.EST_LEAK -> dmaRepository.yoyElFlowDetail(ui.leftId, ui.start, ui.end, ui.compareStart, ui.compareEnd, pageSize, page)
                DmaMetric.LEAK -> dmaRepository.yoyLeakageRateDetail(ui.leftId, ui.yearA, ui.yearB)
                DmaMetric.NRW -> dmaRepository.yoyNrwRateDetail(ui.leftId, ui.yearA, ui.yearB)
            }
        } else {
            when (ui.metric) {
                DmaMetric.SUPPLY -> dmaRepository.contrastFlowDetail(ui.leftId, ui.rightId, ui.start, ui.end, pageSize, page)
                DmaMetric.NIGHT -> dmaRepository.contrastNightFlowDetail(ui.leftId, ui.rightId, ui.start, ui.end, pageSize, page)
                DmaMetric.MNF -> dmaRepository.contrastMinNightFlowDetail(ui.leftId, ui.rightId, ui.start, ui.end, pageSize, page)
                DmaMetric.NIGHT_RATIO -> dmaRepository.contrastNightFlowRateDetail(ui.leftId, ui.rightId, ui.start, ui.end, pageSize, page)
                DmaMetric.KL -> dmaRepository.contrastKlRateDetail(ui.leftId, ui.rightId, ui.start, ui.end, pageSize, page)
                DmaMetric.EST_LEAK -> dmaRepository.contrastElFlowDetail(ui.leftId, ui.rightId, ui.start, ui.end, pageSize, page)
                DmaMetric.LEAK -> dmaRepository.contrastLeakageRateDetail(ui.leftId, ui.rightId, ui.year)
                DmaMetric.NRW -> dmaRepository.contrastNrwRateDetail(ui.leftId, ui.rightId, ui.year)
            }
        }
    }

    private fun publishTrend(data: DmaContrastTrendDto) {
        val nameA = data.labelA.ifBlank { _ui.value.leftName }
        val nameB = data.labelB.ifBlank { _ui.value.rightName }
        val metric = data.labelTrend.ifBlank { "对比" }
        val unit = data.unit
        val who = data.labelName.takeIf { it.isNotBlank() }?.let { "$it · " }.orEmpty()
        _ui.value = _ui.value.copy(
            caption = "$who$metric${if (unit.isBlank()) "" else "（$unit）"} · A：$nameA vs B：$nameB",
            headerA = nameA.ifBlank { "A" },
            headerB = nameB.ifBlank { "B" },
            chartLabels = data.items.map { it.trendItemLabel },
            lineNameA = "A·$nameA",
            lineNameB = "B·$nameB",
            lineA = data.items.map { it.trendItemValueA?.toFloat() ?: Float.NaN },
            lineB = data.items.map { it.trendItemValueB?.toFloat() ?: Float.NaN },
        )
    }

    private fun publishDetail(data: DmaContrastDetailDto, append: Boolean) {
        val rows = data.results.value.map { row ->
            val gap = row.gapValue
            DmaCompareRow(
                label = row.trendItemLabel,
                valueA = row.trendItemValueA.text(),
                valueB = row.trendItemValueB.text(),
                gap = gap.signed(),
                rate = row.averageRate.percent(),
                tone = when {
                    gap == null -> DmaValueTone.DEFAULT
                    gap > 0 -> DmaValueTone.RED
                    gap < 0 -> DmaValueTone.GREEN
                    else -> DmaValueTone.DEFAULT
                },
            )
        }
        val merged = if (append) _ui.value.rows + rows else rows
        val total = data.results.key.pageTotal
        val yearly = _ui.value.yearly()
        _ui.value = _ui.value.copy(
            rows = merged,
            summaryA = data.averageValueA.text(),
            summaryB = data.averageValueB.text(),
            summaryGap = data.averageGapValue.signed(),
            summaryRate = data.averageRate.percent(),
            listHasMore = !yearly && total > merged.size && rows.isNotEmpty(),
        )
    }

    private fun DmaCompareUi.yearly(): Boolean = metric == DmaMetric.LEAK || metric == DmaMetric.NRW

    private fun Double?.text(): String = if (this == null) "—" else amountFormat.format(this)

    private fun Double?.signed(): String = when {
        this == null -> "—"
        this > 0 -> "+${amountFormat.format(this)}"
        else -> amountFormat.format(this)
    }

    private fun Double?.percent(): String = when {
        this == null -> "—"
        this > 0 -> "+${amountFormat.format(this)}%"
        else -> "${amountFormat.format(this)}%"
    }

    private fun recentDays(days: Int): Pair<String, String> = day(-days) to day(-1)

    private fun day(offset: Int): String = shift(today(), offset)

    private fun today(): String = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA).format(Calendar.getInstance().time)

    private fun shift(day: String, offset: Int): String {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA)
        val calendar = Calendar.getInstance()
        calendar.time = runCatching { format.parse(day) }.getOrNull() ?: return day
        calendar.add(Calendar.DAY_OF_YEAR, offset)
        return format.format(calendar.time)
    }

    private fun clip(start: String, end: String): Pair<String, String>? {
        if (start.isBlank() || end.isBlank()) return null
        var from = start
        var to = end
        if (from > to) {
            val swap = from
            from = to
            to = swap
        }
        val yesterday = day(-1)
        if (to > yesterday) to = yesterday
        if (from > to) from = to
        val span = daysBetween(from, to)
        if (span > 366) {
            showToast("自定义范围最长366天，已截取近366天")
            from = shift(to, -365)
        }
        return from to to
    }

    private fun daysBetween(start: String, end: String): Int {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA)
        val from = runCatching { format.parse(start) }.getOrNull() ?: return 0
        val to = runCatching { format.parse(end) }.getOrNull() ?: return 0
        return ((to.time - from.time) / 86_400_000L).toInt() + 1
    }
}

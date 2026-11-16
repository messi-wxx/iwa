package com.cq.iwa.dma

import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.cq.iwa.IwaBaseActivity
import com.cq.iwa.R
import com.cq.iwa.chart.MpLineCharts
import com.cq.iwa.core.dialog.IwaDialogs
import com.cq.iwa.databinding.ActivityDmaCompareBinding
import com.cq.iwa.databinding.ItemDmaCompareRowBinding
import com.cq.iwa.feature.dma.ui.DmaCompareMode
import com.cq.iwa.feature.dma.ui.DmaCompareRow
import com.cq.iwa.feature.dma.ui.DmaCompareUi
import com.cq.iwa.feature.dma.ui.DmaCompareViewModel
import com.cq.iwa.feature.dma.ui.DmaMetric
import com.cq.iwa.feature.dma.ui.DmaValueTone
import com.cq.iwa.installation.InstDateRange
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class DmaCompareActivity : IwaBaseActivity<ActivityDmaCompareBinding>() {

    private val viewModel: DmaCompareViewModel by viewModels()
    private val rowAdapter = RowAdapter()

    override fun statusBarColorRes(): Int = R.color.main_background

    override fun onCreate(savedInstanceState: Bundle?) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val params = window.attributes
            params.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            window.attributes = params
        }
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isStatusBarContrastEnforced = false
            window.isNavigationBarContrastEnforced = false
        }
    }

    override fun inflateBinding(): ActivityDmaCompareBinding =
        ActivityDmaCompareBinding.inflate(layoutInflater)

    override fun initView(savedInstanceState: Bundle?) {
        observeUiEvents(viewModel)
        binding.btnBack.setOnClickListener { finish() }
        binding.tabCompare.setOnClickListener { viewModel.setMode(DmaCompareMode.COMPARE) }
        binding.tabYoy.setOnClickListener { viewModel.setMode(DmaCompareMode.YOY) }
        binding.tabChart.setOnClickListener { viewModel.setShowChart(true) }
        binding.tabList.setOnClickListener { viewModel.setShowChart(false) }
        binding.tvLeft.setOnClickListener { pickPartition(left = true) }
        binding.tvRight.setOnClickListener { pickPartition(left = false) }
        binding.chipDays7.setOnClickListener { viewModel.setDays(7) }
        binding.chipDays15.setOnClickListener { viewModel.setDays(15) }
        binding.chipDays30.setOnClickListener { viewModel.setDays(30) }
        binding.chipDaysCustom.setOnClickListener { viewModel.showCustom() }
        binding.chipYoy7.setOnClickListener { viewModel.setYoyPreset(7) }
        binding.chipYoy30.setOnClickListener { viewModel.setYoyPreset(30) }
        binding.chipYear0.setOnClickListener { viewModel.ui.value.years.getOrNull(0)?.let(viewModel::setYear) }
        binding.chipYear1.setOnClickListener { viewModel.ui.value.years.getOrNull(1)?.let(viewModel::setYear) }
        binding.chipYear2.setOnClickListener { viewModel.ui.value.years.getOrNull(2)?.let(viewModel::setYear) }
        binding.chipYearA0.setOnClickListener { viewModel.ui.value.years.getOrNull(0)?.let(viewModel::setYearA) }
        binding.chipYearA1.setOnClickListener { viewModel.ui.value.years.getOrNull(1)?.let(viewModel::setYearA) }
        binding.chipYearA2.setOnClickListener { viewModel.ui.value.years.getOrNull(2)?.let(viewModel::setYearA) }
        binding.chipYearB0.setOnClickListener { viewModel.ui.value.years.getOrNull(0)?.let(viewModel::setYearB) }
        binding.chipYearB1.setOnClickListener { viewModel.ui.value.years.getOrNull(1)?.let(viewModel::setYearB) }
        binding.chipYearB2.setOnClickListener { viewModel.ui.value.years.getOrNull(2)?.let(viewModel::setYearB) }
        binding.btnLoadMore.setOnClickListener { viewModel.loadMore() }
        buildMetrics()
        binding.rvRows.layoutManager = LinearLayoutManager(this)
        binding.rvRows.adapter = rowAdapter
        MpLineCharts.setup(binding.chart)
        val openBase = {
            val ui = viewModel.ui.value
            InstDateRange.pick(
                this,
                getString(R.string.dma_pick_range),
                InstDateRange.parseDay(ui.start),
                InstDateRange.parseDay(ui.end),
            ) { start, end ->
                val startText = InstDateRange.formatDay(start) ?: return@pick
                val endText = InstDateRange.formatDay(end) ?: return@pick
                viewModel.setRange(startText, endText)
            }
        }
        binding.baseRange.tvStartDate.setOnClickListener { openBase() }
        binding.baseRange.tvEndDate.setOnClickListener { openBase() }
        val openCompare = {
            val ui = viewModel.ui.value
            InstDateRange.pick(
                this,
                getString(R.string.dma_pick_range),
                InstDateRange.parseDay(ui.compareStart),
                InstDateRange.parseDay(ui.compareEnd),
            ) { start, end ->
                val startText = InstDateRange.formatDay(start) ?: return@pick
                val endText = InstDateRange.formatDay(end) ?: return@pick
                viewModel.setCompareRange(startText, endText)
            }
        }
        binding.compareRange.tvStartDate.setOnClickListener { openCompare() }
        binding.compareRange.tvEndDate.setOnClickListener { openCompare() }
        lifecycleScope.launch {
            viewModel.ui.collect { render(it) }
        }
        viewModel.load()
    }

    private fun buildMetrics() {
        binding.metricRow.removeAllViews()
        DmaMetric.entries.forEach { metric ->
            val chip = TextView(this).apply {
                text = getString(metricLabel(metric))
                textSize = 12f
                gravity = android.view.Gravity.CENTER
                setPadding(28, 12, 28, 12)
                setOnClickListener { viewModel.setMetric(metric) }
                tag = metric
            }
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
            )
            params.marginEnd = 16
            binding.metricRow.addView(chip, params)
        }
    }

    private fun render(ui: DmaCompareUi) {
        val yoy = ui.mode == DmaCompareMode.YOY
        val yearly = ui.metric == DmaMetric.LEAK || ui.metric == DmaMetric.NRW
        styleMode(binding.tabCompare, !yoy)
        styleMode(binding.tabYoy, yoy)
        styleMode(binding.tabChart, ui.showChart)
        styleMode(binding.tabList, !ui.showChart)
        binding.tvRight.isVisible = !yoy
        binding.tvLeft.text = ui.leftName.ifBlank { getString(R.string.dma_pick_partition) }
        binding.tvRight.text = ui.rightName.ifBlank { getString(R.string.dma_pick_partition) }
        binding.presetRow.isVisible = !yoy && !yearly
        binding.yearRow.isVisible = !yoy && yearly
        binding.yoyPresetRow.isVisible = yoy && !yearly
        binding.yoyYearBlock.isVisible = yoy && yearly
        val showBaseRange = (!yoy && !yearly && ui.days == null) || (yoy && !yearly)
        binding.tvRangeLabel.isVisible = showBaseRange
        binding.baseRange.root.isVisible = showBaseRange
        binding.tvRangeLabel.setText(if (yoy) R.string.dma_period_a else R.string.dma_base_period)
        binding.tvCompareLabel.isVisible = yoy && !yearly
        binding.compareRange.root.isVisible = yoy && !yearly
        styleChip(binding.chipDays7, ui.days == 7)
        styleChip(binding.chipDays15, ui.days == 15)
        styleChip(binding.chipDays30, ui.days == 30)
        styleChip(binding.chipDaysCustom, ui.days == null)
        styleChip(binding.chipYoy7, ui.days == 7)
        styleChip(binding.chipYoy30, ui.days == 30)
        bindYears(listOf(binding.chipYear0, binding.chipYear1, binding.chipYear2), ui.years, ui.year)
        bindYears(listOf(binding.chipYearA0, binding.chipYearA1, binding.chipYearA2), ui.years, ui.yearA)
        bindYears(listOf(binding.chipYearB0, binding.chipYearB1, binding.chipYearB2), ui.years, ui.yearB)
        InstDateRange.bind(
            binding.baseRange.tvStartDate,
            binding.baseRange.tvEndDate,
            InstDateRange.parseDay(ui.start),
            InstDateRange.parseDay(ui.end),
        )
        InstDateRange.bind(
            binding.compareRange.tvStartDate,
            binding.compareRange.tvEndDate,
            InstDateRange.parseDay(ui.compareStart),
            InstDateRange.parseDay(ui.compareEnd),
        )
        for (index in 0 until binding.metricRow.childCount) {
            val chip = binding.metricRow.getChildAt(index) as TextView
            val selected = chip.tag == ui.metric
            chip.setBackgroundResource(if (selected) R.drawable.bg_chip_uploaded else R.drawable.bg_chip_unread)
            chip.setTextColor(ContextCompat.getColor(this, if (selected) R.color.primary else R.color.text_secondary))
        }
        binding.tvCaption.text = ui.caption
        val hasChart = ui.chartLabels.isNotEmpty()
        binding.chart.isVisible = ui.showChart && hasChart
        if (hasChart) {
            MpLineCharts.bindLines(
                binding.chart,
                ui.chartLabels,
                listOf(ui.lineNameA to ui.lineA, ui.lineNameB to ui.lineB),
                listOf(color(R.color.primary), color(R.color.warning)),
            )
        }
        val hasRows = ui.rows.isNotEmpty()
        binding.listPanel.isVisible = !ui.showChart && hasRows
        binding.tvEmpty.isVisible = if (ui.showChart) !hasChart else !hasRows
        binding.tvEmpty.setText(if (ui.showChart) R.string.dma_chart_empty else R.string.dma_no_rows)
        if (hasRows) {
            bindHeader(binding.listHeader, getString(R.string.dma_col_time), ui.headerA, ui.headerB, getString(R.string.dma_col_gap), getString(R.string.dma_col_rate))
            val headerColor = ContextCompat.getColor(this, R.color.text_secondary)
            listOf(binding.listHeader.tvLabel, binding.listHeader.tvA, binding.listHeader.tvB, binding.listHeader.tvGap, binding.listHeader.tvRate)
                .forEach { it.setTextColor(headerColor) }
            rowAdapter.submit(ui.rows)
            val gapTone = toneOf(ui.summaryGap)
            bindHeader(binding.summaryRow, getString(R.string.dma_avg), ui.summaryA, ui.summaryB, ui.summaryGap, ui.summaryRate)
            val toneColor = ContextCompat.getColor(this, toneColor(gapTone))
            binding.summaryRow.tvGap.setTextColor(toneColor)
            binding.summaryRow.tvRate.setTextColor(toneColor)
            binding.btnLoadMore.isVisible = ui.listHasMore
        }
    }

    private fun bindYears(views: List<TextView>, years: List<Int>, selected: Int) {
        val current = years.lastOrNull()
        views.forEachIndexed { index, view ->
            val year = years.getOrNull(index)
            view.isVisible = year != null
            if (year != null) {
                view.text = if (year == current) getString(R.string.dma_year_current, year) else getString(R.string.dma_year, year)
                styleChip(view, year == selected)
            }
        }
    }

    private fun bindHeader(row: ItemDmaCompareRowBinding, label: String, a: String, b: String, gap: String, rate: String) {
        row.tvLabel.text = label
        row.tvA.text = a
        row.tvB.text = b
        row.tvGap.text = gap
        row.tvRate.text = rate
    }

    private fun styleMode(view: TextView, selected: Boolean) {
        view.setBackgroundResource(if (selected) R.drawable.bg_primary_button else R.drawable.bg_dma_pill)
        view.setTextColor(ContextCompat.getColor(this, if (selected) R.color.white else R.color.text_secondary))
    }

    private fun styleChip(view: TextView, selected: Boolean) {
        view.setBackgroundResource(if (selected) R.drawable.bg_primary_button else R.drawable.bg_dma_pill)
        view.setTextColor(ContextCompat.getColor(this, if (selected) R.color.white else R.color.text_secondary))
    }

    private fun color(res: Int): Int = ContextCompat.getColor(this, res)

    private fun pickPartition(left: Boolean) {
        val options = viewModel.ui.value.options
        if (options.isEmpty()) {
            showToast(getString(R.string.dma_no_partition))
            return
        }
        IwaDialogs.list(this, getString(R.string.dma_pick_partition), options.map { it.name }) { index ->
            viewModel.selectOption(left, options[index])
        }
    }

    private class RowAdapter : RecyclerView.Adapter<RowAdapter.Holder>() {
        private var items: List<DmaCompareRow> = emptyList()

        fun submit(list: List<DmaCompareRow>) {
            items = list
            notifyDataSetChanged()
        }

        override fun getItemCount(): Int = items.size

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
            val binding = ItemDmaCompareRowBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return Holder(binding)
        }

        override fun onBindViewHolder(holder: Holder, position: Int) {
            val item = items[position]
            val binding = holder.binding
            binding.tvLabel.text = item.label
            binding.tvA.text = item.valueA
            binding.tvB.text = item.valueB
            binding.tvGap.text = item.gap
            binding.tvRate.text = item.rate
            val color = ContextCompat.getColor(binding.root.context, toneColor(item.tone))
            binding.tvGap.setTextColor(color)
            binding.tvRate.setTextColor(color)
        }

        class Holder(val binding: ItemDmaCompareRowBinding) : RecyclerView.ViewHolder(binding.root)
    }
}

private fun toneOf(text: String): DmaValueTone = when {
    text.startsWith("+") -> DmaValueTone.RED
    text.startsWith("-") -> DmaValueTone.GREEN
    else -> DmaValueTone.DEFAULT
}

private fun toneColor(tone: DmaValueTone): Int = when (tone) {
    DmaValueTone.GREEN -> R.color.success
    DmaValueTone.RED -> R.color.crimson
    else -> R.color.navy
}

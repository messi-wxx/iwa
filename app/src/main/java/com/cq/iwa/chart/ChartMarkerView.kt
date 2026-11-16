package com.cq.iwa.chart

import android.content.Context
import android.widget.TextView
import com.cq.iwa.R
import com.github.mikephil.charting.components.MarkerView
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.highlight.Highlight
import com.github.mikephil.charting.utils.MPPointF

data class MpMarkerSeriesValue(
    val name: String,
    val value: Float,
)

data class MpMarkerSnapshot(
    val label: String,
    val series: List<MpMarkerSeriesValue>,
)

class ChartMarkerView(
    context: Context,
    layoutResource: Int,
    private val snapshots: List<MpMarkerSnapshot>,
) : MarkerView(context, layoutResource) {

    companion object {
        fun fromPoints(
            context: Context,
            layoutResource: Int,
            points: List<MpLinePoint>,
        ): ChartMarkerView {
            val snapshots = points.map { point ->
                MpMarkerSnapshot(
                    label = point.label,
                    series = listOf(MpMarkerSeriesValue(name = "", value = point.value)),
                )
            }
            return ChartMarkerView(context, layoutResource, snapshots)
        }
    }

    private val tvTime: TextView by lazy { findViewById(R.id.tvTime) }
    private val tvValue: TextView by lazy { findViewById(R.id.tvValue) }

    override fun refreshContent(e: Entry?, highlight: Highlight?) {
        e?.let { entry ->
            val index = entry.x.toInt()
            val snapshot = snapshots.getOrNull(index) ?: return@let
            tvTime.text = snapshot.label
            tvValue.text = formatSeries(snapshot.series)
        }
        super.refreshContent(e, highlight)
    }

    override fun getOffset(): MPPointF {
        return MPPointF(-(width / 2).toFloat(), -height.toFloat())
    }

    private fun formatSeries(series: List<MpMarkerSeriesValue>): String {
        if (series.isEmpty()) return "数值: —"
        if (series.size == 1 && series[0].name.isBlank()) {
            return "数值: ${formatValue(series[0].value)}"
        }
        return series.joinToString("\n") { item ->
            val name = item.name.ifBlank { "数值" }
            "$name: ${formatValue(item.value)}"
        }
    }

    private fun formatValue(value: Float): String {
        return if (value.isNaN()) "—" else value.toString()
    }
}

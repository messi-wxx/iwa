package com.cq.iwa.feature.dma.data

import com.cq.iwa.core.common.model.ApiResult
import com.cq.iwa.core.network.ApiExceptionHandler
import com.cq.iwa.feature.dma.network.DmaApi
import com.cq.iwa.feature.dma.network.DmaContrastDetailDto
import com.cq.iwa.feature.dma.network.DmaContrastTrendDto
import com.cq.iwa.feature.dma.network.DmaDetailDto
import com.cq.iwa.feature.dma.network.DmaOptionDto
import com.cq.iwa.feature.dma.network.DmaDeviceFlowDto
import com.cq.iwa.feature.dma.network.DmaFlowDetailDto
import com.cq.iwa.feature.dma.network.DmaLeakageMonthDto
import com.cq.iwa.feature.dma.network.DmaLevelOptionDto
import com.cq.iwa.feature.dma.network.DmaListDto
import com.cq.iwa.feature.dma.network.DmaNrwMonthDto
import com.cq.iwa.feature.dma.network.DmaParentDto
import com.cq.iwa.feature.dma.network.DmaTrendSeriesDto
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DmaRepository @Inject constructor(
    private val api: DmaApi,
) {

    suspend fun levelOptions(): ApiResult<List<DmaLevelOptionDto>> =
        ApiExceptionHandler.safeApiCall { api.levelOptions() }

    suspend fun parent(): ApiResult<List<DmaParentDto>> =
        ApiExceptionHandler.safeApiCall { api.parent() }

    suspend fun options(): ApiResult<List<DmaOptionDto>> =
        ApiExceptionHandler.safeApiCall { api.options() }

    suspend fun list(
        filterText: String? = null,
        levelNum: Int? = null,
        parentId: Int? = null,
        state: Int? = null,
        sortKind: Int? = null,
        pageSize: Int? = null,
        currentPage: Int? = null,
        pageTotal: Int? = null,
        extraInfo: String? = null,
    ): ApiResult<DmaListDto> = ApiExceptionHandler.safeApiCall {
        api.list(filterText, levelNum, parentId, state, sortKind, pageSize, currentPage, pageTotal, extraInfo)
    }

    suspend fun detail(subareaId: Long): ApiResult<DmaDetailDto> =
        ApiExceptionHandler.safeApiCall { api.detail(subareaId) }

    suspend fun flowTrend(subareaId: Long, beginDate: String, endDate: String): ApiResult<DmaTrendSeriesDto> =
        ApiExceptionHandler.safeApiCall { api.flowTrend(subareaId, beginDate, endDate) }

    suspend fun nightFlowTrend(subareaId: Long, beginDate: String, endDate: String): ApiResult<List<DmaTrendSeriesDto>> =
        ApiExceptionHandler.safeApiCall { api.nightFlowTrend(subareaId, beginDate, endDate) }

    suspend fun minNightFlowTrend(subareaId: Long, beginDate: String, endDate: String): ApiResult<DmaTrendSeriesDto> =
        ApiExceptionHandler.safeApiCall { api.minNightFlowTrend(subareaId, beginDate, endDate) }

    suspend fun nightFlowAndKlRateTrend(subareaId: Long, beginDate: String, endDate: String): ApiResult<List<DmaTrendSeriesDto>> =
        ApiExceptionHandler.safeApiCall { api.nightFlowAndKlRateTrend(subareaId, beginDate, endDate) }

    suspend fun elFlowTrend(subareaId: Long, beginDate: String, endDate: String): ApiResult<DmaTrendSeriesDto> =
        ApiExceptionHandler.safeApiCall { api.elFlowTrend(subareaId, beginDate, endDate) }

    suspend fun leakageRateTrend(subareaId: Long, year: Int): ApiResult<List<DmaTrendSeriesDto>> =
        ApiExceptionHandler.safeApiCall { api.leakageRateTrend(subareaId, year) }

    suspend fun flowDetail(
        subareaId: Long,
        beginDate: String,
        endDate: String,
        pageSize: Int? = null,
        currentPage: Int? = null,
        pageTotal: Int? = null,
        extraInfo: String? = null,
    ): ApiResult<DmaFlowDetailDto> = ApiExceptionHandler.safeApiCall {
        api.flowDetail(subareaId, beginDate, endDate, pageSize, currentPage, pageTotal, extraInfo)
    }

    suspend fun leakageRateDetail(subareaId: Long, year: Int): ApiResult<List<DmaLeakageMonthDto>> =
        ApiExceptionHandler.safeApiCall { api.leakageRateDetail(subareaId, year) }

    suspend fun nonRevenueWaterDetail(subareaId: Long, year: Int): ApiResult<List<DmaNrwMonthDto>> =
        ApiExceptionHandler.safeApiCall { api.nonRevenueWaterDetail(subareaId, year) }

    suspend fun deviceFlow(subareaId: Long, readDate: String): ApiResult<List<DmaDeviceFlowDto>> =
        ApiExceptionHandler.safeApiCall { api.deviceFlow(subareaId, readDate) }

    suspend fun contrastFlowTrend(subareaId1: Long, subareaId2: Long, beginDate: String, endDate: String): ApiResult<DmaContrastTrendDto> =
        ApiExceptionHandler.safeApiCall { api.contrastFlowTrend(subareaId1, subareaId2, beginDate, endDate) }

    suspend fun contrastFlowDetail(
        subareaId1: Long,
        subareaId2: Long,
        beginDate: String,
        endDate: String,
        pageSize: Int? = null,
        currentPage: Int? = null,
        pageTotal: Int? = null,
        extraInfo: String? = null,
    ): ApiResult<DmaContrastDetailDto> = ApiExceptionHandler.safeApiCall {
        api.contrastFlowDetail(subareaId1, subareaId2, beginDate, endDate, pageSize, currentPage, pageTotal, extraInfo)
    }

    suspend fun contrastNightFlowTrend(subareaId1: Long, subareaId2: Long, beginDate: String, endDate: String): ApiResult<DmaContrastTrendDto> =
        ApiExceptionHandler.safeApiCall { api.contrastNightFlowTrend(subareaId1, subareaId2, beginDate, endDate) }

    suspend fun contrastNightFlowDetail(
        subareaId1: Long,
        subareaId2: Long,
        beginDate: String,
        endDate: String,
        pageSize: Int? = null,
        currentPage: Int? = null,
        pageTotal: Int? = null,
        extraInfo: String? = null,
    ): ApiResult<DmaContrastDetailDto> = ApiExceptionHandler.safeApiCall {
        api.contrastNightFlowDetail(subareaId1, subareaId2, beginDate, endDate, pageSize, currentPage, pageTotal, extraInfo)
    }

    suspend fun contrastMinNightFlowTrend(subareaId1: Long, subareaId2: Long, beginDate: String, endDate: String): ApiResult<DmaContrastTrendDto> =
        ApiExceptionHandler.safeApiCall { api.contrastMinNightFlowTrend(subareaId1, subareaId2, beginDate, endDate) }

    suspend fun contrastMinNightFlowDetail(
        subareaId1: Long,
        subareaId2: Long,
        beginDate: String,
        endDate: String,
        pageSize: Int? = null,
        currentPage: Int? = null,
        pageTotal: Int? = null,
        extraInfo: String? = null,
    ): ApiResult<DmaContrastDetailDto> = ApiExceptionHandler.safeApiCall {
        api.contrastMinNightFlowDetail(subareaId1, subareaId2, beginDate, endDate, pageSize, currentPage, pageTotal, extraInfo)
    }

    suspend fun contrastNightFlowRateTrend(subareaId1: Long, subareaId2: Long, beginDate: String, endDate: String): ApiResult<DmaContrastTrendDto> =
        ApiExceptionHandler.safeApiCall { api.contrastNightFlowRateTrend(subareaId1, subareaId2, beginDate, endDate) }

    suspend fun contrastNightFlowRateDetail(
        subareaId1: Long,
        subareaId2: Long,
        beginDate: String,
        endDate: String,
        pageSize: Int? = null,
        currentPage: Int? = null,
        pageTotal: Int? = null,
        extraInfo: String? = null,
    ): ApiResult<DmaContrastDetailDto> = ApiExceptionHandler.safeApiCall {
        api.contrastNightFlowRateDetail(subareaId1, subareaId2, beginDate, endDate, pageSize, currentPage, pageTotal, extraInfo)
    }

    suspend fun contrastKlRateTrend(subareaId1: Long, subareaId2: Long, beginDate: String, endDate: String): ApiResult<DmaContrastTrendDto> =
        ApiExceptionHandler.safeApiCall { api.contrastKlRateTrend(subareaId1, subareaId2, beginDate, endDate) }

    suspend fun contrastKlRateDetail(
        subareaId1: Long,
        subareaId2: Long,
        beginDate: String,
        endDate: String,
        pageSize: Int? = null,
        currentPage: Int? = null,
        pageTotal: Int? = null,
        extraInfo: String? = null,
    ): ApiResult<DmaContrastDetailDto> = ApiExceptionHandler.safeApiCall {
        api.contrastKlRateDetail(subareaId1, subareaId2, beginDate, endDate, pageSize, currentPage, pageTotal, extraInfo)
    }

    suspend fun contrastElFlowTrend(subareaId1: Long, subareaId2: Long, beginDate: String, endDate: String): ApiResult<DmaContrastTrendDto> =
        ApiExceptionHandler.safeApiCall { api.contrastElFlowTrend(subareaId1, subareaId2, beginDate, endDate) }

    suspend fun contrastElFlowDetail(
        subareaId1: Long,
        subareaId2: Long,
        beginDate: String,
        endDate: String,
        pageSize: Int? = null,
        currentPage: Int? = null,
        pageTotal: Int? = null,
        extraInfo: String? = null,
    ): ApiResult<DmaContrastDetailDto> = ApiExceptionHandler.safeApiCall {
        api.contrastElFlowDetail(subareaId1, subareaId2, beginDate, endDate, pageSize, currentPage, pageTotal, extraInfo)
    }

    suspend fun contrastLeakageRateTrend(subareaId1: Long, subareaId2: Long, year: Int): ApiResult<DmaContrastTrendDto> =
        ApiExceptionHandler.safeApiCall { api.contrastLeakageRateTrend(subareaId1, subareaId2, year) }

    suspend fun contrastLeakageRateDetail(subareaId1: Long, subareaId2: Long, year: Int): ApiResult<DmaContrastDetailDto> =
        ApiExceptionHandler.safeApiCall { api.contrastLeakageRateDetail(subareaId1, subareaId2, year) }

    suspend fun contrastNrwRateTrend(subareaId1: Long, subareaId2: Long, year: Int): ApiResult<DmaContrastTrendDto> =
        ApiExceptionHandler.safeApiCall { api.contrastNrwRateTrend(subareaId1, subareaId2, year) }

    suspend fun contrastNrwRateDetail(subareaId1: Long, subareaId2: Long, year: Int): ApiResult<DmaContrastDetailDto> =
        ApiExceptionHandler.safeApiCall { api.contrastNrwRateDetail(subareaId1, subareaId2, year) }

    suspend fun yoyFlowTrend(
        subareaId: Long,
        beginDate1: String,
        endDate1: String,
        beginDate2: String,
        endDate2: String,
    ): ApiResult<DmaContrastTrendDto> = ApiExceptionHandler.safeApiCall {
        api.yoyFlowTrend(subareaId, beginDate1, endDate1, beginDate2, endDate2)
    }

    suspend fun yoyFlowDetail(
        subareaId: Long,
        beginDate1: String,
        endDate1: String,
        beginDate2: String,
        endDate2: String,
        pageSize: Int? = null,
        currentPage: Int? = null,
        pageTotal: Int? = null,
        extraInfo: String? = null,
    ): ApiResult<DmaContrastDetailDto> = ApiExceptionHandler.safeApiCall {
        api.yoyFlowDetail(subareaId, beginDate1, endDate1, beginDate2, endDate2, pageSize, currentPage, pageTotal, extraInfo)
    }

    suspend fun yoyNightFlowTrend(
        subareaId: Long,
        beginDate1: String,
        endDate1: String,
        beginDate2: String,
        endDate2: String,
    ): ApiResult<DmaContrastTrendDto> = ApiExceptionHandler.safeApiCall {
        api.yoyNightFlowTrend(subareaId, beginDate1, endDate1, beginDate2, endDate2)
    }

    suspend fun yoyNightFlowDetail(
        subareaId: Long,
        beginDate1: String,
        endDate1: String,
        beginDate2: String,
        endDate2: String,
        pageSize: Int? = null,
        currentPage: Int? = null,
        pageTotal: Int? = null,
        extraInfo: String? = null,
    ): ApiResult<DmaContrastDetailDto> = ApiExceptionHandler.safeApiCall {
        api.yoyNightFlowDetail(subareaId, beginDate1, endDate1, beginDate2, endDate2, pageSize, currentPage, pageTotal, extraInfo)
    }

    suspend fun yoyMinNightFlowTrend(
        subareaId: Long,
        beginDate1: String,
        endDate1: String,
        beginDate2: String,
        endDate2: String,
    ): ApiResult<DmaContrastTrendDto> = ApiExceptionHandler.safeApiCall {
        api.yoyMinNightFlowTrend(subareaId, beginDate1, endDate1, beginDate2, endDate2)
    }

    suspend fun yoyMinNightFlowDetail(
        subareaId: Long,
        beginDate1: String,
        endDate1: String,
        beginDate2: String,
        endDate2: String,
        pageSize: Int? = null,
        currentPage: Int? = null,
        pageTotal: Int? = null,
        extraInfo: String? = null,
    ): ApiResult<DmaContrastDetailDto> = ApiExceptionHandler.safeApiCall {
        api.yoyMinNightFlowDetail(subareaId, beginDate1, endDate1, beginDate2, endDate2, pageSize, currentPage, pageTotal, extraInfo)
    }

    suspend fun yoyNightFlowRateTrend(
        subareaId: Long,
        beginDate1: String,
        endDate1: String,
        beginDate2: String,
        endDate2: String,
    ): ApiResult<DmaContrastTrendDto> = ApiExceptionHandler.safeApiCall {
        api.yoyNightFlowRateTrend(subareaId, beginDate1, endDate1, beginDate2, endDate2)
    }

    suspend fun yoyNightFlowRateDetail(
        subareaId: Long,
        beginDate1: String,
        endDate1: String,
        beginDate2: String,
        endDate2: String,
        pageSize: Int? = null,
        currentPage: Int? = null,
        pageTotal: Int? = null,
        extraInfo: String? = null,
    ): ApiResult<DmaContrastDetailDto> = ApiExceptionHandler.safeApiCall {
        api.yoyNightFlowRateDetail(subareaId, beginDate1, endDate1, beginDate2, endDate2, pageSize, currentPage, pageTotal, extraInfo)
    }

    suspend fun yoyKlRateTrend(
        subareaId: Long,
        beginDate1: String,
        endDate1: String,
        beginDate2: String,
        endDate2: String,
    ): ApiResult<DmaContrastTrendDto> = ApiExceptionHandler.safeApiCall {
        api.yoyKlRateTrend(subareaId, beginDate1, endDate1, beginDate2, endDate2)
    }

    suspend fun yoyKlRateDetail(
        subareaId: Long,
        beginDate1: String,
        endDate1: String,
        beginDate2: String,
        endDate2: String,
        pageSize: Int? = null,
        currentPage: Int? = null,
        pageTotal: Int? = null,
        extraInfo: String? = null,
    ): ApiResult<DmaContrastDetailDto> = ApiExceptionHandler.safeApiCall {
        api.yoyKlRateDetail(subareaId, beginDate1, endDate1, beginDate2, endDate2, pageSize, currentPage, pageTotal, extraInfo)
    }

    suspend fun yoyElFlowTrend(
        subareaId: Long,
        beginDate1: String,
        endDate1: String,
        beginDate2: String,
        endDate2: String,
    ): ApiResult<DmaContrastTrendDto> = ApiExceptionHandler.safeApiCall {
        api.yoyElFlowTrend(subareaId, beginDate1, endDate1, beginDate2, endDate2)
    }

    suspend fun yoyElFlowDetail(
        subareaId: Long,
        beginDate1: String,
        endDate1: String,
        beginDate2: String,
        endDate2: String,
        pageSize: Int? = null,
        currentPage: Int? = null,
        pageTotal: Int? = null,
        extraInfo: String? = null,
    ): ApiResult<DmaContrastDetailDto> = ApiExceptionHandler.safeApiCall {
        api.yoyElFlowDetail(subareaId, beginDate1, endDate1, beginDate2, endDate2, pageSize, currentPage, pageTotal, extraInfo)
    }

    suspend fun yoyLeakageRateTrend(subareaId: Long, year1: Int, year2: Int): ApiResult<DmaContrastTrendDto> =
        ApiExceptionHandler.safeApiCall { api.yoyLeakageRateTrend(subareaId, year1, year2) }

    suspend fun yoyLeakageRateDetail(subareaId: Long, year1: Int, year2: Int): ApiResult<DmaContrastDetailDto> =
        ApiExceptionHandler.safeApiCall { api.yoyLeakageRateDetail(subareaId, year1, year2) }

    suspend fun yoyNrwRateTrend(subareaId: Long, year1: Int, year2: Int): ApiResult<DmaContrastTrendDto> =
        ApiExceptionHandler.safeApiCall { api.yoyNrwRateTrend(subareaId, year1, year2) }

    suspend fun yoyNrwRateDetail(subareaId: Long, year1: Int, year2: Int): ApiResult<DmaContrastDetailDto> =
        ApiExceptionHandler.safeApiCall { api.yoyNrwRateDetail(subareaId, year1, year2) }
}

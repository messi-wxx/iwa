package com.cq.iwa.feature.dma.network

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * DMA 分区接口。文档里的 customerCode 不传，由登录 token 在服务端解析。
 */
interface DmaApi {

    @GET("dma/v3/AppService/Subarea/LevelOptions")
    suspend fun levelOptions(): Response<List<DmaLevelOptionDto>>

    @GET("dma/v3/AppService/Subarea/Parent")
    suspend fun parent(): Response<List<DmaParentDto>>

    @GET("dma/v3/AppService/Subarea/Options")
    suspend fun options(): Response<List<DmaOptionDto>>

    @GET("dma/v3/AppService/Subarea/List")
    suspend fun list(
        @Query("FilterText") filterText: String? = null,
        @Query("LevelNum") levelNum: Int? = null,
        @Query("ParentId") parentId: Int? = null,
        @Query("State") state: Int? = null,
        @Query("SortKind") sortKind: Int? = null,
        @Query("PageSize") pageSize: Int? = null,
        @Query("CurrentPage") currentPage: Int? = null,
        @Query("PageTotal") pageTotal: Int? = null,
        @Query("ExtraInfo") extraInfo: String? = null,
    ): Response<DmaListDto>

    @GET("dma/v3/AppService/Subarea/Detail")
    suspend fun detail(@Query("subareaId") subareaId: Long): Response<DmaDetailDto>

    @GET("dma/v3/AppService/Subarea/FlowTrend")
    suspend fun flowTrend(
        @Query("subareaId") subareaId: Long,
        @Query("beginDate") beginDate: String,
        @Query("endDate") endDate: String,
    ): Response<DmaTrendSeriesDto>

    @GET("dma/v3/AppService/Subarea/NightFlowTrend")
    suspend fun nightFlowTrend(
        @Query("subareaId") subareaId: Long,
        @Query("beginDate") beginDate: String,
        @Query("endDate") endDate: String,
    ): Response<List<DmaTrendSeriesDto>>

    @GET("dma/v3/AppService/Subarea/MinNightFlowTrend")
    suspend fun minNightFlowTrend(
        @Query("subareaId") subareaId: Long,
        @Query("beginDate") beginDate: String,
        @Query("endDate") endDate: String,
    ): Response<DmaTrendSeriesDto>

    @GET("dma/v3/AppService/Subarea/NightFlowAndKLRateTrend")
    suspend fun nightFlowAndKlRateTrend(
        @Query("subareaId") subareaId: Long,
        @Query("beginDate") beginDate: String,
        @Query("endDate") endDate: String,
    ): Response<List<DmaTrendSeriesDto>>

    @GET("dma/v3/AppService/Subarea/ELFlowTrend")
    suspend fun elFlowTrend(
        @Query("subareaId") subareaId: Long,
        @Query("beginDate") beginDate: String,
        @Query("endDate") endDate: String,
    ): Response<DmaTrendSeriesDto>

    @GET("dma/v3/AppService/Subarea/LeakageRateTrend")
    suspend fun leakageRateTrend(
        @Query("subareaId") subareaId: Long,
        @Query("year") year: Int,
    ): Response<List<DmaTrendSeriesDto>>

    @GET("dma/v3/AppService/Subarea/FlowDetail")
    suspend fun flowDetail(
        @Query("subareaId") subareaId: Long,
        @Query("beginDate") beginDate: String,
        @Query("endDate") endDate: String,
        @Query("PageSize") pageSize: Int? = null,
        @Query("CurrentPage") currentPage: Int? = null,
        @Query("PageTotal") pageTotal: Int? = null,
        @Query("ExtraInfo") extraInfo: String? = null,
    ): Response<DmaFlowDetailDto>

    @GET("dma/v3/AppService/Subarea/LeakageRateDetail")
    suspend fun leakageRateDetail(
        @Query("subareaId") subareaId: Long,
        @Query("year") year: Int,
    ): Response<List<DmaLeakageMonthDto>>

    @GET("dma/v3/AppService/Subarea/NonRevenueWaterDetail")
    suspend fun nonRevenueWaterDetail(
        @Query("subareaId") subareaId: Long,
        @Query("year") year: Int,
    ): Response<List<DmaNrwMonthDto>>

    @GET("dma/v3/AppService/Subarea/DeviceFlow")
    suspend fun deviceFlow(
        @Query("subareaId") subareaId: Long,
        @Query("readDate") readDate: String,
    ): Response<List<DmaDeviceFlowDto>>

    @GET("dma/v3/AppService/SubareaContrast/FlowTrend")
    suspend fun contrastFlowTrend(
        @Query("subareaId1") subareaId1: Long,
        @Query("subareaId2") subareaId2: Long,
        @Query("beginDate") beginDate: String,
        @Query("endDate") endDate: String,
    ): Response<DmaContrastTrendDto>

    @GET("dma/v3/AppService/SubareaContrast/FlowDetail")
    suspend fun contrastFlowDetail(
        @Query("subareaId1") subareaId1: Long,
        @Query("subareaId2") subareaId2: Long,
        @Query("beginDate") beginDate: String,
        @Query("endDate") endDate: String,
        @Query("PageSize") pageSize: Int? = null,
        @Query("CurrentPage") currentPage: Int? = null,
        @Query("PageTotal") pageTotal: Int? = null,
        @Query("ExtraInfo") extraInfo: String? = null,
    ): Response<DmaContrastDetailDto>

    @GET("dma/v3/AppService/SubareaContrast/NightFlowTrend")
    suspend fun contrastNightFlowTrend(
        @Query("subareaId1") subareaId1: Long,
        @Query("subareaId2") subareaId2: Long,
        @Query("beginDate") beginDate: String,
        @Query("endDate") endDate: String,
    ): Response<DmaContrastTrendDto>

    @GET("dma/v3/AppService/SubareaContrast/NightFlowDetail")
    suspend fun contrastNightFlowDetail(
        @Query("subareaId1") subareaId1: Long,
        @Query("subareaId2") subareaId2: Long,
        @Query("beginDate") beginDate: String,
        @Query("endDate") endDate: String,
        @Query("PageSize") pageSize: Int? = null,
        @Query("CurrentPage") currentPage: Int? = null,
        @Query("PageTotal") pageTotal: Int? = null,
        @Query("ExtraInfo") extraInfo: String? = null,
    ): Response<DmaContrastDetailDto>

    @GET("dma/v3/AppService/SubareaContrast/MinNightFlowTrend")
    suspend fun contrastMinNightFlowTrend(
        @Query("subareaId1") subareaId1: Long,
        @Query("subareaId2") subareaId2: Long,
        @Query("beginDate") beginDate: String,
        @Query("endDate") endDate: String,
    ): Response<DmaContrastTrendDto>

    @GET("dma/v3/AppService/SubareaContrast/MinNightFlowDetail")
    suspend fun contrastMinNightFlowDetail(
        @Query("subareaId1") subareaId1: Long,
        @Query("subareaId2") subareaId2: Long,
        @Query("beginDate") beginDate: String,
        @Query("endDate") endDate: String,
        @Query("PageSize") pageSize: Int? = null,
        @Query("CurrentPage") currentPage: Int? = null,
        @Query("PageTotal") pageTotal: Int? = null,
        @Query("ExtraInfo") extraInfo: String? = null,
    ): Response<DmaContrastDetailDto>

    @GET("dma/v3/AppService/SubareaContrast/NightFlowRateTrend")
    suspend fun contrastNightFlowRateTrend(
        @Query("subareaId1") subareaId1: Long,
        @Query("subareaId2") subareaId2: Long,
        @Query("beginDate") beginDate: String,
        @Query("endDate") endDate: String,
    ): Response<DmaContrastTrendDto>

    @GET("dma/v3/AppService/SubareaContrast/NightFlowRateDetail")
    suspend fun contrastNightFlowRateDetail(
        @Query("subareaId1") subareaId1: Long,
        @Query("subareaId2") subareaId2: Long,
        @Query("beginDate") beginDate: String,
        @Query("endDate") endDate: String,
        @Query("PageSize") pageSize: Int? = null,
        @Query("CurrentPage") currentPage: Int? = null,
        @Query("PageTotal") pageTotal: Int? = null,
        @Query("ExtraInfo") extraInfo: String? = null,
    ): Response<DmaContrastDetailDto>

    @GET("dma/v3/AppService/SubareaContrast/KLRateTrend")
    suspend fun contrastKlRateTrend(
        @Query("subareaId1") subareaId1: Long,
        @Query("subareaId2") subareaId2: Long,
        @Query("beginDate") beginDate: String,
        @Query("endDate") endDate: String,
    ): Response<DmaContrastTrendDto>

    @GET("dma/v3/AppService/SubareaContrast/KLRateDetail")
    suspend fun contrastKlRateDetail(
        @Query("subareaId1") subareaId1: Long,
        @Query("subareaId2") subareaId2: Long,
        @Query("beginDate") beginDate: String,
        @Query("endDate") endDate: String,
        @Query("PageSize") pageSize: Int? = null,
        @Query("CurrentPage") currentPage: Int? = null,
        @Query("PageTotal") pageTotal: Int? = null,
        @Query("ExtraInfo") extraInfo: String? = null,
    ): Response<DmaContrastDetailDto>

    @GET("dma/v3/AppService/SubareaContrast/ELFlowTrend")
    suspend fun contrastElFlowTrend(
        @Query("subareaId1") subareaId1: Long,
        @Query("subareaId2") subareaId2: Long,
        @Query("beginDate") beginDate: String,
        @Query("endDate") endDate: String,
    ): Response<DmaContrastTrendDto>

    @GET("dma/v3/AppService/SubareaContrast/ELFlowDetail")
    suspend fun contrastElFlowDetail(
        @Query("subareaId1") subareaId1: Long,
        @Query("subareaId2") subareaId2: Long,
        @Query("beginDate") beginDate: String,
        @Query("endDate") endDate: String,
        @Query("PageSize") pageSize: Int? = null,
        @Query("CurrentPage") currentPage: Int? = null,
        @Query("PageTotal") pageTotal: Int? = null,
        @Query("ExtraInfo") extraInfo: String? = null,
    ): Response<DmaContrastDetailDto>

    @GET("dma/v3/AppService/SubareaContrast/LeakageRateTrend")
    suspend fun contrastLeakageRateTrend(
        @Query("subareaId1") subareaId1: Long,
        @Query("subareaId2") subareaId2: Long,
        @Query("year") year: Int,
    ): Response<DmaContrastTrendDto>

    @GET("dma/v3/AppService/SubareaContrast/LeakageRateDetail")
    suspend fun contrastLeakageRateDetail(
        @Query("subareaId1") subareaId1: Long,
        @Query("subareaId2") subareaId2: Long,
        @Query("year") year: Int,
    ): Response<DmaContrastDetailDto>

    @GET("dma/v3/AppService/SubareaContrast/NRWRateTrend")
    suspend fun contrastNrwRateTrend(
        @Query("subareaId1") subareaId1: Long,
        @Query("subareaId2") subareaId2: Long,
        @Query("year") year: Int,
    ): Response<DmaContrastTrendDto>

    @GET("dma/v3/AppService/SubareaContrast/NRWRateDetail")
    suspend fun contrastNrwRateDetail(
        @Query("subareaId1") subareaId1: Long,
        @Query("subareaId2") subareaId2: Long,
        @Query("year") year: Int,
    ): Response<DmaContrastDetailDto>

    @GET("dma/v3/AppService/SubareaYearOnYear/FlowTrend")
    suspend fun yoyFlowTrend(
        @Query("subareaId") subareaId: Long,
        @Query("beginDate1") beginDate1: String,
        @Query("endDate1") endDate1: String,
        @Query("beginDate2") beginDate2: String,
        @Query("endDate2") endDate2: String,
    ): Response<DmaContrastTrendDto>

    @GET("dma/v3/AppService/SubareaYearOnYear/FlowDetail")
    suspend fun yoyFlowDetail(
        @Query("subareaId") subareaId: Long,
        @Query("beginDate1") beginDate1: String,
        @Query("endDate1") endDate1: String,
        @Query("beginDate2") beginDate2: String,
        @Query("endDate2") endDate2: String,
        @Query("PageSize") pageSize: Int? = null,
        @Query("CurrentPage") currentPage: Int? = null,
        @Query("PageTotal") pageTotal: Int? = null,
        @Query("ExtraInfo") extraInfo: String? = null,
    ): Response<DmaContrastDetailDto>

    @GET("dma/v3/AppService/SubareaYearOnYear/NightFlowTrend")
    suspend fun yoyNightFlowTrend(
        @Query("subareaId") subareaId: Long,
        @Query("beginDate1") beginDate1: String,
        @Query("endDate1") endDate1: String,
        @Query("beginDate2") beginDate2: String,
        @Query("endDate2") endDate2: String,
    ): Response<DmaContrastTrendDto>

    @GET("dma/v3/AppService/SubareaYearOnYear/NightFlowDetail")
    suspend fun yoyNightFlowDetail(
        @Query("subareaId") subareaId: Long,
        @Query("beginDate1") beginDate1: String,
        @Query("endDate1") endDate1: String,
        @Query("beginDate2") beginDate2: String,
        @Query("endDate2") endDate2: String,
        @Query("PageSize") pageSize: Int? = null,
        @Query("CurrentPage") currentPage: Int? = null,
        @Query("PageTotal") pageTotal: Int? = null,
        @Query("ExtraInfo") extraInfo: String? = null,
    ): Response<DmaContrastDetailDto>

    @GET("dma/v3/AppService/SubareaYearOnYear/MinNightFlowTrend")
    suspend fun yoyMinNightFlowTrend(
        @Query("subareaId") subareaId: Long,
        @Query("beginDate1") beginDate1: String,
        @Query("endDate1") endDate1: String,
        @Query("beginDate2") beginDate2: String,
        @Query("endDate2") endDate2: String,
    ): Response<DmaContrastTrendDto>

    @GET("dma/v3/AppService/SubareaYearOnYear/MinNightFlowDetail")
    suspend fun yoyMinNightFlowDetail(
        @Query("subareaId") subareaId: Long,
        @Query("beginDate1") beginDate1: String,
        @Query("endDate1") endDate1: String,
        @Query("beginDate2") beginDate2: String,
        @Query("endDate2") endDate2: String,
        @Query("PageSize") pageSize: Int? = null,
        @Query("CurrentPage") currentPage: Int? = null,
        @Query("PageTotal") pageTotal: Int? = null,
        @Query("ExtraInfo") extraInfo: String? = null,
    ): Response<DmaContrastDetailDto>

    @GET("dma/v3/AppService/SubareaYearOnYear/NightFlowRateTrend")
    suspend fun yoyNightFlowRateTrend(
        @Query("subareaId") subareaId: Long,
        @Query("beginDate1") beginDate1: String,
        @Query("endDate1") endDate1: String,
        @Query("beginDate2") beginDate2: String,
        @Query("endDate2") endDate2: String,
    ): Response<DmaContrastTrendDto>

    @GET("dma/v3/AppService/SubareaYearOnYear/NightFlowRateDetail")
    suspend fun yoyNightFlowRateDetail(
        @Query("subareaId") subareaId: Long,
        @Query("beginDate1") beginDate1: String,
        @Query("endDate1") endDate1: String,
        @Query("beginDate2") beginDate2: String,
        @Query("endDate2") endDate2: String,
        @Query("PageSize") pageSize: Int? = null,
        @Query("CurrentPage") currentPage: Int? = null,
        @Query("PageTotal") pageTotal: Int? = null,
        @Query("ExtraInfo") extraInfo: String? = null,
    ): Response<DmaContrastDetailDto>

    @GET("dma/v3/AppService/SubareaYearOnYear/KLRateTrend")
    suspend fun yoyKlRateTrend(
        @Query("subareaId") subareaId: Long,
        @Query("beginDate1") beginDate1: String,
        @Query("endDate1") endDate1: String,
        @Query("beginDate2") beginDate2: String,
        @Query("endDate2") endDate2: String,
    ): Response<DmaContrastTrendDto>

    @GET("dma/v3/AppService/SubareaYearOnYear/KLRateDetail")
    suspend fun yoyKlRateDetail(
        @Query("subareaId") subareaId: Long,
        @Query("beginDate1") beginDate1: String,
        @Query("endDate1") endDate1: String,
        @Query("beginDate2") beginDate2: String,
        @Query("endDate2") endDate2: String,
        @Query("PageSize") pageSize: Int? = null,
        @Query("CurrentPage") currentPage: Int? = null,
        @Query("PageTotal") pageTotal: Int? = null,
        @Query("ExtraInfo") extraInfo: String? = null,
    ): Response<DmaContrastDetailDto>

    @GET("dma/v3/AppService/SubareaYearOnYear/ELFlowTrend")
    suspend fun yoyElFlowTrend(
        @Query("subareaId") subareaId: Long,
        @Query("beginDate1") beginDate1: String,
        @Query("endDate1") endDate1: String,
        @Query("beginDate2") beginDate2: String,
        @Query("endDate2") endDate2: String,
    ): Response<DmaContrastTrendDto>

    @GET("dma/v3/AppService/SubareaYearOnYear/ELFlowDetail")
    suspend fun yoyElFlowDetail(
        @Query("subareaId") subareaId: Long,
        @Query("beginDate1") beginDate1: String,
        @Query("endDate1") endDate1: String,
        @Query("beginDate2") beginDate2: String,
        @Query("endDate2") endDate2: String,
        @Query("PageSize") pageSize: Int? = null,
        @Query("CurrentPage") currentPage: Int? = null,
        @Query("PageTotal") pageTotal: Int? = null,
        @Query("ExtraInfo") extraInfo: String? = null,
    ): Response<DmaContrastDetailDto>

    @GET("dma/v3/AppService/SubareaYearOnYear/LeakageRateTrend")
    suspend fun yoyLeakageRateTrend(
        @Query("subareaId") subareaId: Long,
        @Query("year1") year1: Int,
        @Query("year2") year2: Int,
    ): Response<DmaContrastTrendDto>

    @GET("dma/v3/AppService/SubareaYearOnYear/LeakageRateDetail")
    suspend fun yoyLeakageRateDetail(
        @Query("subareaId") subareaId: Long,
        @Query("year1") year1: Int,
        @Query("year2") year2: Int,
    ): Response<DmaContrastDetailDto>

    @GET("dma/v3/AppService/SubareaYearOnYear/NRWRateTrend")
    suspend fun yoyNrwRateTrend(
        @Query("subareaId") subareaId: Long,
        @Query("year1") year1: Int,
        @Query("year2") year2: Int,
    ): Response<DmaContrastTrendDto>

    @GET("dma/v3/AppService/SubareaYearOnYear/NRWRateDetail")
    suspend fun yoyNrwRateDetail(
        @Query("subareaId") subareaId: Long,
        @Query("year1") year1: Int,
        @Query("year2") year2: Int,
    ): Response<DmaContrastDetailDto>
}

package com.example.sysmonitor.data.repository

import com.example.sysmonitor.data.model.MetricsModel
import kotlinx.coroutines.flow.StateFlow

object MockDashboardRepository {
    val metricsFlow: StateFlow<MetricsModel> = MockDataStore.dashboardMetrics
}

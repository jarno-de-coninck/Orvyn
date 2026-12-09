package com.glasslauncher.data.repository

import android.content.ComponentName
import com.glasslauncher.data.local.WidgetStackDao
import com.glasslauncher.data.model.WidgetStackItemEntity
import com.glasslauncher.data.model.WidgetType
import com.glasslauncher.system.AppWidgetHostManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WidgetRepository @Inject constructor(
    private val widgetStackDao: WidgetStackDao,
    private val appWidgetHostManager: AppWidgetHostManager
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val widgetStack: Flow<List<WidgetStackItemEntity>> = widgetStackDao.observeAll()

    init {
        scope.launch {
            val current = widgetStackDao.observeAll().first()
            if (current.isEmpty()) {
                widgetStackDao.upsertAll(
                    listOf(
                        WidgetStackItemEntity(
                            type = WidgetType.BUILT_IN_MEDIA,
                            position = 0,
                            label = "Media Player"
                        )
                    )
                )
            } else if (current.any { it.type == WidgetType.BUILT_IN_WEATHER }) {
                // Weather now lives cleanly in the top header; remove duplicate weather stack page
                current.filter { it.type == WidgetType.BUILT_IN_WEATHER }
                    .forEach { widgetStackDao.delete(it.id) }
            }
        }
    }

    suspend fun addAppWidget(appWidgetId: Int, provider: ComponentName, label: String) {
        val current = widgetStackDao.observeAll().first()
        val updated = current + WidgetStackItemEntity(
            type = WidgetType.APP_WIDGET,
            appWidgetId = appWidgetId,
            providerComponent = provider.flattenToString(),
            position = current.size,
            label = label
        )
        widgetStackDao.upsertAll(updated)
    }

    suspend fun addBuiltInWidget(type: WidgetType, label: String) {
        val current = widgetStackDao.observeAll().first()
        if (current.any { it.type == type }) return
        val updated = current + WidgetStackItemEntity(
            type = type,
            position = current.size,
            label = label
        )
        widgetStackDao.upsertAll(updated)
    }

    suspend fun removeWidget(item: WidgetStackItemEntity) {
        item.appWidgetId?.let { appWidgetHostManager.deleteWidgetId(it) }
        widgetStackDao.delete(item.id)
        val remaining = widgetStackDao.observeAll().first()
            .mapIndexed { idx, e -> e.copy(position = idx) }
        widgetStackDao.upsertAll(remaining)
    }

    suspend fun moveWidget(id: Long, delta: Int) {
        val current = widgetStackDao.observeAll().first().toMutableList()
        val idx = current.indexOfFirst { it.id == id }
        if (idx == -1) return
        val target = (idx + delta).coerceIn(0, current.lastIndex)
        if (target == idx) return
        val item = current.removeAt(idx)
        current.add(target, item)
        widgetStackDao.upsertAll(current.mapIndexed { pos, e -> e.copy(position = pos) })
    }
}

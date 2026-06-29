package com.example.calculator

import kotlinx.coroutines.flow.Flow

class HistoryRepository(private val historyDao: HistoryDao) {
    val allHistory: Flow<List<HistoryEntity>> = historyDao.getAllHistory()

    suspend fun insert(entry: HistoryEntity) {
        historyDao.insertHistory(entry)
    }

    suspend fun delete(id: Int) {
        historyDao.deleteHistory(id)
    }

    suspend fun clear() {
        historyDao.clearAllHistory()
    }
}

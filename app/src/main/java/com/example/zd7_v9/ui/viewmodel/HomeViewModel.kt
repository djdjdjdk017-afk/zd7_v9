package com.example.zd7_v9.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.zd7_v9.data.local.AppDatabase
import com.example.zd7_v9.data.local.University
import com.example.zd7_v9.data.remote.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val dao = db.universityDao()

    private val _universities = MutableStateFlow<List<University>>(emptyList())
    val universities: StateFlow<List<University>> = _universities.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    init {
        loadUniversitiesFromApi()
        observeDatabase()
    }

    private fun loadUniversitiesFromApi() {
        viewModelScope.launch {
            // Проверяем, есть ли данные в базе. Если есть - API не трогаем.
            val existingCount = dao.getUniversityCount()
            if (existingCount > 0) {
                _isLoading.value = false
                return@launch
            }

            _isLoading.value = true
            try {
                val apiData = RetrofitClient.api.getUniversities()

                // Очищаем таблицу перед вставкой
                dao.clearAllUniversities()

                // Убираем дубликаты из ответа API (по имени)
                val uniqueUniversities = apiData.distinctBy { it.name }

                // Преобразуем в сущности и вставляем
                val entities = uniqueUniversities.map { dto ->
                    University(
                        name = dto.name,
                        region = dto.country,
                        webPage = dto.webPages?.firstOrNull() ?: ""
                    )
                }
                dao.insertUniversities(entities)

            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun observeDatabase() {
        viewModelScope.launch {
            dao.getAllUniversities().collect { list ->
                _universities.value = list
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        if (query.isEmpty()) {
            observeDatabase()
        } else {
            viewModelScope.launch {
                dao.searchUniversities(query).collect { list ->
                    _universities.value = list
                }
            }
        }
    }
}
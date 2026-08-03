package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.agents.AirTrappingSimulationAgent
import com.example.agents.DosingCalculatorAgent
import com.example.agents.OrchestratorAgent
import com.example.agents.OrchestratorResponse
import com.example.agents.TivaTciAgent
import com.example.data.AnesthesiaRepository
import com.example.data.local.AppDatabase
import com.example.data.local.AuditLogEntity
import com.example.data.local.CustomGuidelineEntity
import com.example.data.model.AirTrappingResult
import com.example.data.model.DrugDosage
import com.example.data.model.GuidelineItem
import com.example.data.model.PatientProfile
import com.example.data.model.TivaResult
import com.example.data.model.TivaTargetParams
import com.example.data.model.VentilatorParams
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AnesthesiaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AnesthesiaRepository

    val auditLogs: StateFlow<List<AuditLogEntity>>
    val customGuidelines: StateFlow<List<CustomGuidelineEntity>>

    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    private val _patientProfile = MutableStateFlow(PatientProfile(ageYears = 45, isMale = true, heightCm = 175f, weightKg = 80f))
    val patientProfile: StateFlow<PatientProfile> = _patientProfile.asStateFlow()

    private val _ventilatorParams = MutableStateFlow(VentilatorParams())
    val ventilatorParams: StateFlow<VentilatorParams> = _ventilatorParams.asStateFlow()

    private val _tivaParams = MutableStateFlow(TivaTargetParams())
    val tivaParams: StateFlow<TivaTargetParams> = _tivaParams.asStateFlow()

    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: StateFlow<Boolean> = _isProcessing.asStateFlow()

    private val _activeResponse = MutableStateFlow<OrchestratorResponse?>(null)
    val activeResponse: StateFlow<OrchestratorResponse?> = _activeResponse.asStateFlow()

    private val _standaloneDosages = MutableStateFlow<List<DrugDosage>>(emptyList())
    val standaloneDosages: StateFlow<List<DrugDosage>> = _standaloneDosages.asStateFlow()

    private val _standaloneAirTrapping = MutableStateFlow<AirTrappingResult>(AirTrappingSimulationAgent.simulateAirTrapping(VentilatorParams()))
    val standaloneAirTrapping: StateFlow<AirTrappingResult> = _standaloneAirTrapping.asStateFlow()

    private val _standaloneTiva = MutableStateFlow<TivaResult>(TivaTciAgent.calculateTivaTci(TivaTargetParams()))
    val standaloneTiva: StateFlow<TivaResult> = _standaloneTiva.asStateFlow()

    private val _guidelineSearchQuery = MutableStateFlow("")
    val guidelineSearchQuery: StateFlow<String> = _guidelineSearchQuery.asStateFlow()

    private val _guidelineResults = MutableStateFlow<List<GuidelineItem>>(emptyList())
    val guidelineResults: StateFlow<List<GuidelineItem>> = _guidelineResults.asStateFlow()

    private val _vectorSearchResults = MutableStateFlow<List<com.example.data.rag.VectorSearchResult>>(emptyList())
    val vectorSearchResults: StateFlow<List<com.example.data.rag.VectorSearchResult>> = _vectorSearchResults.asStateFlow()

    private val _ragAgentResponse = MutableStateFlow<String?>(null)
    val ragAgentResponse: StateFlow<String?> = _ragAgentResponse.asStateFlow()

    private val _vectorChunkCount = MutableStateFlow(0)
    val vectorChunkCount: StateFlow<Int> = _vectorChunkCount.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = AnesthesiaRepository(database)

        auditLogs = repository.allAuditLogs.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        customGuidelines = repository.allCustomGuidelines.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        updateStandaloneCalculations()
        searchGuidelines("")
        performVectorSearch("")
    }

    fun setSelectedTab(tabIndex: Int) {
        _selectedTab.value = tabIndex
    }

    fun updatePatientProfile(profile: PatientProfile) {
        _patientProfile.value = profile
        updateStandaloneCalculations()
    }

    fun updateVentilatorParams(params: VentilatorParams) {
        _ventilatorParams.value = params
        _standaloneAirTrapping.value = AirTrappingSimulationAgent.simulateAirTrapping(params)
    }

    fun updateTivaParams(params: TivaTargetParams) {
        _tivaParams.value = params
        _standaloneTiva.value = TivaTciAgent.calculateTivaTci(params)
    }

    private fun updateStandaloneCalculations() {
        val p = _patientProfile.value
        _standaloneDosages.value = DosingCalculatorAgent.calculateDosage("propofol", p)
        _standaloneTiva.value = TivaTciAgent.calculateTivaTci(_tivaParams.value.copy(patientProfile = p))
    }

    fun runUserQuery(query: String) {
        if (query.isBlank()) return
        viewModelScope.launch {
            _isProcessing.value = true
            val response = OrchestratorAgent.processQuery(
                userQuery = query,
                patient = _patientProfile.value,
                ventilator = _ventilatorParams.value,
                tivaParams = _tivaParams.value.copy(patientProfile = _patientProfile.value),
                customGuidelines = customGuidelines.value,
                repository = repository
            )
            _activeResponse.value = response
            _isProcessing.value = false
        }
    }

    fun searchGuidelines(query: String) {
        _guidelineSearchQuery.value = query
        _guidelineResults.value = repository.searchAllSources(query, customGuidelines.value)
        performVectorSearch(query)
    }

    fun performVectorSearch(query: String) {
        val results = com.example.agents.RagRetrievalAgent.performVectorRetrieval(query, customGuidelines.value)
        _vectorSearchResults.value = results
        _vectorChunkCount.value = com.example.data.rag.VectorDatabaseService.getTotalIndexedChunksCount()
    }

    fun runRagAgentQuery(query: String) {
        if (query.isBlank()) return
        viewModelScope.launch {
            _isProcessing.value = true
            val results = com.example.agents.RagRetrievalAgent.performVectorRetrieval(query, customGuidelines.value)
            _vectorSearchResults.value = results
            val ragAnswer = com.example.agents.RagRetrievalAgent.generateRagResponseMarkdown(query, results)
            _ragAgentResponse.value = ragAnswer
            _isProcessing.value = false
        }
    }

    fun uploadCustomSnippet(title: String, category: String, sourceName: String, content: String) {
        viewModelScope.launch {
            repository.saveCustomGuideline(
                title = title,
                category = category,
                sourceName = sourceName,
                content = content,
                keywords = "$title, $category, $sourceName"
            )
            com.example.data.rag.VectorDatabaseService.indexPdfDocument(
                title = title,
                sourceName = sourceName,
                rawPdfText = content
            )
            searchGuidelines(_guidelineSearchQuery.value)
        }
    }

    fun clearAuditLogs() {
        viewModelScope.launch {
            repository.clearLogs()
        }
    }
}

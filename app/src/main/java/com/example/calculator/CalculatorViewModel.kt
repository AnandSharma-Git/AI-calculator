package com.example.calculator

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale

class CalculatorViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = HistoryRepository(database.historyDao())

    val historyList = repository.allHistory

    private val _expression = MutableStateFlow("")
    val expression = _expression.asStateFlow()

    private val _result = MutableStateFlow("")
    val result = _result.asStateFlow()

    private val _isRadians = MutableStateFlow(true)
    val isRadians = _isRadians.asStateFlow()

    private val _memory = MutableStateFlow(0.0)
    val memory = _memory.asStateFlow()

    // AI Status
    private val _aiLoading = MutableStateFlow(false)
    val aiLoading = _aiLoading.asStateFlow()

    private val _aiResponse = MutableStateFlow<String?>(null)
    val aiResponse = _aiResponse.asStateFlow()

    private val _aiError = MutableStateFlow<String?>(null)
    val aiError = _aiError.asStateFlow()

    private val _aiSuggestedExpression = MutableStateFlow<String?>(null)
    val aiSuggestedExpression = _aiSuggestedExpression.asStateFlow()

    // --- Currency Conversion Live Rates State ---
    private val _currencyRates = MutableStateFlow<Map<String, Double>>(emptyMap())
    val currencyRates = _currencyRates.asStateFlow()

    private val _ratesLoading = MutableStateFlow(false)
    val ratesLoading = _ratesLoading.asStateFlow()

    private val _ratesError = MutableStateFlow<String?>(null)
    val ratesError = _ratesError.asStateFlow()

    init {
        fetchCurrencyRates()
    }

    fun fetchCurrencyRates() {
        _ratesLoading.value = true
        _ratesError.value = null
        viewModelScope.launch {
            try {
                val response = ExchangeRateApiClient.service.getLatestRates()
                if (response.result == "success") {
                    _currencyRates.value = response.rates
                } else {
                    _ratesError.value = "Failed to retrieve live rates: API returned error."
                }
            } catch (e: Exception) {
                _ratesError.value = "Network error: Could not fetch live rates."
            } finally {
                _ratesLoading.value = false
            }
        }
    }

    fun appendToExpression(text: String) {
        _expression.value += text
    }

    fun appendExpression(value: String) {
        _expression.value += value
    }

    fun clearExpression() {
        _expression.value = ""
        _result.value = ""
    }

    fun deleteLastChar() {
        val current = _expression.value
        if (current.isNotEmpty()) {
            _expression.value = current.dropLast(1)
        }
    }

    fun toggleAngleUnit() {
        _isRadians.value = !_isRadians.value
    }

    fun memoryClear() {
        _memory.value = 0.0
    }

    fun memoryRecall() {
        val memoryValue = _memory.value
        _expression.value += String.format(Locale.US, "%.6f", memoryValue).trimEnd('0').trimEnd('.')
    }

    fun memoryAdd() {
        val currentResult = evaluateExpressionSilent()
        if (currentResult != null) {
            _memory.value += currentResult
        }
    }

    fun memorySubtract() {
        val currentResult = evaluateExpressionSilent()
        if (currentResult != null) {
            _memory.value -= currentResult
        }
    }

    fun evaluate() {
        val exp = _expression.value
        if (exp.isEmpty()) return

        try {
            val evaluator = MathEvaluator(isRadians = _isRadians.value)
            val resValue = evaluator.evaluate(exp)
            
            // Format result beautifully
            val resStr = if (resValue.isInfinite()) {
                "Infinity"
            } else if (resValue.isNaN()) {
                "NaN"
            } else {
                val formatted = String.format(Locale.US, "%.10f", resValue)
                    .trimEnd('0')
                    .trimEnd('.')
                formatted
            }
            _result.value = resStr

            // Save to Room database history
            viewModelScope.launch {
                repository.insert(HistoryEntity(expression = exp, result = resStr))
            }
        } catch (e: Exception) {
            _result.value = "Error: ${e.message ?: "Invalid Syntax"}"
        }
    }

    private fun evaluateExpressionSilent(): Double? {
        val exp = _expression.value
        if (exp.isEmpty()) return null
        return try {
            MathEvaluator(isRadians = _isRadians.value).evaluate(exp)
        } catch (e: Exception) {
            null
        }
    }

    fun selectHistoryEntry(entry: HistoryEntity) {
        _expression.value = entry.expression
        _result.value = entry.result
    }

    fun deleteHistoryEntry(id: Int) {
        viewModelScope.launch {
            repository.delete(id)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clear()
        }
    }

    fun loadSuggestedExpression(exp: String) {
        _expression.value = exp
        _result.value = ""
    }

    fun askGeminiToExplainCurrent() {
        val currentExp = _expression.value
        val currentRes = _result.value
        if (currentExp.isEmpty()) {
            _aiError.value = "Please enter an expression first!"
            return
        }

        val prompt = if (currentRes.isNotEmpty()) {
            "Explain the mathematical expression: '$currentExp' which evaluates to '$currentRes'. " +
                    "Break down the steps, the scientific/mathematical logic behind it (e.g., trigonometric or logarithmic principles applied), " +
                    "and give a brief real-world scenario where this calculation is useful."
        } else {
            "Explain the mathematical expression: '$currentExp'. " +
                    "Break down the steps, what scientific functions (e.g., sin, cos, ln, sqrt) are doing in it, " +
                    "and give a brief real-world scenario of its usage."
        }

        callGeminiApi(prompt)
    }

    fun askGeminiGeneral(question: String) {
        if (question.isBlank()) return
        val prompt = "You are a professional mathematician and academic tutor in a Scientific Calculator app. " +
                "The user is asking: '$question'.\n\n" +
                "Provide a step-by-step, elegant, and friendly math explanation. " +
                "At the very end of your response, if applicable, suggest a single mathematical formula or expression " +
                "that evaluates the final answer, wrapped strictly between [FORMULA] and [/FORMULA] tags. " +
                "For example: 'To solve this, use [FORMULA]sqrt(6^2 + 8^2)[/FORMULA]'. " +
                "Ensure the expression uses standard functions supported by our scientific calculator: " +
                "sqrt, cbrt, sin, cos, tan, asin, acos, atan, ln, log, abs, ^ (for power), ! (for factorial), and pi, e. " +
                "Do not include units or non-math characters in the formula tags, and use * for multiplication."

        callGeminiApi(prompt)
    }

    private fun callGeminiApi(prompt: String) {
        _aiLoading.value = true
        _aiResponse.value = null
        _aiError.value = null
        _aiSuggestedExpression.value = null

        viewModelScope.launch {
            try {
                val apiKey = BuildConfig.GEMINI_API_KEY
                if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
                    _aiError.value = "Gemini API key is missing. Please add it via the AI Studio Secrets panel."
                    _aiLoading.value = false
                    return@launch
                }

                val request = GeminiRequest(
                    contents = listOf(
                        GeminiContent(
                            parts = listOf(GeminiPart(text = prompt))
                        )
                    ),
                    systemInstruction = GeminiContent(
                        parts = listOf(GeminiPart(text = "You are a concise, helpful, and highly clear math assistant. Format your replies beautifully with neat spacing and bullets."))
                    )
                )

                val response = GeminiApiClient.service.generateContent(apiKey, request)
                val responseText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text

                if (responseText != null) {
                    _aiResponse.value = responseText
                    // Parse formula from responseText if present
                    val formulaRegex = "\\[FORMULA\\](.*?)\\[/FORMULA\\]".toRegex()
                    val matchResult = formulaRegex.find(responseText)
                    if (matchResult != null) {
                        val parsedFormula = matchResult.groupValues[1].trim()
                        if (parsedFormula.isNotEmpty()) {
                            _aiSuggestedExpression.value = parsedFormula
                        }
                    }
                } else {
                    _aiError.value = "Could not generate assistance. Please try again."
                }
            } catch (e: Exception) {
                _aiError.value = "Error: ${e.localizedMessage ?: e.message ?: "Failed to connect to AI server"}"
            } finally {
                _aiLoading.value = false
            }
        }
    }
    
    fun dismissAiError() {
        _aiError.value = null
    }
}

package com.example.calculator

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import java.util.concurrent.TimeUnit

// Model representing categories
enum class ConversionCategory {
    LENGTH, TEMPERATURE, CURRENCY
}

// Unit definitions with code, symbol, and friendly names
interface ConvertibleUnit {
    val code: String
    val displayName: String
    val symbol: String
}

enum class LengthUnit(override val code: String, override val displayName: String, override val symbol: String, val factorToMeter: Double) : ConvertibleUnit {
    METER("M", "Meters", "m", 1.0),
    KILOMETER("KM", "Kilometers", "km", 1000.0),
    CENTIMETER("CM", "Centimeters", "cm", 0.01),
    MILE("MI", "Miles", "mi", 1609.344),
    FOOT("FT", "Feet", "ft", 0.3048),
    INCH("IN", "Inches", "in", 0.0254)
}

enum class TemperatureUnit(override val code: String, override val displayName: String, override val symbol: String) : ConvertibleUnit {
    CELSIUS("C", "Celsius", "°C"),
    FAHRENHEIT("F", "Fahrenheit", "°F"),
    KELVIN("K", "Kelvin", "K")
}

enum class CurrencyUnit(override val code: String, override val displayName: String, override val symbol: String) : ConvertibleUnit {
    USD("USD", "US Dollar", "$"),
    EUR("EUR", "Euro", "€"),
    GBP("GBP", "British Pound", "£"),
    JPY("JPY", "Japanese Yen", "¥"),
    CAD("CAD", "Canadian Dollar", "C$"),
    AUD("AUD", "Australian Dollar", "A$"),
    INR("INR", "Indian Rupee", "₹"),
    CNY("CNY", "Chinese Yuan", "¥"),
    CHF("CHF", "Swiss Franc", "CHF"),
    AED("AED", "UAE Dirham", "د.إ")
}

// Retrofit interfaces for currency exchange rates
@JsonClass(generateAdapter = true)
data class ExchangeRatesResponse(
    @Json(name = "result") val result: String,
    @Json(name = "base_code") val baseCode: String,
    @Json(name = "rates") val rates: Map<String, Double>
)

interface ExchangeRateService {
    @GET("v6/latest/USD")
    suspend fun getLatestRates(): ExchangeRatesResponse
}

object ExchangeRateApiClient {
    private const val BASE_URL = "https://open.er-api.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    val service: ExchangeRateService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(ExchangeRateService::class.java)
    }
}

object UnitConverterHelper {
    
    fun convertLength(value: Double, from: LengthUnit, to: LengthUnit): Double {
        val valueInMeters = value * from.factorToMeter
        return valueInMeters / to.factorToMeter
    }

    fun convertTemperature(value: Double, from: TemperatureUnit, to: TemperatureUnit): Double {
        // Convert to Celsius first
        val celsius = when (from) {
            TemperatureUnit.CELSIUS -> value
            TemperatureUnit.FAHRENHEIT -> (value - 32.0) * 5.0 / 9.0
            TemperatureUnit.KELVIN -> value - 273.15
        }
        // Convert from Celsius to target
        return when (to) {
            TemperatureUnit.CELSIUS -> celsius
            TemperatureUnit.FAHRENHEIT -> celsius * 9.0 / 5.0 + 32.0
            TemperatureUnit.KELVIN -> celsius + 273.15
        }
    }

    fun convertCurrency(value: Double, from: CurrencyUnit, to: CurrencyUnit, rates: Map<String, Double>): Double {
        // Fallback default rates in case API rates are empty
        val defaultRates = mapOf(
            "USD" to 1.0,
            "EUR" to 0.92,
            "GBP" to 0.79,
            "JPY" to 156.5,
            "CAD" to 1.37,
            "AUD" to 1.51,
            "INR" to 83.5,
            "CNY" to 7.25,
            "CHF" to 0.90,
            "AED" to 3.67
        )

        val rateFrom = rates[from.code] ?: defaultRates[from.code] ?: 1.0
        val rateTo = rates[to.code] ?: defaultRates[to.code] ?: 1.0

        // rates are relative to USD
        val valueInUSD = value / rateFrom
        return valueInUSD * rateTo
    }
}

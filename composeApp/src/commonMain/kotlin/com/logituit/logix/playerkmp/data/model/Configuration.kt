package com.logituit.logix.playerkmp.data.model

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonIgnoreUnknownKeys

/**
 * Data model representing a configuration response.
 */
@Serializable
data class ConfigurationResponse(
    @SerialName("code") val code: Int,
    @SerialName("data") val data: List<DeviceConfiguration>,
    @SerialName("request_id") val requestId: String,
    @SerialName("status") val status: String
)

/**
 * Data model representing a device configuration.
 */
@Serializable
data class DeviceConfiguration(
    @SerialName("device_id") val deviceId: Int,
    @SerialName("device_name") val deviceName: String,
    @SerialName("device_display_ame") val deviceDisplayName: String,
    @SerialName("configs") val configs: DeviceConfigs,
)

/**
 * Data model representing device-specific configurations.
 */
@Serializable
data class DeviceConfigs(
    @SerialName("Plan-to-key ") val planToKey: String,
    @SerialName("android-mobile") val androidMobile: String,
    @SerialName("no_of_cards") val numberOfCards: CardDimensions,
    @SerialName("adConfig") private val adConfigString: String? = null,
    @SerialName("theme") val theme: String? = null
) {
    val adConfig: AdConfigContainer?
        get() = adConfigString?.let { AdConfigContainer.fromJsonString(it) }

    val parsedTheme: DynamicTheme?
        get() = theme?.let { ThemeConfigContainer.fromJsonString(it) }
}

/**
 * Data model representing card dimensions.
 */
@Serializable
data class CardDimensions(
    @SerialName("16x9") val widescreen: Double,
    @SerialName("3x4") val standard: Double
)

/**
 * Container for different ad configuration categories like frame, fence, etc.
 */
@Serializable
data class AdConfigContainer(
    @SerialName("frame") val frame: AdCategoryConfig? = null,
    @SerialName("fence") val fence: AdCategoryConfig? = null
) {
    companion object {
        fun fromJsonString(jsonString: String): AdConfigContainer? {
            return try {
                Json.decodeFromString<AdConfigContainer>(jsonString)
            } catch (e: Exception) {
                null
            }
        }
    }
}

/**
 * Container for different theme configurations.
 */
@Serializable
class ThemeConfigContainer {
    companion object {
        fun fromJsonString(jsonString: String): DynamicTheme? {
            return try {
                Json.decodeFromString<DynamicTheme>(jsonString)
            } catch (e: Exception) {
                null
            }
        }
    }
}

/**
 * Configuration for a specific ad category containing ad unit details.
 */
@OptIn(ExperimentalSerializationApi::class)
@JsonIgnoreUnknownKeys
@Serializable
data class AdCategoryConfig(
    @SerialName("gam") val gam: List<AdUnitConfig>? = null
)

/**
 * Configuration for a specific ad unit with details like id, type, and dimensions.
 */
@OptIn(ExperimentalSerializationApi::class)
@JsonIgnoreUnknownKeys
@Serializable
data class AdUnitConfig(
    @SerialName("adunitid") val adUnitId: String,
    @SerialName("adtype") val adType: String,
    @SerialName("width") val width: String,
    @SerialName("height") val height: String
)

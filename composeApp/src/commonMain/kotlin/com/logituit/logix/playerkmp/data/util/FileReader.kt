package com.logituit.logix.playerkmp.data.util

import com.logituit.logix.playerkmp.LogixLogger
import com.logituit.logix.playerkmp.util.Constants
import logixplayerkmp.composeapp.generated.resources.Res
import org.jetbrains.compose.resources.ExperimentalResourceApi

/**
 * Utility class for reading files from resources.
 * Uses the Compose Resources API for cross-platform compatibility.
 */
class FileReader {

    /**
     * Reads the configuration.json file from resources.
     *
     * @return The content of configuration.json as a string.
     */
    @OptIn(ExperimentalResourceApi::class)
    suspend fun readConfigurationJson(): String {
        return Res.readBytes(Constants.Resources.CONFIGURATION_JSON).decodeToString()
    }

    /**
     * Reads the menu.json file from resources.
     *
     * @return The content of menu.json as a string.
     */
    @OptIn(ExperimentalResourceApi::class)
    suspend fun readMenuJson(): String {
        LogixLogger.d("LogixLog","menu")
        return Res.readBytes(Constants.Resources.MENU_JSON).decodeToString()
    }

    /**
     * Reads the mobile-home.json file from resources.
     *
     * @return The content of mobile-home.json as a string.
     */
    @OptIn(ExperimentalResourceApi::class)
    suspend fun readMobileHomeJson(): String {
        return Res.readBytes(Constants.Resources.MOBILE_HOME_JSON).decodeToString()
    }

    /**
     * Reads the mobile-sports.json file from resources.
     *
     * @return The content of mobile-sports.json as a string.
     */
    @OptIn(ExperimentalResourceApi::class)
    suspend fun readMobileSportsJson(): String {
        return Res.readBytes(Constants.Resources.MOBILE_SPORTS_JSON).decodeToString()
    }

    /**
     * Reads the mobile-more.json file from resources.
     *
     * @return The content of mobile-more.json as a string.
     */
    @OptIn(ExperimentalResourceApi::class)
    suspend fun readMobileMoreJson(): String {
        return Res.readBytes(Constants.Resources.MOBILE_MORE_JSON).decodeToString()
    }

    /**
     * Reads a section JSON file from resources based on the section name.
     *
     * @param sectionName The name of the section to read the JSON file for.
     * @return The content of the section JSON file as a string, or null if the section is not found.
     */
    @OptIn(ExperimentalResourceApi::class)
    suspend fun readSectionJson(sectionName: String): String {
        val filePath =
            Constants.SECTION_JSON_FILES[sectionName] ?: "files/popular_shows.json"
        return Res.readBytes(filePath).decodeToString()
    }

    /**
     * Reads the player-detail.json file from resources.
     *
     * @return The content of player-detail.json as a string.
     */
    @OptIn(ExperimentalResourceApi::class)
    suspend fun readPlayerDetailPageJson(): String {
        return Res.readBytes(Constants.Resources.PLAYER_DETAIL_JSON).decodeToString()
    }

    /**
     * Reads the player_details_content_url.json file from resources.
     *
     * @return The content of player_details_content_url.json as a string.
     */
    @OptIn(ExperimentalResourceApi::class)
    suspend fun readContentUrlJson(): String {
        return Res.readBytes(Constants.Resources.PLAYBACK_URL_JSON).decodeToString()
    }

    @OptIn(ExperimentalResourceApi::class)
    suspend fun readPlaybackSettingsJson(): String {
        return Res.readBytes(Constants.Resources.PLAYBACK_VIDEO_SETTINGS_JSON).decodeToString()
    }
}

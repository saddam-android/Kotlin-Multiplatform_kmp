package com.logituit.logix.playerkmp.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Response model for the mobile-home API endpoint.
 */
@Serializable
data class MobileHomeResponse(
    @SerialName("code") val code: Int,
    @SerialName("data") val data: List<Carousel>,
    @SerialName("request_id") val requestId: String,
    @SerialName("status") val status: String,
    @SerialName("totalCount") val totalCount: Int
)

/**
 * Model for a carousel item in the mobile-home response.
 */
@Serializable
data class Carousel(
    @SerialName("id") val id: Int? = 0,
    @SerialName("name") val name: String,
    @SerialName("displayName") val displayName: String,
    @SerialName("fromVersion") val fromVersion: Int,
    @SerialName("toVersion") val toVersion: Int,
    @SerialName("description") val description: String,
    @SerialName("action") val action: String,
    @SerialName("actionPath") val actionPath: String,
    @SerialName("active") val active: Boolean,
    @SerialName("resultCount") val resultCount: Int,
    @SerialName("order") val order: Int,
    @SerialName("languages") val languages: List<Language>,
    @SerialName("bgImageId") val bgImageId: List<BackgroundImage>,
    @SerialName("carouselType") val carouselType: CarouselType,
    @SerialName("playlistType") val playlistType: PlaylistType,
    @SerialName("showTrayTitle") val showTrayTitle: Boolean,
    @SerialName("showMore") val showMore: Boolean,
)

/**
 * Model for a language in the carousel item.
 */
@Serializable
data class Language(
    @SerialName("id") val id: Int? = 0,
    @SerialName("name") val name: String,
    @SerialName("displayName") val displayName: String
)

/**
 * Model for a background image in the carousel item.
 */
@Serializable
data class BackgroundImage(
    @SerialName("type") val type: String,
    @SerialName("profile") val profile: String,
    @SerialName("imageLink") val imageLink: String,
    @SerialName("layoutType") val layoutType: String
)

/**
 * Model for a carousel type.
 */
@Serializable
data class CarouselType(
    @SerialName("id") val id: Int,
    @SerialName("name") val name: String,
    @SerialName("displayName") val displayName: String
)

/**
 * Model for a playlist type.
 */
@Serializable
data class PlaylistType(
    @SerialName("id") val id: Int,
    @SerialName("name") val name: String,
    @SerialName("displayName") val displayName: String
)

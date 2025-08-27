package com.logituit.logix.playerkmp.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Response model for section content API.
 * This model is designed to handle all types of section content (actors, movies, shows, etc.)
 * with a common structure but flexible content items.
 */
@Serializable
data class SectionContentResponse(
    val code: Int = 200,
    val status: String = "Success",
    @SerialName("request_id")
    val requestId: String = "",
    val totalCount: Int = 0,
    val currentPage: Int = 1,
    val pageSize: Int = 10,
    val totalPages: Int = 1,
    val data: List<ContentItem> = emptyList(),
    val title: String? = "",
    val actionPath: String? = ""
)

/**
 * Generic content item that can represent any type of content from section JSON files.
 * This flexible structure allows handling various content types with different fields.
 */
@Serializable
data class ContentItem(
    val id: Int,
    val contentId: String,
    val title: String,
    val tagline: String? = null,
    val description: String? = null,
    @SerialName("OverView")
    val overView: String? = null,
    val duration: Int? = null,
    val runtime: String? = null,
    val state: Int = 0,
    val isFree: Boolean = false,
    val contentType: ContentType? = null,
    @SerialName("SubContentType")
    val subContentType: ContentType? = null,
    @SerialName("publishedType")
    val publishedType: PublishedType? = null,
    val publishedDate: String? = null,
    val language: Language? = null,
    @SerialName("parentalRating")
    val parentalRating: ParentalRating? = null,
    val rating: List<Rating> = emptyList(),
    val images: List<Image> = emptyList(),
    @SerialName("releaseStatus")
    val releaseStatus: ReleaseStatus? = null,
    val genre: List<Genre> = emptyList(),
    @SerialName("productionHouse")
    val productionHouse: List<ProductionHouse> = emptyList(),
    val studio: Studio? = null,
    @SerialName("displayTags")
    val displayTags: List<DisplayTag> = emptyList(),
    val deeplink: Deeplink? = null,
    val partners: List<Partner> = emptyList(),
    @SerialName("customParameters")
    val customParameters: List<CustomParameter> = emptyList(),
    @SerialName("seriesMeta")
    val seriesMeta: SeriesMeta? = null,
    val preview: List<Preview> = emptyList(),
    val cast: List<Cast> = emptyList(),
    val altmeta: List<AltMeta> = emptyList(),
    val keyword: List<Keyword> = emptyList(),
    val country: Country? = null,
    val filterContentByType: List<FilterContentByType> = emptyList()
) {
    /**
     * Content type information
     */
    @Serializable
    data class ContentType(
        val id: Int = 0,
        val name: String = "",
        val displayName: String = ""
    )
    
    /**
     * Published type information
     */
    @Serializable
    data class PublishedType(
        val id: Int = 0,
        val name: String = "",
        val createdAt: String = ""
    )
    
    /**
     * Language information
     */
    @Serializable
    data class Language(
        val id: Int = 0,
        val name: String = "",
        val displayName: String = ""
    )
    
    /**
     * Parental rating information
     */
    @Serializable
    data class ParentalRating(
        val id: Int = 0,
        val name: String = "",
        val shortName: String = "",
        val tagline: String = "",
        val description: String = "",
        val warningTitle: String = "",
        val isKid: Boolean = false,
        val image: Image? = null
    )
    
    /**
     * Rating information
     */
    @Serializable
    data class Rating(
        val providerName: String = "",
        val providerDisplayName: String = "",
        val rating: Int = 0,
        val ratingLimit: Int = 0,
        val type: String = ""
    )
    
    /**
     * Image information
     */
    @Serializable
    data class Image(
        val id: Int = 0,
        val type: String = "",
        val profile: String = "",
        val imageLink: String = "",
        val layoutType: String = ""
    )
    
    /**
     * Release status information
     */
    @Serializable
    data class ReleaseStatus(
        val releasedDate: String = "",
        val OttReleasedDate: String = "",
        val tvReleasedDate: String = "",
        val budget: String = "",
        val revenue: String = ""
    )
    
    /**
     * Genre information
     */
    @Serializable
    data class Genre(
        val id: String = "",
        val name: String = "",
        val displayName: String = "",
        val image: Image? = null
    )
    
    /**
     * Production house information
     */
    @Serializable
    data class ProductionHouse(
        val name: String = "",
        val displayName: String = "",
        val description: String = "",
        val image: Image? = null
    )
    
    /**
     * Studio information
     */
    @Serializable
    data class Studio(
        val name: String = "",
        val displayName: String = ""
    )
    
    /**
     * Display tag information
     */
    @Serializable
    data class DisplayTag(
        val name: String = "",
        val displayName: String = "",
        val carouselType: String = "",
        val image: Image? = null
    )
    
    /**
     * Deeplink information
     */
    @Serializable
    data class Deeplink(
        val name: String = "",
        val link: String = ""
    )
    
    /**
     * Partner information
     */
    @Serializable
    data class Partner(
        val name: String = "",
        val displayName: String = "",
        val description: String = "",
        val image: Image? = null
    )
    
    /**
     * Custom parameter information
     */
    @Serializable
    data class CustomParameter(
        val name: String = "",
        val key: String = "",
        val value: String = ""
    )
    
    /**
     * Series meta information
     */
    @Serializable
    data class SeriesMeta(
        val index: Int = 0,
        val popularity: Int = 0,
        val episodeNumber: Int = 0,
        val parentContentId: String = "",
        val subParentContentId: String = ""
    )
    
    /**
     * Preview information
     */
    @Serializable
    data class Preview(
        val type: String = "",
        val mimetype: String = "",
        val carouselType: String = "",
        val image: Image? = null,
        val videoURL: VideoURL? = null
    )
    
    /**
     * Video URL information
     */
    @Serializable
    data class VideoURL(
        val type: String = "",
        val profile: String = "",
        val drm_enabled: Boolean = false,
        val licenceUrl: String = "",
        val contentUrl: String = "",
        val protocol: String = "",
        val encryptionType: String = "",
        val qualityBitrate: List<Int>? = null
    )
    
    /**
     * Cast information
     */
    @Serializable
    data class Cast(
        val id: String = "",
        val name: String = "",
        val displayName: String = "",
        val gender: String = "",
        val ordering: Int = 0,
        val popularity: Int = 0,
        val role: Role? = null,
        val image: Image? = null
    )
    
    /**
     * Role information
     */
    @Serializable
    data class Role(
        val name: String = "",
        val displayName: String = "",
        val image: Image? = null
    )
    
    /**
     * Alt meta information
     */
    @Serializable
    data class AltMeta(
        val title: String = "",
        val tagline: String = "",
        val description: String = "",
        val overview: String = "",
        val language: String = ""
    )
    
    /**
     * Keyword information
     */
    @Serializable
    data class Keyword(
        val name: String = "",
        val displayName: String = ""
    )
    
    /**
     * Country information
     */
    @Serializable
    data class Country(
        val displayName: String = "",
        val name: String = "",
        val imageLink: String = "",
        val shortName: String = "",
        val phoneCode: String = "",
        val active: Int = 0,
        val timezone: String = ""
    )
}

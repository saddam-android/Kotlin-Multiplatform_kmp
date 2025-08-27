package com.logituit.logix.playerkmp.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Response model for the detailPage API endpoint.
 */
@Serializable
data class PlaybackDetailsPageResponse(
    @SerialName("code")
    val code: Int? = null,
    @SerialName("data")
    val data: PlaybackDetailsPageItem? = null,
    @SerialName("request_id")
    val requestId: String? = null,
    @SerialName("status")
    val status: String? = null
)

/**
 * Model for a current selected item in the home page item.
 */
@Serializable
data class PlaybackDetailsPageItem(
    @SerialName("altmeta")
    val altmeta: List<Altmeta>? = null,
    @SerialName("cast")
    val cast: List<Cast>? = null,
    @SerialName("contentType")
    val contentType: ContentType? = null,
    @SerialName("country")
    val country: Country? = null,
    @SerialName("customParameters")
    val customParameters: List<CustomParameter>? = null,
    @SerialName("deeplink")
    val deeplink: Deeplink? = null,
    @SerialName("description")
    val description: String? = null,
    @SerialName("displayTags")
    val displayTags: List<DisplayTag>? = null,
    @SerialName("duration")
    val duration: Int? = null,
    @SerialName("genre")
    val genre: List<Genre>? = null,
    @SerialName("id")
    val id: Int? = null,
    @SerialName("images")
    val images: List<ImageXXXX>? = null,
    @SerialName("isFree")
    val isFree: Boolean? = null,
    @SerialName("language")
    val language: Language? = null,
    @SerialName("OverView")
    val overView: String? = null,
    @SerialName("parentalRating")
    val parentalRating: ParentalRating? = null,
    @SerialName("partners")
    val partners: List<Partner>? = null,
    @SerialName("preview")
    val preview: List<Preview>? = null,
    @SerialName("productionHouse")
    val productionHouse: List<ProductionHouse>? = null,
    @SerialName("publishedDate")
    val publishedDate: String? = null,
    @SerialName("publishedType")
    val publishedType: PublishedType? = null,
    @SerialName("rating")
    val rating: List<Rating>? = null,
    @SerialName("releaseStatus")
    val releaseStatus: ReleaseStatus? = null,
    @SerialName("runtime")
    val runtime: String? = null,
    @SerialName("seriesMeta")
    val seriesMeta: SeriesMeta? = null,
    @SerialName("studio")
    val studio: Studio? = null,
    @SerialName("subContentType")
    val subContentType: ContentType? = null,
    @SerialName("tagline")
    val tagline: String? = null,
    @SerialName("title")
    val title: String? = null,
    @SerialName("contentId")
    val contentId: String? = null
)

/**
 * Response model for the publishedType.
 */
@Serializable
data class PublishedType(
    @SerialName("id")
    val id: String? = null,
    @SerialName("name")
    val name: String? = null,
    @SerialName("createdAt")
    val createdAt: String? = null
)


/**
 * Response model for the Cast.
 */
@Serializable
data class Cast(
    @SerialName("displayName")
    val displayName: String? = null,
    @SerialName("gender")
    val gender: String? = null,
    @SerialName("Id")
    val id: Int? = null,
    @SerialName("image")
    val image: ImageXXXX? = null,
    @SerialName("name")
    val name: String? = null,
    @SerialName("ordering")
    val ordering: Int? = null,
    @SerialName("popularity")
    val popularity: Int? = null,
    @SerialName("role")
    val role: Role? = null
)

/**
 * Response model for the Role.
 */
@Serializable
data class Role(
    @SerialName("displayName")
    val displayName: String? = null,
    @SerialName("image")
    val image: ImageXXXX? = null,
    @SerialName("name")
    val name: String? = null
)

/**
 * Response model for the Custom Parameter.
 */
@Serializable
data class CustomParameter(
    @SerialName("key")
    val key: String? = null,
    @SerialName("name")
    val name: String? = null,
    @SerialName("value")
    val value: String? = null
)

/**
 * Response model for the Genere.
 */

@Serializable
data class Genre(
    @SerialName("displayName")
    val displayName: String? = null,
    @SerialName("image")
    val image: ImageXXXX? = null,
    @SerialName("name")
    val name: String? = null
)

/**
 * Response model for the image of the current asset.
 */
@Serializable
data class Image(
    @SerialName("imageLink")
    val imageLink: String? = null,
    @SerialName("layoutType")
    val layoutType: String? = null,
    @SerialName("profile")
    val profile: String? = null,
    @SerialName("type")
    val type: String? = null
)

/**
 * Response model for Parental Rating.
 */
@Serializable
data class ParentalRating(
    @SerialName("description")
    val description: String? = null,
    @SerialName("image")
    val image: Image? = null,
    @SerialName("isKid")
    val isKid: Boolean? = null,
    @SerialName("name")
    val name: String? = null,
    @SerialName("shortName")
    val shortName: String? = null,
    @SerialName("tagline")
    val tagline: String? = null,
    @SerialName("warningTitle")
    val warningTitle: String? = null
)

/**
 * Response model for the Country.
 */
@Serializable
data class Country(
    @SerialName("active")
    val active: Int? = null,
    @SerialName("displayName")
    val displayName: String? = null,
    @SerialName("id")
    val id: Int? = null,
    @SerialName("imageLink")
    val imageLink: String? = null,
    @SerialName("name")
    val name: String? = null,
    @SerialName("phoneCode")
    val phoneCode: String? = null,
    @SerialName("shortName")
    val shortName: String? = null,
    @SerialName("timezone")
    val timezone: String? = null
)

/**
 * Response model for the Studio.
 */
@Serializable
data class Studio(
    @SerialName("displayName")
    val displayName: String? = null,
    @SerialName("id")
    val id: Int? = null,
    @SerialName("name")
    val name: String? = null
)

/**
 * Response model for the Series Meta.
 */
@Serializable
data class SeriesMeta(
    @SerialName("episodeNumber")
    val episodeNumber: Int? = null,
    @SerialName("index")
    val index: Int? = null,
    @SerialName("parentContentId")
    val parentContentId: String? = null,
    @SerialName("popularity")
    val popularity: Int? = null,
    @SerialName("subParentContentId")
    val subParentContentId: String? = null
)

/**
 * Response model for the Release Status.
 */
@Serializable
data class ReleaseStatus(
    @SerialName("budget")
    val budget: String? = null,
    @SerialName("OttReleasedDate")
    val ottReleasedDate: String? = null,
    @SerialName("releasedDate")
    val releasedDate: String? = null,
    @SerialName("revenue")
    val revenue: String? = null,
    @SerialName("tvReleasedDate")
    val tvReleasedDate: String? = null
)

/**
 * Response model for the Rating.
 */
@Serializable
data class Rating(
    @SerialName("providerDisplayName")
    val providerDisplayName: String? = null,
    @SerialName("providerName")
    val providerName: String? = null,
    @SerialName("rating")
    val rating: Int? = null,
    @SerialName("ratingLimit")
    val ratingLimit: Int? = null,
    @SerialName("type")
    val type: String? = null
)

/**
 * Response model for the Preview.
 */
@Serializable
data class Preview(
    @SerialName("carouselType")
    val carouselType: String? = null,
    @SerialName("image")
    val image: ImageXXXX? = null,
    @SerialName("mimetype")
    val mimetype: String? = null,
    @SerialName("type")
    val type: String? = null,
    @SerialName("videoURL")
    val videoURL: VideoURL? = null
)

/**
 * Response model for the Video URL.
 */
@Serializable
data class VideoURL(
    @SerialName("contentUrl")
    val contentUrl: String? = null,
    @SerialName("drm_enabled")
    val drmEnabled: Boolean? = null,
    @SerialName("encryptionType")
    val encryptionType: String? = null,
    @SerialName("licenceUrl")
    val licenceUrl: String? = null,
    @SerialName("profile")
    val profile: String? = null,
    @SerialName("protocol")
    val protocol: String? = null,
    @SerialName("qualityBitrate")
    val qualityBitrate: List<QualityBitrate?>? = null,
    @SerialName("type")
    val type: String? = null
)

/**
 * Response model for the Bitrate Quality of the asset.
 */
@Serializable
data class QualityBitrate(
    @SerialName("displayName")
    val displayName: String? = null,
    @SerialName("maxRange")
    val maxRange: Int? = null,
    @SerialName("minRange")
    val minRange: Int? = null,
    @SerialName("name")
    val name: String? = null
)

/**
 * Response model for the Partner.
 */
@Serializable
data class Partner(
    @SerialName("description")
    val description: String? = null,
    @SerialName("displayName")
    val displayName: String? = null,
    @SerialName("Id")
    val id: Int? = null,
    @SerialName("image")
    val image: ImageXXXX? = null,
    @SerialName("name")
    val name: String? = null
)

/**
 * Response model for the Genre.
 */
/*@Serializable
data class Genre(
    @SerialName("displayName")
    val displayName: String? = null,
    @SerialName("image")
    val image: ImageXXXX? = null,
    @SerialName("name")
    val name: String? = null
)*/

/**
 * Response model for the DisplayTag.
 */
@Serializable
data class DisplayTag(
    @SerialName("carouselType")
    val carouselType: String? = null,
    @SerialName("displayName")
    val displayName: String? = null,
    @SerialName("id")
    val id: Int? = null,
    @SerialName("image")
    val image: ImageXXXX? = null,
    @SerialName("name")
    val name: String? = null
)

/**
 * Response model for the DisplayTag.
 */
@Serializable
data class Deeplink(
    @SerialName("link")
    val link: String? = null,
    @SerialName("name")
    val name: String? = null
)

/**
 * Response model for the ImageXXXX.
 */

@Serializable
data class ImageXXXX(
    @SerialName("imageLink")
    val imageLink: String? = null,
    @SerialName("layoutType")
    val layoutType: String? = null,
    @SerialName("profile")
    val profile: String? = null,
    @SerialName("type")
    val type: String? = null
)

/**
 * Response model for the ContentType.
 */
@Serializable
data class ContentType(
    @SerialName("displayName")
    val displayName: String?,
    @SerialName("name")
    val name: String?,
    @SerialName("id")
    val id: Int? = 0
)

/**
 * Response model for the AltMeta.
 */
@Serializable
data class Altmeta(
    @SerialName("description")
    val description: String? = null,
    @SerialName("language")
    val language: String? = null,
    @SerialName("overview")
    val overview: String? = null,
    @SerialName("tagline")
    val tagline: String? = null,
    @SerialName("title")
    val title: String? = null
)

/**
 * Response model for the Production House.
 */
@Serializable
data class ProductionHouse(
    @SerialName("description")
    val description: String? = null,
    @SerialName("displayName")
    val displayName: String? = null,
    @SerialName("image")
    val image: ImageXXXX? = null,
    @SerialName("name")
    val name: String? = null
)
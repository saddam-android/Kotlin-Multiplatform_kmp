package com.logituit.logix.playerkmp.data.model.content

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ContentResponse(
    @SerialName("id") var id: Int? = null,
    @SerialName("contentId") var contentId: String? = null,
    @SerialName("title") var title: String? = null,
    @SerialName("tagline") var tagline: String? = null,
    @SerialName("description") var description: String? = null,
    @SerialName("OverView") var OverView: String? = null,
    @SerialName("duration") var duration: Int? = null,
    @SerialName("runtime") var runtime: String? = null,
    @SerialName("state") var state: Int? = null,
    @SerialName("isFree") var isFree: Boolean? = null,
    @SerialName("contentType") var contentType: ContentType? = ContentType(),
    @SerialName("publishedDate") var publishedDate: String? = null,
    @SerialName("language") var language: Language? = Language(),
    @SerialName("parentalRating") var parentalRating: ParentalRating? = ParentalRating(),
    @SerialName("images") var images: ArrayList<Images> = arrayListOf(),
    @SerialName("genre") var genre: ArrayList<Genre> = arrayListOf(),
    @SerialName("deeplink") var deeplink: Deeplink? = Deeplink(),
    @SerialName("preview") var preview: ArrayList<Preview> = arrayListOf(),
    @SerialName("cast") var cast: ArrayList<Cast> = arrayListOf(),
)
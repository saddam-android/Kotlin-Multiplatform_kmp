package com.logituit.logix.playerkmp.data.model.content

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Image (

  @SerialName("type"       ) var type       : String? = null,
  @SerialName("profile"    ) var profile    : String? = null,
  @SerialName("imageLink"  ) var imageLink  : String? = null,
  @SerialName("layoutType" ) var layoutType : String? = null

)
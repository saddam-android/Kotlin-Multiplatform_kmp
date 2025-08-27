package com.logituit.logix.playerkmp.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Represents the overall menu response structure.
 */
@Serializable
data class MenuResponse(
    @SerialName("code") val code: Int? = 0,
    @SerialName("data") val `data`: List<MenuGroup>? = null,
    @SerialName("request_id") val requestId: String? = null,
    @SerialName("status") val status: String? = null
)

/**
 * Represents a group of menus.
 */
@Serializable
data class MenuGroup(
    @SerialName("id") val id: Int? = 0,
    @SerialName("menu_group_name") val menuGroupName: String? = null,
    @SerialName("menu_group_display_name") val menuGroupDisplayName: String? = null,
    @SerialName("menu") val menuItems: List<MenuItem>? = null
)

/**
 * Represents an individual menu item.
 */
@Serializable
data class MenuItem(
    @SerialName("id") val id: Int,
    @SerialName("name") val name: String,
    @SerialName("toVersion") val toVersion: Int,
    @SerialName("fromVersion") val fromVersion: Int,
    @SerialName("displayType") val displayType: DisplayType,
    @SerialName("navigationType") val navigationType: NavigationType,
    @SerialName("details") val details: MenuItemDetails
)

/**
 * Represents the display type of a menu item.
 */
@Serializable
data class DisplayType(
    @SerialName("name") val name: String,
    @SerialName("displayName") val displayName: String
)

/**
 * Represents the navigation type of a menu item.
 */
@Serializable
data class NavigationType(
    @SerialName("name") val name: String,
    @SerialName("displayName") val displayName: String
)

/**
 * Represents the details of a menu item.
 */
@Serializable
data class MenuItemDetails(
    @SerialName("name") val name: String,
    @SerialName("displayName") val displayName: String,
    @SerialName("typeId") val typeId: Int,
    @SerialName("menuType") val menuType: MenuType,
    @SerialName("key") val key: String,
    @SerialName("data") val data: String? = null,
    @SerialName("primaryParameter") val primaryParameter: String? = null,
    @SerialName("secondaryParameter") val secondaryParameter: String? = null,
    @SerialName("selectedImageLink") val selectedImageLink: String,
    @SerialName("unselectedImageLink") val unselectedImageLink: String? = null,
    @SerialName("focusImageLink") val focusImageLink: String? = null,
    @SerialName("ordering") val ordering: Int? = null,
    @SerialName("contentUrl") val contentUrl: String? = null
)

/**
 * Represents the type of a menu item.
 */
@Serializable
data class MenuType(
    @SerialName("id") val id: Int,
    @SerialName("name") val name: String,
    @SerialName("displayName") val displayName: String
)

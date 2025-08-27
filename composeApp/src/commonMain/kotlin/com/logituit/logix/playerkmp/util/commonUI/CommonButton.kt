package com.logituit.logix.playerkmp.util.commonUI

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.size
import androidx.compose.material.Button
import androidx.compose.material.ButtonColors
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.ButtonElevation
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image

import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource


@Composable
fun CommonButton(
    modifier: Modifier = Modifier,
    buttonType: CommonButtonType = CommonButtonType.ContainedButton,
    buttonPrimaryText: String = "",
    buttonSecondaryText: String = "",
    primaryTextProperties: CommonButtonTextProperties = CommonButtonTextProperties(),
    secondaryTextProperties: CommonButtonTextProperties = CommonButtonTextProperties(),
    contentDescription: String? = null,
    onClick: () -> Unit,
    buttonState: CommonButtonState = CommonButtonState.ENABLED,
    shape: Shape = MaterialTheme.shapes.small,
    buttonColor: ButtonColors? = ButtonDefaults.buttonColors(),
    elevation: ButtonElevation? = ButtonDefaults.elevation(),
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    clickLabel: String? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    iconButtonConfig: CommonIconButtonProperties = CommonIconButtonProperties(),
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .semantics(mergeDescendants = true) {
                this.contentDescription = contentDescription ?: ""
            },
//            .clickable(onClickLabel = clickLabel, onClick = onClick),
        interactionSource = interactionSource,
        elevation = elevation,
        enabled = buttonState.enabled,
        shape = shape,
        border = if (buttonType is CommonButtonType.OutlinedButton) buttonType.border else border,
        contentPadding = contentPadding,
        content = if (buttonType is CommonButtonType.CustomButton) {
            // If buttonType is CustomButton, set the content to the custom content
            buttonType.content
        } else {
            // If buttonType is not CustomButton
            {
                if (buttonState != CommonButtonState.LOADING) {
                    // If buttonState is not LOADING, display the button content
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // Display icon if its position is at the start
                        if (iconButtonConfig.position == ImagePosition.START) LoadIconButtonImage(
                            iconButtonConfig
                        )
                        // Display text block with  text
                        ShowText(
                            buttonPrimaryText,
                            primaryTextProperties,
                            buttonSecondaryText,
                            secondaryTextProperties,
                            contentDescription,
                            buttonState,
                        )
                        // Display icon if its position is at the end
                        if (iconButtonConfig.position == ImagePosition.END) LoadIconButtonImage(
                            iconButtonConfig
                        )
                    }
                }
            }
        },
        colors = buttonColor ?: when (buttonType) {
            is CommonButtonType.ContainedButton -> ButtonDefaults.buttonColors()
            is CommonButtonType.TextButton -> ButtonDefaults.buttonColors()
            is CommonButtonType.OutlinedButton -> ButtonDefaults.outlinedButtonColors()
            is CommonButtonType.CustomButton -> ButtonDefaults.buttonColors()
        },
    )

}

@Composable
fun ShowText(
    primaryButtonText: String,
    buttonTextConfig: CommonButtonTextProperties,
    secondaryButtonText: String,
    secondaryTextConfiguration: CommonButtonTextProperties,
    contentDescription: String?,
    buttonState: CommonButtonState
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        if (primaryButtonText.isNotBlank()) {
            CommonText(
                modifier = buttonTextConfig.modifier.semantics
                {
                    // to prevent accessibility Service from reading the text set on the Text, when Content Description is set to the parent,
                    // pass empty Annotated String to text
                    if (!contentDescription.isNullOrEmpty()) {
                        this.text = AnnotatedString("")
                    }
                },
                text = primaryButtonText,
                textColor = if (buttonState == CommonButtonState.ENABLED) {
                    buttonTextConfig.color
                } else
                    buttonTextConfig.color.copy(alpha = 0.3f),
                commonTextProperty = buttonTextConfig.commonTextProperty,
            )
        }
        if (secondaryButtonText.isNotBlank()) {
            CommonText(
                modifier = secondaryTextConfiguration.modifier.semantics
                {
                    if (!contentDescription.isNullOrEmpty()) {
                        this.text = AnnotatedString("")
                    }
                },
                text = secondaryButtonText,
                textColor = secondaryTextConfiguration.color,
                commonTextProperty = secondaryTextConfiguration.commonTextProperty,
            )
        }
    }

}

@Composable
private fun LoadIconButtonImage(iconButtonConfig: CommonIconButtonProperties) {
    if (iconButtonConfig.image != null) {
        Image(
            painter = painterResource(iconButtonConfig.image),
            contentDescription = null,
            contentScale = iconButtonConfig.contentScale,
            modifier = Modifier.size(iconButtonConfig.size),
        )
    }
}

sealed class CommonButtonType {
    data object TextButton : CommonButtonType()
    data object ContainedButton : CommonButtonType()
    data class OutlinedButton(val border: BorderStroke) : CommonButtonType()
    data class CustomButton(val content: @Composable RowScope.() -> Unit) : CommonButtonType()
}




data class CommonIconButtonProperties(
    val image: DrawableResource? = null,
    val position: ImagePosition = ImagePosition.START,
    val size: Dp = 24.dp,
    val contentScale: ContentScale = ContentScale.Fit
)

enum class ImagePosition {
    START,
    END,
}

enum class CommonButtonState(val enabled: Boolean) {
    LOADING(enabled = false),
    ENABLED(enabled = true),
}

data class CommonButtonTextProperties(
    val modifier: Modifier = Modifier,
    val textType: CommonTextType = CommonTextType.NormalText,
    val color: Color = Color.Gray,
    val commonTextProperty: CommonTextProperty = CommonTextProperty(),
)

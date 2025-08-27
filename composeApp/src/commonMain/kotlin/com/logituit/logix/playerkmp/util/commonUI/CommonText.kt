package com.logituit.logix.playerkmp.util.commonUI

import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import com.logituit.logix.playerkmp.data.model.BorderStrokeItem
import com.logituit.logix.playerkmp.util.CommonFunctions


@Composable
fun CommonText(
    text: String,
    modifier: Modifier = Modifier,
    textColor: Color = MaterialTheme.colors.onPrimary,
    commonTextProperty: CommonTextProperty = CommonTextProperty()
) {

    val textModifier: Modifier = commonTextProperty.borderConfig?.let{
        modifier
    } ?: modifier

    val alignment: TextAlign = CommonFunctions.getTextAlignment(commonTextProperty.textAlign)
    Text(
        text = text,
        modifier = textModifier,
        letterSpacing = commonTextProperty.letterSpacing,
        fontStyle = commonTextProperty.fontStyle,
        fontWeight = commonTextProperty.fontWeight,
        fontSize = commonTextProperty.fontSize,
        fontFamily = commonTextProperty.fontFamily,
        textDecoration = commonTextProperty.textDecoration,
        lineHeight = commonTextProperty.lineHeight,
        overflow = commonTextProperty.overflow,
        softWrap = commonTextProperty.softWrap,
        maxLines = commonTextProperty.maxLines,
        textAlign = alignment,
        color = textColor,
    )
}




sealed class CommonTextType {
    data object NormalText : CommonTextType()
}

data class CommonTextProperty(
    val fontSize: TextUnit = TextUnit.Unspecified,
    val fontStyle: FontStyle? = null,
    val fontWeight: FontWeight? = null,
    val fontFamily: FontFamily? = null,
    val letterSpacing: TextUnit = TextUnit.Unspecified,
    val textDecoration: TextDecoration? = null,
    val textAlign: PlatformInformation.AlignmentType = PlatformInformation.AlignmentType.START,
    val lineHeight: TextUnit = TextUnit.Unspecified,
    val overflow: TextOverflow = TextOverflow.Clip,
    val softWrap: Boolean = false,
    val maxLines: Int = Int.MAX_VALUE,
    val onTextLayout: (TextLayoutResult) -> Unit = {},
    val borderConfig: BorderStrokeItem? = null
)

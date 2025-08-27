
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Text
import androidx.compose.material.TextFieldDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.logituit.logix.playerkmp.manager.NavigationManager
import com.logituit.logix.playerkmp.ui.drawerNavigation.navigationBar.NavRoutes.SETTINGS
import com.logituit.logix.playerkmp.ui.viewmodel.MobileHomeViewModel
import com.logituit.logix.playerkmp.ui.viewmodel.SettingsViewModel
import com.logituit.logix.playerkmp.ui.viewmodel.UserSessionViewModel
import com.logituit.logix.playerkmp.util.Constants
import com.logituit.logix.playerkmp.util.Constants.Navigation.SOURCE
import com.logituit.logix.playerkmp.util.Constants.UIConstants.CARD_IMAGE_URL
import com.logituit.logix.playerkmp.util.Constants.UIConstants.CONTENT_ID
import com.logituit.logix.playerkmp.util.Constants.UIConstants.INVALID_KEY
import com.logituit.logix.playerkmp.util.Constants.UIConstants.KEY_MESSAGE
import com.logituit.logix.playerkmp.util.Constants.UIConstants.SUCCESS_MESSAGE
import com.logituit.logix.playerkmp.util.Constants.UIConstants.TEXTFIELD_PLACEHOLDER
import com.logituit.logix.playerkmp.util.Constants.UIConstants.TITLE
import com.logituit.logix.playerkmp.util.Constants.UIConstants.TRAY_NAME
import com.logituit.logix.playerkmp.util.Constants.UIConstants.WELCOME_MESSAGE
import org.koin.compose.koinInject

@Composable
fun UserLogin() {
    val userSessionViewModel = koinInject<UserSessionViewModel>()
    val settingsViewModel = koinInject<SettingsViewModel>()
    val mobileHomeViewModel = koinInject<MobileHomeViewModel>()

    var inputField by remember { mutableStateOf(TextFieldValue("")) }
    var showError by remember { mutableStateOf(false) }
    val navigationManager = koinInject<NavigationManager>()

    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    var isFocused by remember { mutableStateOf(false) }

    val formattedText = inputField.text
    val isKeyValid = userSessionViewModel.isKeyValid(formattedText)
    val buttonEnabled = userSessionViewModel.isButtonEnabled(formattedText)

    if (isFocused) {
        keyboardController?.show()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            Text(
                text = WELCOME_MESSAGE,
                color = MaterialTheme.colorScheme.onPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = KEY_MESSAGE,
                color = MaterialTheme.colorScheme.onPrimary,
                fontSize = 16.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = inputField,
                onValueChange = { newValue ->
                    inputField = userSessionViewModel.formatInputField(newValue)
                },
                textStyle = TextStyle(
                    color = MaterialTheme.colorScheme.onSecondary,
                    fontSize = 18.sp,
                    textAlign = TextAlign.Center
                ),
                placeholder = {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = TEXTFIELD_PLACEHOLDER,
                            color = MaterialTheme.colorScheme.onSecondary,
                            fontSize = 18.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .onFocusChanged { isFocused = it.isFocused },
                keyboardOptions = KeyboardOptions.Default.copy(
                    keyboardType = KeyboardType.Number
                ),
                singleLine = true,
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.primary,
                    textColor = MaterialTheme.colorScheme.onSecondary,
                    cursorColor = MaterialTheme.colorScheme.secondary,
                    placeholderColor = MaterialTheme.colorScheme.onSecondary
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    showError = !isKeyValid
                    focusManager.clearFocus()

                    if (isKeyValid) {
                        userSessionViewModel.saveLogin(true)
                        settingsViewModel.login()

                        val currentBackStackEntry = navigationManager.navHostController?.previousBackStackEntry
                        val source = currentBackStackEntry?.savedStateHandle?.get<String>(SOURCE)

                        val previousEntry = navigationManager.navHostController?.previousBackStackEntry
                        val cardImageUrl =
                            previousEntry?.savedStateHandle?.get<String>(CARD_IMAGE_URL)
                        val contentID = previousEntry?.savedStateHandle?.get<String>(CONTENT_ID)
                        val trayName = previousEntry?.savedStateHandle?.get<String>(TRAY_NAME)
                        val title = previousEntry?.savedStateHandle?.get<String>(TITLE)

                        navigationManager.navHostController?.popBackStack()
                        if (source == SETTINGS) {
                            navigationManager.navigate(
                                route = SETTINGS,
                                popUpToRoute = SETTINGS,
                                isInclusive = true,
                            )
                        } else if (Constants.IS_MINI_PLAYER_ENABLED) {
                            contentID.let { mobileHomeViewModel.playVideo(it.toString()) }
                        } else {
                            navigationManager.navigate(
                                route = "playerDetails/$contentID/$trayName/$title"
                            )
                        }
                    }
                },
                enabled = buttonEnabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    backgroundColor = MaterialTheme.colorScheme.primary,
                    disabledBackgroundColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    disabledContentColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f)
                )
            ) {
                Text(
                    text = SUCCESS_MESSAGE,
                    color = MaterialTheme.colorScheme.onSecondary
                )
            }


            if (showError && !isKeyValid) {
                Text(
                    text = INVALID_KEY,
                    color = MaterialTheme.colorScheme.onSecondary,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
        }
    }
}


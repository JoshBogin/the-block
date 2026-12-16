package com.openlane.theblock.app.login.presentation

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.openlane.theblock.R
import com.openlane.theblock.core.presentation.LightStatusBarIcons
import com.openlane.theblock.ui.theme.LoginHeroDark
import com.openlane.theblock.ui.theme.LoginHeroLight
import com.openlane.theblock.ui.theme.LoginHeroSubtitle
import com.openlane.theblock.ui.theme.TheBlockAppTheme
import kotlinx.coroutines.flow.collectLatest

@Composable
fun LoginScreen(
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = hiltViewModel(),
) {
    val canSubmit by viewModel.canSubmit.collectAsStateWithLifecycle()
    val isSigningIn by viewModel.isSigningIn.collectAsStateWithLifecycle()
    val invalidCredentials by viewModel.invalidCredentials.collectAsStateWithLifecycle()
    val signInFailed by viewModel.signInFailed.collectAsStateWithLifecycle()
    val username = rememberTextFieldState()
    val password = rememberTextFieldState()

    LightStatusBarIcons()

    LaunchedEffect(username) {
        snapshotFlow { username.text.toString() }.collectLatest(viewModel::onUsernameChange)
    }
    LaunchedEffect(password) {
        snapshotFlow { password.text.toString() }.collectLatest(viewModel::onPasswordChange)
    }

    LoginContent(
        username = username,
        password = password,
        canSubmit = canSubmit,
        isSigningIn = isSigningIn,
        invalidCredentials = invalidCredentials,
        signInFailed = signInFailed,
        onSubmit = viewModel::onSubmit,
        modifier = modifier,
    )
}

@Composable
private fun LoginContent(
    username: TextFieldState,
    password: TextFieldState,
    canSubmit: Boolean,
    isSigningIn: Boolean,
    invalidCredentials: Boolean,
    signInFailed: Boolean,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(if (isSystemInDarkTheme()) LoginHeroDark else LoginHeroLight)
            .tireTracks(Color.White.copy(alpha = 0.07f)),
    ) {
        LoginHero(
            Modifier
                .weight(1f)
                .statusBarsPadding(),
        )
        LoginForm(
            username = username,
            password = password,
            canSubmit = canSubmit,
            isSigningIn = isSigningIn,
            invalidCredentials = invalidCredentials,
            signInFailed = signInFailed,
            onSubmit = onSubmit,
            modifier = Modifier.fillMaxHeight(0.5f),
        )
    }
}

@Composable
private fun LoginHero(modifier: Modifier = Modifier) {
    Column(
        verticalArrangement = Arrangement.spacedBy(28.dp, Alignment.CenterVertically),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 28.dp, vertical = 32.dp),
    ) {
        Image(
            painter = painterResource(R.drawable.ic_openlane_logo_white),
            contentDescription = stringResource(R.string.openlane),
            modifier = Modifier.size(width = 128.dp, height = 16.dp),
        )
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = stringResource(R.string.app_name),
                style = typography.displaySmall,
                color = Color.White,
            )
            Text(
                text = stringResource(R.string.login_tagline),
                style = typography.bodyLarge,
                color = LoginHeroSubtitle,
                modifier = Modifier.widthIn(max = 300.dp),
            )
        }
    }
}

@Composable
private fun LoginForm(
    username: TextFieldState,
    password: TextFieldState,
    canSubmit: Boolean,
    isSigningIn: Boolean,
    invalidCredentials: Boolean,
    signInFailed: Boolean,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    val errorRes = when {
        invalidCredentials -> R.string.login_invalid
        signInFailed -> R.string.login_failed
        else -> null
    }
    val invalidMessage: (@Composable () -> Unit)? = errorRes?.let { { Text(stringResource(it)) } }

    Surface(
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        color = colorScheme.surface,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .imePadding()
                .padding(start = 24.dp, end = 24.dp, top = 32.dp, bottom = 24.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.login_title),
                    style = typography.headlineSmall,
                    color = colorScheme.secondary,
                )
                Text(
                    text = stringResource(R.string.login_subtitle),
                    style = typography.bodyLarge,
                    color = colorScheme.onSurfaceVariant,
                )
            }
            FieldLabel(R.string.login_username) {
                OutlinedTextField(
                    state = username,
                    placeholder = { Text(stringResource(R.string.login_username_hint)) },
                    lineLimits = TextFieldLineLimits.SingleLine,
                    keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, imeAction = ImeAction.Next),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentType = ContentType.Username },
                )
            }
            FieldLabel(R.string.login_password) {
                OutlinedSecureTextField(
                    state = password,
                    placeholder = { Text(stringResource(R.string.login_password_hint)) },
                    textObfuscationMode = if (passwordVisible) {
                        TextObfuscationMode.Visible
                    } else {
                        TextObfuscationMode.RevealLastTyped
                    },
                    trailingIcon = {
                        PasswordVisibilityToggle(
                            visible = passwordVisible,
                            onToggle = { passwordVisible = !passwordVisible },
                        )
                    },
                    isError = errorRes != null,
                    supportingText = invalidMessage,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    onKeyboardAction = { onSubmit() },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentType = ContentType.Password },
                )
            }
            SignInButton(
                enabled = canSubmit,
                loading = isSigningIn,
                onClick = onSubmit,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

@Composable
private fun FieldLabel(
    @StringRes label: Int,
    modifier: Modifier = Modifier,
    field: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = modifier) {
        Text(
            text = stringResource(label),
            style = typography.labelMedium,
            color = colorScheme.onSurfaceVariant,
        )
        field()
    }
}

@Composable
private fun PasswordVisibilityToggle(
    visible: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IconButton(onClick = onToggle, modifier = modifier) {
        Icon(
            painter = painterResource(if (visible) R.drawable.ic_visibility_off else R.drawable.ic_visibility),
            contentDescription = stringResource(
                if (visible) R.string.login_hide_password else R.string.login_show_password,
            ),
        )
    }
}

@Composable
private fun SignInButton(
    enabled: Boolean,
    loading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = colorScheme.tertiary,
            contentColor = colorScheme.onTertiary,
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
    ) {
        if (loading) {
            CircularProgressIndicator(
                strokeWidth = 2.dp,
                color = colorScheme.onTertiary,
                modifier = Modifier.size(20.dp),
            )
        } else {
            Text(text = stringResource(R.string.login_submit), style = typography.labelLarge)
            Spacer(Modifier.width(10.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

// Two faint bands of tire-tread chevrons, angled across the hero like the design.
private fun Modifier.tireTracks(color: Color) = drawWithCache {
    val unit = 1.dp.toPx()
    val chevron = Path().apply {
        moveTo(2 * unit, 3 * unit)
        lineTo(9 * unit, 9 * unit)
        lineTo(16 * unit, 3 * unit)
    }
    val stroke = Stroke(width = 3 * unit, cap = StrokeCap.Round, join = StrokeJoin.Round)
    onDrawBehind {
        rotate(degrees = -24f, pivot = Offset(size.width / 2, 240 * unit)) {
            for (bandTop in listOf(285f, 345f)) {
                for (row in 0 until 3) {
                    var x = -60 * unit
                    while (x < size.width + 110 * unit) {
                        translate(left = x, top = (bandTop + row * 14) * unit) {
                            drawPath(chevron, color, style = stroke)
                        }
                        x += 18 * unit
                    }
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun LoginContentPreview() {
    TheBlockAppTheme {
        LoginContent(
            username = TextFieldState("Josh"),
            password = TextFieldState(),
            canSubmit = false,
            isSigningIn = false,
            invalidCredentials = false,
            signInFailed = false,
            onSubmit = {},
        )
    }
}

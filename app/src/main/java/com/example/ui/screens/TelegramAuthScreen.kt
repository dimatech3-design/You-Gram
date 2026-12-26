package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.core.net.toUri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import kotlinx.coroutines.delay
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.telegram.TelegramAuthState
import com.example.ui.components.AnimatedAuthHeroBanner
import com.example.ui.components.AnimatedAuthStepIndicator
import com.example.ui.components.AnimatedOtpBoxes
import com.example.ui.components.QrCodeView
import com.example.ui.theme.MonoFontFamily

private data class CountryCode(
    val flag: String,
    val name: String,
    val dialCode: String,
    val example: String,
)

private val COUNTRIES = listOf(
    CountryCode("🇷🇺", "Россия", "+7", "999 123 45 67"),
    CountryCode("🇰🇿", "Казахстан", "+7", "701 123 45 67"),
    CountryCode("🇧🇾", "Беларусь", "+375", "29 123 45 67"),
    CountryCode("🇺🇦", "Украина", "+380", "50 123 45 67"),
    CountryCode("🇺🇿", "Узбекистан", "+998", "90 123 45 67"),
    CountryCode("🇰🇬", "Кыргызстан", "+996", "555 123 456"),
    CountryCode("🇦🇲", "Армения", "+374", "77 123 456"),
    CountryCode("🇬🇪", "Грузия", "+995", "555 12 34 56"),
    CountryCode("🇦🇿", "Азербайджан", "+994", "50 123 45 67"),
    CountryCode("🇹🇯", "Таджикистан", "+992", "90 123 45 67"),
    CountryCode("🇲🇩", "Молдова", "+373", "68 123 456"),
    CountryCode("🇩🇪", "Германия", "+49", "151 23456789"),
    CountryCode("🇵🇱", "Польша", "+48", "501 234 567"),
    CountryCode("🇹🇷", "Турция", "+90", "532 123 45 67"),
    CountryCode("🇦🇪", "ОАЭ", "+971", "50 123 4567"),
    CountryCode("🇬🇧", "Великобритания", "+44", "7700 900123"),
    CountryCode("🇺🇸", "США", "+1", "415 555 0123"),
    CountryCode("🇪🇸", "Испания", "+34", "612 34 56 78"),
    CountryCode("🇫🇷", "Франция", "+33", "6 12 34 56 78"),
    CountryCode("🇮🇹", "Италия", "+39", "312 345 6789"),
    CountryCode("🇨🇿", "Чехия", "+420", "601 123 456"),
    CountryCode("🇮🇱", "Израиль", "+972", "50 123 4567"),
    CountryCode("🇬🇷", "Греция", "+30", "691 234 5678"),
    CountryCode("🇨🇳", "Китай", "+86", "138 0013 8000"),
    CountryCode("🇯🇵", "Япония", "+81", "90 1234 5678"),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelegramAuthScreen(
    authState: TelegramAuthState,
    errorText: String?,
    statusText: String? = null,
    connectionLabel: String = "",
    isSubmitting: Boolean = false,
    onBack: () -> Unit,
    onConnect: () -> Unit,
    onSubmitPhone: (String) -> Unit,
    onRequestQr: () -> Unit,
    onSubmitCode: (String) -> Unit,
    onResendCode: () -> Unit,
    onChangePhone: () -> Unit,
    onResetSession: () -> Unit,
    onSubmitPassword: (String) -> Unit,
    onLogOut: () -> Unit,
    onClearError: () -> Unit = {},
) {
    BackHandler {
        if (authState is TelegramAuthState.WaitCode || authState is TelegramAuthState.WaitQr) onChangePhone() else onBack()
    }
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val otpFocusRequester = remember { FocusRequester() }
    var copiedBanner by remember { mutableStateOf(false) }

    var selectedCountry by remember { mutableStateOf(COUNTRIES.first()) }
    var showCountrySheet by remember { mutableStateOf(false) }
    var localPhone by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var lastSubmittedCode by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var remainingSec by remember { mutableIntStateOf(0) }
    var resendTrigger by remember { mutableIntStateOf(0) }

    val waitCodePhone = (authState as? TelegramAuthState.WaitCode)?.phone
    val waitCodeLen = (authState as? TelegramAuthState.WaitCode)?.codeLength ?: 0
    val waitCodeTimeout = (authState as? TelegramAuthState.WaitCode)?.timeoutSec ?: 0

    // Reset OTP input only when entering WaitCode for a new phone/length, not on state refresh
    LaunchedEffect(waitCodePhone, waitCodeLen) {
        if (waitCodePhone != null) {
            code = ""
            lastSubmittedCode = ""
        }
    }

    LaunchedEffect(waitCodePhone, waitCodeTimeout, resendTrigger) {
        if (waitCodePhone != null && waitCodeTimeout > 0) {
            remainingSec = waitCodeTimeout
            while (remainingSec > 0) {
                delay(1000L)
                remainingSec -= 1
            }
        } else {
            remainingSec = 0
        }
    }

    val stepIndex = when (authState) {
        is TelegramAuthState.WaitPhone, is TelegramAuthState.WaitQr -> 0
        is TelegramAuthState.WaitCode -> 1
        is TelegramAuthState.WaitPassword -> 2
        is TelegramAuthState.Ready -> 3
        else -> -1
    }

    LaunchedEffect(copiedBanner) {
        if (copiedBanner) {
            delay(2000L)
            copiedBanner = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        cs.primaryContainer.copy(alpha = 0.28f),
                        cs.background,
                        cs.background,
                    )
                )
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(
                    onClick = {
                        if (authState is TelegramAuthState.WaitCode || authState is TelegramAuthState.WaitQr) onChangePhone() else onBack()
                    }
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Назад")
                }
                if (stepIndex in 0..2) {
                    AnimatedAuthStepIndicator(stepIndex = stepIndex, totalSteps = 3)
                }
                Spacer(Modifier.width(48.dp))
            }

            Spacer(Modifier.height(10.dp))

            // Hero You Gram Emblem Banner with ambient animated glow
            AnimatedAuthHeroBanner(
                connectionLabel = connectionLabel,
                isConnecting = authState is TelegramAuthState.Connecting || isSubmitting,
            )

            Spacer(Modifier.height(14.dp))

            // Main animated step card
            Surface(
                shape = RoundedCornerShape(30.dp),
                color = cs.surfaceContainerLowest.copy(alpha = 0.96f),
                tonalElevation = 1.dp,
                shadowElevation = 4.dp,
                border = BorderStroke(
                    width = 0.9.dp,
                    color = cs.outlineVariant.copy(alpha = 0.6f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(
                        animationSpec = spring(
                            dampingRatio = 0.80f,
                            stiffness = Spring.StiffnessMediumLow,
                        )
                    ),
            ) {
                AnimatedContent(
                    targetState = authState,
                    transitionSpec = {
                        fun rank(s: TelegramAuthState): Int = when (s) {
                            is TelegramAuthState.MissingSecrets -> -2
                            is TelegramAuthState.Idle -> -1
                            is TelegramAuthState.Connecting -> 0
                            is TelegramAuthState.WaitPhone -> 1
                            is TelegramAuthState.WaitQr -> 2
                            is TelegramAuthState.WaitCode -> 3
                            is TelegramAuthState.WaitPassword -> 4
                            is TelegramAuthState.Ready -> 5
                            is TelegramAuthState.Error -> 6
                        }
                        val forward = rank(targetState) >= rank(initialState)
                        val slideIn = slideInHorizontally(
                            animationSpec = spring(
                                dampingRatio = 0.82f,
                                stiffness = Spring.StiffnessMediumLow,
                            )
                        ) { full -> if (forward) full / 3 else -full / 3 }
                        val slideOut = slideOutHorizontally(
                            animationSpec = tween(220, easing = FastOutSlowInEasing)
                        ) { full -> if (forward) -full / 4 else full / 4 }
                        (slideIn + fadeIn(tween(240)) + scaleIn(initialScale = 0.95f, animationSpec = tween(240))) togetherWith
                            (slideOut + fadeOut(tween(180)) + scaleOut(targetScale = 0.96f, animationSpec = tween(180)))
                    },
                    label = "tgAuthStep",
                ) { state ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 22.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        when (state) {
                            is TelegramAuthState.MissingSecrets -> {
                                Icon(Icons.Rounded.Key, contentDescription = null, tint = cs.primary, modifier = Modifier.size(44.dp))
                                Text("Остался один шаг", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Text(
                                    "Открой панель Secrets в AI Studio и добавь:\n• TELEGRAM_API_ID\n• TELEGRAM_API_HASH\nПосле пересборки вход по номеру заработает сразу при запуске.",
                                    fontSize = 13.sp,
                                    color = cs.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                                OutlinedButton(onClick = onBack, shape = CircleShape, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                                    Text("Открыть You Gram")
                                }
                            }

                            is TelegramAuthState.Idle -> {
                                Text("Вход в Telegram", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Text(
                                    "Войдите, чтобы загрузить свои реальные чаты и сообщения прямо в You Gram.",
                                    fontSize = 13.sp,
                                    color = cs.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                                Button(onClick = onConnect, shape = CircleShape, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                                    Text("Подключиться", fontWeight = FontWeight.SemiBold)
                                }
                            }

                            is TelegramAuthState.Connecting -> {
                                Spacer(Modifier.height(8.dp))
                                CircularProgressIndicator()
                                Text("Соединение с Telegram…", fontSize = 14.sp, color = cs.onSurfaceVariant)
                                Spacer(Modifier.height(8.dp))
                            }

                            is TelegramAuthState.WaitPhone -> {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Ваш телефон", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        "Выберите страну и введите номер Telegram",
                                        fontSize = 13.sp,
                                        color = cs.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                    )
                                }

                                // Country Selector Card with smooth crossfade
                                Surface(
                                    onClick = { showCountrySheet = true },
                                    shape = RoundedCornerShape(20.dp),
                                    color = cs.surfaceContainerHigh,
                                    border = BorderStroke(0.8.dp, cs.outlineVariant.copy(alpha = 0.55f)),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    AnimatedContent(
                                        targetState = selectedCountry,
                                        transitionSpec = {
                                            (fadeIn(tween(180)) + slideInHorizontally { it / 6 }) togetherWith
                                                (fadeOut(tween(140)) + slideOutHorizontally { -it / 6 })
                                        },
                                        label = "countrySwitch",
                                    ) { country ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(country.flag, fontSize = 25.sp)
                                            Spacer(Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(country.name, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                                                Text(
                                                    "Код страны ${country.dialCode}",
                                                    fontSize = 12.sp,
                                                    color = cs.onSurfaceVariant,
                                                    fontFamily = MonoFontFamily,
                                                )
                                            }
                                            Icon(Icons.Rounded.ChevronRight, contentDescription = "Выбрать страну", tint = cs.onSurfaceVariant)
                                        }
                                    }
                                }

                                // Phone Number Field with fixed dial code prefix
                                OutlinedTextField(
                                    value = localPhone,
                                    onValueChange = { raw ->
                                        if (!errorText.isNullOrBlank()) onClearError()
                                        val digits = raw.filter { it.isDigit() }
                                        val dialDigits = selectedCountry.dialCode.filter { it.isDigit() }
                                        localPhone = when {
                                            // If user pastes full +7999... strip leading dial code so it won't double
                                            dialDigits == "7" && digits.length == 11 && (digits.startsWith("7") || digits.startsWith("8")) ->
                                                digits.drop(1)
                                            digits.startsWith(dialDigits) && digits.length > dialDigits.length + 6 ->
                                                digits.removePrefix(dialDigits)
                                            else -> digits.take(12)
                                        }
                                    },
                                    label = { Text("Номер телефона") },
                                    placeholder = { Text(selectedCountry.example, fontFamily = MonoFontFamily) },
                                    prefix = {
                                        Text(
                                            "${selectedCountry.dialCode} ",
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = MonoFontFamily,
                                            color = cs.primary,
                                        )
                                    },
                                    textStyle = TextStyle(
                                        fontFamily = MonoFontFamily,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = 0.5.sp,
                                    ),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    singleLine = true,
                                    shape = RoundedCornerShape(20.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                )

                                val fullPreview = selectedCountry.dialCode + localPhone.filter { it.isDigit() }
                                AnimatedVisibility(
                                    visible = localPhone.isNotEmpty(),
                                    enter = expandVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
                                    exit = shrinkVertically() + fadeOut(),
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = cs.primaryContainer.copy(alpha = 0.65f),
                                        border = BorderStroke(0.7.dp, cs.primary.copy(alpha = 0.28f)),
                                    ) {
                                        Text(
                                            text = "Код придёт на: $fullPreview",
                                            fontSize = 12.sp,
                                            color = cs.onPrimaryContainer,
                                            fontFamily = MonoFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                        )
                                    }
                                }

                                Button(
                                    onClick = { onSubmitPhone(fullPreview) },
                                    enabled = !isSubmitting && localPhone.filter { it.isDigit() }.length >= 6,
                                    shape = CircleShape,
                                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("request_code_button"),
                                ) {
                                    if (isSubmitting) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            strokeWidth = 2.dp,
                                            color = cs.onPrimary,
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text("Отправляем…", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                    } else {
                                        Text("Получить код", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }

                                FilledTonalButton(
                                    onClick = onRequestQr,
                                    enabled = !isSubmitting,
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("qr_login_button"),
                                ) {
                                    Icon(Icons.Rounded.QrCode2, contentDescription = null, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Войти по QR-коду (без SMS/кода)", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }

                            is TelegramAuthState.WaitQr -> {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Вход по QR-коду", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        "Работает мгновенно, без SMS и ожидания кода",
                                        fontSize = 13.sp,
                                        color = cs.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                    )
                                }

                                QrCodeView(data = state.link, size = 210.dp)

                                Text(
                                    text = "Telegram → Настройки → Устройства → Подключить устройство",
                                    fontSize = 12.sp,
                                    color = cs.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )

                                Button(
                                    onClick = {
                                        runCatching {
                                            val intent = Intent(Intent.ACTION_VIEW, state.link.toUri())
                                            context.startActivity(intent)
                                        }
                                    },
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("open_qr_link_button"),
                                ) {
                                    Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Открыть в Telegram", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            val cm = context.getSystemService(ClipboardManager::class.java)
                                            cm?.setPrimaryClip(ClipData.newPlainText("Telegram QR Link", state.link))
                                            copiedBanner = true
                                        },
                                        shape = CircleShape,
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("copy_qr_link_button"),
                                    ) {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(if (copiedBanner) "Скопировано" else "Ссылка", fontSize = 13.sp)
                                    }
                                    OutlinedButton(
                                        onClick = onChangePhone,
                                        shape = CircleShape,
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("back_to_phone_button"),
                                    ) {
                                        Text("По номеру", fontSize = 13.sp)
                                    }
                                }
                            }

                            is TelegramAuthState.WaitCode -> {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Введите код", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        "Мы отправили ${state.codeLength}-значный код ${state.deliveryLabel}",
                                        fontSize = 13.sp,
                                        color = cs.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                    )
                                }

                                // Phone pill with Edit button
                                Surface(
                                    onClick = onChangePhone,
                                    shape = CircleShape,
                                    color = cs.surfaceContainerHigh,
                                    border = BorderStroke(0.8.dp, cs.outlineVariant.copy(alpha = 0.55f)),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(state.phone, fontWeight = FontWeight.Bold, fontSize = 14.sp, fontFamily = MonoFontFamily)
                                        Spacer(Modifier.width(8.dp))
                                        Icon(Icons.Rounded.Edit, contentDescription = "Изменить номер", tint = cs.primary, modifier = Modifier.size(16.dp))
                                    }
                                }

                                // Animated OTP boxes with blinking caret, bouncy digit pop-in & error shake
                                AnimatedOtpBoxes(
                                    code = code,
                                    codeLength = state.codeLength,
                                    hasError = !errorText.isNullOrBlank(),
                                    errorKey = errorText,
                                    focusRequester = otpFocusRequester,
                                    onTapBoxes = {
                                        runCatching { otpFocusRequester.requestFocus() }
                                        keyboardController?.show()
                                    },
                                    onCodeChange = { raw ->
                                        val cleaned = raw.filter { it.isDigit() }.take(state.codeLength)
                                        if (cleaned != code && !errorText.isNullOrBlank()) {
                                            onClearError()
                                        }
                                        code = cleaned
                                        if (cleaned.length < state.codeLength) {
                                            lastSubmittedCode = ""
                                        } else if (cleaned != lastSubmittedCode && !isSubmitting) {
                                            lastSubmittedCode = cleaned
                                            onSubmitCode(cleaned)
                                        }
                                    },
                                )

                                Text(
                                    text = "Открой чат «Telegram» (Служебные уведомления) и введи самый последний код.",
                                    fontSize = 12.sp,
                                    color = cs.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )

                                Button(
                                    onClick = {
                                        lastSubmittedCode = code
                                        onSubmitCode(code)
                                    },
                                    enabled = !isSubmitting && code.length >= 4,
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("submit_code_button"),
                                ) {
                                    if (isSubmitting) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = cs.onPrimary,
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text("Проверяем…", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                    } else {
                                        Text("Подтвердить код", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                ) {
                                    val resendLabel = when {
                                        remainingSec > 0 -> "Повтор через ${remainingSec} с"
                                        state.nextDeliveryLabel != null -> "Снова (${state.nextDeliveryLabel})"
                                        else -> "Отправить снова"
                                    }
                                    TextButton(
                                        onClick = {
                                            code = ""
                                            lastSubmittedCode = ""
                                            resendTrigger += 1
                                            onResendCode()
                                        },
                                        enabled = !isSubmitting && remainingSec == 0,
                                        modifier = Modifier.testTag("resend_code_button"),
                                    ) {
                                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(resendLabel, fontSize = 12.sp)
                                    }
                                    TextButton(
                                        onClick = {
                                            code = ""
                                            lastSubmittedCode = ""
                                            onChangePhone()
                                        },
                                        modifier = Modifier.testTag("change_phone_button"),
                                    ) {
                                        Text("Другой номер", fontSize = 12.sp)
                                    }
                                }

                                FilledTonalButton(
                                    onClick = {
                                        code = ""
                                        lastSubmittedCode = ""
                                        onRequestQr()
                                    },
                                    enabled = !isSubmitting,
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("qr_fallback_button"),
                                ) {
                                    Icon(Icons.Rounded.QrCode2, contentDescription = null, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Войти по QR-коду (без кода)", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                }

                                OutlinedButton(
                                    onClick = {
                                        code = ""
                                        lastSubmittedCode = ""
                                        onResetSession()
                                    },
                                    enabled = !isSubmitting,
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("reset_session_button"),
                                ) {
                                    Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Сбросить и запросить заново", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                }

                                if (state.serverDebug.isNotBlank()) {
                                    val meta = buildString {
                                        append("Ответ сервера: ").append(state.serverDebug)
                                        if (state.requestedAtLabel.isNotBlank()) {
                                            append(" • ").append(state.requestedAtLabel)
                                        }
                                    }
                                    Text(
                                        text = meta,
                                        fontSize = 10.sp,
                                        color = cs.onSurfaceVariant.copy(alpha = 0.72f),
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }

                            is TelegramAuthState.WaitPassword -> {
                                Icon(Icons.Rounded.Lock, contentDescription = null, tint = cs.primary, modifier = Modifier.size(44.dp))
                                Text("Облачный пароль", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                                if (state.hint.isNotBlank()) {
                                    Text("Подсказка: ${state.hint}", fontSize = 13.sp, color = cs.onSurfaceVariant)
                                }
                                OutlinedTextField(
                                    value = password,
                                    onValueChange = {
                                        password = it
                                        if (!errorText.isNullOrBlank()) onClearError()
                                    },
                                    label = { Text("Пароль 2FA") },
                                    visualTransformation = PasswordVisualTransformation(),
                                    singleLine = true,
                                    shape = RoundedCornerShape(20.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Button(
                                    onClick = { onSubmitPassword(password) },
                                    enabled = !isSubmitting && password.isNotEmpty(),
                                    shape = CircleShape,
                                    modifier = Modifier.fillMaxWidth().height(52.dp),
                                ) {
                                    if (isSubmitting) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = cs.onPrimary,
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text("Входим…", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                    } else {
                                        Text("Войти", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }

                            is TelegramAuthState.Ready -> {
                                val checkScale = remember { Animatable(0.4f) }
                                LaunchedEffect(Unit) {
                                    checkScale.animateTo(
                                        targetValue = 1f,
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioLowBouncy,
                                            stiffness = Spring.StiffnessMediumLow,
                                        ),
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = cs.primaryContainer,
                                    modifier = Modifier
                                        .size(72.dp)
                                        .graphicsLayer {
                                            scaleX = checkScale.value
                                            scaleY = checkScale.value
                                        },
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = cs.primary, modifier = Modifier.size(46.dp))
                                    }
                                }
                                Text("Вы в Telegram!", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    "Чаты и сообщения синхронизированы напрямую с серверами Telegram.",
                                    fontSize = 13.sp,
                                    color = cs.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                                Button(onClick = onBack, shape = CircleShape, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                                    Text("Открыть чаты")
                                }
                                OutlinedButton(onClick = onLogOut, shape = CircleShape, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                                    Text("Выйти из аккаунта")
                                }
                            }

                            is TelegramAuthState.Error -> {
                                Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = cs.error, modifier = Modifier.size(44.dp))
                                Text("Ошибка подключения", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = cs.error)
                                Text(state.message, fontSize = 13.sp, color = cs.onSurfaceVariant, textAlign = TextAlign.Center)
                                Button(onClick = onConnect, shape = CircleShape, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                                    Text("Повторить")
                                }
                            }
                        }

                        AnimatedVisibility(
                            visible = !statusText.isNullOrBlank(),
                            enter = expandVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
                            exit = shrinkVertically() + fadeOut(),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = cs.primaryContainer.copy(alpha = 0.72f),
                                border = BorderStroke(0.7.dp, cs.primary.copy(alpha = 0.25f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Rounded.Info, contentDescription = null, tint = cs.onPrimaryContainer, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(statusText.orEmpty(), color = cs.onPrimaryContainer, fontSize = 12.sp)
                                }
                            }
                        }

                        AnimatedVisibility(
                            visible = !errorText.isNullOrBlank(),
                            enter = expandVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
                            exit = shrinkVertically() + fadeOut(),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = cs.errorContainer.copy(alpha = 0.78f),
                                border = BorderStroke(0.7.dp, cs.error.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = cs.onErrorContainer, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(errorText.orEmpty(), color = cs.onErrorContainer, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            TextButton(onClick = onBack) {
                Text("Пропустить и открыть интерфейс", color = cs.onSurfaceVariant, fontSize = 13.sp)
            }
            Spacer(Modifier.height(18.dp))
        }
    }

    // Searchable Country Code Picker Sheet
    if (showCountrySheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var countrySearch by remember { mutableStateOf("") }
        val filtered = remember(countrySearch) {
            val q = countrySearch.trim().lowercase()
            if (q.isEmpty()) COUNTRIES
            else COUNTRIES.filter { it.name.lowercase().contains(q) || it.dialCode.contains(q) }
        }
        ModalBottomSheet(
            onDismissRequest = { showCountrySheet = false },
            sheetState = sheetState,
            containerColor = cs.surfaceContainerLow,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
            ) {
                Text("Выберите страну", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = countrySearch,
                    onValueChange = { countrySearch = it },
                    placeholder = { Text("Поиск страны или кода…") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = CircleShape,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(10.dp))
                LazyColumn(modifier = Modifier.height(380.dp)) {
                    items(filtered) { country ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    selectedCountry = country
                                    showCountrySheet = false
                                }
                                .padding(horizontal = 10.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(country.flag, fontSize = 24.sp)
                            Spacer(Modifier.width(12.dp))
                            Text(country.name, fontSize = 15.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                            Text(country.dialCode, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = cs.primary)
                        }
                        HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.35f))
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

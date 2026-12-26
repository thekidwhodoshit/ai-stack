package me.rerere.rikkahub.ui

import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import me.rerere.rikkahub.R
import me.rerere.hugeicons.HugeIcons
import me.rerere.hugeicons.stroke.AiMagic
import me.rerere.hugeicons.stroke.ArrowLeft01

/**
 * App lock (rikkahub/apply-compat.sh edit 8): a full-screen gate over the whole app,
 * shown when the app opens after being backgrounded longer than the configured cooldown.
 *
 * It asks the DEVICE for its own screen lock. Two paths, split at API 30 (R):
 *   - API 30+: framework BiometricPrompt with BIOMETRIC_WEAK | DEVICE_CREDENTIAL -
 *     biometric first, credential fallback. The non-deprecated path, no additional
 *     library; needs USE_BIOMETRIC, declared as a normal permission by the patch
 *     script. DEVICE_CREDENTIAL alone would mean strictly PIN/pattern/password - the
 *     deprecated intent it replaces bundled biometrics in, so WEAK is what keeps them.
 *   - API 26-29: KeyguardManager's confirm-credential intent, deprecated on the newest
 *     API levels but the supported credential-only path below R - suppressed there on
 *     purpose, with a comment.
 * On a device without a screen lock the gate explains how to set one instead of
 * prompting (isDeviceSecure == false).
 *
 * Behavior (operator request, 2026-12-14): while locked the gate does not just cover
 * the app - on a cold start RouteActivity renders ONLY this gate (the app does not
 * compose until the first unlock, see appLockEverUnlocked), and the gate animates in
 * and out (fade + scale) so the unlock transition hides the content's first
 * composition. The "<" button (onDismissed) leaves without unlocking: the app goes to
 * the background and the gate re-arms for the next open.
 *
 * Engagement lives in RouteActivity (onStart plus a cold-start pass from the
 * composition side effect, because the settings snapshot may not have arrived by the
 * first onStart); this file is only the surface. Dismissing the system prompt keeps
 * the gate - the Unlock button re-prompts.
 *
 * The gate is reusable for other surfaces (apply-compat.sh edit 10 reuses it for the
 * Settings lock via SettingsLockGate): every instance holds its own remembered state -
 * nothing static - and promptTitle / promptSubtitle let the second gate speak for its
 * own target without changing the default wording.
 */
@Composable
fun AppLockOverlay(
    locked: Boolean,
    onUnlocked: () -> Unit,
    modifier: Modifier = Modifier,
    onDismissed: (() -> Unit)? = null,
    promptTitle: String = stringResource(R.string.app_lock_prompt_title),
    promptSubtitle: String = stringResource(R.string.app_lock_prompt_subtitle),
) {
    AnimatedVisibility(
        visible = locked,
        enter = fadeIn() + scaleIn(initialScale = 0.94f),
        exit = fadeOut() + scaleOut(targetScale = 0.96f),
    ) {
        val context = LocalContext.current
        val keyguard = remember(context) {
            context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        }
        val deviceSecure = keyguard?.isDeviceSecure == true
        var promptAttempt by remember { mutableStateOf(0) }
        var activeSignal by remember { mutableStateOf<CancellationSignal?>(null) }
        val launcher = rememberLauncherForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                onUnlocked()
            }
            // Dismissed: stay locked; the Unlock button re-prompts.
        }
        DisposableEffect(Unit) {
            onDispose {
                activeSignal?.cancel()
            }
        }
        LaunchedEffect(deviceSecure, promptAttempt) {
            val manager = keyguard ?: return@LaunchedEffect
            if (!deviceSecure) return@LaunchedEffect
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                // A cancelled signal cannot be reused - every attempt gets a fresh one.
                activeSignal?.cancel()
                val signal = CancellationSignal()
                activeSignal = signal
                val callback = object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
                        onUnlocked()
                    }
                }
                BiometricPrompt.Builder(context)
                    .setTitle(promptTitle)
                    .setSubtitle(promptSubtitle)
                    .setAllowedAuthenticators(
                        BiometricManager.Authenticators.BIOMETRIC_WEAK or
                            BiometricManager.Authenticators.DEVICE_CREDENTIAL
                    )
                    .build()
                    .authenticate(signal, ContextCompat.getMainExecutor(context), callback)
            } else {
                // API 26-29: the framework BiometricPrompt gained the credential-only
                // authenticator in R; below that the deprecated intent is the supported
                // credential-only path. Suppressed deliberately, and scoped to this one call.
                @Suppress("DEPRECATION")
                val intent = manager.createConfirmDeviceCredentialIntent(
                    promptTitle,
                    promptSubtitle,
                )
                intent?.let { launcher.launch(it) }
            }
        }
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .then(modifier),
            color = MaterialTheme.colorScheme.surface,
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                if (onDismissed != null) {
                    // "<" - leave without unlocking. The host decides what leaving means
                    // (app lock: background the task; settings lock: nothing opened).
                    IconButton(
                        onClick = onDismissed,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(start = 8.dp, top = 8.dp),
                    ) {
                        Icon(
                            imageVector = HugeIcons.ArrowLeft01,
                            contentDescription = null,
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    // Shape badge in the app's own design language (the assistant header and
                    // the settings warning card use the same MaterialShapes treatment).
                    Box(
                        modifier = Modifier
                            .size(112.dp)
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant,
                                MaterialShapes.Cookie12Sided.toShape(),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = HugeIcons.AiMagic,
                            contentDescription = null,
                            modifier = Modifier.size(44.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "AIStack",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Black,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (deviceSecure) {
                            stringResource(R.string.app_lock_locked_message)
                        } else {
                            stringResource(R.string.app_lock_no_device_lock)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    if (deviceSecure) {
                        Spacer(modifier = Modifier.height(32.dp))
                        Button(
                            onClick = { promptAttempt++ },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(text = stringResource(R.string.app_lock_unlock))
                        }
                    }
                }
            }
        }
    }
}

/**
 * Settings lock (rikkahub/apply-compat.sh edit 10): the edit-8 gate as THE ROUTE -
 * [content] (the Settings page) does not compose until the gate passes, so a failed
 * or skipped unlock leaves Settings unopened (operator request, 2026-12-14: "it does
 * not show settings immediately... otherwise nothing opens").
 *
 * Lifecycle: the gate engages on entry when [enabled] and the cooldown since the last
 * leave has expired (secondsSinceLeave == Long.MAX_VALUE means "never left" - first
 * entry always locks). Leaving Settings after a PASSED unlock (this route's disposal
 * - including going deeper into a sub-page and coming back) calls [onLeave], which
 * stamps the cooldown clock on the activity; the clock survives this route's
 * disposal. Leaving WITHOUT passing (biometric failed, prompt dismissed, "<" pressed)
 * does NOT stamp - the clock keeps its old value, so the very next entry locks again.
 * Dismissing the prompt or pressing "<" calls [onDismissed] - the host pops the
 * route, so nothing opens. Passing flips to [content] with a fade+scale, which also
 * covers the page's first composition.
 *
 * Entered-while-disabled never gates: toggling the lock ON while already inside
 * Settings must not lock the operator mid-visit (passed starts at !enabled), and
 * toggling it OFF opens instantly.
 */
@Composable
fun SettingsLockGate(
    enabled: Boolean,
    cooldownSeconds: Int,
    secondsSinceLeave: Long,
    onLeave: () -> Unit,
    onDismissed: () -> Unit,
    content: @Composable () -> Unit,
) {
    var passed by rememberSaveable { mutableStateOf(!enabled) }
    DisposableEffect(Unit) {
        onDispose {
            // Only a PASSED visit starts the grace window. A failed or dismissed gate
            // leaves the clock untouched, so re-entering locks again - "<" + re-enter
            // used to restart the countdown and skip the lock entirely (exploit,
            // operator report, 2026-12-14).
            if (passed) onLeave()
        }
    }
    val locked = enabled && !passed &&
        (secondsSinceLeave == Long.MAX_VALUE || secondsSinceLeave >= cooldownSeconds * 1000L)
    AnimatedContent(
        targetState = locked,
        transitionSpec = {
            (fadeIn() + scaleIn(initialScale = 0.97f)) togetherWith
                (fadeOut() + scaleOut(targetScale = 0.97f))
        },
        label = "SettingsLockGate",
    ) { isLocked ->
        if (isLocked) {
            AppLockOverlay(
                locked = true,
                onUnlocked = { passed = true },
                onDismissed = onDismissed,
                promptSubtitle = stringResource(R.string.app_lock_settings_prompt_subtitle),
            )
        } else {
            content()
        }
    }
}

package com.example.ui.components

import android.content.Context
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.BuildConfig
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

object AdMobManager {
    private const val TAG = "AdMobManager"
    private const val TEST_BANNER_UNIT_ID = "ca-app-pub-3940256099942544/9214589741"
    private val initialized = AtomicBoolean(false)

    val bannerAdUnitId: String
        get() = BuildConfig.ADMOB_BANNER_AD_UNIT_ID.takeIf { it.isNotBlank() } ?: TEST_BANNER_UNIT_ID

    /**
     * Initializes the Google Mobile Ads SDK off the main thread so cold-start latency
     * remains minimal on low-end Android devices.
     */
    fun initializeAsync(context: Context) {
        if (!initialized.compareAndSet(false, true)) return
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                MobileAds.initialize(appContext) {
                    Log.d(TAG, "Google Mobile Ads SDK initialized")
                }
            } catch (e: Exception) {
                Log.w(TAG, "AdMob initialization skipped: ${e.message}")
            }
        }
    }
}

/**
 * Lifecycle-safe Anchored Adaptive Banner Ad for Jetpack Compose.
 * - Uses BoxWithConstraints to compute container width dynamically (foldable/tablet safe).
 * - Automatically pauses, resumes, and destroys the underlying AdView to prevent memory leaks.
 * - Collapses cleanly when offline or if no ad fills so farmer workflows are never obstructed.
 */
@Composable
fun KisanAdMobBanner(
    modifier: Modifier = Modifier,
    adUnitId: String = AdMobManager.bannerAdUnitId
) {
    if (LocalInspectionMode.current) return

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var adLoaded by remember(adUnitId) { mutableStateOf(false) }
    var adFailed by remember(adUnitId) { mutableStateOf(false) }

    if (adFailed) return

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .testTag("admob_banner_container"),
        contentAlignment = Alignment.Center
    ) {
        val widthDp = maxWidth.value.toInt().coerceAtLeast(320)
        val adView = remember(adUnitId, widthDp) {
            runCatching {
                AdView(context).apply {
                    this.adUnitId = adUnitId
                    setAdSize(
                        AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, widthDp)
                    )
                    adListener = object : AdListener() {
                        override fun onAdLoaded() {
                            adLoaded = true
                            adFailed = false
                        }

                        override fun onAdFailedToLoad(error: LoadAdError) {
                            Log.d("KisanAdMobBanner", "Banner ad failed to load (${error.code}): ${error.message}")
                            adLoaded = false
                            adFailed = true
                        }
                    }
                    loadAd(AdRequest.Builder().build())
                }
            }.onFailure { err ->
                Log.w("KisanAdMobBanner", "Banner AdView unavailable: ${err.message}")
                adFailed = true
            }.getOrNull()
        }

        if (adView == null) return@BoxWithConstraints

        DisposableEffect(lifecycleOwner, adView) {
            val observer = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_RESUME -> runCatching { adView.resume() }
                    Lifecycle.Event.ON_PAUSE -> runCatching { adView.pause() }
                    else -> Unit
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
                runCatching { adView.destroy() }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (adLoaded) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                Text(
                    text = "Ad",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .align(Alignment.End)
                        .padding(end = 8.dp, top = 2.dp)
                )
            }
            AndroidView(
                factory = { adView },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

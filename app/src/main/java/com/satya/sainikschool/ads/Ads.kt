package com.satya.sainikschool.ads

import android.content.Context
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.AgeRestrictedTreatment
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.satya.sainikschool.BuildConfig

object Ads {
    /** False in release builds until the real AdMob IDs are set in gradle.properties. */
    val enabled: Boolean = BuildConfig.ADMOB_BANNER_ID.isNotEmpty()

    /**
     * The audience includes children under 13, so every user is treated as a child:
     * G-rated, non-personalised ads only (Play Families policy). Do not relax this.
     */
    fun init(context: Context) {
        if (!enabled) return
        MobileAds.setRequestConfiguration(
            RequestConfiguration.Builder()
                .setAgeRestrictedTreatment(AgeRestrictedTreatment.CHILD)
                .setMaxAdContentRating(RequestConfiguration.MAX_AD_CONTENT_RATING_G)
                .build()
        )
        Thread { MobileAds.initialize(context) }.start()
    }
}

/**
 * Labelled banner for a screen's bottom bar. Its space is reserved while loading, so it never
 * slides under a finger, and it disappears when no ad is available (e.g. offline).
 * Never use it on the exam screen.
 */
@Composable
fun BannerAd() {
    if (!Ads.enabled) return
    var failed by remember { mutableStateOf(false) }
    if (failed) return
    Surface(color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            HorizontalDivider()
            Text(
                "Advertisement", Modifier.padding(vertical = 2.dp),
                style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                val context = LocalContext.current
                val width = maxWidth.value.toInt()
                val size = remember(width) { AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, width) }
                val adView = remember(size) {
                    AdView(context).apply {
                        adUnitId = BuildConfig.ADMOB_BANNER_ID
                        setAdSize(size)
                        adListener = object : AdListener() {
                            override fun onAdFailedToLoad(error: LoadAdError) { failed = true }
                        }
                        loadAd(AdRequest.Builder().build())
                    }
                }
                DisposableEffect(adView) { onDispose { adView.destroy() } }
                LifecycleResumeEffect(adView) {
                    adView.resume()
                    onPauseOrDispose { adView.pause() }
                }
                androidx.compose.runtime.key(adView) {
                    AndroidView(factory = { adView }, modifier = Modifier.height(size.height.dp))
                }
            }
        }
    }
}

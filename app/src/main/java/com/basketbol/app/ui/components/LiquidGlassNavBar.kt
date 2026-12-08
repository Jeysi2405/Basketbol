package com.basketbol.app.ui.components

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Bottom clearance required so scrollable tab content can scroll completely above the
 * floating liquid glass pill navigation bar while still visibly sliding behind it.
 */
val LocalFloatingNavBarBottomPadding = compositionLocalOf<Dp> { 0.dp }

data class LiquidGlassNavItem<T>(
    val id: T,
    val label: String,
    val icon: ImageVector,
    val hasBadge: Boolean = false
)

/**
 * Shared geometric & interactive state connecting the floating liquid glass pill with the
 * live backdrop AGSL refraction layer rendered on the content behind it.
 */
@Stable
class LiquidGlassBackdropState {
    var rootBounds by mutableStateOf(Rect.Zero)
    var pillBoundsInRoot by mutableStateOf(Rect.Zero)
    var touchPosInRoot by mutableStateOf(Offset.Zero)
    var isTouched by mutableStateOf(false)
    var touchGlow by mutableFloatStateOf(0f)

    fun pillRectInBackdrop(): Rect {
        if (pillBoundsInRoot.isEmpty || rootBounds.isEmpty) return Rect.Zero
        return pillBoundsInRoot.translate(-rootBounds.left, -rootBounds.top)
    }

    fun touchPosInBackdrop(): Offset {
        if (rootBounds.isEmpty) return Offset.Zero
        return Offset(
            x = touchPosInRoot.x - rootBounds.left,
            y = touchPosInRoot.y - rootBounds.top
        )
    }
}

@Composable
fun rememberLiquidGlassBackdropState(): LiquidGlassBackdropState {
    return remember { LiquidGlassBackdropState() }
}

/**
 * AGSL backdrop shader modeled directly on bilalgursen/liquid-glass (engine.ts):
 * - Capsule pill SDF with dual tight + ambient drop shadow outside the pill
 * - Curved Glisse bezel refraction: pull = bend * (1 - sqrt((2 - x) * x))
 * - RGB chromatic dispersion along the curved bevel rim
 * - 16-tap golden-angle spiral Gaussian frost inside the glass body
 * - Vibrancy boost, adaptive light/dark tint, inner bevel shading, warm bottom caustic
 * - iOS Liquid Glass 1.22dp diagonal specular rim highlight & interactive pointer light
 */
private const val LIQUID_GLASS_PILL_BACKDROP_AGSL = """
uniform shader content;
uniform float2 uResolution;
uniform float2 uPillCenter;
uniform float2 uPillHalf;
uniform float uDensity;
uniform float uIsDark;
uniform float2 uTouchPos;
uniform float uTouchGlow;

float roundRect(float2 p, float2 b, float r) {
    float2 q = abs(p) - b + r;
    return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
}

float3 sampleClamped(float2 pos) {
    float2 safe = clamp(pos, float2(0.5), max(uResolution - float2(0.5), float2(1.0)));
    return float3(content.eval(safe).rgb);
}

float3 frostedSpiral(float2 centerPos, float sigma) {
    float3 sum = float3(0.0);
    float total = 0.0;
    float invTwoSigmaSq = 0.5 / max(sigma * sigma, 1e-3);
    for (int i = 0; i < 16; i++) {
        float f = float(i) + 0.5;
        float r = sqrt(f / 16.0) * 2.15 * sigma;
        float a = f * 2.39996323;
        float w = exp(-r * r * invTwoSigmaSq);
        sum += sampleClamped(centerPos + r * float2(cos(a), sin(a))) * w;
        total += w;
    }
    return sum / max(total, 1e-4);
}

float dimCurve(float k) {
    return pow(clamp(k, 0.0, 1.0), 1.0 / 2.2);
}

half4 main(float2 fragCoord) {
    if (uPillHalf.x < 2.0 || uPillHalf.y < 2.0) {
        return content.eval(fragCoord);
    }

    float shadowMargin = 30.0 * uDensity;
    if (fragCoord.x < uPillCenter.x - uPillHalf.x - shadowMargin ||
        fragCoord.x > uPillCenter.x + uPillHalf.x + shadowMargin ||
        fragCoord.y < uPillCenter.y - uPillHalf.y - shadowMargin ||
        fragCoord.y > uPillCenter.y + uPillHalf.y + shadowMargin) {
        return content.eval(fragCoord);
    }

    float2 local = fragCoord - uPillCenter;
    float radius = min(uPillHalf.x, uPillHalf.y);
    float dist = roundRect(local, uPillHalf, radius);

    // Dual-layer tight + ambient drop shadow under the floating pill
    float shadowOffset = 6.5 * uDensity;
    float shadowSoft = 17.0 * uDensity;
    float nearSh = 1.0 - smoothstep(-2.0 * uDensity, shadowSoft * 0.62,
        roundRect(local - float2(0.0, shadowOffset * 0.65), uPillHalf, radius));
    float farSh = 1.0 - smoothstep(-4.0 * uDensity, shadowSoft * 1.38,
        roundRect(local - float2(0.0, shadowOffset * 1.35), uPillHalf, radius));
    float ny = clamp(local.y / max(uPillHalf.y, 1.0), -1.0, 1.0);
    float nx = clamp(local.x / max(uPillHalf.x, 1.0), -1.0, 1.0);
    float vFade = smoothstep(-0.25, 0.85, ny) * 0.88 + 0.12;
    float shadowAmt = mix(0.09, 0.34, uIsDark);
    float sh = clamp((nearSh * 0.62 + farSh * 0.45) * shadowAmt * vFade, 0.0, 0.62);

    float3 bg = sampleClamped(fragCoord);
    float3 outsideCol = bg * (1.0 - sh);

    float mask = 1.0 - smoothstep(-0.75, 0.75, dist);
    if (mask <= 0.001) {
        return half4(half(outsideCol.r), half(outsideCol.g), half(outsideCol.b), half(1.0));
    }

    // Outward SDF gradient normal
    float e = 1.0 * uDensity;
    float2 grad = float2(
        roundRect(local + float2(e, 0.0), uPillHalf, radius) - dist,
        roundRect(local + float2(0.0, e), uPillHalf, radius) - dist
    );
    float2 dir = grad / max(length(grad), 1e-4);

    // Bezel refraction optics (bilalgursen/liquid-glass engine.ts Glisse curve)
    float bezelDepth = min(uPillHalf.y * 0.78, 22.0 * uDensity);
    float x = clamp(-dist / max(bezelDepth, 1.0), 0.0, 1.0);
    float dome = 1.0 - sqrt(max(0.0, (2.0 - x) * x));
    float pull = (13.5 * uDensity) * dome;

    float2 refractedPos = uPillCenter + local / 1.045 - dir * pull;
    float2 spread = dir * pull * 0.20;

    // Golden-angle frosted interior blended with crisp chromatic bezel bend near the rim
    float sigma = mix(2.2 * uDensity, 5.8 * uDensity, smoothstep(0.0, 0.7, x));
    float3 frosted = frostedSpiral(refractedPos, sigma);
    float rimZone = 1.0 - smoothstep(0.0, bezelDepth * 0.55, -dist);
    float3 bentRgb = float3(
        sampleClamped(refractedPos + spread).r,
        sampleClamped(refractedPos).g,
        sampleClamped(refractedPos - spread).b
    );
    float3 glass = mix(frosted, bentRgb, rimZone * 0.42);

    // Vibrancy boost so team logos and cards glow through the glass
    float luma = dot(glass, float3(0.2126, 0.7152, 0.0722));
    glass = max(mix(float3(luma), glass, mix(1.18, 1.32, uIsDark)), 0.0);

    // Adaptive glass surface tint (thins slightly at the refractive rim)
    float3 tintCol = mix(float3(0.985, 0.988, 0.996), float3(0.105, 0.11, 0.128), uIsDark);
    float tintCover = mix(0.56, 0.52, uIsDark) * mix(0.72, 1.0, x);
    glass = mix(glass, tintCol, tintCover);

    // Subtle top reflection & inner bevel depth shading
    float topRefl = (1.0 - smoothstep(-0.15, 0.75, ny)) * (1.0 - nx * 0.08);
    if (uIsDark > 0.5) {
        glass += float3(1.0) * topRefl * 0.055;
    } else {
        float up = clamp(-dir.y, 0.0, 1.0);
        float left = clamp(-dir.x, 0.0, 1.0);
        float right = clamp(dir.x, 0.0, 1.0);
        float down = clamp(dir.y, 0.0, 1.0);
        float innerBand = smoothstep(-bezelDepth * 0.35, -bezelDepth * 0.04, dist);
        glass *= dimCurve(1.0 - innerBand * (up * 0.5 + left * 0.3 + right * 0.15 + down * 0.1) * 0.09);
    }

    // Warm bottom caustic inside lower rim
    float downDir = clamp(dir.y, 0.0, 1.0);
    float causticBand = 1.0 - smoothstep(0.0, bezelDepth * 0.42, -dist);
    glass += float3(1.0, 0.93, 0.86) * causticBand * downDir * mix(0.06, 0.09, uIsDark);

    // iOS Liquid Glass 1.25dp diagonal specular bezel shine (upper-left + bottom-right echo)
    float toLight = abs(dir.x + dir.y);
    float along = max(-dist, 0.0) / (1.35 * uDensity * sqrt(max(1.0, toLight)));
    if (along < 1.0) {
        float shinePower = pow(clamp(toLight, 0.0, 1.0), 1.45) * (1.0 - pow(max(along, 0.0), 1.5));
        float shineAmt = mix(0.62, 0.42, uIsDark);
        glass = mix(glass, float3(1.0), shineAmt * shinePower);
    }

    // Subtle outer hairline border so pill stays crisply defined on pure white & pure black
    float borderW = 0.85 * uDensity;
    float borderMask = smoothstep(-borderW - 0.75, -borderW + 0.75, dist);
    float3 borderCol = mix(float3(0.08, 0.08, 0.10), float3(1.0, 1.0, 1.0), uIsDark);
    float borderAlpha = mix(0.09, 0.14, uIsDark);
    glass = mix(glass, borderCol, borderMask * borderAlpha);

    // Interactive pointer glow tracking finger press/drag inside the glass
    if (uTouchGlow > 0.001) {
        float touchRadius = uPillHalf.y * 2.3;
        float w = uTouchGlow * max(1.0 - length(fragCoord - uTouchPos) / max(touchRadius, 1.0), 0.0);
        glass = mix(glass, float3(1.0), min(w * mix(0.20, 0.16, uIsDark), 0.32));
    }

    float3 finalCol = mix(outsideCol, clamp(glass, 0.0, 1.0), mask);
    return half4(half(finalCol.r), half(finalCol.g), half(finalCol.b), half(1.0));
}
"""

/**
 * AGSL travelling lens shader modeled on bilalgursen/liquid-glass GlassLens (glass-lens.tsx):
 * Applied to the tab icons & labels while the lens is pressed, dragged, or travelling between
 * tabs. Magnifies and bends the tab icons/labels passing under the clear swollen glass droplet,
 * with subtle chromatic split and specular rim lighting.
 */
private const val LIQUID_GLASS_TRAVELLING_LENS_AGSL = """
uniform shader content;
uniform float2 uSize;
uniform float2 uLensCenter;
uniform float2 uLensHalf;
uniform float uDensity;
uniform float uStrength;
uniform float uIsDark;

float roundRect(float2 p, float2 b, float r) {
    float2 q = abs(p) - b + r;
    return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
}

half4 samplePremul(float2 pos) {
    if (pos.x < 0.0 || pos.y < 0.0 || pos.x > uSize.x || pos.y > uSize.y) {
        return half4(0.0);
    }
    return content.eval(pos);
}

half4 main(float2 fragCoord) {
    if (uStrength <= 0.01 || uLensHalf.x < 2.0 || uLensHalf.y < 2.0) {
        return content.eval(fragCoord);
    }

    float2 local = fragCoord - uLensCenter;
    float radius = min(uLensHalf.x, uLensHalf.y);
    float dist = roundRect(local, uLensHalf, radius);
    float mask = 1.0 - smoothstep(-0.75, 0.75, dist);

    half4 base = content.eval(fragCoord);
    if (mask <= 0.001) {
        return base;
    }

    float e = 1.0 * uDensity;
    float2 grad = float2(
        roundRect(local + float2(e, 0.0), uLensHalf, radius) - dist,
        roundRect(local + float2(0.0, e), uLensHalf, radius) - dist
    );
    float2 dir = grad / max(length(grad), 1e-4);

    // Optical height & edge bend (glass-lens.tsx: magnify=0.12*pc, dispersion=0.12*pc)
    float bevel = min(uLensHalf.y * 0.85, 18.0 * uDensity);
    float x = clamp(-dist / max(bevel, 1.0), 0.0, 1.0);
    float h = sqrt(max(0.0, 1.0 - (1.0 - x) * (1.0 - x)));
    float edge = 1.0 - smoothstep(0.0, bevel * 0.55, -dist);

    float mag = 0.12 * uStrength;
    float2 magnified = local / (mag * h + 1.0);
    float2 bend = -dir * (8.5 * uDensity * uStrength) * pow(max(edge, 0.0), 1.35);
    float2 at = uLensCenter + magnified + bend;
    float2 split = bend * (0.14 * uStrength);

    half4 sR = samplePremul(at + split);
    half4 sG = samplePremul(at);
    half4 sB = samplePremul(at - split);

    float3 fgRgb = float3(float(sR.r), float(sG.g), float(sB.b));
    float fgA = clamp(max(float(sG.a), max(float(sR.a), float(sB.a))), 0.0, 1.0);

    // Subtle luminous specular rim on the swollen clear glass lens
    float toLight = abs(dir.x + dir.y);
    float along = max(-dist, 0.0) / (1.35 * uDensity * sqrt(max(1.0, toLight)));
    float rimShine = 0.0;
    if (along < 1.0) {
        rimShine = pow(clamp(toLight, 0.0, 1.0), 1.4) * (1.0 - pow(max(along, 0.0), 1.5))
            * mix(0.65, 0.50, uIsDark) * uStrength;
    }

    // Soft glass body fill under the magnified icons
    float3 lensTint = mix(float3(1.0, 1.0, 1.0), float3(1.0, 1.0, 1.0), uIsDark);
    float bodyAlpha = mix(0.20, 0.13, uIsDark) * uStrength;

    // Premultiplied srcOver: fg over body, then rim shine over all
    float3 compRgb = fgRgb + (lensTint * bodyAlpha) * (1.0 - fgA);
    float compA = fgA + bodyAlpha * (1.0 - fgA);

    compRgb = compRgb * (1.0 - rimShine) + float3(1.0) * rimShine;
    compA = compA + rimShine * (1.0 - compA);

    float3 outRgb = mix(float3(base.rgb), clamp(compRgb, 0.0, 1.0), mask);
    float outA = mix(float(base.a), clamp(compA, 0.0, 1.0), mask);
    return half4(half(outRgb.r), half(outRgb.g), half(outRgb.b), half(outA));
}
"""

/**
 * Applies the live AGSL liquid glass backdrop shader on Android 13+ (API 33+) to the full-screen
 * content container behind the floating pill. On API 24-32 this is a lightweight no-op while
 * [FloatingLiquidGlassNavBar] renders a frosted specular glass fallback.
 */
fun Modifier.liquidGlassPillBackdrop(
    state: LiquidGlassBackdropState,
    isDark: Boolean
): Modifier = composed {
    val density = LocalDensity.current.density
    val animatedTouchGlow by animateFloatAsState(
        targetValue = if (state.isTouched) 1f else 0f,
        animationSpec = tween(durationMillis = if (state.isTouched) 140 else 320),
        label = "liquid_glass_touch_glow"
    )
    state.touchGlow = animatedTouchGlow

    var backdropSize by remember { mutableStateOf(IntSize.Zero) }
    val shader = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            RuntimeShader(LIQUID_GLASS_PILL_BACKDROP_AGSL)
        } else {
            null
        }
    }

    this
        .onGloballyPositioned { coords ->
            state.rootBounds = coords.boundsInRoot()
            backdropSize = coords.size
        }
        .graphicsLayer {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && shader != null) {
                val pillRect = state.pillRectInBackdrop()
                if (!pillRect.isEmpty && backdropSize.width > 0 && backdropSize.height > 0) {
                    val touchPos = state.touchPosInBackdrop()
                    shader.setFloatUniform(
                        "uResolution",
                        backdropSize.width.toFloat(),
                        backdropSize.height.toFloat()
                    )
                    shader.setFloatUniform(
                        "uPillCenter",
                        pillRect.center.x,
                        pillRect.center.y
                    )
                    shader.setFloatUniform(
                        "uPillHalf",
                        pillRect.width * 0.5f,
                        pillRect.height * 0.5f
                    )
                    shader.setFloatUniform("uDensity", density)
                    shader.setFloatUniform("uIsDark", if (isDark) 1f else 0f)
                    shader.setFloatUniform("uTouchPos", touchPos.x, touchPos.y)
                    shader.setFloatUniform("uTouchGlow", state.touchGlow)
                    renderEffect = RenderEffect
                        .createRuntimeShaderEffect(shader, "content")
                        .asComposeRenderEffect()
                } else {
                    renderEffect = null
                }
            }
        }
}

/**
 * Floating Liquid Glass Pill Navigation Bar built around bilalgursen/liquid-glass's
 * optical model and GlassTabs/GlassLens spring & drag-to-scrub physics.
 */
@Composable
fun <T> FloatingLiquidGlassNavBar(
    items: List<LiquidGlassNavItem<T>>,
    selectedItem: T,
    onSelect: (T) -> Unit,
    backdropState: LiquidGlassBackdropState,
    isDark: Boolean = isSystemInDarkTheme(),
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return

    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val selectedIndex = items.indexOfFirst { it.id == selectedItem }.coerceAtLeast(0)
    val latestItems by rememberUpdatedState(items)
    val latestOnSelect by rememberUpdatedState(onSelect)
    val latestSelectedIndex by rememberUpdatedState(selectedIndex)

    // Spring-driven normalized lens center index [0f .. items.lastIndex]
    val lensIndex = remember { Animatable(selectedIndex.toFloat()) }
    var isDragging by remember { mutableStateOf(false) }
    var isPressed by remember { mutableStateOf(false) }
    var lastHapticIndex by remember { mutableIntStateOf(selectedIndex) }
    var trackSize by remember { mutableStateOf(IntSize.Zero) }
    var pillTopLeftInRoot by remember { mutableStateOf(Offset.Zero) }

    // Synchronize spring when selectedIndex changes externally or via tap
    // SPRINGS.slide from bilalgursen/liquid-glass: omega=14, zeta=0.75 (~stiffness 260, dampingRatio 0.75)
    LaunchedEffect(selectedIndex) {
        if (!isDragging) {
            lastHapticIndex = selectedIndex
            lensIndex.animateTo(
                targetValue = selectedIndex.toFloat(),
                animationSpec = spring(
                    dampingRatio = 0.75f,
                    stiffness = 280f
                )
            )
        }
    }

    // Exact glass-lens.tsx rule: lens stays clear & swollen while pressed, dragging, or > 6% away from target
    val isTraveling = isPressed || isDragging || abs(lensIndex.value - selectedIndex.toFloat()) > 0.06f
    val lensOpen by animateFloatAsState(
        targetValue = if (isTraveling) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.65f,
            stiffness = 320f
        ),
        label = "liquid_glass_lens_open"
    )

    val pillShape = RoundedCornerShape(50)
    val supportsAgsl = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
    val lensShader = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            RuntimeShader(LIQUID_GLASS_TRAVELLING_LENS_AGSL)
        } else {
            null
        }
    }

    // Fallback surface colors for API 24-32 (on API 33+, the AGSL backdrop renders the glass body)
    val fallbackContainerColor = if (isDark) {
        Color(0xD616171C)
    } else {
        Color(0xE8F8F8FA)
    }
    val fallbackBorderBrush = remember(isDark) {
        if (isDark) {
            Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.34f),
                    Color.White.copy(alpha = 0.08f),
                    Color.White.copy(alpha = 0.22f)
                )
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.95f),
                    Color.Black.copy(alpha = 0.09f),
                    Color.White.copy(alpha = 0.70f)
                )
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .height(64.dp)
                .onGloballyPositioned { coords ->
                    val bounds = coords.boundsInRoot()
                    backdropState.pillBoundsInRoot = bounds
                    pillTopLeftInRoot = bounds.topLeft
                }
                .then(
                    if (!supportsAgsl) {
                        Modifier
                            .shadow(
                                elevation = if (isDark) 18.dp else 14.dp,
                                shape = pillShape,
                                ambientColor = Color.Black.copy(alpha = if (isDark) 0.55f else 0.16f),
                                spotColor = Color.Black.copy(alpha = if (isDark) 0.65f else 0.22f)
                            )
                            .clip(pillShape)
                            .background(fallbackContainerColor)
                            .border(1.dp, fallbackBorderBrush, pillShape)
                    } else {
                        Modifier
                    }
                )
                .padding(5.dp)
                .onSizeChanged { trackSize = it }
                .pointerInput(items.size) {
                    val count = items.size
                    if (count == 0) return@pointerInput

                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val width = size.width.toFloat().coerceAtLeast(1f)
                        val slotWidth = width / count
                        val downIndex = (down.position.x / slotWidth)
                            .toInt()
                            .coerceIn(0, count - 1)

                        isPressed = true
                        backdropState.isTouched = true
                        backdropState.touchPosInRoot = Offset(
                            x = pillTopLeftInRoot.x + down.position.x + with(density) { 5.dp.toPx() },
                            y = pillTopLeftInRoot.y + down.position.y + with(density) { 5.dp.toPx() }
                        )

                        var dragged = false
                        var latestIndex = downIndex
                        val startPos = down.position
                        val dragSlop = viewConfiguration.touchSlop * 0.55f

                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Main)
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) {
                                change.consume()
                                break
                            }

                            val pos = change.position
                            backdropState.touchPosInRoot = Offset(
                                x = pillTopLeftInRoot.x + pos.x + with(density) { 5.dp.toPx() },
                                y = pillTopLeftInRoot.y + pos.y + with(density) { 5.dp.toPx() }
                            )

                            if (!dragged && abs(pos.x - startPos.x) > dragSlop) {
                                dragged = true
                                isDragging = true
                            }

                            if (dragged) {
                                change.consume()
                                val continuousIndex = ((pos.x - slotWidth * 0.5f) / slotWidth)
                                    .coerceIn(0f, (count - 1).toFloat())
                                val hoveredIndex = continuousIndex
                                    .roundToInt()
                                    .coerceIn(0, count - 1)

                                if (hoveredIndex != lastHapticIndex) {
                                    lastHapticIndex = hoveredIndex
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                latestIndex = hoveredIndex

                                scope.launch {
                                    lensIndex.snapTo(continuousIndex)
                                }
                            }
                        }

                        isPressed = false
                        isDragging = false
                        backdropState.isTouched = false

                        val targetIdx = if (dragged) latestIndex else downIndex
                        val chosen = latestItems.getOrNull(targetIdx)
                        if (chosen != null) {
                            if (targetIdx != latestSelectedIndex) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                latestOnSelect(chosen.id)
                            }
                            scope.launch {
                                lensIndex.animateTo(
                                    targetValue = targetIdx.toFloat(),
                                    animationSpec = spring(
                                        dampingRatio = 0.75f,
                                        stiffness = 280f
                                    )
                                )
                            }
                        }
                    }
                }
        ) {
            val count = items.size
            val slotWidthPx = if (count > 0) trackSize.width.toFloat() / count else 0f
            val trackHeightPx = trackSize.height.toFloat()

            // Active Glass Lens geometry (swells while pressed/travelling per glass-lens.tsx)
            val lensScaleX = 1f + 0.08f * lensOpen
            val lensScaleY = 1f + 0.10f * lensOpen
            val lensCenterX = slotWidthPx * (lensIndex.value + 0.5f)
            val lensCenterY = trackHeightPx * 0.5f
            val lensHalfW = (slotWidthPx * 0.5f) * lensScaleX
            val lensHalfH = (trackHeightPx * 0.5f) * lensScaleY

            // Resting inner frosted glass capsule (fades smoothly into clear refractive lens while moving)
            if (slotWidthPx > 1f && trackHeightPx > 1f) {
                val restingFrost = (1f - lensOpen * 0.65f).coerceIn(0.25f, 1f)
                val lensWidthDp = with(density) { (slotWidthPx * lensScaleX).toDp() }
                val lensHeightDp = with(density) { (trackHeightPx * lensScaleY).toDp() }
                val offsetXPx = (lensCenterX - lensHalfW).roundToInt()
                val offsetYPx = (lensCenterY - lensHalfH).roundToInt()

                val capsuleFill = if (isDark) {
                    Color.White.copy(alpha = 0.13f * restingFrost)
                } else {
                    Color.White.copy(alpha = 0.84f * restingFrost)
                }
                val capsuleRim = remember(isDark) {
                    if (isDark) {
                        Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.36f),
                                Color.White.copy(alpha = 0.06f),
                                Color.White.copy(alpha = 0.22f)
                            )
                        )
                    } else {
                        Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.96f),
                                Color.Black.copy(alpha = 0.07f),
                                Color.White.copy(alpha = 0.72f)
                            )
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .offset { IntOffset(offsetXPx, offsetYPx) }
                        .width(lensWidthDp)
                        .height(lensHeightDp)
                        .drawBehind {
                            // Subtle elevation shadow beneath the active glass pill
                            val shadowColor = if (isDark) {
                                Color.Black.copy(alpha = 0.22f * restingFrost)
                            } else {
                                Color.Black.copy(alpha = 0.075f * restingFrost)
                            }
                            drawRoundRect(
                                color = shadowColor,
                                topLeft = Offset(0f, 2.dp.toPx()),
                                size = Size(size.width, size.height),
                                cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
                            )
                        }
                        .clip(CircleShape)
                        .background(capsuleFill)
                        .border(0.9.dp, capsuleRim, CircleShape)
                )
            }

            // Tab items row — refracted & magnified locally by the AGSL GlassLens while travelling
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            lensShader != null &&
                            lensOpen > 0.02f &&
                            trackSize.width > 0 &&
                            trackSize.height > 0
                        ) {
                            lensShader.setFloatUniform(
                                "uSize",
                                trackSize.width.toFloat(),
                                trackSize.height.toFloat()
                            )
                            lensShader.setFloatUniform("uLensCenter", lensCenterX, lensCenterY)
                            lensShader.setFloatUniform("uLensHalf", lensHalfW, lensHalfH)
                            lensShader.setFloatUniform("uDensity", density.density)
                            lensShader.setFloatUniform("uStrength", lensOpen)
                            lensShader.setFloatUniform("uIsDark", if (isDark) 1f else 0f)
                            renderEffect = RenderEffect
                                .createRuntimeShaderEffect(lensShader, "content")
                                .asComposeRenderEffect()
                        } else {
                            renderEffect = null
                        }
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEachIndexed { index, item ->
                    // Highlight whichever tab the sliding glass lens is currently covering
                    val distanceFromLens = abs(lensIndex.value - index.toFloat())
                    val activeFraction = (1f - distanceFromLens).coerceIn(0f, 1f)
                    val isSelected = index == selectedIndex

                    val activeTint = MaterialTheme.colorScheme.primary
                    val inactiveTint = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                        alpha = if (isDark) 0.80f else 0.78f
                    )
                    val itemColor = androidx.compose.ui.graphics.lerp(
                        inactiveTint,
                        activeTint,
                        activeFraction
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .semantics(mergeDescendants = true) {
                                role = Role.Tab
                                selected = isSelected
                                contentDescription = item.label
                                onClick {
                                    if (index != selectedIndex) {
                                        latestOnSelect(item.id)
                                    }
                                    true
                                }
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        if (item.hasBadge) {
                            BadgedBox(
                                badge = {
                                    Badge(
                                        containerColor = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(7.dp)
                                    )
                                }
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = null,
                                    tint = itemColor,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        } else {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = null,
                                tint = itemColor,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                fontWeight = if (activeFraction > 0.5f) {
                                    FontWeight.SemiBold
                                } else {
                                    FontWeight.Medium
                                }
                            ),
                            color = itemColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

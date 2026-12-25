package com.newtube.mobile.ui.common;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.util.TypedValue;

import androidx.annotation.AttrRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;
import androidx.dynamicanimation.animation.SpringAnimation;
import androidx.dynamicanimation.animation.SpringForce;

import com.liskovsoft.smartyoutubetv2.tv.R;

/**
 * MEETUBE(m3 expressive): optional Material 3 Expressive visual mode alongside Liquid glass.
 *
 * <p>Designed for smooth 60–120 Hz performance on low-end devices: replaces real-time RenderEffect
 * blurs, AGSL refraction shaders, PixelCopy sheet copies, grain overlays, and software shadow
 * layers with crisp tonal M3 Expressive surface containers, hardware ripples, expressive pill
 * geometry, and Material 1.14.0's official spring physics.</p>
 */
public final class M3Expressive {
    private static final String PREFS = "meetube_m3e";
    private static final String KEY_ENABLED = "enabled";
    private static final String KEY_DYNAMIC_COLOR = "dynamic_color";

    // Official Material 1.14.0 M3 Expressive spring tokens (m3_sys_motion_expressive_spring_*).
    public static final float FAST_SPATIAL_STIFFNESS = 800f;
    public static final float FAST_SPATIAL_DAMPING = 0.6f;
    public static final float DEFAULT_SPATIAL_STIFFNESS = 380f;
    public static final float DEFAULT_SPATIAL_DAMPING = 0.8f;
    public static final float SLOW_SPATIAL_STIFFNESS = 200f;
    public static final float SLOW_SPATIAL_DAMPING = 0.8f;
    public static final float FAST_EFFECTS_STIFFNESS = 3800f;
    public static final float FAST_EFFECTS_DAMPING = 1.0f;
    public static final float DEFAULT_EFFECTS_STIFFNESS = 1600f;
    public static final float DEFAULT_EFFECTS_DAMPING = 1.0f;

    private static int sEnabled = -1;
    private static int sDynamicColor = -1;

    private M3Expressive() {
    }

    private static SharedPreferences prefs(@NonNull Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** True when the Material 3 Expressive design system is active. */
    public static boolean isOn(@NonNull Context context) {
        if (sEnabled < 0) {
            sEnabled = prefs(context).getBoolean(KEY_ENABLED, false) ? 1 : 0;
        }
        return sEnabled == 1;
    }

    public static void setOn(@NonNull Context context, boolean on) {
        sEnabled = on ? 1 : 0;
        prefs(context).edit().putBoolean(KEY_ENABLED, on).apply();
    }

    /** True when Android 12+ wallpaper-derived Dynamic Color (Monet) is enabled inside M3E. */
    public static boolean isDynamicColor(@NonNull Context context) {
        if (sDynamicColor < 0) {
            sDynamicColor = prefs(context).getBoolean(KEY_DYNAMIC_COLOR, true) ? 1 : 0;
        }
        return sDynamicColor == 1 && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S;
    }

    /** Raw saved preference (shown in Settings on Android 12+). */
    public static boolean dynamicColorPref(@NonNull Context context) {
        if (sDynamicColor < 0) {
            sDynamicColor = prefs(context).getBoolean(KEY_DYNAMIC_COLOR, true) ? 1 : 0;
        }
        return sDynamicColor == 1;
    }

    public static void setDynamicColor(@NonNull Context context, boolean on) {
        sDynamicColor = on ? 1 : 0;
        prefs(context).edit().putBoolean(KEY_DYNAMIC_COLOR, on).apply();
    }

    /** Changes whenever the M3E toggle or Dynamic Color toggle changes (tracks recreation). */
    public static int key(@NonNull Context context) {
        int key = isOn(context) ? 1 : 0;
        if (dynamicColorPref(context)) {
            key |= 2;
        }
        return key;
    }

    /** Applies the M3 Expressive overlay (and optional Dynamic Color on Android 12+) to {@code theme}. */
    static void applyTo(@NonNull Context context, @NonNull Resources.Theme theme) {
        if (!isOn(context)) {
            return;
        }
        theme.applyStyle(R.style.ThemeOverlay_MeeTube_M3Expressive, true);
        if (isDynamicColor(context)) {
            theme.applyStyle(com.google.android.material.R.style.ThemeOverlay_Material3Expressive_DynamicColors_DayNight, true);
            // Re-assert MeeTube's window/sheet invariants (no elevation overlay washout, crisp M3E ripples).
            theme.applyStyle(R.style.ThemeOverlay_MeeTube_M3Expressive_PostDynamic, true);
        }
    }

    /** Animates a SpringAnimation toward {@code target} using an official M3 Expressive spring pair. */
    public static void spring(@NonNull SpringAnimation anim, float target, float stiffness, float damping) {
        SpringForce force = anim.getSpring();
        if (force == null) {
            force = new SpringForce(target);
            anim.setSpring(force);
        }
        force.setStiffness(stiffness);
        force.setDampingRatio(damping);
        anim.animateToFinalPosition(target);
    }

    /** Resolves a theme color attribute, returning {@code fallback} when unset. */
    public static int resolveColor(@NonNull Context context, @AttrRes int attr, int fallback) {
        TypedValue tv = new TypedValue();
        if (context.getTheme().resolveAttribute(attr, tv, true)) {
            if (tv.type >= TypedValue.TYPE_FIRST_COLOR_INT && tv.type <= TypedValue.TYPE_LAST_COLOR_INT) {
                return tv.data;
            }
            if (tv.resourceId != 0) {
                try {
                    return ContextCompat.getColor(context, tv.resourceId);
                } catch (Resources.NotFoundException ignored) {
                }
            }
        }
        return fallback;
    }

    /** Primary accent: Dynamic Color primary when active, else the picked MeeTube Accent. */
    public static int primary(@NonNull Context context) {
        if (isDynamicColor(context)) {
            return resolveColor(context, androidx.appcompat.R.attr.colorPrimary,
                    ContextCompat.getColor(context, R.color.m3e_primary));
        }
        int i = Accent.index(context);
        int accent = Accent.START[i];
        return accent != 0 ? accent : ContextCompat.getColor(context, R.color.m3e_primary);
    }

    /** High-contrast ink on top of {@link #primary}. */
    public static int onPrimary(@NonNull Context context) {
        if (isDynamicColor(context)) {
            return resolveColor(context, com.google.android.material.R.attr.colorOnPrimary,
                    ColorUtils.calculateLuminance(primary(context)) > 0.5 ? 0xFF1C1B1F : Color.WHITE);
        }
        return ColorUtils.calculateLuminance(primary(context)) > 0.5 ? 0xFF1C1B1F : Color.WHITE;
    }

    /** Tonal primary container (subtle pill highlight derived from primary when custom accent is used). */
    public static int primaryContainer(@NonNull Context context) {
        if (isDynamicColor(context)) {
            return resolveColor(context, com.google.android.material.R.attr.colorPrimaryContainer,
                    ContextCompat.getColor(context, R.color.m3e_primary_container));
        }
        int p = primary(context);
        return ThemeMode.isLight(context)
                ? ColorUtils.blendARGB(Color.WHITE, p, 0.16f)
                : ColorUtils.blendARGB(0xFF141218, p, 0.28f);
    }

    public static int onPrimaryContainer(@NonNull Context context) {
        if (isDynamicColor(context)) {
            return resolveColor(context, com.google.android.material.R.attr.colorOnPrimaryContainer,
                    ContextCompat.getColor(context, R.color.m3e_on_primary_container));
        }
        return ThemeMode.isLight(context)
                ? ColorUtils.blendARGB(0xFF1C1B1F, primary(context), 0.65f)
                : ColorUtils.blendARGB(Color.WHITE, primary(context), 0.30f);
    }

    /** M3E active indicator pill color (nav bar, segmented chips, toggles). */
    public static int secondaryContainer(@NonNull Context context) {
        if (isDynamicColor(context)) {
            return resolveColor(context, com.google.android.material.R.attr.colorSecondaryContainer,
                    ContextCompat.getColor(context, R.color.m3e_secondary_container));
        }
        int p = primary(context);
        return ThemeMode.isLight(context)
                ? ColorUtils.blendARGB(0xFFF3EDF7, p, 0.18f)
                : ColorUtils.blendARGB(0xFF211F26, p, 0.32f);
    }

    /** Ink on top of {@link #secondaryContainer}. */
    public static int onSecondaryContainer(@NonNull Context context) {
        if (isDynamicColor(context)) {
            return resolveColor(context, com.google.android.material.R.attr.colorOnSecondaryContainer,
                    ContextCompat.getColor(context, R.color.m3e_on_secondary_container));
        }
        return ThemeMode.isLight(context)
                ? ColorUtils.blendARGB(0xFF1D1B20, primary(context), 0.45f)
                : ColorUtils.blendARGB(0xFFE6E0E9, primary(context), 0.22f);
    }

    public static int surfaceContainerLowest(@NonNull Context context) {
        return resolveColor(context, com.google.android.material.R.attr.colorSurfaceContainerLowest,
                ContextCompat.getColor(context, R.color.m3e_surface_container_lowest));
    }

    public static int surfaceContainerLow(@NonNull Context context) {
        return resolveColor(context, com.google.android.material.R.attr.colorSurfaceContainerLow,
                ContextCompat.getColor(context, R.color.m3e_surface_container_low));
    }

    public static int surfaceContainer(@NonNull Context context) {
        return resolveColor(context, com.google.android.material.R.attr.colorSurfaceContainer,
                ContextCompat.getColor(context, R.color.m3e_surface_container));
    }

    public static int surfaceContainerHigh(@NonNull Context context) {
        return resolveColor(context, com.google.android.material.R.attr.colorSurfaceContainerHigh,
                ContextCompat.getColor(context, R.color.m3e_surface_container_high));
    }

    public static int surfaceContainerHighest(@NonNull Context context) {
        return resolveColor(context, com.google.android.material.R.attr.colorSurfaceContainerHighest,
                ContextCompat.getColor(context, R.color.m3e_surface_container_highest));
    }

    public static int onSurface(@NonNull Context context) {
        return resolveColor(context, com.google.android.material.R.attr.colorOnSurface,
                ContextCompat.getColor(context, R.color.mobile_color_on_surface));
    }

    public static int onSurfaceVariant(@NonNull Context context) {
        return resolveColor(context, com.google.android.material.R.attr.colorOnSurfaceVariant,
                ContextCompat.getColor(context, R.color.m3e_on_surface_variant));
    }

    public static int outline(@NonNull Context context) {
        return resolveColor(context, com.google.android.material.R.attr.colorOutline,
                ContextCompat.getColor(context, R.color.m3e_outline));
    }

    public static int outlineVariant(@NonNull Context context) {
        return resolveColor(context, com.google.android.material.R.attr.colorOutlineVariant,
                ContextCompat.getColor(context, R.color.m3e_outline_variant));
    }

    public static int inverseSurface(@NonNull Context context) {
        return resolveColor(context, com.google.android.material.R.attr.colorSurfaceInverse,
                ContextCompat.getColor(context, R.color.mobile_color_inverse_surface));
    }

    public static int onInverseSurface(@NonNull Context context) {
        return resolveColor(context, com.google.android.material.R.attr.colorOnSurfaceInverse,
                ContextCompat.getColor(context, R.color.mobile_color_on_inverse_surface));
    }

    public static int inversePrimary(@NonNull Context context) {
        return resolveColor(context, com.google.android.material.R.attr.colorPrimaryInverse,
                primary(context));
    }

    /** Crisp hardware-accelerated ripple background with an optional rounded tonal surface. */
    @NonNull
    public static Drawable ripple(@NonNull Context context, int fillColor, float cornerPx,
                                  @Nullable Integer strokeColor, int strokePx, boolean lightRipple) {
        GradientDrawable content = new GradientDrawable();
        content.setColor(fillColor);
        content.setCornerRadius(cornerPx);
        if (strokeColor != null && strokePx > 0) {
            content.setStroke(strokePx, strokeColor);
        }
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(cornerPx);
        int rippleColor = lightRipple ? 0x33FFFFFF
                : ColorUtils.setAlphaComponent(onSurface(context), ThemeMode.isLight(context) ? 0x1F : 0x28);
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), content, mask);
    }

    /** Video-overlay pill color: crisp translucent dark scrim (no blur cost, high readability). */
    public static int videoPillFill() {
        return 0xB8141218;
    }

    /** Very subtle hairline for video-overlay pills so they stand out cleanly on bright scenes. */
    public static int videoPillStroke() {
        return 0x24FFFFFF;
    }
}

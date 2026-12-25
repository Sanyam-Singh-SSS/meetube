package com.newtube.mobile.player;

import android.content.Context;

/**
 * MEETUBE(issue #740): Settings > Player > Video quality > Video renderer. Automatic draws on the
 * texture and moves HDR and high frame rates to the SurfaceView; a pick holds for every video.
 * Shorts, the mini player and a swipe down always use the texture (a SurfaceView can't be morphed
 * or drawn over by the glass).
 */
public final class VideoRenderer {
    public static final int AUTO = 0;
    public static final int TEXTURE = 1;
    public static final int SURFACE = 2;

    private static final String PREFS = "meetube_player";
    private static final String KEY = "video_renderer";

    private VideoRenderer() {
    }

    public static int get(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt(KEY, AUTO);
    }

    public static void set(Context context, int renderer) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putInt(KEY, renderer).apply();
    }

    private static volatile Boolean sLegacyOmxQcom;

    /**
     * True on devices whose hardware video decoder uses legacy Qualcomm OMX ({@code OMX.qcom.video.decoder.*}).
     * On such stacks (e.g. Android 17 custom ROMs on SD439), calling {@code MediaCodec.setOutputSurface()}
     * to swap between TextureView and SurfaceView mid-playback can trigger a BufferQueue generation
     * mismatch and freeze the device for seconds.
     */
    public static boolean hasLegacyOmxQcomDecoder() {
        Boolean cached = sLegacyOmxQcom;
        if (cached != null) {
            return cached;
        }
        boolean found = false;
        try {
            android.media.MediaCodecInfo[] infos =
                    new android.media.MediaCodecList(android.media.MediaCodecList.ALL_CODECS).getCodecInfos();
            for (android.media.MediaCodecInfo info : infos) {
                if (info.isEncoder()) {
                    continue;
                }
                String name = info.getName();
                if (name != null && name.toLowerCase(java.util.Locale.ROOT).startsWith("omx.qcom.video.decoder.")) {
                    found = true;
                    break;
                }
            }
        } catch (Throwable ignored) {
            found = false;
        }
        sLegacyOmxQcom = found;
        return found;
    }

    /** Test hook to override legacy OMX detection cleanly. */
    static void setLegacyOmxQcomForTesting(Boolean value) {
        sLegacyOmxQcom = value;
    }
}

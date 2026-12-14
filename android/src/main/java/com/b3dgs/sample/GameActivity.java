package com.b3dgs.sample;

import android.app.Activity;
import android.graphics.Rect;
import android.os.Build;
import android.os.Bundle;
import android.util.DisplayMetrics;

import com.b3dgs.lionengine.platform.android.AndroidLogSink;
import com.b3dgs.lionengine.platform.android.AndroidPlatform;
import com.b3dgs.lionengine.render.opengl.GlRenderBackend;
import com.b3dgs.lionengine.resources.Resources;

/** AndroidPlatform installs the GL view and observes activity lifecycle events. */
public final class GameActivity extends Activity
{
    @Override
    protected void onCreate(Bundle state)
    {
        super.onCreate(state);
        final Rect bounds = windowBounds();
        final AndroidPlatform platform = new AndroidPlatform(this, bounds.width(), bounds.height(),
                                                              Game.display(), new AndroidLogSink());
        Game.start(platform, new GlRenderBackend(platform, new Resources()));
    }

    @SuppressWarnings("deprecation")
    private Rect windowBounds()
    {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R)
        {
            return getWindowManager().getCurrentWindowMetrics().getBounds();
        }
        final DisplayMetrics metrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getRealMetrics(metrics);
        return new Rect(0, 0, metrics.widthPixels, metrics.heightPixels);
    }
}

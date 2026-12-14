package com.b3dgs.sample;

import java.awt.DisplayMode;
import java.awt.GraphicsEnvironment;

import com.b3dgs.lionengine.Log;
import com.b3dgs.lionengine.platform.awt.AwtPlatform;
import com.b3dgs.lionengine.render.awt.AwtRenderBackend;

/** Borderless desktop launcher. Close with the system window shortcut. */
public final class Desktop
{
    private Desktop()
    {
    }

    public static void main(String[] args)
    {
        final DisplayMode mode = GraphicsEnvironment.getLocalGraphicsEnvironment()
                                                    .getDefaultScreenDevice().getDisplayMode();
        final AwtPlatform platform = new AwtPlatform(mode.getWidth(), mode.getHeight(), Game.display(),
                                                     new Log().getSink());
        Game.start(platform, new AwtRenderBackend(platform));
    }
}

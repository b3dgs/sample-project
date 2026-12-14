package com.b3dgs.sample;

import java.util.Collections;

import com.b3dgs.lionengine.Log;
import com.b3dgs.lionengine.platform.DisplayRequest;
import com.b3dgs.lionengine.platform.Platform;
import com.b3dgs.lionengine.platform.ScreenMode;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.render.RenderBackend;
import com.b3dgs.lionengine.render.ScalingPolicy;
import com.b3dgs.lionengine.runtime.GameLoop;
import com.b3dgs.lionengine.runtime.LoopConfig;

/** Shared game logic. Each launcher owns its window and renderer. */
public final class Game
{
    private Game()
    {
    }

    /** Cover the display without changing its current video mode. */
    public static DisplayRequest display()
    {
        return new DisplayRequest(ScreenMode.FULL_WINDOW, null, null, ScalingPolicy.FIT, Collections.emptyList());
    }

    /** Start on the calling platform's game thread. */
    public static void start(Platform platform, RenderBackend renderer)
    {
        platform.attach(renderer);
        final CommandBuffer frame = new CommandBuffer(platform.getLogicalWidth(), platform.getLogicalHeight(), 1);
        final GameLoop loop = new GameLoop(LoopConfig.DEFAULT, new Log(platform.getLogSink()), step ->
        {
            // Advance game state here.
        }, (alpha, delta) ->
        {
            frame.clear();
            // Add drawing commands here. Both backends clear an empty frame to opaque black.
            renderer.present(frame);
        });
        platform.start(loop, loop.getInbox());
    }
}

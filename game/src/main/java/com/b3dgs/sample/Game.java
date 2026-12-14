/*
 * Copyright (C) 2013-2026 Byron 3D Games Studio (www.b3dgs.com) Pierre-Alexandre (contact@b3dgs.com)
 * 
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */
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

/**
 * Shared game logic. Each launcher owns its window and renderer.
 */
public final class Game
{
    /** Maximum number of drawing commands in a frame. */
    private static final int COMMAND_CAPACITY = 1;

    /**
     * Create the display request, covering the display without changing its current video mode.
     * 
     * @return The display request.
     */
    public static DisplayRequest display()
    {
        return new DisplayRequest(ScreenMode.FULL_WINDOW, null, null, ScalingPolicy.FIT, Collections.emptyList());
    }

    /**
     * Start the game on the game thread of the calling platform.
     * 
     * @param platform The platform owning the window.
     * @param renderer The renderer to attach and to present frames with.
     */
    public static void start(Platform platform, RenderBackend renderer)
    {
        platform.attach(renderer);
        final CommandBuffer frame = new CommandBuffer(platform.getLogicalWidth(),
                                                      platform.getLogicalHeight(),
                                                      COMMAND_CAPACITY);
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

    /**
     * Private constructor.
     */
    private Game()
    {
        throw new UnsupportedOperationException();
    }
}

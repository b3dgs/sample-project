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
package com.b3dgs.sample.scene;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.composition.GameLaunch;
import com.b3dgs.lionengine.testsupport.HeadlessPlatform;
import com.b3dgs.lionengine.testsupport.RecordingBackend;
import com.b3dgs.sample.Game;

/**
 * Test {@link FirstScene}.
 */
final class FirstSceneTest
{
    /** Width of the display. */
    private static final int WIDTH = 1280;
    /** Height of the display. */
    private static final int HEIGHT = 800;
    /** Duration of a step, in seconds. */
    private static final double STEP = 0.5;

    /** The platform, created with a frame smaller than its display. */
    private final HeadlessPlatform platform = new HeadlessPlatform(WIDTH / 2, HEIGHT / 2);
    /** The renderer. */
    private final RecordingBackend renderer = new RecordingBackend();
    /** The launch of the scene. */
    private final GameLaunch launch = new GameLaunch(Game.createOptions(), platform, renderer, () -> 0L);
    /** The scene. */
    private final FirstScene scene = new FirstScene(launch.getContext());

    /**
     * Create the test.
     */
    FirstSceneTest()
    {
        super();
    }

    /**
     * Test that each update advances the steps and the simulated time.
     */
    @Test
    void testUpdate()
    {
        assertEquals(0L, scene.getSteps());

        scene.update(STEP);
        scene.update(STEP);

        assertEquals(2L, scene.getSteps());
        assertEquals(2 * STEP, scene.getTime());
    }

    /**
     * Test that the frame has the size of the display, and that the initial scene draws nothing in it.
     */
    @Test
    void testFrame()
    {
        launch.start(context -> scene);
        platform.resize(WIDTH, HEIGHT);
        platform.iterate();
        platform.iterate();

        assertEquals(WIDTH, platform.getLogicalWidth());
        assertEquals(HEIGHT, platform.getLogicalHeight());
        assertEquals(0, renderer.getLastFrame().size());
        launch.close();
    }
}

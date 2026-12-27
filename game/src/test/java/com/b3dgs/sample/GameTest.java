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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.composition.GameLaunch;
import com.b3dgs.lionengine.composition.LaunchOptions;
import com.b3dgs.lionengine.platform.DisplayRequest;
import com.b3dgs.lionengine.platform.PlatformEvent;
import com.b3dgs.lionengine.platform.ScreenMode;
import com.b3dgs.lionengine.runtime.LoopConfig;
import com.b3dgs.lionengine.runtime.LoopState;
import com.b3dgs.lionengine.testsupport.HeadlessPlatform;
import com.b3dgs.lionengine.testsupport.RecordingBackend;
import com.b3dgs.sample.scene.FirstScene;
import com.b3dgs.sample.strings.Strings;

/**
 * Test {@link Game}, launched without a window as the launchers do.
 */
final class GameTest
{
    /** Rate of a game that updates less often than the template. */
    private static final int SLOW_RATE = 50;
    /** Simulated duration of a run, in seconds. */
    private static final double RUN_SECONDS = 2.0;
    /** Simulated duration of a frame, in nanoseconds: 100 frames per second. */
    private static final long FRAME_NANOS = 10_000_000L;
    /** Precision of a simulated time, in seconds. */
    private static final double PRECISION = 1.0E-9;

    /** The simulated time, in nanoseconds. */
    private long nanos;

    /**
     * Create the test.
     */
    GameTest()
    {
        super();
    }

    /**
     * Assert that the logic runs every whole step of the simulated time, each of the step of the rate.
     * 
     * @param rate The update rate.
     * @return The steps run.
     */
    private long assertRate(int rate)
    {
        final LaunchOptions options = Game.createOptions().withUpdateRate(rate);
        final HeadlessPlatform platform = new HeadlessPlatform(options.size().width(), options.size().height());
        try (GameLaunch launch = new GameLaunch(options, platform, new RecordingBackend(), () -> nanos))
        {
            final FirstScene scene = new FirstScene(launch.getContext());
            launch.start(context -> scene);
            platform.iterate();
            final long end = nanos + Math.round(RUN_SECONDS * 1.0E9);
            while (nanos < end)
            {
                nanos += FRAME_NANOS;
                platform.iterate();
            }

            assertEquals(Math.round(RUN_SECONDS * 1.0E9) / options.loop().stepNanos(), scene.getSteps());
            assertEquals(scene.getSteps() * options.loop().stepSeconds(), scene.getTime(), PRECISION);
            return scene.getSteps();
        }
    }

    /**
     * Test the constructor.
     * 
     * @throws ReflectiveOperationException If the constructor is not found.
     */
    @Test
    void testConstructorPrivate() throws ReflectiveOperationException
    {
        final Constructor<Game> constructor = Game.class.getDeclaredConstructor();
        constructor.setAccessible(true);

        final InvocationTargetException exception = assertThrows(InvocationTargetException.class,
                                                                 constructor::newInstance);
        assertInstanceOf(UnsupportedOperationException.class, exception.getCause());
    }

    /**
     * Test that the video mode and the window size are left to the display.
     */
    @Test
    void testDisplay()
    {
        final DisplayRequest request = Game.createOptions().display();

        assertEquals(ScreenMode.FULL_WINDOW, request.screenMode());
        assertNull(request.displayMode());
        assertNull(request.windowSize());
        assertTrue(request.filters().isEmpty());
    }

    /**
     * Test that the title is the one of the strings, and that the options hold the resources of the game.
     */
    @Test
    void testTitleAndResources()
    {
        final LaunchOptions options = Game.createOptions();

        assertEquals(Strings.load(Game.createResources(), Locale.getDefault().getLanguage()).get(Strings.TITLE),
                     options.title());
        assertTrue(options.shaders().exists(Strings.key(Strings.REFERENCE)));
    }

    /**
     * Test that the loop of the game updates at {@link Game#RATE} with the engine defaults otherwise.
     */
    @Test
    void testLoop()
    {
        assertEquals(LoopConfig.DEFAULT.withUpdateRate(Game.RATE), Game.createOptions().loop());
    }

    /**
     * Test that the launched game presents its first scene, an empty frame, until its window is closed.
     */
    @Test
    void testLaunchUntilClosed()
    {
        final LaunchOptions options = Game.createOptions();
        final HeadlessPlatform platform = new HeadlessPlatform(options.size().width(), options.size().height());
        final RecordingBackend renderer = new RecordingBackend();
        try (GameLaunch launch = new GameLaunch(options, platform, renderer, () -> nanos))
        {
            launch.start(Game::create);
            platform.iterate();

            assertEquals(1, renderer.getFrameCount());
            assertEquals(List.of(), renderer.getLastFrame());
            assertTrue(launch.getContext().getWiring().getLoop().isRunning());

            platform.post(PlatformEvent.Kind.CLOSE_REQUESTED);
            platform.iterate();

            assertEquals(LoopState.STOPPED, launch.getContext().getWiring().getLoop().getState());
        }
    }

    /**
     * Test that the logic runs at {@link Game#RATE} steps per simulated second.
     */
    @Test
    void testLogicAtGameRate()
    {
        assertTrue(assertRate(Game.RATE) > 0);
    }

    /**
     * Test that the logic follows another rate: the same simulated time in fewer, longer steps.
     */
    @Test
    void testLogicAtFifty()
    {
        assertEquals(Math.round(RUN_SECONDS * SLOW_RATE), assertRate(SLOW_RATE));
    }

    /**
     * Test that the game resources are read from the folder of its package.
     */
    @Test
    void testResources()
    {
        assertEquals(Game.class.getPackageName(), Game.RESOURCES.replace('/', '.'));
        assertTrue(Game.createResources().exists(Strings.key(Strings.REFERENCE)));
    }
}

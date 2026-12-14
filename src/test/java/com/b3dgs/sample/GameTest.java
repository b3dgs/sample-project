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

import static org.junit.jupiter.api.Assertions.*;

import java.awt.EventQueue;
import java.awt.Frame;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import com.b3dgs.lionengine.platform.ScreenMode;

class GameTest
{
    @Test
    void leavesVideoModeAndWindowSizeToTheDisplay()
    {
        final var request = Game.display();
        assertEquals(ScreenMode.FULL_WINDOW, request.screenMode());
        assertNull(request.displayMode());
        assertNull(request.windowSize());
        assertTrue(request.filters().isEmpty());
    }

    @Test
    @EnabledIfSystemProperty(named = "screenTest", matches = "true")
    void coversScreenWithBlackUntilClosed() throws Exception
    {
        final Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment()
            .getDefaultScreenDevice().getDefaultConfiguration().getBounds();
        final var error = new AtomicReference<Throwable>();
        final Thread game = new Thread(() -> Desktop.main(new String[0]));
        game.setUncaughtExceptionHandler((thread, failure) -> error.set(failure));
        final long start = System.nanoTime();
        game.start();
        final var window = new AtomicReference<Frame>();
        for (int attempt = 0; attempt < 100 && game.isAlive() && window.get() == null; attempt++)
        {
            Thread.sleep(100);
            EventQueue.invokeAndWait(() ->
            {
                for (Frame frame : Frame.getFrames())
                {
                    if (frame.isShowing())
                    {
                        window.set(frame);
                    }
                }
            });
        }
        final Frame frame = window.get();
        assertNotNull(frame, () -> "No game window, launcher error " + error.get());
        System.out.println("Desktop startup to visible frame (ms) " + (System.nanoTime() - start) / 1_000_000L);
        try
        {
            final Robot robot = new Robot();
            robot.delay(1000);
            assertTrue(game.isAlive());
            assertEquals(screen, frame.getBounds());
            final BufferedImage image = robot.createScreenCapture(screen);
            for (int y = 0; y < image.getHeight(); y++)
            {
                for (int x = 0; x < image.getWidth(); x++)
                {
                    if (image.getRGB(x, y) != 0xff000000)
                    {
                        fail("Non-black pixel at " + x + ", " + y);
                    }
                }
            }
        }
        finally
        {
            EventQueue.invokeAndWait(() -> frame.dispatchEvent(new WindowEvent(frame, WindowEvent.WINDOW_CLOSING)));
            game.join(TimeUnit.SECONDS.toMillis(10));
        }
        assertFalse(game.isAlive());
        assertNull(error.get());
    }
}

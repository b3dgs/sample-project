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
package com.b3dgs.sample.desktop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.awt.EventQueue;
import java.awt.Frame;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

/**
 * Test {@link Desktop}.
 */
final class DesktopTest
{
    /** Opaque black pixel. */
    private static final int BLACK = 0xFF000000;

    /**
     * Test the constructor.
     * 
     * @throws ReflectiveOperationException If the constructor is not found.
     */
    @Test
    void testConstructorPrivate() throws ReflectiveOperationException
    {
        final Constructor<Desktop> constructor = Desktop.class.getDeclaredConstructor();
        constructor.setAccessible(true);

        final InvocationTargetException exception = assertThrows(InvocationTargetException.class,
                                                                 constructor::newInstance);
        assertInstanceOf(UnsupportedOperationException.class, exception.getCause());
    }

    /**
     * Test that the launcher covers the screen with black until its window is closed.
     * 
     * @throws Exception If the display cannot be observed.
     */
    @Test
    @EnabledIfSystemProperty(named = "screenTest", matches = "true")
    void testCoversScreenWithBlackUntilClosed() throws Exception
    {
        final Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment()
                                                    .getDefaultScreenDevice()
                                                    .getDefaultConfiguration()
                                                    .getBounds();
        final AtomicReference<Throwable> error = new AtomicReference<>();
        final Thread game = new Thread(() -> Desktop.main(new String[0]));
        game.setUncaughtExceptionHandler((thread, failure) -> error.set(failure));
        final long start = System.nanoTime();
        game.start();

        final Frame frame = awaitVisibleFrame(game);
        assertNotNull(frame, () -> "No game window, launcher error " + error.get());
        System.out.println("Desktop startup to visible frame (ms) "
                           + TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start));
        try
        {
            final Robot robot = new Robot();
            robot.delay(1000);

            assertTrue(game.isAlive());
            assertEquals(screen, frame.getBounds());
            assertBlack(robot.createScreenCapture(screen));
        }
        finally
        {
            EventQueue.invokeAndWait(() -> frame.dispatchEvent(new WindowEvent(frame, WindowEvent.WINDOW_CLOSING)));
            game.join(TimeUnit.SECONDS.toMillis(10));
        }
        assertFalse(game.isAlive());
        assertNull(error.get());
    }

    /**
     * Wait for the game window to be visible.
     * 
     * @param game The game thread.
     * @return The visible frame, <code>null</code> if none after the delay or if the game stopped.
     * @throws Exception If the wait is interrupted.
     */
    private static Frame awaitVisibleFrame(Thread game) throws Exception
    {
        final AtomicReference<Frame> window = new AtomicReference<>();
        for (int attempt = 0; attempt < 100 && game.isAlive() && window.get() == null; attempt++)
        {
            Thread.sleep(100);
            EventQueue.invokeAndWait(() ->
            {
                for (final Frame frame : Frame.getFrames())
                {
                    if (frame.isShowing())
                    {
                        window.set(frame);
                    }
                }
            });
        }
        return window.get();
    }

    /**
     * Assert that every pixel is opaque black.
     * 
     * @param image The image to check.
     */
    private static void assertBlack(BufferedImage image)
    {
        for (int y = 0; y < image.getHeight(); y++)
        {
            for (int x = 0; x < image.getWidth(); x++)
            {
                if (image.getRGB(x, y) != BLACK)
                {
                    fail("Non-black pixel at " + x + ", " + y);
                }
            }
        }
    }
}

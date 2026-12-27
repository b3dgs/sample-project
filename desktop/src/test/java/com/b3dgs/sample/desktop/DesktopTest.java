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
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import com.b3dgs.lionengine.Configuration;
import com.b3dgs.lionengine.JsonArray;
import com.b3dgs.lionengine.JsonReader;
import com.b3dgs.lionengine.composition.GameContext;
import com.b3dgs.lionengine.launcher.desktop.DesktopLauncher;
import com.b3dgs.lionengine.platform.Platform;
import com.b3dgs.lionengine.platform.awt.AwtPlatform;
import com.b3dgs.lionengine.platform.lwjgl.LwjglPlatform;
import com.b3dgs.sample.Game;

/**
 * Test {@link Desktop}.
 */
final class DesktopTest
{
    /** The property that runs the tests which need a display. */
    private static final String SCREEN_TEST = "screenTest";
    /** Most captures of the screen while the window opens. */
    private static final int ATTEMPTS = 100;
    /** The first scene check, shared with the Android check: game/src/test/resources. */
    private static final String FIRST_SCENE_CHECK = "/first-scene-check.json";
    /** The optional aspect of the frame in a check. */
    private static final String ASPECT = "aspect";
    /** The width of an aspect or of a region in a check. */
    private static final String WIDTH = "width";
    /** The height of an aspect or of a region in a check. */
    private static final String HEIGHT = "height";
    /** Mask of a color channel. */
    private static final int CHANNEL = 0xFF;
    /** Bits of a color channel. */
    private static final int BITS = 8;
    /** Number of color channels. */
    private static final int CHANNELS = 3;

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
     * Test that the first scene check covers the whole image, passes on a black one and fails on a single other pixel.
     * 
     * @throws IOException If the check cannot be read.
     */
    @Test
    void testFirstSceneCheck() throws IOException
    {
        final Configuration check = readCheck();
        final BufferedImage image = new BufferedImage(32, 20, BufferedImage.TYPE_INT_RGB);
        assertEquals(List.of(), findFailures(check, image));

        image.setRGB(31, 19, 0x000001);
        assertEquals(1, findFailures(check, image).size());
    }

    /**
     * Test that a check of several regions looks for each color in its place of the frame of the aspect.
     */
    @Test
    void testCheckOfRegions()
    {
        final Configuration check = read("""
            {"aspect": {"width": 2, "height": 1}, "regions": [
              {"name": "sky", "x": 0.0, "y": 0.0, "width": 1.0, "height": 0.5,
               "color": "#0000F0", "tolerance": 15, "coverage": 0.9, "most": 1.0},
              {"name": "ground", "x": 0.0, "y": 0.5, "width": 1.0, "height": 0.5,
               "color": "#00FF00", "tolerance": 0, "coverage": 0.4, "most": 0.6}]}
            """.getBytes(StandardCharsets.UTF_8));
        assertEquals(new Rectangle(0, 5, 20, 10), findFrame(20, 20, check));
        assertEquals(new Rectangle(10, 0, 20, 10), findFrame(40, 10, check));

        final BufferedImage image = new BufferedImage(20, 20, BufferedImage.TYPE_INT_RGB);
        final Graphics2D graphics = image.createGraphics();
        graphics.setColor(Color.BLUE);
        graphics.fillRect(0, 5, 20, 5);
        graphics.setColor(Color.GREEN);
        graphics.fillRect(0, 10, 10, 5);
        assertEquals(List.of(), findFailures(check, image));

        graphics.fillRect(10, 10, 10, 5);
        graphics.dispose();
        assertEquals(List.of("ground 1.0"), findFailures(check, image));
    }

    /**
     * Test that the window drawn with OpenGL covers the screen with the first scene until the game ends.
     * 
     * @throws Exception If the display cannot be observed.
     */
    @Test
    @EnabledIfSystemProperty(named = SCREEN_TEST, matches = "true")
    void testCoversScreenWithOpenGl() throws Exception
    {
        assumeTrue(DesktopLauncher.isOpenGl(Game.createOptions()), "No OpenGL here");

        assertInstanceOf(LwjglPlatform.class, assertCoversScreen("OpenGL"));
    }

    /**
     * Test that the argument of the AWT window gives the game a window drawn by AWT, which covers the screen with the first scene until the game ends.
     * 
     * @throws Exception If the display cannot be observed.
     */
    @Test
    @EnabledIfSystemProperty(named = SCREEN_TEST, matches = "true")
    void testCoversScreenWithAwt() throws Exception
    {
        assertInstanceOf(AwtPlatform.class, assertCoversScreen("AWT", DesktopLauncher.AWT_ARGUMENT));
    }

    /**
     * Launch the game over a white screen, assert that its first scene covers it, then stop the game.
     * 
     * @param renderer The name of the renderer expected, for the startup time.
     * @param arguments The arguments of the launch.
     * @return The platform the game had.
     * @throws Exception If the display cannot be observed.
     */
    private static Platform assertCoversScreen(String renderer, String... arguments) throws Exception
    {
        final Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment()
                                                    .getDefaultScreenDevice()
                                                    .getDefaultConfiguration()
                                                    .getBounds();
        final Robot robot = new Robot();
        final Window backdrop = new Window(null);
        EventQueue.invokeAndWait(() ->
        {
            backdrop.setBackground(Color.WHITE);
            backdrop.setBounds(screen);
            backdrop.setVisible(true);
        });
        final AtomicReference<Throwable> error = new AtomicReference<>();
        final AtomicReference<GameContext> given = new AtomicReference<>();
        final Thread game = new Thread(() -> Desktop.launch(context ->
        {
            given.set(context);
            return Game.create(context);
        }, arguments));
        game.setUncaughtExceptionHandler((thread, failure) -> error.set(failure));
        try
        {
            assertFalse(awaitFirstScene(robot, screen, 1).isEmpty(), "The screen is not white before the launch");
            final long start = System.nanoTime();
            game.start();

            assertEquals(List.of(), awaitFirstScene(robot, screen, ATTEMPTS), () -> "Launcher error " + error.get());
            System.out.println("Desktop startup to the first scene, " + renderer + " (ms) "
                               + TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start));
            assertTrue(game.isAlive());
        }
        finally
        {
            if (given.get() != null)
            {
                given.get().getWiring().stop();
            }
            game.join(TimeUnit.SECONDS.toMillis(10));
            EventQueue.invokeAndWait(backdrop::dispose);
        }
        assertFalse(game.isAlive());
        assertNull(error.get());
        final Platform platform = given.get().getPlatform();
        assertEquals(screen.getSize(), new Dimension(platform.getLogicalWidth(), platform.getLogicalHeight()));
        return platform;
    }

    /**
     * Capture the screen until it passes the first scene check, every 100 milliseconds.
     * 
     * @param robot The robot of the captures.
     * @param screen The bounds of the screen.
     * @param attempts The most captures.
     * @return The failures of the last capture, none once the check passes.
     * @throws IOException If the check cannot be read.
     */
    private static List<String> awaitFirstScene(Robot robot, Rectangle screen, int attempts) throws IOException
    {
        final Configuration check = readCheck();
        List<String> failures = List.of();
        for (int attempt = 0; attempt < attempts; attempt++)
        {
            robot.delay(100);
            failures = findFailures(check, robot.createScreenCapture(screen));
            if (failures.isEmpty())
            {
                break;
            }
        }
        return failures;
    }

    /**
     * Read the first scene check.
     * 
     * @return The check.
     * @throws IOException If the check cannot be read.
     */
    private static Configuration readCheck() throws IOException
    {
        try (InputStream input = DesktopTest.class.getResourceAsStream(FIRST_SCENE_CHECK))
        {
            assertNotNull(input, FIRST_SCENE_CHECK);
            return read(input.readAllBytes());
        }
    }

    /**
     * Read a check.
     * 
     * @param json The JSON of the check.
     * @return The check.
     */
    private static Configuration read(byte[] json)
    {
        return new Configuration(new JsonReader().read(json, FIRST_SCENE_CHECK).asObject());
    }

    /**
     * Find the frame in an image: the whole image, or the largest centered rectangle of the aspect of the check.
     * 
     * @param width The width of the image.
     * @param height The height of the image.
     * @param check The check, with an aspect (a width and a height) or without.
     * @return The frame.
     */
    private static Rectangle findFrame(int width, int height, Configuration check)
    {
        final Configuration aspect = check.getObject(ASPECT, null);
        if (aspect == null)
        {
            return new Rectangle(width, height);
        }
        final double ratio = aspect.getInt(WIDTH) / (double) aspect.getInt(HEIGHT);
        final int frameWidth = (int) Math.min(width, Math.round(height * ratio));
        final int frameHeight = (int) Math.min(height, Math.round(width / ratio));
        return new Rectangle((width - frameWidth) / 2, (height - frameHeight) / 2, frameWidth, frameHeight);
    }

    /**
     * Get the share of the pixels of a region close to its color.
     * 
     * @param image The image.
     * @param frame The frame in the image.
     * @param region The region, in fractions of the frame from its top left.
     * @return The share, from 0 to 1.
     */
    private static double getShare(BufferedImage image, Rectangle frame, Configuration region)
    {
        final int color = Integer.parseInt(region.getString("color").substring(1), 16);
        final int tolerance = region.getInt("tolerance");
        final int left = (int) Math.ceil(region.getDouble("x") * frame.width);
        final int top = (int) Math.ceil(region.getDouble("y") * frame.height);
        final int right = (int) Math.floor((region.getDouble("x") + region.getDouble(WIDTH)) * frame.width);
        final int bottom = (int) Math.floor((region.getDouble("y") + region.getDouble(HEIGHT)) * frame.height);
        long matching = 0L;
        for (int y = top; y < bottom; y++)
        {
            for (int x = left; x < right; x++)
            {
                if (isClose(image.getRGB(frame.x + x, frame.y + y), color, tolerance))
                {
                    matching++;
                }
            }
        }
        return matching / (double) ((right - left) * (bottom - top));
    }

    /**
     * Get the regions of a check an image fails: too few pixels of the color, or too many.
     * 
     * @param check The check, one region at least.
     * @param image The image to check.
     * @return The name and the coverage of each, none if the image passes.
     */
    private static List<String> findFailures(Configuration check, BufferedImage image)
    {
        final JsonArray regions = check.getArray("regions");
        assertTrue(regions.size() > 0, "No region");
        final Rectangle frame = findFrame(image.getWidth(), image.getHeight(), check);
        final List<String> failures = new ArrayList<>();
        for (int index = 0; index < regions.size(); index++)
        {
            final Configuration region = new Configuration(regions.get(index).asObject());
            final double share = getShare(image, frame, region);
            if (share < region.getDouble("coverage") || share > region.getDouble("most"))
            {
                failures.add(region.getString("name") + " " + share);
            }
        }
        return failures;
    }

    /**
     * Tell whether two colors differ by at most a tolerance on each channel.
     * 
     * @param rgb The pixel, alpha ignored.
     * @param color The expected color, alpha ignored.
     * @param tolerance The largest difference of a channel.
     * @return <code>true</code> if the pixel is close to the color.
     */
    private static boolean isClose(int rgb, int color, int tolerance)
    {
        boolean close = true;
        for (int channel = 0; channel < CHANNELS; channel++)
        {
            final int shift = channel * BITS;
            close &= Math.abs((rgb >> shift & CHANNEL) - (color >> shift & CHANNEL)) <= tolerance;
        }
        return close;
    }
}

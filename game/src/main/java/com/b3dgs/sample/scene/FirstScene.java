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

import com.b3dgs.lionengine.composition.GameContext;
import com.b3dgs.lionengine.platform.LogicalSize;
import com.b3dgs.lionengine.platform.Platform;
import com.b3dgs.lionengine.render.Shapes;
import com.b3dgs.lionengine.runtime.Scene;

/**
 * The initial scene: its state changes only in {@link #update(double)}, at the fixed rate of the game, and
 * {@link #render(double, double)} reads it. Replace its content with the first scene of the game.
 */
public final class FirstScene implements Scene
{
    /** The platform, whose surface gives the size of the frame. */
    private final Platform platform;
    /** Number of update steps since the start. */
    private long steps;
    /** Simulated time since the start, in seconds. */
    private double time;
    /** Trial. */
    private final GameContext context;
    /** Trial. */
    private Shapes shapes;

    /**
     * Create the scene in its initial state.
     * 
     * @param context What the launcher gives the game.
     */
    public FirstScene(GameContext context)
    {
        super();
        platform = context.getPlatform();
        this.context = context;
    }

    /**
     * Enter the scene: the frame takes the size of the surface, one pixel of the frame per pixel of the display.
     */
    @Override
    public void enter()
    {
        platform.setLogicalSize(new LogicalSize(platform.getSurfaceWidth(), platform.getSurfaceHeight()));
        shapes = new Shapes(context.getRenderer().getTextureStore());
    }

    /**
     * Advance the state by one fixed step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    @Override
    public void update(double stepSeconds)
    {
        steps++;
        time += stepSeconds;
    }

    /**
     * Draw the current state: nothing, every renderer clears an empty frame to opaque black. To draw, add commands to
     * those of the context ({@code context.getWiring().getCommands()}), cleared before this call and presented after.
     * 
     * @param alpha The share of a step elapsed since the last update, from 0 to 1.
     * @param unscaledDeltaSeconds The real time since the previous frame, in seconds.
     */
    @Override
    public void render(double alpha, double unscaledDeltaSeconds)
    {
        shapes.color(0xFFFF0000);
        shapes.fillRectangle(context.getWiring().getCommands(), 0, 0, platform.getSurfaceWidth() / 2, platform.getSurfaceHeight() / 2);
    }

    /**
     * Leave the scene: release here what {@link #enter()} loads.
     */
    @Override
    public void exit()
    {
        // The initial scene holds no resource.
    }

    /**
     * Get the number of update steps since the start.
     * 
     * @return The step count.
     */
    public long getSteps()
    {
        return steps;
    }

    /**
     * Get the simulated time since the start.
     * 
     * @return The time in seconds.
     */
    public double getTime()
    {
        return time;
    }
}

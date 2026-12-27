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

import com.b3dgs.lionengine.composition.GameFactory;
import com.b3dgs.lionengine.composition.LaunchOptions;
import com.b3dgs.lionengine.launcher.awt.AwtLauncher;
import com.b3dgs.lionengine.launcher.lwjgl.LwjglLauncher;
import com.b3dgs.lionengine.platform.lwjgl.LwjglPlatform;
import com.b3dgs.sample.Game;

/**
 * Borderless desktop launcher: a window drawn with OpenGL, or by AWT where OpenGL cannot start, the reason logged.
 * Close with the system window shortcut.
 */
public final class Desktop
{
    /**
     * Main function.
     * 
     * @param args The arguments (none).
     */
    public static void main(String[] args) // CHECKSTYLE IGNORE LINE: TrailingComment|UncommentedMain
    {
        final LaunchOptions options = Game.createOptions();
        launch(options, Game::create, LwjglPlatform.isAvailable(options.log().getSink()));
    }

    /**
     * Launch the game in its window until it ends.
     * 
     * @param options The options of the game.
     * @param factory The factory of its first scene.
     * @param openGl {@code true} to draw with OpenGL, {@code false} with AWT.
     */
    static void launch(LaunchOptions options, GameFactory factory, boolean openGl)
    {
        if (openGl)
        {
            LwjglLauncher.launch(options, factory);
        }
        else
        {
            AwtLauncher.launch(options, factory);
        }
    }

    /**
     * Private constructor.
     */
    private Desktop()
    {
        throw new UnsupportedOperationException();
    }
}

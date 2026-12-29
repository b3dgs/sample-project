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
package com.b3dgs.sample.ios;

import com.b3dgs.lionengine.Log;
import com.b3dgs.lionengine.composition.GameContext;
import com.b3dgs.lionengine.composition.LaunchOptions;
import com.b3dgs.lionengine.platform.ios.IosLogSink;
import com.b3dgs.lionengine.runtime.Scene;
import com.b3dgs.sample.Game;

/**
 * iOS launcher. The application of the engine opens the window, the GL view, the devices, the sound output and the
 * saves, follows the lifecycle and releases everything when the system ends it.
 */
public final class GameApplication extends com.b3dgs.lionengine.launcher.ios.GameApplication
{
    /**
     * Main function.
     * 
     * @param args The arguments (none).
     */
    public static void main(String[] args) // CHECKSTYLE IGNORE LINE: TrailingComment|UncommentedMain
    {
        launch(args, GameApplication.class);
    }

    /**
     * Create the application, by the system.
     */
    public GameApplication()
    {
        super();
    }

    @Override
    protected LaunchOptions createOptions()
    {
        return Game.createOptions().withLog(new Log(new IosLogSink()));
    }

    @Override
    public Scene create(GameContext context)
    {
        return Game.create(context);
    }
}

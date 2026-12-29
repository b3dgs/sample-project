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
package com.b3dgs.sample.web;

import java.io.IOException;

import org.teavm.jso.JSBody;

import com.b3dgs.lionengine.Log;
import com.b3dgs.lionengine.composition.LaunchOptions;
import com.b3dgs.lionengine.launcher.web.WebLauncher;
import com.b3dgs.lionengine.platform.ScreenMode;
import com.b3dgs.lionengine.platform.web.WebLogSink;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.lionengine.resources.web.WebFiles;
import com.b3dgs.sample.Game;

/**
 * Web launcher, over the one of the engine. The page is the window: the game is drawn in it, and the full screen is
 * left to the browser. The sound starts at the first key or press, as a browser wants. The saves are kept by the
 * browser.
 */
public final class Web
{
    /** Folder of the resources of the game, beside the page. */
    private static final String ASSETS = "assets";

    /**
     * Leave the page once the game is quit: back to the page the player came from, or the menu again in a tab opened
     * for the game.
     */
    @JSBody(script = "if (history.length > 1) { history.back(); } else { location.reload(); }")
    private static native void leave();

    /**
     * Main function.
     * 
     * @param args The arguments (none).
     * @throws IOException If the server does not give the resources.
     */
    public static void main(String[] args) throws IOException // CHECKSTYLE IGNORE LINE: TrailingComment|UncommentedMain
    {
        final WebFiles files = WebFiles.open(ASSETS);
        files.preload(WebLauncher::showProgress);
        final Resources resources = new Resources(files);
        final LaunchOptions options = Game.createOptions(resources);
        // The full screen would come by itself at the first key: the page starts in its place instead.
        WebLauncher.launch(options.withDisplay(options.display().withScreenMode(ScreenMode.WINDOWED))
                                  .withLog(new Log(new WebLogSink())),
                           Game::create);
        leave();
    }

    /**
     * Private constructor.
     */
    private Web()
    {
        throw new UnsupportedOperationException();
    }
}

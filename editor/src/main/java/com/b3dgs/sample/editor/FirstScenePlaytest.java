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
package com.b3dgs.sample.editor;

import java.util.List;

import com.b3dgs.lionengine.composition.GameContext;
import com.b3dgs.lionengine.editor.PlaytestContext;
import com.b3dgs.lionengine.editor.PlaytestGame;
import com.b3dgs.lionengine.editor.PlaytestProbe;
import com.b3dgs.lionengine.editor.PlaytestRun;
import com.b3dgs.lionengine.editor.PlaytestValues;
import com.b3dgs.lionengine.input.ActionFrame;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.sample.Game;
import com.b3dgs.sample.scene.FirstScene;

/**
 * The playtest hook of the game: the initial scene run by the editor at the update rate of the game, one update of
 * {@link Game#RATE} per step of a script. The initial scene has no level file: a script names it {@value #LEVEL}.
 * Replace it with the play scene of the game at a level file when the game has levels.
 */
final class FirstScenePlaytest implements PlaytestGame
{
    /** The level key of the initial scene in a script. */
    static final String LEVEL = "first-scene";
    /** The probe of the update count. */
    static final String STEPS = "steps";
    /** The probe of the simulated time. */
    static final String TIME = "time";

    /** The probes of the game. */
    private static final List<PlaytestProbe> PROBES = List.of(PlaytestProbe.number(STEPS, "", "Update steps run."),
                                                              PlaytestProbe.number(TIME, "s", "Simulated time."));

    /**
     * Create the hook.
     */
    FirstScenePlaytest()
    {
        super();
    }

    @Override
    public int getUpdateRate()
    {
        return Game.RATE;
    }

    @Override
    public List<PlaytestProbe> getProbes()
    {
        return PROBES;
    }

    @Override
    public PlaytestRun start(PlaytestContext context)
    {
        if (!LEVEL.equals(context.level().path()))
        {
            throw new IllegalArgumentException("The game plays only the level " + LEVEL + ": " + context.level());
        }
        return new Run(new GameContext(Game.createOptions().withLog(context.log()),
                                       context.platform(),
                                       context.backend(),
                                       System::nanoTime));
    }

    /**
     * A run of the initial scene.
     */
    private static final class Run implements PlaytestRun
    {
        /** The scene. */
        private final FirstScene scene;
        /** What the scene gets, with the renderer of the pictures. */
        private final GameContext context;

        /**
         * Create a run.
         * 
         * @param context What the scene gets, its loop never started: the script gives the steps.
         */
        Run(GameContext context)
        {
            this.context = context;
            scene = new FirstScene(context);
            scene.enter();
        }

        @Override
        public void step(ActionFrame input)
        {
            scene.update(1.0 / Game.RATE);
        }

        @Override
        public void read(PlaytestValues values)
        {
            values.number(STEPS, (double) scene.getSteps());
            values.number(TIME, scene.getTime());
        }

        @Override
        public boolean isEnded()
        {
            return false;
        }

        @Override
        public void draw()
        {
            final CommandBuffer commands = context.getWiring().getCommands();
            commands.clear();
            scene.render(1.0, 0.0);
            context.getRenderer().present(commands);
        }

        @Override
        public void close()
        {
            scene.exit();
        }
    }
}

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
package com.b3dgs.sample.strings;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.StringTable;
import com.b3dgs.lionengine.StringTableBuilder;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.lionengine.resources.StringTableLoader;
import com.b3dgs.sample.Game;

/**
 * Test {@link Strings} and the strings files of every language.
 */
final class StringsTest
{
    /** Counts that reach every plural form of the languages of the game. */
    private static final long[] COUNTS =
    {
        0L, 1L, 2L, 5L, 21L, 100L, 1_000_000L
    };

    /**
     * Load the file of a language alone, without fallback.
     * 
     * @param language The language.
     * @return The texts of the file.
     */
    private static StringTable loadFile(String language)
    {
        return new StringTableLoader(Game.createResources()).load(Strings.key(language));
    }

    /**
     * Get every form of a text: the text, or each plural form.
     * 
     * @param table The texts.
     * @param key The key.
     * @return The forms.
     */
    private static List<String> forms(StringTable table, String key)
    {
        final List<String> forms = new ArrayList<>();
        if (table.isPlural(key))
        {
            for (final long count : COUNTS)
            {
                forms.add(table.getPlural(key, count));
            }
        }
        else
        {
            forms.add(table.get(key));
        }
        return forms;
    }

    /**
     * Get the characters of a table the font lacks.
     * 
     * @param table The texts.
     * @return The missing characters, with their key.
     */
    private static List<String> missingCharacters(StringTable table)
    {
        final List<String> missing = new ArrayList<>();
        for (final String key : table.getKeys())
        {
            for (final String form : forms(table, key))
            {
                form.codePoints()
                    .filter(c -> Strings.FONT_CHARACTERS.indexOf(c) < 0)
                    .forEach(c -> missing.add(table.getLanguage() + " " + key + " U+" + Integer.toHexString(c)));
            }
        }
        return missing;
    }

    /**
     * Test the constructor.
     * 
     * @throws ReflectiveOperationException If the constructor is not found.
     */
    @Test
    void testConstructorPrivate() throws ReflectiveOperationException
    {
        final Constructor<Strings> constructor = Strings.class.getDeclaredConstructor();
        constructor.setAccessible(true);

        final InvocationTargetException exception = assertThrows(InvocationTargetException.class,
                                                                 constructor::newInstance);
        assertInstanceOf(UnsupportedOperationException.class, exception.getCause());
    }

    /**
     * Test that every language file has the keys and the placeholders of the reference, and its own language.
     */
    @Test
    void testSameKeysAndPlaceholders()
    {
        final StringTable reference = loadFile(Strings.REFERENCE);
        assertTrue(reference.has(Strings.TITLE));
        for (final String language : Strings.LANGUAGES)
        {
            final StringTable table = loadFile(language);

            assertEquals(language, table.getLanguage());
            assertEquals(List.of(), table.findProblems(reference));
            // The other way finds the keys the reference lacks.
            assertEquals(List.of(), reference.findProblems(table));
        }
    }

    /**
     * Test that the font has every character of every text, each character once.
     */
    @Test
    void testFontHasEveryCharacter()
    {
        for (final String language : Strings.LANGUAGES)
        {
            assertEquals(List.of(), missingCharacters(loadFile(language)));
        }
        assertEquals(Strings.FONT_CHARACTERS.length(), Strings.FONT_CHARACTERS.chars().distinct().count());
        final StringTable table = new StringTableBuilder("en").put("a", "\u4e2d").build();
        assertEquals(List.of("en a U+4e2d"), missingCharacters(table));
    }

    /**
     * Test the language choice and the fallback on the reference.
     */
    @Test
    void testLoad()
    {
        final Resources resources = Game.createResources();
        final String title = Strings.load(resources, Strings.REFERENCE).get(Strings.TITLE);

        assertEquals(title, Strings.load(resources, "fr").get(Strings.TITLE));
        assertEquals(Strings.REFERENCE, Strings.load(resources, "xx").getLanguage());
        assertNotEquals("", title);
    }
}

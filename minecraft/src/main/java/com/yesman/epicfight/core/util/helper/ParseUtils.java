package com.yesman.epicfight.core.util.helper;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonSyntaxException;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import it.unimi.dsi.fastutil.floats.FloatList;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import org.jspecify.annotations.Nullable;

import java.util.Locale;

public class ParseUtils {
    /// Convert a [JsonArray] into primitive float array
    ///
    /// @throws JsonSyntaxException when given array is not a float array
    public static float[] jsonArrayToPrimitiveFloat(JsonArray array) throws JsonSyntaxException {
        try {
            FloatList result = new FloatArrayList();

            for (JsonElement je : array) {
                result.add(je.getAsFloat());
            }

            return result.toFloatArray();
        } catch (NumberFormatException e) {
            throw new JsonSyntaxException("Can't convert to a float array", e);
        }
    }

    /// Convert a [JsonArray] into primitive int array
    ///
    /// @throws JsonSyntaxException when given array is not a int array
    public static int[] jsonArrayToPrimitiveInt(JsonArray array) throws JsonSyntaxException {
        try {
            IntList result = new IntArrayList();

            for (JsonElement je : array) {
                result.add(je.getAsInt());
            }

            return result.toIntArray();
        } catch (NumberFormatException e) {
            throw new JsonSyntaxException("Can't convert to a int array", e);
        }
    }

    /// Returns an enum object by enum name that is non-case sensitive
    public static <T extends Enum<T>> @Nullable T enumValueOfOrNull(Class<T> enumCls, String enumName) {
        try {
            return Enum.valueOf(enumCls, enumName.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException | NullPointerException e) {
            return null;
        }
    }

    /// Returns a string with all lower cases
    public static String toLowerCase(String s) {
        return s.toLowerCase(Locale.ROOT);
    }

    /// Returns a string with all upper cases
    public static String toUpperCase(String s) {
        return s.toUpperCase(Locale.ROOT);
    }

    private ParseUtils() {}
}

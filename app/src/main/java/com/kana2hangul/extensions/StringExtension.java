package com.kana2hangul.extensions;

import java.util.Arrays;

/**
 * String utility methods equivalent to C#'s StringExtension
 */
public class StringExtension {
    
    /**
     * Removes empty lines from a string
     * @param str input string
     * @return string with empty lines removed
     */
    public static String removeEmptyLine(String str) {
        if (str == null) return "";
        
        String[] strArray = str.split(System.lineSeparator());
        return Arrays.stream(strArray)
                .filter(line -> line != null && !line.trim().isEmpty())
                .reduce("", (acc, line) -> acc.isEmpty() ? line : acc + System.lineSeparator() + line);
    }
    
    /**
     * Splits a line into units by spaces (both regular and full-width spaces)
     * @param str input string
     * @return array of units
     */
    public static String[] lineToUnits(String str) {
        if (str == null) return new String[0];
        
        // Split by regular space ' ' and full-width space '　'
        return Arrays.stream(str.split("[\\s　]+"))
                .filter(unit -> !unit.isEmpty())
                .toArray(String[]::new);
    }
}
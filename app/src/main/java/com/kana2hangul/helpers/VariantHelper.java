package com.kana2hangul.helpers;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Helper class for handling Chinese character variants (Simplified/Traditional) Equivalent to C#'s VariantHelper class
 */
public class VariantHelper {
  private static Map<Character, Character> simplifiedVariant;
  private static Map<Character, Character> traditionalVariant;
  private static boolean initialized = false;

  /**
   * Initialize variant dictionaries from resource files
   */
  public static void init() {
    if (initialized) return;

    try {
      simplifiedVariant = getVariantDictionary(
          "/variants/kSimplifiedVariant.txt",
          "/variants/kTraditionalVariant.txt");
      traditionalVariant = getVariantDictionary(
          "/variants/kTraditionalVariant.txt",
          "/variants/kSimplifiedVariant.txt");
      initialized = true;
    } catch (IOException e) {
      System.err.println("Failed to initialize VariantHelper: " + e.getMessage());
      // Initialize empty maps as fallback
      simplifiedVariant = new HashMap<>();
      traditionalVariant = new HashMap<>();
      initialized = true;
    }
  }

  /**
   * Load variant dictionary from resource files
   */
  private static Map<Character, Character> getVariantDictionary(String filePath, String variantPath)
      throws IOException {
    // Load variant file first
    Map<String, String> variantDictionary = new HashMap<>();
    try (InputStream variantStream = VariantHelper.class.getResourceAsStream(variantPath);
        BufferedReader variantReader = new BufferedReader(
            new InputStreamReader(variantStream, StandardCharsets.UTF_8))) {

      String line;
      while ((line = variantReader.readLine()) != null) {
        line = line.trim();
        if (!line.isEmpty()) {
          String[] items = line.split("\\t");
          if (items.length > 0) {
            String[] parts = items[0].split(" ");
            if (parts.length >= 2) {
              variantDictionary.put(parts[0], parts[1]);
            }
          }
        }
      }
    }

    // Load main file and build dictionary
    Map<Character, Character> dictionary = new HashMap<>();
    try (InputStream mainStream = VariantHelper.class.getResourceAsStream(filePath);
        BufferedReader mainReader = new BufferedReader(
            new InputStreamReader(mainStream, StandardCharsets.UTF_8))) {

      String line;
      while ((line = mainReader.readLine()) != null) {
        line = line.trim();
        if (!line.isEmpty()) {
          String[] items = line.split("\\t");
          if (items.length >= 3) {
            String variant = variantDictionary.get(items[2]);
            if (variant != null) {
              String[] parts = items[0].split(" ");
              if (parts.length >= 2 && !parts[1].isEmpty()) {
                char c = parts[1].charAt(0);
                if (!dictionary.containsKey(c) && !variant.isEmpty()) {
                  dictionary.put(c, variant.charAt(0));
                }
              }
            }
          }
        }
      }
    }

    return dictionary;
  }

  /**
   * Get simplified variant (returns original if not found)
   */
  public static char getSimplifiedVariant(char input) {
    if (!initialized) init();
    return simplifiedVariant.getOrDefault(input, input);
  }

  /**
   * Get traditional variant (returns original if not found)
   */
  public static char getTraditionalVariant(char input) {
    if (!initialized) init();
    return traditionalVariant.getOrDefault(input, input);
  }

  /**
   * Get any variant (simplified first, then traditional, returns original if not found)
   */
  public static char getVariant(char input) {
    char simplifiedVariant = getSimplifiedVariant(input);
    if (simplifiedVariant != input) {
      return simplifiedVariant;
    }
    return getTraditionalVariant(input);
  }
}

package com.kana2hangul.helpers;

import com.atilika.kuromoji.unidic.Token;
import com.atilika.kuromoji.unidic.Tokenizer;
import com.kana2hangul.extensions.StringExtension;
import com.kana2hangul.models.ConvertedLine;
import com.kana2hangul.models.ConvertedUnit;
import com.kana2hangul.models.ReplaceString;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Core helper class for converting Japanese text to Korean Hangul Equivalent to C#'s HangulHelper class, using Kuromoji instead of MeCab
 */
public class HangulHelper {

  // Kuromoji tokenizer (replaces MeCab)
  private static Tokenizer tokenizer;

  // Custom dictionary <original text, kana>
  private static Map<String, String> customizeDict;

  // Regex patterns
  private static final Pattern ENGLISH_PATTERN = Pattern.compile("^[\\x20-\\x7E]+$");
  private static final Pattern JAPANESE_PATTERN = Pattern.compile("^[\\u3040-\\u30ff]+$");
  private static final Pattern NON_ALPHANUMERIC_HANGUL_PATTERN = Pattern.compile("[^a-zA-Z0-9\\uAC00-\\uD7A3 ]");

  private static boolean initialized = false;

  /**
   * Initialize the tokenizer and custom dictionary
   */
  public static void init() {
    if (initialized) return;

    try {
      // Initialize Kuromoji tokenizer
      tokenizer = new Tokenizer();

      // Load custom dictionary
      customizeDict = new HashMap<>();
      loadCustomDictionary();

      initialized = true;
      System.out.println("HangulHelper initialized successfully!");
    } catch (Exception e) {
      System.err.println("Failed to initialize HangulHelper: " + e.getMessage());
      e.printStackTrace();
    }
  }

  /**
   * Load custom dictionary from resources
   */
  private static void loadCustomDictionary() {
    try (InputStream inputStream = HangulHelper.class.getResourceAsStream("/customizeDict.txt")) {
      if (inputStream == null) {
        System.out.println("Custom dictionary not found, using empty dictionary");
        return;
      }

      try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
        String line;
        while ((line = reader.readLine()) != null) {
          line = line.trim();
          if (!line.isEmpty()) {
            String[] parts = line.split(" ");
            if (parts.length >= 2) {
              customizeDict.put(parts[0], parts[1]);
            }
          }
        }
      }
    } catch (IOException e) {
      System.err.println("Error loading custom dictionary: " + e.getMessage());
    }
  }

  /**
   * Convert text to ConvertedLine list (main logic with Chinese detection and variant handling)
   */
  public static List<ConvertedLine> toRomaji(String text, boolean isAutoVariant, float chineseRate) {
    if (!initialized) init();

    String[] lineTextList = StringExtension.removeEmptyLine(text).split(System.lineSeparator());
    List<ConvertedLine> convertedText = new ArrayList<>();

    for (int index = 0; index < lineTextList.length; index++) {
      String line = lineTextList[index];
      ConvertedLine convertedLine = new ConvertedLine();

      if (isChinese(line, chineseRate)) continue;

      convertedLine.setJapanese(line.replace("\0", "")); // Remove null characters

      String[] sentences = StringExtension.lineToUnits(line); // Split line into sentences
      List<ConvertedUnit[]> multiUnits = new ArrayList<>();

      for (String sentence : sentences) {
        if (isEnglish(sentence)) {
          multiUnits.add(new ConvertedUnit[] {
              new ConvertedUnit(sentence, sentence, sentence, sentence, sentence, false, "", "", "")
          });
          continue;
        }

        ConvertedUnit[] units = sentenceToHangul(sentence);

        // Handle variants if enabled
        if (isAutoVariant) {
          String romajiKanas = Arrays.stream(units)
              .map(ConvertedUnit::getRomajiKana)
              .collect(Collectors.joining(""));

          Matcher hanMatches = NON_ALPHANUMERIC_HANGUL_PATTERN.matcher(romajiKanas);
          if (hanMatches.find()) {
            String tempSentence = sentence;

            // Find all non-English characters and try to replace with variants
            for (int i = 0; i < romajiKanas.length(); i++) {
              char c = romajiKanas.charAt(i);
              if (NON_ALPHANUMERIC_HANGUL_PATTERN.matcher(String.valueOf(c)).matches()) {
                char variant = VariantHelper.getVariant(c);
                if (variant != c) {
                  tempSentence = tempSentence.replace(c, variant);
                  convertedLine.setJapanese(convertedLine.getJapanese().replace(c, variant));

                  // Test if the variant conversion works
                  String tempRomajiKana = Arrays.stream(sentenceToHangul(tempSentence))
                      .map(ConvertedUnit::getRomajiKana)
                      .collect(Collectors.joining(""));

                  if (!NON_ALPHANUMERIC_HANGUL_PATTERN.matcher(tempRomajiKana).find()) {
                    break; // Success, stop trying variants
                  }
                }
              }
            }

            units = sentenceToHangul(tempSentence);
          }
        }

        multiUnits.add(units);
      }

      convertedLine.setUnits(multiUnits.stream()
          .flatMap(Arrays::stream)
          .toArray(ConvertedUnit[]::new));

      // Handle Chinese line following Japanese line
      if (index + 1 < lineTextList.length && isChinese(lineTextList[index + 1], chineseRate)) {
        convertedLine.setChinese(lineTextList[index + 1]);
      }

      convertedLine.setIndex(convertedText.size());
      convertedText.add(convertedLine);
    }

    return convertedText;
  }

  /**
   * Convert sentence to Hangul units using Kuromoji
   */
  public static ConvertedUnit[] sentenceToHangul(String str) {
    if (!initialized) init();

    List<Token> tokens = tokenizer.tokenize(str);
    List<ConvertedUnit> result = new ArrayList<>();

    for (Token token : tokens) {
      ConvertedUnit unit = null;
      String surface = token.getSurface();
      String pos1 = getPos1(token);
      String pos2 = getPos2(token);
      String pos3 = getPos3(token);

      // Debug output
      // System.out.println("Word: " + surface + ", POS1: " + pos1 + ", POS2: " + pos2 + ", POS3: " + pos3);

      if (surface != null && !surface.isEmpty()) {
        String customResult = tryCustomConvert(surface);

        if (customResult != null) {
          // Custom dictionary conversion
          unit = new ConvertedUnit(surface,
              customResult,
              customResult,
              KanaHelper.katakanaToRomaji(customResult),
              KanaHelper.katakanaToRomaji(customResult),
              true,
              pos1, pos2, pos3);
        } else if (!"助詞".equals(pos1) && isJapanese(surface)) {
          // Pure kana processing
          unit = new ConvertedUnit(surface,
              KanaHelper.toHiragana(surface),
              KanaHelper.toHiragana(surface),
              convertLongSound2Hyphen(KanaHelper.katakanaToRomaji(surface)),
              KanaHelper.convertHyphen2LongSound(KanaHelper.katakanaToRomaji(surface)),
              false,
              pos1, pos2, pos3);
        } else if ("補助記号".equals(pos1)) {
          // Punctuation or unrecognizable characters
          unit = new ConvertedUnit(surface,
              surface,
              surface,
              "",
              "",
              false,
              "助詞", // Treat like particle (no space before)
              pos2, pos3);
        } else if (isEnglish(surface) && !"数詞".equals(pos2)) {
          // English text
          unit = new ConvertedUnit(surface,
              surface,
              surface,
              surface,
              surface,
              false,
              pos1, pos2, pos3);
        } else {
          // Kanji or particle processing
          String pron = getPronunciation(token);
          String kana = getKana(token);

          unit = new ConvertedUnit(surface,
              KanaHelper.toHiragana(pron),
              KanaHelper.toHiragana(kana),
              KanaHelper.katakanaToRomaji(pron),
              KanaHelper.katakanaToRomaji(kana),
              !isJapanese(surface),
              pos1, pos2, pos3);

          // Set replacement data
          setReplaceData(unit, token, pron, kana);
        }
      }

      if (unit != null) {
        result.add(unit);
      }
    }

    return result.toArray(new ConvertedUnit[0]);
  }

  /**
   * Get POS1 (part of speech) from token
   */
  private static String getPos1(Token token) {
    String[] features = token.getAllFeaturesArray();
    return features.length > 0 ? features[0] : "";
  }

  /**
   * Get POS2 from token
   */
  private static String getPos2(Token token) {
    String[] features = token.getAllFeaturesArray();
    return features.length > 1 ? features[1] : "";
  }

  /**
   * Get POS3 from token
   */
  private static String getPos3(Token token) {
    String[] features = token.getAllFeaturesArray();
    return features.length > 2 ? features[2] : "";
  }

  /**
   * Get pronunciation from token
   */
  private static String getPronunciation(Token token) {
    String pron = token.getPronunciation();
    return pron != null ? pron : token.getLemmaReadingForm();

  }

  /**
   * Get kana reading from token
   */
  private static String getKana(Token token) {
    String pos1 = getPos1(token);
    if ("助詞".equals(pos1)) {
      return getPronunciation(token);
    }
    String reading = token.getLemmaReadingForm();
    return reading != null ? reading : getPronunciation(token);
  }

  /**
   * Set replacement data for a ConvertedUnit
   */
  private static void setReplaceData(ConvertedUnit unit, Token token, String pron, String kana) {
    // For simplicity, we'll just add the current pronunciation/kana
    // In a full implementation, you might want to get alternative readings
    List<ReplaceString> replaceHiraganaPron = new ArrayList<>();
    List<ReplaceString> replaceRomajiPron = new ArrayList<>();
    List<ReplaceString> replaceHiraganaKana = new ArrayList<>();
    List<ReplaceString> replaceRomajiKana = new ArrayList<>();

    replaceHiraganaPron.add(new ReplaceString(1, KanaHelper.toHiragana(pron), true));
    replaceRomajiPron.add(new ReplaceString(1, KanaHelper.katakanaToRomaji(pron), true));
    replaceHiraganaKana.add(new ReplaceString(1, KanaHelper.toHiragana(kana), true));
    replaceRomajiKana.add(new ReplaceString(1, KanaHelper.katakanaToRomaji(kana), true));

    unit.setReplaceHiraganaPron(replaceHiraganaPron);
    unit.setReplaceRomajiPron(replaceRomajiPron);
    unit.setReplaceHiraganaKana(replaceHiraganaKana);
    unit.setReplaceRomajiKana(replaceRomajiKana);
  }

  /**
   * Convert long sound marks to hyphens (equivalent to C#'s ConvertLongSound2Hyphen)
   */
  private static String convertLongSound2Hyphen(String str) {
    // This is a simplified version - you might want to implement the full logic
    return str; // For now, return as-is
  }

  /**
   * Try custom dictionary conversion
   */
  private static String tryCustomConvert(String str) {
    return customizeDict.get(str);
  }

  /**
   * Check if string is Chinese
   */
  private static boolean isChinese(String str, float rate) {
    if (str.length() < 2) return false;

    char[] wordArray = str.toCharArray();
    int total = wordArray.length;
    float chCount = 0f;
    float enCount = 0f;

    for (char word : wordArray) {
      if (word != 'ー' && isJapanese(String.valueOf(word))) {
        return false; // Contains Japanese, definitely not Chinese
      }

      int codePoint = (int) word;
      if (codePoint >= 0x4E00 && codePoint <= 0x9FFF) { // CJK Unified Ideographs
        chCount++;
      } else if ((codePoint >= 65 && codePoint <= 90) || (codePoint >= 97 && codePoint <= 122)) { // English letters
        enCount++;
      } else {
        total--;
      }
    }

    if (chCount == 0) return false; // No Chinese characters

    return (chCount + enCount) / total >= rate;
  }

  /**
   * Check if string is all single-byte characters (English)
   */
  private static boolean isEnglish(String str) {
    return ENGLISH_PATTERN.matcher(str).matches();
  }

  /**
   * Check if string is all Kana characters
   */
  private static boolean isJapanese(String str) {
    return JAPANESE_PATTERN.matcher(str).matches();
  }
}

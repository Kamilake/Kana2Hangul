package com.kana2hangul.helpers;

import java.util.ArrayList;
import java.util.List;

/**
 * Helper class for Korean spacing rules based on POS (Part of Speech) tags
 * Handles proper spacing between words in Korean text conversion
 */
public class SpacingHelper {

  /**
   * Generate Korean pronunciation with proper spacing based on POS tags
   * 
   * @param romajiPronList List of romaji pronunciations for each unit
   * @param pos1List List of POS1 tags for each unit
   * @param pos2List List of POS2 tags for each unit 
   * @param pos3List List of POS3 tags for each unit
   * @return Korean pronunciation string with proper spacing
   */
  public static String generateKoreanPronunciation(List<String> romajiPronList,
      List<String> pos1List, List<String> pos2List, List<String> pos3List) {
    
    List<String> koreanPronWithoutParticleSpaces = new ArrayList<>();
    
    for (int i = 0; i < romajiPronList.size(); i++) {
      boolean shouldPrependSpace = shouldPrependSpace(i, pos1List, pos2List, pos3List);
      if (shouldPrependSpace) {
        koreanPronWithoutParticleSpaces.add(" " + romajiPronList.get(i));
      } else {
        koreanPronWithoutParticleSpaces.add(romajiPronList.get(i));
      }
    }

    return KanaHelper.convertHyphen2LongSound(
        String.join("", koreanPronWithoutParticleSpaces));
  }

  /**
   * Determine if space should be prepended based on Korean spacing rules
   * 
   * @param i Current index in the word list
   * @param pos1List List of POS1 tags
   * @param pos2List List of POS2 tags
   * @param pos3List List of POS3 tags
   * @return true if space should be added before current word, false otherwise
   */
  public static boolean shouldPrependSpace(int i, List<String> pos1List,
      List<String> pos2List, List<String> pos3List) {
    if (i == 0) return false; // No space before first word

    String currentPos1 = pos1List.get(i);
    String prevPos1 = pos1List.get(i - 1);
    String prevPos2 = pos2List.get(i - 1);
    String prevPos3 = pos3List.get(i - 1);

    // 1) Particles attach to previous word
    if (isParticle(currentPos1)) return false;

    // 2) Auxiliary verb policy (default=space, allow=attach)
    boolean stickAuxToPrev = false; // Can be made configurable
    if (isAux(currentPos1) && stickAuxToPrev) return false;

    // 3) If previous is prefix, attach
    if (isPrefix(prevPos1)) return false;

    // 4) After punctuation, start new word group
    if (isPunct(prevPos1, prevPos2, prevPos3)) return true;

    // 5) Content words start new word group
    if (isContent(currentPos1)) return true;

    // 6) After particle, add space
    if (isParticle(prevPos1)) return true;

    return false;
  }

  /**
   * Check if POS1 is a particle (조사)
   * 
   * @param pos1 POS1 tag
   * @return true if it's a particle, false otherwise
   */
  public static boolean isParticle(String pos1) {
    return "助詞".equals(pos1);
  }

  /**
   * Check if POS1 is an auxiliary verb (보조 용언)
   * 
   * @param pos1 POS1 tag
   * @return true if it's an auxiliary verb, false otherwise
   */
  public static boolean isAux(String pos1) {
    return "助動詞".equals(pos1);
  }

  /**
   * Check if POS1 is a prefix (접두사)
   * 
   * @param pos1 POS1 tag
   * @return true if it's a prefix, false otherwise
   */
  public static boolean isPrefix(String pos1) {
    return "接頭辞".equals(pos1);
  }

  /**
   * Check if POS1 is content word (내용어)
   * 
   * @param pos1 POS1 tag
   * @return true if it's a content word, false otherwise
   */
  public static boolean isContent(String pos1) {
    return "名詞".equals(pos1) || "動詞".equals(pos1) || "形容詞".equals(pos1) ||
        "副詞".equals(pos1) || "連体詞".equals(pos1) || "代名詞".equals(pos1) ||
        "接続詞".equals(pos1) || "感動詞".equals(pos1);
  }

  /**
   * Check if it's punctuation (문장부호)
   * 
   * @param pos1 POS1 tag
   * @param pos2 POS2 tag  
   * @param pos3 POS3 tag
   * @return true if it's punctuation, false otherwise
   */
  public static boolean isPunct(String pos1, String pos2, String pos3) {
    return "記号".equals(pos1) || "補助記号".equals(pos1) ||
        "句点".equals(pos2) || "読点".equals(pos2);
  }
}
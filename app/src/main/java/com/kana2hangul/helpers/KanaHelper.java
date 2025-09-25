package com.kana2hangul.helpers;

import java.util.HashMap;
import java.util.Map;

/**
 * Helper class for converting between Hiragana, Katakana, and Korean Hangul Equivalent to C#'s KanaHelper class
 */
public class KanaHelper {

  // Unicode constants for Hangul composition
  private static final int S_BASE = 0xAC00; // '가'
  private static final int L_BASE = 0x1100; // ᄀ
  private static final int V_COUNT = 21;
  private static final int T_COUNT = 28;
  private static final int N_COUNT = V_COUNT * T_COUNT; // 588

  // Jungseong (vowel) indices
  private static final int V_ㅏ = 0, V_ㅐ = 1, V_ㅑ = 2, V_ㅒ = 3, V_ㅓ = 4,
      V_ㅔ = 5, V_ㅕ = 6, V_ㅖ = 7, V_ㅗ = 8, V_ㅘ = 9,
      V_ㅙ = 10, V_ㅚ = 11, V_ㅛ = 12, V_ㅜ = 13, V_ㅝ = 14,
      V_ㅞ = 15, V_ㅟ = 16, V_ㅠ = 17, V_ㅡ = 18, V_ㅢ = 19, V_ㅣ = 20;

  /**
   * Convert Hiragana to Katakana
   */
  public static String toKatakana(String str) {
    if (str == null) return "";

    StringBuilder result = new StringBuilder();
    for (char c : str.toCharArray()) {
      int codePoint = (int) c;
      // Hiragana range: U+3040-U+309F, convert to Katakana: U+30A0-U+30FF
      if (codePoint >= 0x3040 && codePoint <= 0x309F) {
        result.append((char) (codePoint + 0x60));
      } else {
        result.append(c);
      }
    }
    return result.toString();
  }

  /**
   * Convert Katakana to Hiragana
   */
  public static String toHiragana(String str) {
    if (str == null) return "";

    StringBuilder result = new StringBuilder();
    for (char c : str.toCharArray()) {
      int codePoint = (int) c;
      // Katakana range: U+30A0-U+30FF, convert to Hiragana: U+3040-U+309F
      if (codePoint >= 0x30A0 && codePoint <= 0x30FF) {
        result.append((char) (codePoint - 0x60));
      } else {
        result.append(c);
      }
    }
    return result.toString();
  }

  /**
   * Convert Kana (Hiragana/Katakana) to Korean Hangul
   */
  public static String katakanaToRomaji(String str) {
    if (str == null) return "";

    StringBuilder result = new StringBuilder();

    for (int i = 0; i < str.length();) {
      // Try 2-character combination first
      if (i < str.length() - 1) {
        String extendedWord = str.substring(i, i + 2);
        if (EXTENDED_KANA_DICTIONARY.containsKey(extendedWord)) {
          result.append(EXTENDED_KANA_DICTIONARY.get(extendedWord));
          i += 2;
          continue;
        }
      }

      // Single character conversion
      String word = String.valueOf(str.charAt(i));
      if (KANA_DICTIONARY.containsKey(word)) {
        result.append(KANA_DICTIONARY.get(word));
      } else if ("ー".equals(word)) {
        // Long vowel mark
        result.append("-");
      } else {
        // Unknown character, keep as is
        result.append(word);
      }
      i++;
    }

    // Post-process for sokuon (っ/ッ) and n (ん/ン)
    return postProcessKanaConversion(result);
  }

  /**
   * Post-process converted string to handle sokuon and n properly
   */
  private static String postProcessKanaConversion(StringBuilder result) {
    for (int i = 0; i < result.length(); i++) {
      char c = result.charAt(i);

      // Handle sokuon (っ/ッ)
      if (c == 'っ' || c == 'ッ') {
        if (i == 0 || result.length() <= 1) {
          result.setCharAt(i, 'ㅅ'); // Default consonant
          continue;
        }

        char prevChar = result.charAt(i - 1);
        if (isHangulSyllable(prevChar)) {
          int unicodeIndex = prevChar - S_BASE;
          int jungseong = (unicodeIndex / T_COUNT) % V_COUNT;
          int choseong = unicodeIndex / (V_COUNT * T_COUNT);
          int newChar = S_BASE + (choseong * V_COUNT * T_COUNT) + (jungseong * T_COUNT) + 19; // Add ㅅ batchim
          result.setCharAt(i - 1, (char) newChar);
          result.deleteCharAt(i);
          i--; // Adjust index
        } else {
          result.setCharAt(i, 'ㅅ');
        }
      }

      // Handle n (ん/ン)
      else if (c == 'ん' || c == 'ン') {
        if (i == 0 || result.length() <= 1) {
          result.setCharAt(i, 'ㄴ'); // Default consonant
          continue;
        }

        char prevChar = result.charAt(i - 1);
        if (prevChar == '-') {
          result.setCharAt(i, 'ㄴ'); // Will be processed by ConvertHyphen2LongSound
        } else if (isHangulSyllable(prevChar)) {
          int unicodeIndex = prevChar - S_BASE;
          int jungseong = (unicodeIndex / T_COUNT) % V_COUNT;
          int choseong = unicodeIndex / (V_COUNT * T_COUNT);
          int newChar = S_BASE + (choseong * V_COUNT * T_COUNT) + (jungseong * T_COUNT) + 4; // Add ㄴ batchim
          result.setCharAt(i - 1, (char) newChar);
          result.deleteCharAt(i);
          i--; // Adjust index
        } else {
          result.setCharAt(i, 'ㄴ');
        }
      }
    }
    return result.toString();
  }

  /**
   * Convert long vowel marks to appropriate vowel sounds
   */
  public static String convertHyphen2LongSound(String str) {
    if (str == null) return "";

    StringBuilder result = new StringBuilder();
    for (int i = 0; i < str.length(); i++) {
      char c = str.charAt(i);

      if (c == '-' && i > 0) {
        char prevChar = str.charAt(i - 1);
        result.append(getLongSoundStr(prevChar));
      } else if (c == 'ㄴ' && i > 0 && str.charAt(i - 1) == '-') {
        // Handle '-ㄴ' pattern
        int baseIndex = i - 2;
        while (baseIndex >= 0 && str.charAt(baseIndex) == '-') {
          baseIndex--;
        }

        if (baseIndex >= 0 && isHangulSyllable(str.charAt(baseIndex))) {
          char baseChar = str.charAt(baseIndex);
          int unicodeIndex = baseChar - S_BASE;
          int vowelIndex = (unicodeIndex / T_COUNT) % V_COUNT;
          int mappedVowel = mapVowelForChoonpu(vowelIndex);
          result.append(getAppropriateNSyllable(mappedVowel));
        } else {
          result.append('ㄴ');
        }
      } else {
        result.append(c);
      }
    }
    return result.toString();
  }

  /**
   * Check if character is a Hangul syllable
   */
  private static boolean isHangulSyllable(char ch) {
    return ch >= 0xAC00 && ch <= 0xD7A3;
  }

  /**
   * Map vowel for long sound (choonpu)
   */
  private static int mapVowelForChoonpu(int v) {
    switch (v) {
      case V_ㅑ:
        return V_ㅏ;
      case V_ㅕ:
        return V_ㅓ;
      case V_ㅛ:
        return V_ㅗ;
      case V_ㅠ:
        return V_ㅜ;
      case V_ㅖ:
        return V_ㅔ;
      case V_ㅒ:
        return V_ㅐ;
      case V_ㅘ:
        return V_ㅏ;
      case V_ㅝ:
        return V_ㅓ;
      case V_ㅙ:
        return V_ㅐ;
      case V_ㅞ:
        return V_ㅔ;
      case V_ㅚ:
        return V_ㅔ;
      case V_ㅟ:
        return V_ㅣ;
      default:
        return v;
    }
  }

  /**
   * Get long sound string for a given character
   */
  private static String getLongSoundStr(char prev) {
    if (!isHangulSyllable(prev)) return String.valueOf(prev);

    int sIndex = prev - S_BASE;
    int v = (sIndex % N_COUNT) / T_COUNT;
    int mappedV = mapVowelForChoonpu(v);

    int lIndexIeung = 0x110B - L_BASE; // 초성 'ᄋ'
    int newSIndex = (lIndexIeung * N_COUNT) + (mappedV * T_COUNT); // 종성 없음
    return String.valueOf((char) (S_BASE + newSIndex));
  }

  /**
   * Get appropriate N syllable for vowel
   */
  private static String getAppropriateNSyllable(int vowelIndex) {
    switch (vowelIndex) {
      case V_ㅏ:
        return "안";
      case V_ㅓ:
        return "언";
      case V_ㅗ:
        return "온";
      case V_ㅜ:
        return "운";
      case V_ㅡ:
        return "은";
      case V_ㅣ:
        return "인";
      case V_ㅐ:
        return "앤";
      case V_ㅔ:
        return "엔";
      case V_ㅑ:
        return "안";
      case V_ㅕ:
        return "언";
      case V_ㅛ:
        return "온";
      case V_ㅠ:
        return "운";
      default:
        return "엔";
    }
  }

  // Kana to Hangul conversion dictionary
  private static final Map<String, String> KANA_DICTIONARY = new HashMap<>();
  private static final Map<String, String> EXTENDED_KANA_DICTIONARY = new HashMap<>();

  static {
    // Initialize basic kana dictionary
    // Hiragana
    KANA_DICTIONARY.put("あ", "아");
    KANA_DICTIONARY.put("い", "이");
    KANA_DICTIONARY.put("う", "우");
    KANA_DICTIONARY.put("え", "에");
    KANA_DICTIONARY.put("お", "오");
    KANA_DICTIONARY.put("か", "카");
    KANA_DICTIONARY.put("き", "키");
    KANA_DICTIONARY.put("く", "쿠");
    KANA_DICTIONARY.put("け", "케");
    KANA_DICTIONARY.put("こ", "코");
    KANA_DICTIONARY.put("さ", "사");
    KANA_DICTIONARY.put("し", "시");
    KANA_DICTIONARY.put("す", "스");
    KANA_DICTIONARY.put("せ", "세");
    KANA_DICTIONARY.put("そ", "소");
    KANA_DICTIONARY.put("た", "타");
    KANA_DICTIONARY.put("ち", "치");
    KANA_DICTIONARY.put("つ", "츠");
    KANA_DICTIONARY.put("て", "테");
    KANA_DICTIONARY.put("と", "토");
    KANA_DICTIONARY.put("な", "나");
    KANA_DICTIONARY.put("に", "니");
    KANA_DICTIONARY.put("ぬ", "누");
    KANA_DICTIONARY.put("ね", "네");
    KANA_DICTIONARY.put("の", "노");
    KANA_DICTIONARY.put("は", "하");
    KANA_DICTIONARY.put("ひ", "히");
    KANA_DICTIONARY.put("ふ", "후");
    KANA_DICTIONARY.put("へ", "헤");
    KANA_DICTIONARY.put("ほ", "호");
    KANA_DICTIONARY.put("ま", "마");
    KANA_DICTIONARY.put("み", "미");
    KANA_DICTIONARY.put("む", "무");
    KANA_DICTIONARY.put("め", "메");
    KANA_DICTIONARY.put("も", "모");
    KANA_DICTIONARY.put("や", "야");
    KANA_DICTIONARY.put("ゆ", "유");
    KANA_DICTIONARY.put("よ", "요");
    KANA_DICTIONARY.put("ら", "라");
    KANA_DICTIONARY.put("り", "리");
    KANA_DICTIONARY.put("る", "루");
    KANA_DICTIONARY.put("れ", "레");
    KANA_DICTIONARY.put("ろ", "로");
    KANA_DICTIONARY.put("わ", "와");
    KANA_DICTIONARY.put("を", "오");

    // Voiced consonants
    KANA_DICTIONARY.put("が", "가");
    KANA_DICTIONARY.put("ぎ", "기");
    KANA_DICTIONARY.put("ぐ", "구");
    KANA_DICTIONARY.put("げ", "게");
    KANA_DICTIONARY.put("ご", "고");
    KANA_DICTIONARY.put("ざ", "자");
    KANA_DICTIONARY.put("じ", "지");
    KANA_DICTIONARY.put("ず", "즈");
    KANA_DICTIONARY.put("ぜ", "제");
    KANA_DICTIONARY.put("ぞ", "조");
    KANA_DICTIONARY.put("だ", "다");
    KANA_DICTIONARY.put("ぢ", "지");
    KANA_DICTIONARY.put("づ", "즈");
    KANA_DICTIONARY.put("で", "데");
    KANA_DICTIONARY.put("ど", "도");
    KANA_DICTIONARY.put("ば", "바");
    KANA_DICTIONARY.put("び", "비");
    KANA_DICTIONARY.put("ぶ", "부");
    KANA_DICTIONARY.put("べ", "베");
    KANA_DICTIONARY.put("ぼ", "보");
    KANA_DICTIONARY.put("ぱ", "파");
    KANA_DICTIONARY.put("ぴ", "피");
    KANA_DICTIONARY.put("ぷ", "푸");
    KANA_DICTIONARY.put("ぺ", "페");
    KANA_DICTIONARY.put("ぽ", "포");

    // Katakana (basic)
    KANA_DICTIONARY.put("ア", "아");
    KANA_DICTIONARY.put("イ", "이");
    KANA_DICTIONARY.put("ウ", "우");
    KANA_DICTIONARY.put("エ", "에");
    KANA_DICTIONARY.put("オ", "오");
    KANA_DICTIONARY.put("カ", "카");
    KANA_DICTIONARY.put("キ", "키");
    KANA_DICTIONARY.put("ク", "쿠");
    KANA_DICTIONARY.put("ケ", "케");
    KANA_DICTIONARY.put("コ", "코");
    KANA_DICTIONARY.put("サ", "사");
    KANA_DICTIONARY.put("シ", "시");
    KANA_DICTIONARY.put("ス", "스");
    KANA_DICTIONARY.put("セ", "세");
    KANA_DICTIONARY.put("ソ", "소");
    KANA_DICTIONARY.put("タ", "타");
    KANA_DICTIONARY.put("チ", "치");
    KANA_DICTIONARY.put("ツ", "츠");
    KANA_DICTIONARY.put("テ", "테");
    KANA_DICTIONARY.put("ト", "토");
    KANA_DICTIONARY.put("ナ", "나");
    KANA_DICTIONARY.put("ニ", "니");
    KANA_DICTIONARY.put("ヌ", "누");
    KANA_DICTIONARY.put("ネ", "네");
    KANA_DICTIONARY.put("ノ", "노");
    KANA_DICTIONARY.put("ハ", "하");
    KANA_DICTIONARY.put("ヒ", "히");
    KANA_DICTIONARY.put("フ", "후");
    KANA_DICTIONARY.put("ヘ", "헤");
    KANA_DICTIONARY.put("ホ", "호");
    KANA_DICTIONARY.put("マ", "마");
    KANA_DICTIONARY.put("ミ", "미");
    KANA_DICTIONARY.put("ム", "무");
    KANA_DICTIONARY.put("メ", "메");
    KANA_DICTIONARY.put("モ", "모");
    KANA_DICTIONARY.put("ヤ", "야");
    KANA_DICTIONARY.put("ユ", "유");
    KANA_DICTIONARY.put("ヨ", "요");
    KANA_DICTIONARY.put("ラ", "라");
    KANA_DICTIONARY.put("リ", "리");
    KANA_DICTIONARY.put("ル", "루");
    KANA_DICTIONARY.put("レ", "레");
    KANA_DICTIONARY.put("ロ", "로");
    KANA_DICTIONARY.put("ワ", "와");
    KANA_DICTIONARY.put("ヲ", "오");

    // Voiced Katakana
    KANA_DICTIONARY.put("ガ", "가");
    KANA_DICTIONARY.put("ギ", "기");
    KANA_DICTIONARY.put("グ", "구");
    KANA_DICTIONARY.put("ゲ", "게");
    KANA_DICTIONARY.put("ゴ", "고");
    KANA_DICTIONARY.put("ザ", "자");
    KANA_DICTIONARY.put("ジ", "지");
    KANA_DICTIONARY.put("ズ", "즈");
    KANA_DICTIONARY.put("ゼ", "제");
    KANA_DICTIONARY.put("ゾ", "조");
    KANA_DICTIONARY.put("ダ", "다");
    KANA_DICTIONARY.put("ヂ", "지");
    KANA_DICTIONARY.put("ヅ", "즈");
    KANA_DICTIONARY.put("デ", "데");
    KANA_DICTIONARY.put("ド", "도");
    KANA_DICTIONARY.put("バ", "바");
    KANA_DICTIONARY.put("ビ", "비");
    KANA_DICTIONARY.put("ブ", "부");
    KANA_DICTIONARY.put("ベ", "베");
    KANA_DICTIONARY.put("ボ", "보");
    KANA_DICTIONARY.put("パ", "파");
    KANA_DICTIONARY.put("ピ", "피");
    KANA_DICTIONARY.put("プ", "푸");
    KANA_DICTIONARY.put("ペ", "페");
    KANA_DICTIONARY.put("ポ", "포");

    // Small kana
    KANA_DICTIONARY.put("ぁ", "아");
    KANA_DICTIONARY.put("ぃ", "이");
    KANA_DICTIONARY.put("ぅ", "우");
    KANA_DICTIONARY.put("ぇ", "에");
    KANA_DICTIONARY.put("ぉ", "오");
    KANA_DICTIONARY.put("ゃ", "야");
    KANA_DICTIONARY.put("ゅ", "유");
    KANA_DICTIONARY.put("ょ", "요");
    KANA_DICTIONARY.put("ゎ", "와");
    KANA_DICTIONARY.put("ァ", "아");
    KANA_DICTIONARY.put("ィ", "이");
    KANA_DICTIONARY.put("ゥ", "우");
    KANA_DICTIONARY.put("ェ", "에");
    KANA_DICTIONARY.put("ォ", "오");
    KANA_DICTIONARY.put("ャ", "야");
    KANA_DICTIONARY.put("ュ", "유");
    KANA_DICTIONARY.put("ョ", "요");
    KANA_DICTIONARY.put("ヮ", "와");

    // Extended combinations (yōon)
    // Hiragana yōon
    EXTENDED_KANA_DICTIONARY.put("きゃ", "캬");
    EXTENDED_KANA_DICTIONARY.put("きゅ", "큐");
    EXTENDED_KANA_DICTIONARY.put("きょ", "쿄");
    EXTENDED_KANA_DICTIONARY.put("しゃ", "샤");
    EXTENDED_KANA_DICTIONARY.put("しゅ", "슈");
    EXTENDED_KANA_DICTIONARY.put("しょ", "쇼");
    EXTENDED_KANA_DICTIONARY.put("ちゃ", "챠");
    EXTENDED_KANA_DICTIONARY.put("ちゅ", "츄");
    EXTENDED_KANA_DICTIONARY.put("ちょ", "쵸");
    EXTENDED_KANA_DICTIONARY.put("にゃ", "냐");
    EXTENDED_KANA_DICTIONARY.put("にゅ", "뉴");
    EXTENDED_KANA_DICTIONARY.put("にょ", "뇨");
    EXTENDED_KANA_DICTIONARY.put("ひゃ", "햐");
    EXTENDED_KANA_DICTIONARY.put("ひゅ", "휴");
    EXTENDED_KANA_DICTIONARY.put("ひょ", "효");
    EXTENDED_KANA_DICTIONARY.put("みゃ", "먀");
    EXTENDED_KANA_DICTIONARY.put("みゅ", "뮤");
    EXTENDED_KANA_DICTIONARY.put("みょ", "묘");
    EXTENDED_KANA_DICTIONARY.put("りゃ", "랴");
    EXTENDED_KANA_DICTIONARY.put("りゅ", "류");
    EXTENDED_KANA_DICTIONARY.put("りょ", "료");
    EXTENDED_KANA_DICTIONARY.put("ぎゃ", "갸");
    EXTENDED_KANA_DICTIONARY.put("ぎゅ", "규");
    EXTENDED_KANA_DICTIONARY.put("ぎょ", "교");
    EXTENDED_KANA_DICTIONARY.put("じゃ", "자");
    EXTENDED_KANA_DICTIONARY.put("じゅ", "주");
    EXTENDED_KANA_DICTIONARY.put("じょ", "조");
    EXTENDED_KANA_DICTIONARY.put("ぢゃ", "자");
    EXTENDED_KANA_DICTIONARY.put("ぢゅ", "주");
    EXTENDED_KANA_DICTIONARY.put("ぢょ", "조");
    EXTENDED_KANA_DICTIONARY.put("びゃ", "뱌");
    EXTENDED_KANA_DICTIONARY.put("びゅ", "뷰");
    EXTENDED_KANA_DICTIONARY.put("びょ", "뵤");
    EXTENDED_KANA_DICTIONARY.put("ぴゃ", "퍄");
    EXTENDED_KANA_DICTIONARY.put("ぴゅ", "퓨");
    EXTENDED_KANA_DICTIONARY.put("ぴょ", "표");

    // Katakana yōon
    EXTENDED_KANA_DICTIONARY.put("キャ", "캬");
    EXTENDED_KANA_DICTIONARY.put("キュ", "큐");
    EXTENDED_KANA_DICTIONARY.put("キョ", "쿄");
    EXTENDED_KANA_DICTIONARY.put("シャ", "샤");
    EXTENDED_KANA_DICTIONARY.put("シュ", "슈");
    EXTENDED_KANA_DICTIONARY.put("ショ", "쇼");
    EXTENDED_KANA_DICTIONARY.put("チャ", "챠");
    EXTENDED_KANA_DICTIONARY.put("チュ", "츄");
    EXTENDED_KANA_DICTIONARY.put("チョ", "쵸");
    EXTENDED_KANA_DICTIONARY.put("ニャ", "냐");
    EXTENDED_KANA_DICTIONARY.put("ニュ", "뉴");
    EXTENDED_KANA_DICTIONARY.put("ニョ", "뇨");
    EXTENDED_KANA_DICTIONARY.put("ヒャ", "햐");
    EXTENDED_KANA_DICTIONARY.put("ヒュ", "휴");
    EXTENDED_KANA_DICTIONARY.put("ヒョ", "효");
    EXTENDED_KANA_DICTIONARY.put("ミャ", "먀");
    EXTENDED_KANA_DICTIONARY.put("ミュ", "뮤");
    EXTENDED_KANA_DICTIONARY.put("ミョ", "묘");
    EXTENDED_KANA_DICTIONARY.put("リャ", "랴");
    EXTENDED_KANA_DICTIONARY.put("リュ", "류");
    EXTENDED_KANA_DICTIONARY.put("リョ", "료");
    EXTENDED_KANA_DICTIONARY.put("ギャ", "갸");
    EXTENDED_KANA_DICTIONARY.put("ギュ", "규");
    EXTENDED_KANA_DICTIONARY.put("ギョ", "교");
    EXTENDED_KANA_DICTIONARY.put("ジャ", "자");
    EXTENDED_KANA_DICTIONARY.put("ジュ", "주");
    EXTENDED_KANA_DICTIONARY.put("ジョ", "조");
    EXTENDED_KANA_DICTIONARY.put("ヂャ", "자");
    EXTENDED_KANA_DICTIONARY.put("ヂュ", "주");
    EXTENDED_KANA_DICTIONARY.put("ヂョ", "조");
    EXTENDED_KANA_DICTIONARY.put("ビャ", "뱌");
    EXTENDED_KANA_DICTIONARY.put("ビュ", "뷰");
    EXTENDED_KANA_DICTIONARY.put("ビョ", "뵤");
    EXTENDED_KANA_DICTIONARY.put("ピャ", "퍄");
    EXTENDED_KANA_DICTIONARY.put("ピュ", "퓨");
    EXTENDED_KANA_DICTIONARY.put("ピョ", "표");

    // Foreign sounds
    EXTENDED_KANA_DICTIONARY.put("イェ", "예");
    EXTENDED_KANA_DICTIONARY.put("ウィ", "위");
    EXTENDED_KANA_DICTIONARY.put("ウェ", "웨");
    EXTENDED_KANA_DICTIONARY.put("ウォ", "워");
    EXTENDED_KANA_DICTIONARY.put("ヴァ", "바");
    EXTENDED_KANA_DICTIONARY.put("ヴィ", "비");
    EXTENDED_KANA_DICTIONARY.put("ヴ", "부");
    EXTENDED_KANA_DICTIONARY.put("ヴェ", "베");
    EXTENDED_KANA_DICTIONARY.put("ヴォ", "보");
    EXTENDED_KANA_DICTIONARY.put("ヴュ", "뷰");
    EXTENDED_KANA_DICTIONARY.put("クァ", "콰");
    EXTENDED_KANA_DICTIONARY.put("クィ", "퀴");
    EXTENDED_KANA_DICTIONARY.put("クェ", "퀘");
    EXTENDED_KANA_DICTIONARY.put("クォ", "쿼");
    EXTENDED_KANA_DICTIONARY.put("グァ", "과");
    EXTENDED_KANA_DICTIONARY.put("シェ", "셰");
    EXTENDED_KANA_DICTIONARY.put("ジェ", "제");
    EXTENDED_KANA_DICTIONARY.put("チェ", "체");
    EXTENDED_KANA_DICTIONARY.put("ツァ", "차");
    EXTENDED_KANA_DICTIONARY.put("ツィ", "치");
    EXTENDED_KANA_DICTIONARY.put("ツェ", "체");
    EXTENDED_KANA_DICTIONARY.put("ツォ", "초");
    EXTENDED_KANA_DICTIONARY.put("ティ", "티");
    EXTENDED_KANA_DICTIONARY.put("トゥ", "투");
    EXTENDED_KANA_DICTIONARY.put("テュ", "튜");
    EXTENDED_KANA_DICTIONARY.put("ディ", "디");
    EXTENDED_KANA_DICTIONARY.put("ドゥ", "두");
    EXTENDED_KANA_DICTIONARY.put("デュ", "듀");
    EXTENDED_KANA_DICTIONARY.put("ファ", "파");
    EXTENDED_KANA_DICTIONARY.put("フィ", "피");
    EXTENDED_KANA_DICTIONARY.put("フェ", "페");
    EXTENDED_KANA_DICTIONARY.put("フォ", "포");
    EXTENDED_KANA_DICTIONARY.put("フュ", "퓨");
  }
}

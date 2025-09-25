package com.kana2hangul;

import com.kana2hangul.helpers.HangulHelper;
import com.kana2hangul.helpers.KanaHelper;
import com.kana2hangul.helpers.SpacingHelper;
import com.kana2hangul.extensions.StringExtension;
import com.kana2hangul.models.ConvertedUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Main class for Kana2Hangul Java application Equivalent to C#'s Program class
 */
public class Main {

  public static void main(String[] args) {
    try {
      // Initialize HangulHelper
      HangulHelper.init();

      // Test input
      String input = "この番組はご覧のスポンサーの提供でお送りします。";

      try {
        System.out.println("입력: " + input);

        // Split input text into units
        String[] units = StringExtension.lineToUnits(input);

        List<String> kanjiResult = new ArrayList<>();
        List<String> koreanResult = new ArrayList<>();

        List<String> pos1List = new ArrayList<>();
        List<String> pos2List = new ArrayList<>();
        List<String> pos3List = new ArrayList<>();
        List<String> isKanjiList = new ArrayList<>();
        List<String> selectIdList = new ArrayList<>();
        List<String> hiraganaKanaList = new ArrayList<>();
        List<String> romajiKanaList = new ArrayList<>();
        List<String> romajiPronList = new ArrayList<>();
        List<String> japaneseList = new ArrayList<>();
        List<String> hiraganaPronList = new ArrayList<>();

        for (String unitString : units) {
          // Convert each unit to Hangul
          ConvertedUnit[] convertedUnits = HangulHelper.sentenceToHangul(unitString);

          // Collect Japanese (kanji) results
          kanjiResult.add(Arrays.stream(convertedUnits)
              .map(ConvertedUnit::getJapanese)
              .collect(Collectors.joining(" ")));

          // Collect metadata
          Arrays.stream(convertedUnits).forEach(p -> {
            pos1List.add(p.getPos1());
            pos2List.add(p.getPos2());
            pos3List.add(p.getPos3());
            isKanjiList.add(String.valueOf(p.isKanji()));
            selectIdList.add(String.valueOf(p.getSelectId()));
            hiraganaKanaList.add(p.getHiraganaKana());
            romajiKanaList.add(p.getRomajiKana());
            romajiPronList.add(p.getRomajiPron());
            japaneseList.add(p.getJapanese());
            hiraganaPronList.add(p.getHiraganaPron());
          });

          // Collect Korean pronunciation (convert HiraganaKana using KanaHelper)
          List<String> koreanUnits = Arrays.stream(convertedUnits)
              .map(p -> {
                if (p.getHiraganaKana() == null || p.getHiraganaKana().isEmpty()) {
                  return p.getJapanese(); // Use original if no conversion possible
                }
                // Convert to Korean pronunciation
                return KanaHelper.katakanaToRomaji(p.getHiraganaKana());
              })
              .collect(Collectors.toList());

          koreanResult.add(String.join(" ", koreanUnits));
        }

        // Generate Korean pronunciation with proper spacing based on POS
        String koreanPronResult = SpacingHelper.generateKoreanPronunciation(
            romajiPronList, pos1List, pos2List, pos3List);

        System.out.println("한자: " + String.join(" ", kanjiResult));
        System.out.println("한국어: " + String.join(" ", koreanResult));
        System.out.println("히라가나: " + String.join(" ", hiraganaPronList));
        System.out.println("결과: " + koreanPronResult);

      } catch (Exception ex) {
        System.err.println(ex.toString());
        ex.printStackTrace();
      }
    } catch (Exception ex) {
      System.err.println("프로그램 실행 중 오류가 발생했습니다: " + ex.getMessage());
      System.err.println("사전 파일이나 라이브러리가 올바르게 설치되어 있는지 확인하세요.");

      // Print detailed error information for debugging
      System.err.println("상세 오류: ");
      ex.printStackTrace();
    }
  }

}

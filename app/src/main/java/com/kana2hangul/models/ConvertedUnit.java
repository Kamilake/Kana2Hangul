package com.kana2hangul.models;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a converted unit of Japanese text with various forms and metadata Equivalent to C#'s ConvertedUnit class (without PropertyChangedEvent since this is console app)
 */
public class ConvertedUnit {
  private String japanese = "";
  private String hiraganaPron = "";
  private String hiraganaKana = "";
  private String romajiPron = "";
  private String romajiKana = "";
  private boolean isKanji;
  private String pos1 = "";
  private String pos2 = "";
  private String pos3 = "";
  private int selectId;

  // Replace ObservableCollection with ArrayList for console app
  private List<ReplaceString> replaceHiraganaPron = new ArrayList<>();
  private List<ReplaceString> replaceHiraganaKana = new ArrayList<>();
  private List<ReplaceString> replaceRomajiPron = new ArrayList<>();
  private List<ReplaceString> replaceRomajiKana = new ArrayList<>();

  public ConvertedUnit(String japanese, String hiraganaPron, String hiraganaKana,
      String romajiPron, String romajiKana, boolean isKanji,
      String pos1, String pos2, String pos3) {
    this.japanese = japanese;
    this.hiraganaPron = hiraganaPron;
    this.hiraganaKana = hiraganaKana;
    this.romajiPron = romajiPron;
    this.romajiKana = romajiKana;
    this.isKanji = isKanji;
    this.pos1 = pos1;
    this.pos2 = pos2;
    this.pos3 = pos3;
    this.selectId = 1;

    // Initialize replacement lists
    this.replaceHiraganaPron.add(new ReplaceString(1, hiraganaPron, true));
    this.replaceRomajiPron.add(new ReplaceString(1, romajiPron, true));
    this.replaceHiraganaKana.add(new ReplaceString(1, hiraganaKana, true));
    this.replaceRomajiKana.add(new ReplaceString(1, romajiKana, true));
  }

  // Getters and setters
  public String getJapanese() {
    return japanese;
  }

  public void setJapanese(String japanese) {
    this.japanese = japanese;
  }

  public String getHiraganaPron() {
    return hiraganaPron;
  }

  public void setHiraganaPron(String hiraganaPron) {
    this.hiraganaPron = hiraganaPron;
  }

  public String getHiraganaKana() {
    return hiraganaKana;
  }

  public void setHiraganaKana(String hiraganaKana) {
    this.hiraganaKana = hiraganaKana;
  }

  public String getRomajiPron() {
    return romajiPron;
  }

  public void setRomajiPron(String romajiPron) {
    this.romajiPron = romajiPron;
  }

  public String getRomajiKana() {
    return romajiKana;
  }

  public void setRomajiKana(String romajiKana) {
    this.romajiKana = romajiKana;
  }

  public boolean isKanji() {
    return isKanji;
  }

  public void setKanji(boolean kanji) {
    isKanji = kanji;
  }

  public String getPos1() {
    return pos1;
  }

  public void setPos1(String pos1) {
    this.pos1 = pos1;
  }

  public String getPos2() {
    return pos2;
  }

  public void setPos2(String pos2) {
    this.pos2 = pos2;
  }

  public String getPos3() {
    return pos3;
  }

  public void setPos3(String pos3) {
    this.pos3 = pos3;
  }

  public int getSelectId() {
    return selectId;
  }

  public void setSelectId(int selectId) {
    this.selectId = selectId;
  }

  public List<ReplaceString> getReplaceHiraganaPron() {
    return replaceHiraganaPron;
  }

  public void setReplaceHiraganaPron(List<ReplaceString> replaceHiraganaPron) {
    this.replaceHiraganaPron = replaceHiraganaPron;
  }

  public List<ReplaceString> getReplaceHiraganaKana() {
    return replaceHiraganaKana;
  }

  public void setReplaceHiraganaKana(List<ReplaceString> replaceHiraganaKana) {
    this.replaceHiraganaKana = replaceHiraganaKana;
  }

  public List<ReplaceString> getReplaceRomajiPron() {
    return replaceRomajiPron;
  }

  public void setReplaceRomajiPron(List<ReplaceString> replaceRomajiPron) {
    this.replaceRomajiPron = replaceRomajiPron;
  }

  public List<ReplaceString> getReplaceRomajiKana() {
    return replaceRomajiKana;
  }

  public void setReplaceRomajiKana(List<ReplaceString> replaceRomajiKana) {
    this.replaceRomajiKana = replaceRomajiKana;
  }
}

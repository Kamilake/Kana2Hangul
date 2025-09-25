package com.kana2hangul.models;

/**
 * Represents a converted line with index and units Equivalent to C#'s ConvertedLine class
 */
public class ConvertedLine {
  private int index;
  private String chinese;
  private String japanese;
  private ConvertedUnit[] units;

  public ConvertedLine() {
    this.index = 0;
    this.chinese = "";
    this.japanese = "";
    this.units = new ConvertedUnit[0];
  }

  public int getIndex() {
    return index;
  }

  public void setIndex(int index) {
    this.index = index;
  }

  public String getChinese() {
    return chinese;
  }

  public void setChinese(String chinese) {
    this.chinese = chinese;
  }

  public String getJapanese() {
    return japanese;
  }

  public void setJapanese(String japanese) {
    this.japanese = japanese;
  }

  public ConvertedUnit[] getUnits() {
    return units;
  }

  public void setUnits(ConvertedUnit[] units) {
    this.units = units;
  }
}

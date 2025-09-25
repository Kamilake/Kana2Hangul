package com.kana2hangul.models;

/**
 * Represents a replacement string with ID and system flag Equivalent to C#'s ReplaceString class
 */
public class ReplaceString {
  private int id;
  private String value;
  private boolean isSystem;

  public ReplaceString(int id, String value, boolean isSystem) {
    this.id = id;
    this.value = value;
    this.isSystem = isSystem;
  }

  public int getId() {
    return id;
  }

  public void setId(int id) {
    this.id = id;
  }

  public String getValue() {
    return value;
  }

  public void setValue(String value) {
    this.value = value;
  }

  public boolean isSystem() {
    return isSystem;
  }

  public void setSystem(boolean system) {
    isSystem = system;
  }

  @Override
  public String toString() {
    return value;
  }
}

package dev.flexmodel.entity;

import dev.flexmodel.annotation.ModelClass;

/**
 * @author cjbi
 */
@ModelClass("test_typed_update_article")
public class ArticleEntity {

  private String id;
  private String title;
  private String note;

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public String getNote() {
    return note;
  }

  public void setNote(String note) {
    this.note = note;
  }
}

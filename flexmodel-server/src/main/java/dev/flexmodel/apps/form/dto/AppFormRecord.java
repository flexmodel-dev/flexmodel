package dev.flexmodel.apps.form.dto;

import com.fasterxml.jackson.annotation.JsonAlias;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 应用表单记录（f_app_form 表的内存结构，整包导入导出与内部传递使用）。
 *
 * @param name          表单英文名称，同时作为实体名
 * @param label         表单展示名
 * @param description   表单描述
 * @param displayField  主显字段
 * @param searchField   搜索字段
 * @param createdAt     创建时间
 * @param updatedAt     更新时间
 * @param fields        字段配置
 * @param layout        表单布局
 * @param viewTabs      视图配置
 * @param readScope     默认查看范围`
 * @param featurePermissions 功能权限；仅保存偏离默认（启用 + 所有成员）的项，为 null 表示全部使用默认
 */
public record AppFormRecord(
  String name,
  String label,
  String description,
  @JsonAlias("nameField") String displayField,
  String searchField,
  LocalDateTime createdAt,
  LocalDateTime updatedAt,
  List<AppFormFieldRecord> fields,
  AppFormLayoutRecord layout,
  List<AppFormViewTabRecord> viewTabs,
  AppFormReadScope readScope,
  List<AppFormFeaturePermission> featurePermissions
) {
  public AppFormRecord {
    if (readScope == null) readScope = AppFormReadScope.SELF;
  }
}

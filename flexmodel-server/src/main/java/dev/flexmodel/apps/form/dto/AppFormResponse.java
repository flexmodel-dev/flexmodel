package dev.flexmodel.apps.form.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 应用表单响应。
 *
 * @param name         表单英文名称
 * @param label        表单展示名
 * @param description  表单描述
 * @param displayField 主显字段
 * @param searchField  搜索字段
 * @param managed      是否已纳入应用表单配置
 * @param builtin      是否内置表单
 * @param createdAt    创建时间
 * @param updatedAt    更新时间
 * @param fields       字段列表
 * @param layout       表单布局
 * @param viewTabs     视图配置
 * @param readScope    默认查看范围
 * @param featurePermissions 功能权限配置（全量功能 + 当前值，仅 id/enabled/members；展示名称与分组由前端目录维护），仅应用管理者可见，其他用户为 null
 */
public record AppFormResponse(
  String name,
  String label,
  String description,
  String displayField,
  String searchField,
  boolean managed,
  boolean builtin,
  LocalDateTime createdAt,
  LocalDateTime updatedAt,
  List<AppFormFieldResponse> fields,
  AppFormLayoutRecord layout,
  List<AppFormViewTabRecord> viewTabs,
  AppFormReadScope readScope,
  List<AppFormFeaturePermission> featurePermissions
) {
  /**
   * 兼容不需要功能权限配置的调用方（列表、整包传输、测试）。
   */
  public AppFormResponse(
    String name, String label, String description, String displayField, String searchField,
    boolean managed, boolean builtin, LocalDateTime createdAt, LocalDateTime updatedAt,
    List<AppFormFieldResponse> fields, AppFormLayoutRecord layout,
    List<AppFormViewTabRecord> viewTabs, AppFormReadScope readScope
  ) {
    this(name, label, description, displayField, searchField, managed, builtin, createdAt, updatedAt,
      fields, layout, viewTabs, readScope, null);
  }

  public AppFormResponse withFeaturePermissions(List<AppFormFeaturePermission> value) {
    return new AppFormResponse(name, label, description, displayField, searchField, managed, builtin,
      createdAt, updatedAt, fields, layout, viewTabs, readScope, value);
  }
}

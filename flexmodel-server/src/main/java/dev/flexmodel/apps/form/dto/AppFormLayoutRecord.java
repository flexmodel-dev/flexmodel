package dev.flexmodel.apps.form.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;
import java.util.Map;

/**
 * 表单设计布局。
 *
 * @param items             有序布局节点
 * @param controls          按字段名配置的隐藏、必填、只读控制
 * @param featurePermissions 功能权限；仅保存偏离默认（启用 + 所有成员）的项，为 null 表示全部使用默认
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record AppFormLayoutRecord(
  List<AppFormItemRecord> items,
  Map<String, AppFormFieldControls> controls,
  List<AppFormFeaturePermission> featurePermissions
) {
  public AppFormLayoutRecord(List<AppFormItemRecord> items) {
    this(items, null, null);
  }

  public AppFormLayoutRecord(List<AppFormItemRecord> items, Map<String, AppFormFieldControls> controls) {
    this(items, controls, null);
  }
}

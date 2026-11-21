package dev.flexmodel.apps.form.dto;

import java.util.List;

/**
 * 应用表单局部更新请求。
 *
 * @param viewTabs   视图配置
 * @param readScope  默认查看范围
 * @param featurePermissions 功能权限变更项；每项以 id 定位，只需带要修改的字段，未提及的功能保持原状
 */
public record AppFormPatchRequest(
  List<AppFormViewTabRecord> viewTabs,
  AppFormReadScope readScope,
  List<AppFormFeaturePermission> featurePermissions
) {
  public AppFormPatchRequest(List<AppFormViewTabRecord> viewTabs, AppFormReadScope readScope) {
    this(viewTabs, readScope, null);
  }
}

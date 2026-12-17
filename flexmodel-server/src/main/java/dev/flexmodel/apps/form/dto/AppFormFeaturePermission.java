package dev.flexmodel.apps.form.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import dev.flexmodel.apps.navigation.dto.NavVisibilityRule;

import java.util.List;

/**
 * 表单功能权限项。存储、PATCH 入参、表单详情响应共用同一形状；
 * 展示用的名称与分组由前端目录维护，后台只存功能标识与授权值。
 *
 * <p>语义约定（对 AI 与调用方完全显式，无隐藏规则）：
 * <ul>
 *   <li>{@code id} 功能标识，取值见 {@code AppFormService.FORM_FEATURE_IDS}；</li>
 *   <li>{@code enabled} 是否启用；响应中恒为 true/false；PATCH 省略表示不修改；</li>
 *   <li>{@code members} 授权成员；空数组表示所有可访问此表单的成员，PATCH 省略表示不修改。</li>
 * </ul>
 *
 * <p>持久化时只保存偏离默认（启用 + 所有成员）的项，
 * 因此同一份 JSON 既能直接读取，也能改一个字段后原样 PATCH 回去。
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record AppFormFeaturePermission(
  String id,
  Boolean enabled,
  List<NavVisibilityRule> members
) {
}

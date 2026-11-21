package dev.flexmodel.query;

import dev.flexmodel.JsonUtils;

import java.util.Map;
import java.util.Objects;

/**
 * 带类型的DSL合并构建器
 */
public class TypedDSLMergeBuilder<T> {
  private final DSLMergeBuilder delegate;
  private final Class<T> entityClass;
  private Map<String, Object> dataMap;
  private T values;
  private boolean ignoreNull;

  public TypedDSLMergeBuilder(DSLMergeBuilder delegate, Class<T> entityClass) {
    this.delegate = delegate;
    this.entityClass = entityClass;
  }

  /**
   * 设置要合并的值
   */
  public TypedDSLMergeBuilder<T> values(T values) {
    this.values = values;
    dataMap = JsonUtils.convertValue(values, Map.class);
    delegate.values(dataMap);
    if (ignoreNull) {
      dataMap.values().removeIf(Objects::isNull);
    }
    return this;
  }

  /**
   * 忽略实体中值为 null 的字段（更新已有记录时保持数据库旧值）。
   * 可在 values() 之前或之后调用。
   */
  public TypedDSLMergeBuilder<T> ignoreNull() {
    this.ignoreNull = true;
    if (dataMap != null) {
      dataMap.values().removeIf(Objects::isNull);
    }
    return this;
  }

  /**
   * 执行合并操作
   */
  public int execute() {
    try {
      return delegate.execute();
    } catch (Exception e) {
      throw new RuntimeException(e);
    } finally {
      values = JsonUtils.updateValue(values, dataMap);
    }
  }
}

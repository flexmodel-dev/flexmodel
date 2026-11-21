package dev.flexmodel.query;

import dev.flexmodel.JsonUtils;

import java.util.Map;
import java.util.Objects;

/**
 * 带类型的DSL更新构建器
 */
public class TypedDSLUpdateBuilder<T> {
  private final DSLUpdateBuilder delegate;
  private final Class<T> entityClass;
  private Map<String, Object> dataMap;
  private T values;
  private boolean ignoreNull;

  public TypedDSLUpdateBuilder(DSLUpdateBuilder delegate, Class<T> entityClass) {
    this.delegate = delegate;
    this.entityClass = entityClass;
  }

  /**
   * 设置单个字段的值
   */
  public TypedDSLUpdateBuilder<T> set(String field, Object value) {
    delegate.set(field, value);
    return this;
  }

  /**
   * 设置单个字段的值（使用字段引用）
   */
  public TypedDSLUpdateBuilder<T> set(FilterExpression<?> field, Object value) {
    delegate.set(field.getFieldName(), value);
    return this;
  }

  /**
   * 设置多个字段的值
   */
  public TypedDSLUpdateBuilder<T> values(T values) {
    this.values = values;
    dataMap = JsonUtils.convertValue(values, Map.class);
    if (ignoreNull) {
      dataMap.values().removeIf(Objects::isNull);
    }
    delegate.values(dataMap);
    return this;
  }

  /**
   * 忽略实体中值为 null 的字段（不更新对应列，保持数据库旧值）。
   * 可在 values() 之前或之后调用；也会过滤 set(field, null) 的显式置空。
   * 不调用时默认全字段更新，null 字段会被写入 SQL NULL。
   */
  public TypedDSLUpdateBuilder<T> ignoreNull() {
    this.ignoreNull = true;
    if (dataMap != null) {
      dataMap.values().removeIf(Objects::isNull);
      delegate.removeNullValues();
    }
    return this;
  }


  /**
   * 设置多个字段的值（Map 形式，跳过实体转换）
   */
  public TypedDSLUpdateBuilder<T> values(Map<String, Object> values) {
    delegate.values(values);
    return this;
  }


  /**
   * 设置WHERE条件（字符串形式）
   */
  public TypedDSLUpdateBuilder<T> where(String condition) {
    delegate.where(condition);
    return this;
  }

  /**
   * 设置WHERE条件（Predicate形式）
   */
  public TypedDSLUpdateBuilder<T> where(Predicate predicate) {
    delegate.where(predicate);
    return this;
  }

  /**
   * 设置WHERE条件（按ID）
   */
  public TypedDSLUpdateBuilder<T> whereId(Object id) {
    delegate.whereId(id);
    return this;
  }

  /**
   * 执行更新操作
   */
  public int execute() {
    try {
      return delegate.execute();
    } catch (Exception e) {
      throw new RuntimeException(e);
    } finally {
      if (values != null) {
        values = JsonUtils.updateValue(values, dataMap);
      }
    }
  }
}

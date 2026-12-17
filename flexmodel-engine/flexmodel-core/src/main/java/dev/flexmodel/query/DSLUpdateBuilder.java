package dev.flexmodel.query;

import dev.flexmodel.reflect.ReflectionUtils;
import dev.flexmodel.session.Session;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * DSL更新构建器
 */
public class DSLUpdateBuilder {
  private final Session session;
  private String modelName;
  private Class<?> entityClass;
  private Map<String, Object> values = new HashMap<>();
  private String whereCondition;
  private Object whereId;

  public DSLUpdateBuilder(Session session) {
    this.session = session;
  }

  /**
   * 设置要更新的模型名称
   */
  public DSLUpdateBuilder update(String modelName) {
    this.modelName = modelName;
    this.entityClass = null;
    return this;
  }

  /**
   * 设置要更新的实体类
   */
  public <T> TypedDSLUpdateBuilder<T> update(Class<T> entityClass) {
    this.entityClass = entityClass;
    this.modelName = ReflectionUtils.getModelNameFromClass(entityClass);
    return new TypedDSLUpdateBuilder<>(this, entityClass);
  }

  /**
   * 设置单个字段的值
   */
  public DSLUpdateBuilder set(String field, Object value) {
    this.values.put(field, value);
    return this;
  }

  /**
   * 设置多个字段的值
   */
  public DSLUpdateBuilder values(Map<String, Object> values) {
    this.values.putAll(values);
    return this;
  }

  /**
   * 移除所有值为 null 的字段（供 typed 构建器的 ignoreNull 使用）
   */
  void removeNullValues() {
    values.values().removeIf(Objects::isNull);
  }

  /**
   * 设置WHERE条件（字符串形式）
   */
  public DSLUpdateBuilder where(String condition) {
    this.whereCondition = condition;
    this.whereId = null;
    return this;
  }

  /**
   * 设置WHERE条件（Predicate形式）
   */
  public DSLUpdateBuilder where(Predicate predicate) {
    this.whereCondition = predicate.toJsonString();
    this.whereId = null;
    return this;
  }

  /**
   * 设置WHERE条件（按ID）
   */
  public DSLUpdateBuilder whereId(Object id) {
    this.whereId = id;
    this.whereCondition = null;
    return this;
  }

  /**
   * 执行更新操作
   */
  public int execute() {
    if (modelName == null) {
      throw new IllegalStateException("Model name or entity class must be specified using update() method");
    }
    if (values.isEmpty()) {
      throw new IllegalStateException("Values must be specified using set() or values() method");
    }

    if (whereId != null) {
      return session.data().updateById(modelName, values, whereId);
    } else if (whereCondition != null) {
      return session.data().update(modelName, values, whereCondition);
    } else {
      throw new IllegalStateException("WHERE condition must be specified using where() or whereId() method");
    }
  }

}

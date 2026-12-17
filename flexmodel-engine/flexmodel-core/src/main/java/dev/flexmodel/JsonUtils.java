package dev.flexmodel;

import dev.flexmodel.annotation.ModelClass;
import dev.flexmodel.supports.jackson.FlexmodelCoreModule;
import dev.flexmodel.supports.jackson.ModelFieldAnnotationIntrospector;
import tools.jackson.core.JacksonException;
import tools.jackson.core.json.JsonReadFeature;
import tools.jackson.databind.DatabindException;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.cfg.EnumFeature;
import tools.jackson.databind.introspect.JacksonAnnotationIntrospector;
import tools.jackson.databind.json.JsonMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author cjbi
 */
public class JsonUtils {

  private static final JsonMapper JSON;

  /**
   * 专用于 Java 对象间转换的 Mapper（不使用 @ModelField 命名），
   * 解决 Entity → DTO 转换时因 @ModelField 蛇形命名与 DTO 驼峰命名不匹配导致字段丢失的问题。
   */
  private static final ObjectMapper CONVERT_MAPPER;

  private JsonUtils() {

  }

  static {
    JSON = JsonMapper.builder()
      .enable(JsonReadFeature.ALLOW_UNQUOTED_PROPERTY_NAMES)
      .disable(MapperFeature.SORT_PROPERTIES_ALPHABETICALLY)
      .disable(SerializationFeature.FAIL_ON_EMPTY_BEANS)
      .disable(EnumFeature.READ_ENUMS_USING_TO_STRING, EnumFeature.WRITE_ENUMS_USING_TO_STRING)
      .addModule(new FlexmodelCoreModule())
      .findAndAddModules()
      .annotationIntrospector(new ModelFieldAnnotationIntrospector())
      .build();

    // 为 Entity → DTO / DTO → Entity 等 Java 对象间转换构建独立 Mapper，
    // 使用标准 JacksonAnnotationIntrospector 以保持驼峰命名一致
    CONVERT_MAPPER = JSON.rebuild()
        .annotationIntrospector(new JacksonAnnotationIntrospector())
        .build();
  }

  public static String toJsonString(Object obj) {
    try {
      return JSON.writeValueAsString(obj);
    } catch (JacksonException e) {
      throw new IllegalArgumentException("Failed to serialize object to JSON", e);
    }
  }

  public static <T> T parseToObject(String jsonString, Class<T> cls) {
    try {
      if (jsonString == null) {
        return null;
      }
      return JSON.readValue(jsonString, cls);
    } catch (JacksonException e) {
      throw new IllegalArgumentException(e);
    }
  }

  /**
   * 将对象转换为目标类型。
   * <p>
   * 当目标类型是实体（标注了 {@link ModelClass}）或 Map/List 时，
   * 使用带 {@link ModelFieldAnnotationIntrospector} 的 Mapper，保证
   * 数据库列名（@ModelField）在序列化和反序列化中正确匹配。
   * <p>
   * 当目标类型是普通 DTO（无模型注解）时，使用标准 Mapper，
   * 避免 @ModelField 蛇形命名与 DTO 驼峰命名不匹配导致字段值丢失。
   */
  @SuppressWarnings("all")
  public static <T> T convertValue(Object fromValue, Class<T> cls) {
    if (fromValue != null && cls.isAssignableFrom(fromValue.getClass())) {
      return (T) fromValue;
    }
    if (needsModelAnnotationIntrospector(cls)) {
      return JSON.convertValue(fromValue, cls);
    }
    return CONVERT_MAPPER.convertValue(fromValue, cls);
  }

  /**
   * 判断目标类型是否需要 @ModelField 命名（实体、Map、List 等与数据库直接交互的类型）。
   */
  private static boolean needsModelAnnotationIntrospector(Class<?> cls) {
    if (cls == null) {
      return false;
    }
    // Map / List 可能用于数据库操作，保留 @ModelField 命名
    if (Map.class.isAssignableFrom(cls) || List.class.isAssignableFrom(cls)) {
      return true;
    }
    // 检查实体注解
    return cls.isAnnotationPresent(ModelClass.class);
  }

  public static <T> T updateValue(T target, Object source) {
    try {
      return JSON.updateValue(target, source);
    } catch (DatabindException e) {
      throw new IllegalArgumentException("Failed to update value from source", e);
    }
  }

  @SuppressWarnings("all")
  public static <T> List<T> parseToList(String json, Class<T> clz) {
    return convertValueList(parseToObject(json, List.class), clz);
  }

  public static <T> List<T> convertValueList(List<?> fromValues, Class<T> cls) {
    List<T> list = new ArrayList<>();
    for (Object fromValue : fromValues) {
      list.add(convertValue(fromValue, cls));
    }
    return list;
  }

  @SuppressWarnings("unchecked")
  public static Map<String, Object> parseToMap(String jsonString) {
    return parseToObject(jsonString, Map.class);
  }

  @SuppressWarnings("unchecked")
  public static List<Map<String, Object>> parseToMapList(String jsonString) {
    return parseToObject(jsonString, List.class);
  }

}

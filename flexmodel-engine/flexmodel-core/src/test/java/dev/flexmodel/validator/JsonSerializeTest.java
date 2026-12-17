package dev.flexmodel.validator;

import dev.flexmodel.model.field.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import dev.flexmodel.JsonUtils;

import java.util.List;
import java.util.Set;
import dev.flexmodel.model.EntityDefinition;
import dev.flexmodel.model.EnumDefinition;
import dev.flexmodel.model.EnumElement;
import dev.flexmodel.model.IndexDefinition;
import dev.flexmodel.model.NativeQueryDefinition;
import dev.flexmodel.model.SchemaObject;
import dev.flexmodel.query.Direction;

/**
 * @author cjbi
 */
public class JsonSerializeTest {

  @Test
  void test() {
    EntityDefinition entity = new EntityDefinition("students");
    // 主键
    LongField idField = new LongField("id");
    idField.setComment("Primary Key");
    entity.addField(new LongField("id").asIdentity().setComment("Primary Key"));
    entity.setComment("学生表");
    // 姓名
    StringField name = new StringField("name");
    name.setComment("姓名");
    name.setNullable(false);
    name.setLength(10);
    entity.addField(name);
    LongField age = new LongField("age");
    age.setComment("年龄");
    entity.addField(age);
    // 备注
    StringField description = new StringField("description");
    description.setComment("备注");
    entity.addField(description);
    // 生日
    DateField birthday = new DateField("birthday");
    birthday.setComment("生日");
    entity.addField(birthday);
    // 是否禁用
    BooleanField isLocked = new BooleanField("isLocked");
    isLocked.setNullable(false);
    isLocked.setFixedDefaultValue(false);
    isLocked.setComment("是否禁用");
    entity.addField(isLocked);
    // 创建时间
    DateTimeField createDatetime = new DateTimeField("createDatetime");
    createDatetime.setComment("创建日期时间");
    createDatetime.setNullable(false);
    entity.addField(createDatetime);
    // 扩展信息
    JSONField extra = new JSONField("extra");
    extra.setComment("扩展信息");
    entity.addField(extra);
    // 邮箱
    StringField email = new StringField("email");
    email.setComment("邮箱");
    email.setLength(20);
    entity.addField(email);

    String json = JsonUtils.toJsonString(entity);
    EntityDefinition deSerializeEntity = JsonUtils.parseToObject(json, EntityDefinition.class);
    Assertions.assertNotNull(deSerializeEntity);
  }


  @Test
  void textFieldSurvivesJsonRoundTrip() {
    EntityDefinition entity = new EntityDefinition("article");
    entity.addField(new LongField("id").asIdentity());
    entity.addField(new TextField("content").setComment("正文"));

    String json = JsonUtils.toJsonString(entity);
    Assertions.assertTrue(json.contains("\"type\":\"Text\""), json);

    EntityDefinition deserialized = JsonUtils.parseToObject(json, EntityDefinition.class);
    Assertions.assertInstanceOf(TextField.class, deserialized.getField("content"));
    Assertions.assertEquals("Text", deserialized.getField("content").getType());
  }

  @Test
  void enumElementCodesSurviveJsonRoundTrip() {
    EnumDefinition definition = new EnumDefinition("OrderStatus");
    definition.setElements(List.of(
      new EnumElement("PENDING", 1L, "待支付"),
      new EnumElement("PAID", 2L, null)));

    String json = JsonUtils.toJsonString(definition);
    Assertions.assertTrue(json.contains("\"elements\":[{\"name\":\"PENDING\""));
    Assertions.assertFalse(json.contains("\"elementDefinitions\""));

    EnumDefinition deserialized = JsonUtils.parseToObject(json, EnumDefinition.class);
    Assertions.assertEquals(2, deserialized.getElements().size());
    Assertions.assertEquals("PENDING", deserialized.getElements().get(0).getName());
    Assertions.assertEquals(1, ((Number) deserialized.getElements().get(0).getCode()).intValue());
    Assertions.assertEquals("待支付", deserialized.getElements().get(0).getComment());
    Assertions.assertEquals(2, ((Number) deserialized.getElements().get(1).getCode()).intValue());
  }

  @Test
  void indexFieldsSurviveJsonRoundTrip() {
    EntityDefinition entity = new EntityDefinition("article");
    var index = new IndexDefinition("article", "by_title").addField("title", Direction.DESC);
    entity.addIndex(index);

    EntityDefinition deserialized = JsonUtils.parseToObject(JsonUtils.toJsonString(entity), EntityDefinition.class);

    Assertions.assertEquals(index.getFields(), deserialized.getIndex("by_title").getFields());
  }

  @Test
  void nativeQuerySurvivesJsonRoundTrip() {
    String statement = "select * from article where id = ${id}";
    var query = new NativeQueryDefinition("find_article").setStatement(statement);

    SchemaObject deserialized = JsonUtils.parseToObject(JsonUtils.toJsonString(query), SchemaObject.class);
    var restored = Assertions.assertInstanceOf(NativeQueryDefinition.class, deserialized);

    Assertions.assertEquals(query.getName(), restored.getName());
    Assertions.assertEquals(statement, restored.getStatement());
    Assertions.assertEquals(Set.of("id"), restored.getParameters());
  }
}

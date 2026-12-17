package dev.flexmodel.supports.jackson;

import dev.flexmodel.model.*;
import dev.flexmodel.model.field.*;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;
import tools.jackson.databind.module.SimpleModule;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @author cjbi
 */
public class FlexmodelCoreModule extends SimpleModule {

  public FlexmodelCoreModule() {
    // Model
    setMixInAnnotation(SchemaObject.class, ModelMixIn.class);
    setMixInAnnotation(ModelDefinition.class, ModelMixIn.class);
    setMixInAnnotation(EntityDefinition.class, ModelMixIn.class);
    setMixInAnnotation(EnumDefinition.class, ModelMixIn.class);
    setMixInAnnotation(NativeQueryDefinition.class, ModelMixIn.class);
    // Field
    setMixInAnnotation(TypedField.class, TypedFieldMixIn.class);
    setMixInAnnotation(StringField.class, TypedFieldMixIn.class);
    setMixInAnnotation(TextField.class, TypedFieldMixIn.class);
    setMixInAnnotation(FloatField.class, TypedFieldMixIn.class);
    setMixInAnnotation(IntField.class, TypedFieldMixIn.class);
    setMixInAnnotation(LongField.class, TypedFieldMixIn.class);
    setMixInAnnotation(BooleanField.class, TypedFieldMixIn.class);
    setMixInAnnotation(DateTimeField.class, TypedFieldMixIn.class);
    setMixInAnnotation(DateField.class, TypedFieldMixIn.class);
    setMixInAnnotation(TimeField.class, TypedFieldMixIn.class);
    setMixInAnnotation(JSONField.class, TypedFieldMixIn.class);
    setMixInAnnotation(ModelRefField.class, TypedFieldMixIn.class);
    setMixInAnnotation(EnumRefField.class, TypedFieldMixIn.class);
    // Index
    setMixInAnnotation(IndexDefinition.class, IndexMixIn.class);

    // Date类型序列化
    addSerializer(Date.class, new ValueSerializer<>() {
      @Override
      public void serialize(Date date, JsonGenerator g, SerializationContext context) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.sss");
        g.writeString(sdf.format(date));
      }
    });

  }
}

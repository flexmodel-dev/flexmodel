package dev.flexmodel.common.config.web.json;

import dev.flexmodel.common.config.web.json.jackson.FlexmodelServerModule;
import dev.flexmodel.supports.jackson.FlexmodelCoreModule;
import io.quarkus.jackson.JsonMapperBuilderCustomizer;
import jakarta.inject.Singleton;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.cfg.EnumFeature;
import tools.jackson.databind.json.JsonMapper;

@Singleton
public class RegisterCustomModuleCustomizer implements JsonMapperBuilderCustomizer {

  @Override
  public void customize(JsonMapper.Builder builder) {
    builder.addModule(new FlexmodelCoreModule())
      .addModule(new FlexmodelServerModule())
      // 导入预览根据序列化后的应用结构计算摘要。
      .disable(MapperFeature.SORT_PROPERTIES_ALPHABETICALLY)
      .disable(EnumFeature.READ_ENUMS_USING_TO_STRING, EnumFeature.WRITE_ENUMS_USING_TO_STRING);
  }
}

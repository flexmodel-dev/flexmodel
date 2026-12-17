package dev.flexmodel.common.config.web.json.jackson;

import dev.flexmodel.common.config.web.json.jackson.mixin.AuthProviderMixIn;
import dev.flexmodel.common.config.web.json.jackson.mixin.ScheduledTriggerConfigMixIn;
import dev.flexmodel.projectauth.provider.AuthProvider;
import dev.flexmodel.scheduling.config.TriggerConfig;
import tools.jackson.databind.module.SimpleModule;

/**
 * @author cjbi
 */
public class FlexmodelServerModule extends SimpleModule {

  public FlexmodelServerModule() {
    setMixInAnnotation(AuthProvider.class, AuthProviderMixIn.class);
    setMixInAnnotation(TriggerConfig.class, ScheduledTriggerConfigMixIn.class);
  }
}

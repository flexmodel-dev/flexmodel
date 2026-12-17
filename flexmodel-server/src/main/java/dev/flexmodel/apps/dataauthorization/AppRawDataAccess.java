package dev.flexmodel.apps.dataauthorization;

import dev.flexmodel.apps.AppRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.ForbiddenException;

@ApplicationScoped
public class AppRawDataAccess {
  @Inject
  AppRepository apps;

  public void requireNonAppProject(String projectId) {
    if (apps.findApp(projectId) != null) {
      throw new ForbiddenException("应用业务数据须通过表单记录接口访问");
    }
  }
}

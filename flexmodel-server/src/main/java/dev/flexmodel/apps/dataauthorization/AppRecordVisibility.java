package dev.flexmodel.apps.dataauthorization;

import dev.flexmodel.JsonUtils;
import dev.flexmodel.apps.form.dto.AppFormReadScope;
import dev.flexmodel.apps.form.dto.AppFormResponse;
import dev.flexmodel.apps.navigation.AppNavigationService;
import dev.flexmodel.auth.repository.UserDepartmentRepository;
import dev.flexmodel.codegen.entity.UserDepartment;
import dev.flexmodel.common.SessionContext;
import dev.flexmodel.common.authz.PermissionHelper;
import dev.flexmodel.query.Expressions;
import dev.flexmodel.query.Predicate;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.ForbiddenException;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static dev.flexmodel.query.Expressions.field;

@ApplicationScoped
public class AppRecordVisibility {
  @Inject
  SessionContext context;

  @Inject
  UserDepartmentRepository departments;

  @Inject
  AppNavigationService navigation;

  public Predicate restriction(String appId, AppFormResponse form) {
    if (form.builtin()) return null;
    String user = requireActor();
    var permissions = context.getPermissions();
    boolean signedIn = context.isAuthenticatedUser();
    if ((signedIn && !navigation.canAccessForm(appId, form.name()))
      || (permissions != null && !PermissionHelper.hasPermission(permissions, "data:" + form.name() + ":view"))) {
      throw new ForbiddenException("没有表单查看权限");
    }
    AppFormReadScope scope = Objects.requireNonNullElse(form.readScope(), AppFormReadScope.SELF);
    if (scope == AppFormReadScope.APP && signedIn) return null;
    if (form.fields().stream().noneMatch(field -> "owner_id".equals(field.name()))) {
      return field("id").eq(null);
    }
    if (scope == AppFormReadScope.DEPARTMENT && signedIn) {
      var owners = new LinkedHashSet<String>();
      owners.add(user);
      var departmentIds = departments.findByUserId(user).stream().map(UserDepartment::getDepartmentId).distinct().toList();
      if (!departmentIds.isEmpty()) {
        departments.findByDepartmentIds(departmentIds).stream().map(UserDepartment::getUserId).forEach(owners::add);
      }
      return Expressions.<String>field("owner_id").in(owners);
    }
    return field("owner_id").eq(user);
  }

  public String filter(String appId, AppFormResponse form, String filter) {
    Predicate restriction = restriction(appId, form);
    if (restriction == null) return filter;
    if (filter == null || filter.isBlank()) return restriction.toJsonString();
    return JsonUtils.toJsonString(Map.of("_and", List.of(restriction.toMap(), JsonUtils.parseToMap(filter))));
  }

  public String requireActor() {
    String user = context.getUserId();
    if (user == null || user.isBlank() || "anonymous".equals(user)) {
      throw new ForbiddenException("没有访问业务数据的身份");
    }
    return user;
  }

  public void requireOwner(AppFormResponse form, Map<String, Object> record) {
    if (!form.builtin() && !requireActor().equals(record.get("owner_id"))) {
      throw new ForbiddenException("只有记录所有者可以修改或删除记录");
    }
  }
}

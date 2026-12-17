package dev.flexmodel.apps.flow;

import dev.flexmodel.apps.dataauthorization.AppRecordVisibility;
import dev.flexmodel.apps.form.AppFormService;
import dev.flexmodel.apps.record.AppRecordService;
import dev.flexmodel.common.ProjectUnitOfWork;
import dev.flexmodel.common.ValidationException;
import dev.flexmodel.project.ProjectService;
import dev.flexmodel.query.Predicate;
import dev.flexmodel.query.Query.OrderBy;
import dev.flexmodel.session.Session;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static dev.flexmodel.apps.flow.AppFlowJson.value;
import static dev.flexmodel.common.Values.*;
import static dev.flexmodel.query.Expressions.TRUE;
import static dev.flexmodel.query.Expressions.field;

/**
 * Application metadata is resolved on the server. No datasource or raw filter is accepted from nodes.
 */
@ApplicationScoped
public class AppFlowRecordActions {
  @Inject
  AppFormService appFormService;
  @Inject
  AppRecordService appRecordService;
  @Inject
  AppRecordVisibility visibility;
  @Inject
  ProjectService projectService;
  @Inject
  dev.flexmodel.common.persistence.ServerSessions sessions;
  @Inject
  ProjectUnitOfWork transactions;

  public String schema(String appId, String form) {
    var metadata = appFormService.findForm(appId, form);
    if (metadata.builtin()) throw new ValidationException("工作流数据节点仅支持应用业务表单");
    return projectService.resolveDatabaseName(appId);
  }

  public Map<String, Object> snapshot(String appId, String form, String id) {
    return appRecordService.requireRecordForView(appId, appFormService.findForm(appId, form), id);
  }

  public Object execute(String appId, Map<String, Object> cfg, Map<String, Object> variables) {
    String kind = text(cfg, "kind"), form = text(object(cfg.get("form")), "name");
    String schema = schema(appId, form);
    Map<String, Object> assignments = new LinkedHashMap<>();
    for (var assignment : objects(cfg.get("assignments")))
      assignments.put(text(assignment, "field"), value(object(assignment.get("value")), variables));
    if (kind.equals("create")) return transactions.execute(appId, () -> {
      var created = appRecordService.createRecord(appId, form, assignments, null, null, null);
      return snapshot(appId, form, text(created, "id"));
    });
    Predicate match = predicate(objects(cfg.get("conditions")), text(cfg, "match"), variables);
    Predicate restriction = visibility.restriction(appId, appFormService.findForm(appId, form));
    if (!kind.equals("query")) {
      restriction = field("owner_id").eq(visibility.requireActor());
    }
    Predicate filter = restriction == null ? match : match.and(restriction);
    if (kind.equals("query")) {
      try (Session session = sessions.open(schema)) {
        List<Map<String, Object>> selected = session.dsl().selectFrom(form).where(filter)
          .limit(text(cfg, "queryMode").equals("one") ? 1 : 1001).execute();
        if (selected.size() > 1000) throw new ValidationException("单个节点最多处理 1000 条记录，请收紧筛选条件");
        return text(cfg, "queryMode").equals("one") ? selected.stream().findFirst().orElse(null) : selected;
      }
    }
    // 数据节点的业务写入独立成事务，与平台库事务分离
    return transactions.execute(appId, () -> {
      try (Session session = sessions.open(schema)) {
        // 稳定记录顺序取行锁，降低并发节点相互死锁的风险
        List<Map<String, Object>> selected = session.dsl().selectFrom(form).where(filter)
          .orderBy(new OrderBy().asc("id")).limit(1001).execute();
        if (selected.size() > 1000) throw new ValidationException("单个节点最多处理 1000 条记录，请收紧筛选条件");
        List<Map<String, Object>> changed = new ArrayList<>();
        for (var record : selected) {
          String id = text(record, "id");
          if (kind.equals("update")) {
            appRecordService.updateRecord(appId, form, id, assignments, null, null, null);
            changed.add(snapshot(appId, form, id));
          } else {
            appRecordService.deleteRecord(appId, form, id, null, null, null);
            changed.add(record);
          }
        }
        return Map.of("affectedCount", changed.size(), "records", changed);
      }
    });
  }

  public static Predicate predicate(List<Map<String, Object>> conditions, String match, Map<String, Object> variables) {
    Predicate result = null;
    for (var condition : conditions) {
      var field = field(text(condition, "field"));
      Object right = value(object(condition.get("value")), variables);
      Predicate next = ConditionOperator.parse(text(condition, "operator")).test(field, right);
      result = result == null ? next : match.equals("any") ? result.or(next) : result.and(next);
    }
    return result == null ? TRUE : result;
  }

  public static boolean matches(Map<String, Object> cfg, Map<String, Object> variables) {
    List<Boolean> results = objects(cfg.get("conditions")).stream().map(condition -> {
      Object left = path(variables, text(condition, "field")), right = value(object(condition.get("value")), variables);
      return ConditionOperator.parse(text(condition, "operator")).apply(left, right);
    }).toList();
    return text(cfg, "match").equals("any") ? results.stream().anyMatch(Boolean::booleanValue) : results.stream().allMatch(Boolean::booleanValue);
  }
}

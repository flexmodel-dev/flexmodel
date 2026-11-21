package dev.flexmodel.apps.dataauthorization;

import dev.flexmodel.SQLiteTestResource;
import dev.flexmodel.apps.AppService;
import dev.flexmodel.apps.dto.AppCreateRequest;
import dev.flexmodel.apps.form.AppFormService;
import dev.flexmodel.apps.form.dto.AppFormCreateRequest;
import dev.flexmodel.apps.form.dto.AppFormFieldCreateRequest;
import dev.flexmodel.apps.form.dto.AppFormLayoutRequest;
import dev.flexmodel.apps.form.dto.AppFormReadScope;
import dev.flexmodel.apps.form.dto.AppFormItemRecord;
import dev.flexmodel.apps.form.dto.AppFormPatchRequest;
import dev.flexmodel.apps.form.dto.AppReferenceValueResponse;
import dev.flexmodel.apps.record.AppRecordService;
import dev.flexmodel.auth.repository.UserDepartmentRepository;
import dev.flexmodel.codegen.entity.UserDepartment;
import dev.flexmodel.common.NotFoundException;
import dev.flexmodel.common.SessionContext;
import dev.flexmodel.common.config.web.jwt.JwtService;
import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.ws.rs.ForbiddenException;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
@QuarkusTestResource(SQLiteTestResource.class)
class AppRecordVisibilityTest {
  @Inject
  AppService apps;
  @Inject
  AppFormService forms;
  @Inject
  AppRecordService records;
  @Inject
  UserDepartmentRepository departments;
  @Inject
  SessionContext context;
  @Inject
  JwtService jwt;

  @Test
  void scopesApplyToListDetailReferencesStatisticsAndExport() {
    String suffix = UUID.randomUUID().toString().substring(0, 8);
    String app = "scope" + suffix;
    String alice = "alice" + suffix;
    String bob = "bob" + suffix;
    String team = "team" + suffix;
    signIn(alice);
    apps.createApp(new AppCreateRequest("范围测试", "", app, "Boxes", "blue"));
    try {
      var form = forms.createForm(app, new AppFormCreateRequest("客户", "customer", "", true));
      assertEquals(AppFormReadScope.SELF, form.readScope());
      String aliceRecord = create(app, "customer", Map.of("name", "甲"));
      signIn(bob);
      String bobRecord = create(app, "customer", Map.of("name", "乙"));
      assertEquals(List.of(bobRecord), ids(app));
      assertTrue(records.findRecords(app, "customer", 1, 10, null, null, null, null, null, null, null,
        "{\"_or\":[{\"name\":{\"_eq\":\"甲\"}}]}").list().isEmpty());
      assertThrows(NotFoundException.class, () -> records.findRecord(app, "customer", aliceRecord, null, null, null));
      assertEquals(1, records.countViewRecords(app, form, null));
      assertEquals(1, records.exportRows(app, form, 1, 10, null, null).size());
      assertThrows(ForbiddenException.class, () -> forms.patchForm(app, "customer", new AppFormPatchRequest(null, AppFormReadScope.APP)));

      forms.createFormWithFields(app, new AppFormCreateRequest("订单", "orders", "", true),
        List.of(new AppFormFieldCreateRequest("客户", "customer_id", "REFERENCE", false, null, "customer")));
      forms.saveFormLayout(app, "orders", new AppFormLayoutRequest(List.of(
        new AppFormItemRecord("FIELD", "customer_id", "客户", null, null, null, null, null, null))));
      String order = create(app, "orders", Map.of("name", "订单", "customer_id", aliceRecord));
      assertEquals(new AppReferenceValueResponse(aliceRecord, "不可查看的记录", "customer"),
        records.findRecord(app, "orders", order, null, null, null).get("customer_id"));

      signIn(alice);
      forms.patchForm(app, "customer", new AppFormPatchRequest(null, AppFormReadScope.DEPARTMENT));
      addDepartment(alice, team);
      addDepartment(bob, team);
      signIn(bob);
      assertEquals(2, ids(app).size());
      assertEquals(new AppReferenceValueResponse(aliceRecord, "甲", "customer"),
        records.findRecord(app, "orders", order, null, null, null).get("customer_id"));
      assertThrows(ForbiddenException.class, () -> records.deleteRecord(app, "customer", aliceRecord, null, null, null));
      departments.deleteByUserId(bob);
      assertEquals(List.of(bobRecord), ids(app));

      signIn(alice);
      var shared = forms.patchForm(app, "customer", new AppFormPatchRequest(null, AppFormReadScope.APP));
      assertEquals(form.viewTabs(), shared.viewTabs());
      signIn(bob);
      assertEquals(2, ids(app).size());
      assertEquals(2L, ((Number) records.aggregateRecords(app, shared, null, null, "count", null, 1)
        .getFirst().get("value")).longValue());
      context.setPermissions(Set.of("data:orders:view"));
      assertThrows(ForbiddenException.class, () -> ids(app));
      context.setPermissions(null);
      context.setAuthenticatedUser(false);
      context.setUserId("api_key:test");
      assertTrue(ids(app).isEmpty());
      context.setUserId("anonymous");
      assertThrows(ForbiddenException.class, () -> ids(app));

      given().header("Authorization", "Bearer " + jwt.sign(bob, Duration.ofMinutes(5)))
        .get("/projects/" + app + "/models/customer/records").then().statusCode(403);
      given().get("/open/" + app + "/models/customer/records").then().statusCode(403);
      given().header("Authorization", "Bearer " + jwt.sign(bob, Duration.ofMinutes(5)))
        .get("/apps/" + app + "/forms/customer/records/" + aliceRecord).then().statusCode(200);
    } finally {
      signIn(alice);
      departments.deleteByUserId(alice);
      departments.deleteByUserId(bob);
      apps.deleteApp(app);
    }
  }

  private void signIn(String user) {
    context.setUserId(user);
    context.setAuthenticatedUser(true);
  }

  private void addDepartment(String user, String department) {
    var relation = new UserDepartment();
    relation.setId(UUID.randomUUID().toString());
    relation.setUserId(user);
    relation.setDepartmentId(department);
    relation.setIsMain(false);
    departments.save(relation);
  }

  private String create(String app, String form, Map<String, Object> fields) {
    return records.createRecord(app, form, fields, null, null, null).get("id").toString();
  }

  private List<Object> ids(String app) {
    return records.findRecords(app, "customer", 1, 10, null, null, null, null, null, null, null, null)
      .list().stream().map(record -> record.get("id")).toList();
  }
}

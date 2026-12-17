package dev.flexmodel.system.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import dev.flexmodel.apps.form.dto.AppFieldConfig;
import dev.flexmodel.apps.form.dto.AppFormFieldOptionResponse;

import java.util.List;

/**
 * 系统表单字段配置。
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record SystemFormFieldRecord(
  String name,
  String label,
  String type,
  @JsonSetter(nulls = Nulls.AS_EMPTY) boolean required,
  @JsonSetter(nulls = Nulls.AS_EMPTY) boolean locked,
  @JsonSetter(nulls = Nulls.AS_EMPTY) boolean extension,
  @JsonSetter(nulls = Nulls.AS_EMPTY) boolean virtual,
  @JsonSetter(nulls = Nulls.AS_EMPTY) boolean readonly,
  List<AppFormFieldOptionResponse> options,
  String referenceForm,
  AppFieldConfig config
) {
  public SystemFormFieldRecord(String name, String label, String type, boolean required, boolean locked,
                                boolean extension, boolean virtual, boolean readonly,
                                List<AppFormFieldOptionResponse> options, String referenceForm) {
    this(name, label, type, required, locked, extension, virtual, readonly, options, referenceForm, null);
  }
}

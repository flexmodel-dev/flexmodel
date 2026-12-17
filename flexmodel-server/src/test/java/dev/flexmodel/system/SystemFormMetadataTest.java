package dev.flexmodel.system;

import dev.flexmodel.JsonUtils;
import dev.flexmodel.system.dto.SystemFormMetadataRecord;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SystemFormMetadataTest {
  @Test
  void defaultsOptionalFlagsInStoredMetadata() {
    var stored = JsonUtils.parseToMap("""
      {
        "fields": [
          {"name": "name", "type": "TEXT", "required": true, "locked": null},
          {"name": "note", "type": "TEXT", "readonly": true}
        ]
      }
      """);

    var metadata = JsonUtils.convertValue(stored, SystemFormMetadataRecord.class);
    var name = metadata.fields().getFirst();
    var note = metadata.fields().getLast();

    assertFalse(metadata.designable());
    assertTrue(name.required());
    assertFalse(name.locked());
    assertFalse(name.extension());
    assertFalse(name.virtual());
    assertFalse(name.readonly());
    assertFalse(note.required());
    assertFalse(note.locked());
    assertTrue(note.readonly());
  }
}

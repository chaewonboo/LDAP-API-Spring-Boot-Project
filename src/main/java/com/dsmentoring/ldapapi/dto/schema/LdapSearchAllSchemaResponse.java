package com.dsmentoring.ldapapi.dto.schema;

import jakarta.validation.constraints.NotNull;
import java.util.List;

public class LdapSearchAllSchemaResponse {
    @NotNull(message = "Schema 목록은 비어 있을 수 없습니다.")
    private List<String> schemaNames;

    // 기본 생성자
    public LdapSearchAllSchemaResponse() {}

    // 매개변수가 있는 생성자
    public LdapSearchAllSchemaResponse(List<String> schemaNames) {
        this.schemaNames = schemaNames;
    }

    // Getter
    public List<String> getSchemaNames() {
        return schemaNames;
    }

    // Setter
    public void setSchemaNames(List<String> schemaNames) {
        this.schemaNames = schemaNames;
    }
}

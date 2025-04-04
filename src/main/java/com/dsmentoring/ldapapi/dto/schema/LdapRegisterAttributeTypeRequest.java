package com.dsmentoring.ldapapi.dto.schema;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public class LdapRegisterAttributeTypeRequest {

    @NotNull(message = "OID는 필수 입력 항목입니다.")
    private String oid;

    @NotNull(message = "Attribute 이름은 필수 입력 항목입니다.")
    private String attributeName;

    @NotNull(message = "Syntax는 필수 입력 항목입니다.")
    @Schema(description = "LDAP Attribute Syntax",
            allowableValues = {
                    "directory string", "boolean", "integer", "dn", "generalized time", "utc time",
                    "printable string", "ia5 string", "numeric string", "telephone number", "octet string",
                    "object identifier", "postal address", "bit string", "jpeg", "delivery method", "fax"
            }
    )
    private String syntax;  // 사용자 입력값 (ex: "directory string")

    private String description;

    public String getOid() {
        return oid;
    }

    public void setOid(String oid) {
        this.oid = oid;
    }

    public String getAttributeName() {
        return attributeName;
    }

    public void setAttributeName(String attributeName) {
        this.attributeName = attributeName;
    }

    public String getSyntax() {
        return syntax;
    }

    public void setSyntax(String syntax) {
        this.syntax = syntax;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}

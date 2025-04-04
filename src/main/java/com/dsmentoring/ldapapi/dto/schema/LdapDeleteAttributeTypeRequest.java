package com.dsmentoring.ldapapi.dto.schema;

import jakarta.validation.constraints.NotNull;

public class LdapDeleteAttributeTypeRequest {

    @NotNull(message = "OID는 필수입니다.")
    private String oid;

    @NotNull(message = "Attribute 이름은 필수입니다.")
    private String attributeName;

    @NotNull(message = "Syntax는 필수입니다.")
    private String syntax;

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

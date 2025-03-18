package com.dsmentoring.ldapapi.dto.schema;

import jakarta.validation.constraints.NotNull;
import java.util.List;

// 사용자의 Json 입력을 받아서 LDIF 파일 생성 후 LDAP Server에 LDIF Schema 등록
public class LdapRegisterSchemaRequest {
    @NotNull(message = "OID는 필수 입력 항목입니다.")
    private String oid;

    @NotNull(message = "ObjectClass 이름은 필수 입력 항목입니다.")
    private String objectClassName;

    private String description;

    @NotNull(message = "ObjectClass 유형은 필수 입력 항목입니다.")
    private String objectClassType; // STRUCTURAL, AUXILIARY, ABSTRACT

    private List<String> mustAttributes;
    private List<String> mayAttributes;
    private List<String> superiorClasses;

    // 기본 생성자
    public LdapRegisterSchemaRequest() {}

    // 모든 필드를 포함한 생성자
    public LdapRegisterSchemaRequest(String oid, String objectClassName, String description,
                                     String objectClassType, List<String> mustAttributes,
                                     List<String> mayAttributes, List<String> superiorClasses) {
        this.oid = oid;
        this.objectClassName = objectClassName;
        this.description = description;
        this.objectClassType = objectClassType;
        this.mustAttributes = mustAttributes;
        this.mayAttributes = mayAttributes;
        this.superiorClasses = superiorClasses;
    }

    // Getter & Setter
    public String getOid() {
        return oid;
    }

    public void setOid(String oid) {
        this.oid = oid;
    }

    public String getObjectClassName() {
        return objectClassName;
    }

    public void setObjectClassName(String objectClassName) {
        this.objectClassName = objectClassName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getObjectClassType() {
        return objectClassType;
    }

    public void setObjectClassType(String objectClassType) {
        this.objectClassType = objectClassType;
    }

    public List<String> getMustAttributes() {
        return mustAttributes;
    }

    public void setMustAttributes(List<String> mustAttributes) {
        this.mustAttributes = mustAttributes;
    }

    public List<String> getMayAttributes() {
        return mayAttributes;
    }

    public void setMayAttributes(List<String> mayAttributes) {
        this.mayAttributes = mayAttributes;
    }

    public List<String> getSuperiorClasses() {
        return superiorClasses;
    }

    public void setSuperiorClasses(List<String> superiorClasses) {
        this.superiorClasses = superiorClasses;
    }
}

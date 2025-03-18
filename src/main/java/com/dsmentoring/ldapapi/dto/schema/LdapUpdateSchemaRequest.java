package com.dsmentoring.ldapapi.dto.schema;

import jakarta.validation.constraints.NotNull;
import java.util.List;

// LDAP에서는 등록된 Schema에 대해 직접적인 수정이 불가하기에 Update로 이름을 결정
// 기존에 있던 ObjectClass를 삭제한 후, 같은 이름으로 다시 추가해주는 방식임
public class LdapUpdateSchemaRequest {
    @NotNull(message = "OID는 필수 입력 항목입니다.")
    private String oid;

    // Update할 Schema 이름
    @NotNull(message = "ObjectClass name cannot be null")
    private String objectClassName;

    private String description;

    @NotNull(message = "ObjectClass 유형은 필수 입력 항목입니다.")
    private String objectClassType; // STRUCTURAL, AUXILIARY, ABSTRACT

    private List<String> mustAttributes;
    private List<String> mayAttributes;
    private List<String> superiorClasses;

    // 기본 생성자
    public LdapUpdateSchemaRequest() {
    }

    // 매개변수 생성자
    public LdapUpdateSchemaRequest(String oid, String objectClassName, String description,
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

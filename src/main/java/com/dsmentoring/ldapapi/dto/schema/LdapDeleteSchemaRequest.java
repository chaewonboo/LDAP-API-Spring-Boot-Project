package com.dsmentoring.ldapapi.dto.schema;

import jakarta.validation.constraints.NotNull;

// objectClass 삭제는 이름만으로도 돌아가네?
// ldap 명령어 에서는 ldif 파일로 해야함..
public class LdapDeleteSchemaRequest {
    @NotNull(message = "ObjectClass name cannot be null")
    private String objectClassName;

    // 기본 생성자
    public LdapDeleteSchemaRequest() {}

    // 매개변수 생성자
    public LdapDeleteSchemaRequest(String objectClassName) {
        this.objectClassName = objectClassName;
    }

    // Getter & Setter
    public String getObjectClassName() {
        return objectClassName;
    }

    public void setObjectClassName(String objectClassName) {
        this.objectClassName = objectClassName;
    }
}

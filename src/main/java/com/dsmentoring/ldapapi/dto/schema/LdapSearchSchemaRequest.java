package com.dsmentoring.ldapapi.dto.schema;

import jakarta.validation.constraints.NotNull;

// 특정 objectClass를 입력 받아, 해당 objectClass 정보를 출력
// LdapSearchSchemaResponse 클래스와 연동됨
public class LdapSearchSchemaRequest {
    // 정보를 조회하고 싶은 단일 objectClass 입력
    // 멀티도 작동하나?
    @NotNull(message = "ObjectClass cannot be null")
    private String objectClass;

    // Getters and Setters function
    public String getObjectClass() {
        return objectClass;
    }

    public void setObjectClass(String objectClass) {
        this.objectClass = objectClass;
    }
}

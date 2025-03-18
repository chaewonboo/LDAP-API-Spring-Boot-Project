package com.dsmentoring.ldapapi.dto.attribute;

import jakarta.validation.constraints.NotNull;

// Entry의 Attribute 추가 시 추가가능한 Attribute의 목록 확인을 위해 entry DN Search
// LdapSearchAttributeSchemaResponse 클래스와 같이 사용
public class LdapSearchAttributeSchemaRequest {
    @NotNull(message = "DN cannot be null")
    private String dn;  // must&may Attribute를 조회하고자 하는 엔트리의 DN

    // Getters and Setters
    public String getDn() {
        return dn;
    }

    public void setDn(String dn) {
        this.dn = dn;
    }
}

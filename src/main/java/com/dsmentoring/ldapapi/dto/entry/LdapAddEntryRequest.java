package com.dsmentoring.ldapapi.dto.entry;

import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.Map;

// LDAP Entry 추가 요청을 위한 DTO 클래스 추가
public class LdapAddEntryRequest {
    // Entry 고유 DN (distinguishedName)(e.g., "cn=Test.2, ou=신입사원, o=dsmentoring")
    @NotNull(message = "Distinguished Name cannot be null")
    private String distinguishedName;

    // Entry가 가질 ObjectClass 모음 (objectClassInput) (e.g., ["top", "person")
    @NotNull(message = "Object classes cannot be null")
    private List<String> objectClassInput;

    // Entry에 추가할 attributeValue(e.g., {"sn": ["test_sn"], "cn": ["test.2"]})
    @NotNull(message = "Attributes cannot be null")
    private Map<String, List<String>> attributeValue;

    // Getters and Setters
    public String getDistinguishedName() {
        return distinguishedName;
    }

    public void setDistinguishedName(String distinguishedName) {
        this.distinguishedName = distinguishedName;
    }

    public List<String> getObjectClassInput() {
        return objectClassInput;
    }

    public void setObjectClassInput(List<String> objectClassInput) {
        this.objectClassInput = objectClassInput;
    }

    public Map<String, List<String>> getAttributeValue() {
        return attributeValue;
    }

    public void setAttributeValue(Map<String, List<String>> attributeValue) {
        this.attributeValue = attributeValue;
    }
}

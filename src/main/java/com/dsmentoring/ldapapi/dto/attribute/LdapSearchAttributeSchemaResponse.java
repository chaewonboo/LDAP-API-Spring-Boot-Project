package com.dsmentoring.ldapapi.dto.attribute;

import java.util.List;
import java.util.Map;

// Entry의 Attribute 추가 시 추가가능한 Attribute의 목록 확인을 위해 entry의 ObjectClass Search
// LdapSearchAttributeSchemaRequest 클래스와 같이 사용
public class LdapSearchAttributeSchemaResponse {
    private String dn;
    private List<String> objectClasses; // entry가 가지고 있는 objectClass 목록
    private List<String> mustAttributes; // objectClass들이 무조건 포함해야하는 attributes
    private List<String> mayAttributes; // objectClass들이 option으로 포함 가능한 attributes

    // Constructor
    public LdapSearchAttributeSchemaResponse(String dn, List<String> objectClasses, List<String> mustAttributes, List<String> mayAttributes) {
        this.dn = dn;
        this.objectClasses = objectClasses;
        this.mustAttributes = mustAttributes;
        this.mayAttributes = mayAttributes;
    }
    
    // 사용자가 입력한 DN을 기반으로 objectClass를 조회하고 필수/선택 속성을 반환
    // Getters
    public String getDn() {
        return dn;
    }

    public List<String> getObjectClasses() {
        return objectClasses;
    }

    public List<String> getMustAttributes() {
        return mustAttributes;
    }

    public List<String> getMayAttributes() {
        return mayAttributes;
    }
}

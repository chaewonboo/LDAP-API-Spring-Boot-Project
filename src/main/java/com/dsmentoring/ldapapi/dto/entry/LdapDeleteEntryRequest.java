package com.dsmentoring.ldapapi.dto.entry;

import jakarta.validation.constraints.NotNull;

public class LdapDeleteEntryRequest {
    // distinguishedName 삭제 할 Entry의 DN (e.g., cn=Test.1, ou=신입사원, o=dsmentoring)
    @NotNull(message = "Distinguished Name (DN) cannot be null")
    private String distinguishedName;

    // Getter & Setter function
    public String getDistinguishedName() {
        return distinguishedName;
    }

    public void setDistinguishedName(String distinguishedName) {
        this.distinguishedName = distinguishedName;
    }
}

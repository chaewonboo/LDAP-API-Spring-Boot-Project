package com.dsmentoring.ldapapi.dto.entry;

import jakarta.validation.constraints.NotNull;

public class LdapDeleteEntryRequest {

    @NotNull(message = "Distinguished Name (DN) cannot be null")
    private String distinguishedName;

    // 하위 엔트리 포함 삭제 여부
    private boolean includeSubtree = false;

    public String getDistinguishedName() {
        return distinguishedName;
    }

    public void setDistinguishedName(String distinguishedName) {
        this.distinguishedName = distinguishedName;
    }

    public boolean isIncludeSubtree() {
        return includeSubtree;
    }

    public void setIncludeSubtree(boolean includeSubtree) {
        this.includeSubtree = includeSubtree;
    }
}

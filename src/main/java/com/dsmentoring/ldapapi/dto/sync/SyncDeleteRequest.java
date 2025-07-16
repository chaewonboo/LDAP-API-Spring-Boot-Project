package com.dsmentoring.ldapapi.dto.sync;

public class SyncDeleteRequest {
    private String distinguishedName;
    private boolean includeSubtree;

    public SyncDeleteRequest() {
    }

    public SyncDeleteRequest(String distinguishedName, boolean includeSubtree) {
        this.distinguishedName = distinguishedName;
        this.includeSubtree = includeSubtree;
    }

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

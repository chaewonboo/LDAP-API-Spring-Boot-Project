package com.dsmentoring.ldapapi.dto.etc;

import java.util.List;

public class LdapExportRequest {
    private String baseDN;
    private String outputFilePath;
    private String filter;
    private List<String> attributes;
    private String scope;
    private boolean decodeBase64 = false;

    public LdapExportRequest() {
    }

    public LdapExportRequest(String baseDN, String outputFilePath, String filter, List<String> attributes, String scope,
            boolean decodeBase64) {
        this.baseDN = baseDN;
        this.outputFilePath = outputFilePath;
        this.filter = filter;
        this.attributes = attributes;
        this.scope = scope;
        this.decodeBase64 = decodeBase64;
    }

    // Get & Set Function
    public String getBaseDN() {
        return baseDN;
    }

    public void setBaseDN(String baseDN) {
        this.baseDN = baseDN;
    }

    public String getOutputFilePath() {
        return outputFilePath;
    }

    public void setOutputFilePath(String outputFilePath) {
        this.outputFilePath = outputFilePath;
    }

    public String getFilter() {
        return filter;
    }

    public void setFilter(String filter) {
        this.filter = filter;
    }

    public List<String> getAttributes() {
        return attributes;
    }

    public void setAttributes(List<String> attributes) {
        this.attributes = attributes;
    }

    public String getScope() {
        return scope;
    }

    public void setScope(String scope) {
        this.scope = scope;
    }

    public boolean isDecodeBase64() {
        return decodeBase64;
    }

    public void setDecodeBase64(boolean decodeBase64) {
        this.decodeBase64 = decodeBase64;
    }
}

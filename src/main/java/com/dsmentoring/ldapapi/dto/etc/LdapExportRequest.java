package com.dsmentoring.ldapapi.dto.etc;

import java.util.List;

public class LdapExportRequest {
    private String baseDN;
    private String outputFilePath;
    private String filter;
    private List<String> attributes;
    private String scope;

    public LdapExportRequest() {
    }

    public LdapExportRequest(String baseDN, String outputFilePath, String filter, List<String> attributes,
            String scope) {
        this.baseDN = baseDN;
        this.outputFilePath = outputFilePath;
        this.filter = filter;
        this.attributes = attributes;
        this.scope = scope;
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
}

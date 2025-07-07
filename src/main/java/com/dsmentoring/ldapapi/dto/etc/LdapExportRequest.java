package com.dsmentoring.ldapapi.dto.etc;

import java.util.List;

public class LdapExportRequest {
    private String baseDN;
    private String outputFilePath; // 서버 저장용
    private String filter;
    private List<String> attributes;
    private String scope;
    private boolean decodeBase64 = false;
    private boolean download = false; // 브라우저 다운로드용, true 시 브라우저 다운로드

    public LdapExportRequest() {
    }

    public LdapExportRequest(String baseDN, String outputFilePath, String filter, List<String> attributes, String scope,
            boolean decodeBase64, boolean download) {
        this.baseDN = baseDN;
        this.outputFilePath = outputFilePath;
        this.filter = filter;
        this.attributes = attributes;
        this.scope = scope;
        this.decodeBase64 = decodeBase64;
        this.download = download;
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

    public boolean isDownload() {
        return download;
    }

    public void setDownload(boolean download) {
        this.download = download;
    }
}

package com.dsmentoring.ldapapi.dto.log;

import java.util.List;

public class LdapAuditLogListResponse {
    private List<String> logFiles;

    // 기본 생성자
    public LdapAuditLogListResponse() {}

    // 매개변수 생성자
    public LdapAuditLogListResponse(List<String> logFiles) {
        this.logFiles = logFiles;
    }

    // Getter & Setter
    public List<String> getLogFiles() {
        return logFiles;
    }

    public void setLogFiles(List<String> logFiles) {
        this.logFiles = logFiles;
    }
}

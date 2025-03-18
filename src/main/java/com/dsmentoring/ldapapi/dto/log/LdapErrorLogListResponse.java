package com.dsmentoring.ldapapi.dto.log;

import java.util.List;

public class LdapErrorLogListResponse {
    private List<String> logFiles;

    // 기본 생성자
    public LdapErrorLogListResponse() {}

    // 매개변수 생성자
    public LdapErrorLogListResponse(List<String> logFiles) {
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

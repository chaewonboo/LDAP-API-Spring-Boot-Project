package com.dsmentoring.ldapapi.dto.log;

import java.util.List;

public class LdapReplicationLogListResponse {
    private List<String> logFiles;

    // 기본 생성자
    public LdapReplicationLogListResponse() {}

    // 매개변수 생성자
    public LdapReplicationLogListResponse(List<String> logFiles) {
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

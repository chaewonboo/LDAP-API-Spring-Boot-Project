package com.dsmentoring.ldapapi.dto.sync;

public class SyncRunRequest {
    private String systemName;  // e.g., 정부디렉토리
    private boolean runNow;     // 즉시 실행 여부

    public String getSystemName() {
        return systemName;
    }

    public void setSystemName(String systemName) {
        this.systemName = systemName;
    }

    public boolean isRunNow() {
        return runNow;
    }

    public void setRunNow(boolean runNow) {
        this.runNow = runNow;
    }
}

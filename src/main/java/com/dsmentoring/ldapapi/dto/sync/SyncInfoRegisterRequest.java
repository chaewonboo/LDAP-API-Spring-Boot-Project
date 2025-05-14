package com.dsmentoring.ldapapi.dto.sync;

import jakarta.validation.constraints.NotNull;

public class SyncInfoRegisterRequest {

    @NotNull(message = "시스템명은 필수입니다.")
    private String systemName;

    @NotNull(message = "DB 종류는 필수입니다.")
    private String dbType;

    private String dbVersion;

    @NotNull(message = "Cron 표현식은 필수입니다.")
    private String cron;

    @NotNull(message = "활성화 여부는 필수입니다.")
    private Boolean isActive;

    // 추가: DB 연결 정보 필드 -> application.properties에서 정보 삭제 후 동적으로 데이터 저장

    // DB 연결 정보인 경우
    private String dbHost;
    private String dbPort;
    private String dbName;
    private String dbUser;
    private String dbPassword;
    private String dbDriver;

    // LDAP 연결 정보인 경우
    private String targetBaseDn;

    // Getter & Setter
    public String getSystemName() { return systemName; }
    public void setSystemName(String systemName) { this.systemName = systemName; }

    public String getDbType() { return dbType; }
    public void setDbType(String dbType) { this.dbType = dbType; }

    public String getDbVersion() { return dbVersion; }
    public void setDbVersion(String dbVersion) { this.dbVersion = dbVersion; }

    public String getCron() { return cron; }
    public void setCron(String cron) { this.cron = cron; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }

    public String getDbHost() { return dbHost; }
    public void setDbHost(String dbHost) { this.dbHost = dbHost; }

    public String getDbPort() { return dbPort; }
    public void setDbPort(String dbPort) { this.dbPort = dbPort; }

    public String getDbName() { return dbName; }
    public void setDbName(String dbName) { this.dbName = dbName; }

    public String getDbUser() { return dbUser; }
    public void setDbUser(String dbUser) { this.dbUser = dbUser; }

    public String getDbPassword() { return dbPassword; }
    public void setDbPassword(String dbPassword) { this.dbPassword = dbPassword; }

    public String getDbDriver() { return dbDriver; }
    public void setDbDriver(String dbDriver) { this.dbDriver = dbDriver; }

    public String getTargetBaseDn() { return targetBaseDn; }
    public void setTargetBaseDn(String targetBaseDn) { this.targetBaseDn = targetBaseDn; }

}

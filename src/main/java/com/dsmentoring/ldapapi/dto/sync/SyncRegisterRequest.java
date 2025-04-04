package com.dsmentoring.ldapapi.dto.sync;

import jakarta.validation.constraints.NotNull;
import java.util.Map;

public class SyncRegisterRequest {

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
    @NotNull(message = "DB 호스트는 필수입니다.")
    private String dbHost;

    @NotNull(message = "DB 포트는 필수입니다.")
    private String dbPort;

    @NotNull(message = "DB 이름은 필수입니다.")
    private String dbName;

    @NotNull(message = "DB 사용자명은 필수입니다.")
    private String dbUser;

    @NotNull(message = "DB 비밀번호는 필수입니다.")
    private String dbPassword;

    @NotNull(message = "DB 드라이버는 필수입니다.")
    private String dbDriver;

    private Map<String, String> mappingAttributes; // LDAP 속성 → DB 컬럼명 매핑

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

    public Map<String, String> getMappingAttributes() {
        return mappingAttributes;
    }

    public void setMappingAttributes(Map<String, String> mappingAttributes) {
        this.mappingAttributes = mappingAttributes;
    }
}

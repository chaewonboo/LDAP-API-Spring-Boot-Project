package com.dsmentoring.ldapapi.dto.monitor;

import java.util.List;
import java.util.Map;

public class LdapServerStatusResponse {
    // Unboundid RootDSE Class로 가져올 수 있는 LDAP Sever 정보들
    private String vendorName; // LDAP Server 제공업체 이름 e.g., OpenDJ, OpenLDAP, Active Directory
    private String vendorVersion; // LDAP Server 버전 정보 e.g., 4.4.11, 2.4.59
    private List<Integer> supportedLDAPVersions; // 서버가 지원하는 LDAP 프로토콜 버전 목록 e.g., [2, 3] → LDPA v2,v3
    private List<String> namingContexts; // LDAP Server의 Root DIT 목록 e.g., o=dsmentoring
    private List<String> supportedAuthPasswordSchemes; // 지원하는 비밀번호 해싱/저장 Algorithm e.g, SHA, SSHA, BCRYPT
    private List<String> supportedControlOIDs; // 지원하는 LDAP 요ㅗ청 컨트롤 OID 목록 e.g., ["1.2.840.113556.1.4.473"] → Paged Results Control)
    private List<String> supportedExtendedOperations; // 지원하는 LDAP 확장 명령 e.g., ["1.3.6.1.4.1.1466.20037"] → StartTLS
    private List<String> supportedFeatures; // LDAP 서버에서 제공하는 기능 목록 e.g., ["1.3.6.1.4.1.4203.1.5.1"] → Modify Increment)
    private List<String> supportedSASLMechanisms; // 지원하는 SASL 인증 방식 e.g., ["PLAIN", "DIGEST-MD5", "GSSAPI"]
    private String changelogDN; // 변경 Log를 저장하는 LDAP Entry DN e.g., "cn=changelog"
    private Long firstChangeNumber; // 변경 Log의 첫 번째 변경 번호 e.g., 12345
    private Long lastChangeNumber; // 변경 Log의 최신 변경 번호 e.g., 67890
    private Long lastPurgedChangeNumber; // 삭제된 변경 로그의 마지막 변경 번호 e.g., 10000
    // altServerURIs가 NULL 일 경우 Null point Exception 발생 → 예외처리 해줌
    private List<String> altServerURIs; // 장애 발생 시 연결 가능한 대체 LDPA 서버 목록 e.g., ["ldap://backup.example.com:389"]
    private String subschemaSubentryDN; // Server의 Schema정보를 포함하는 Entry DN 조회 e.g., "cn=schema"

    // Unboundid MonitoringEntry Class로 가져올 수 있는 LDAP Server Status
    private String dn; // 현재 Monitoring Entry의 DN
    private String monitorClass; // LDAP Monitoring Entry Object 이름
    private String monitorName; // LDAP Monitoring Entry 이름
    private String monitorDisplayName; // 사람이 읽기 쉬운 LDAP Monitoring Entry 이름
    private String monitorDescription; // Monitoring Entry 설명
    private Map<String, String> monitorAttributes; // Monitoring 속성

    // ./status와 ldap3 라이브러리에서 얻을 수 있던 정보를 SpringBoot에 추가
    private String serverRunningStatus; // 실행 상태 (Running / Stopped)
    private int openSockets; // 현재 열려 있는 소켓 개수
    private long bytesTransmitted;
    private long bytesReceived;
    private int messagesTransmitted;
    private int messagesReceived;
    private long serverUptimeSeconds; // 서버 운영 시간 (초)
    private Map<String, Integer> operationCounts; // 연산 횟수 (e.g., Search, Bind, Modify 등)

    // 기본 생성자
    public LdapServerStatusResponse() {}

    // 모든 필드 포함한 생성자
    public LdapServerStatusResponse(String vendorName, String vendorVersion, List<Integer> supportedLDAPVersions,
                                    List<String> namingContexts, List<String> supportedAuthPasswordSchemes,
                                    List<String> supportedControlOIDs, List<String> supportedExtendedOperations,
                                    List<String> supportedFeatures, List<String> supportedSASLMechanisms,
                                    String changelogDN, Long firstChangeNumber, Long lastChangeNumber,
                                    Long lastPurgedChangeNumber, List<String> altServerURIs, String subschemaSubentryDN,
                                    String dn, String monitorClass, String monitorName, String monitorDisplayName,
                                    String monitorDescription, Map<String, String> monitorAttributes,
                                    String serverRunningStatus, int openSockets, long bytesTransmitted,
                                    long bytesReceived, int messagesTransmitted, int messagesReceived,
                                    long serverUptimeSeconds, Map<String, Integer> operationCounts) {

        // Unboundid RootDSE Class로 가져올 수 있는 LDAP Sever 정보들
        this.vendorName = vendorName;
        this.vendorVersion = vendorVersion;
        this.supportedLDAPVersions = supportedLDAPVersions;
        this.namingContexts = namingContexts;
        this.supportedAuthPasswordSchemes = supportedAuthPasswordSchemes;
        this.supportedControlOIDs = supportedControlOIDs;
        this.supportedExtendedOperations = supportedExtendedOperations;
        this.supportedFeatures = supportedFeatures;
        this.supportedSASLMechanisms = supportedSASLMechanisms;
        this.changelogDN = changelogDN;
        this.firstChangeNumber = firstChangeNumber;
        this.lastChangeNumber = lastChangeNumber;
        this.lastPurgedChangeNumber = lastPurgedChangeNumber;
        this.altServerURIs = altServerURIs;
        this.subschemaSubentryDN = subschemaSubentryDN;

        // Unboundid MonitoringEntry Class로 가져올 수 있는 LDAP Server Status
        this.dn = dn;
        this.monitorClass = monitorClass;
        this.monitorName = monitorName;
        this.monitorDisplayName = monitorDisplayName;
        this.monitorDescription = monitorDescription;
        this.monitorAttributes = monitorAttributes;

        // ./status와 ldap3 라이브러리에서 얻을 수 있던 정보를 SpringBoot에 추가
        this.serverRunningStatus = serverRunningStatus;
        this.openSockets = openSockets;
        this.bytesTransmitted = bytesTransmitted;
        this.bytesReceived = bytesReceived;
        this.messagesTransmitted = messagesTransmitted;
        this.messagesReceived = messagesReceived;
        this.serverUptimeSeconds = serverUptimeSeconds;
        this.operationCounts = operationCounts;
    }

    // Getter & Setter

    // Unboundid RootDSE Class로 가져올 수 있는 LDAP Sever 정보들
    public String getVendorName() {
        return vendorName;
    }

    public void setVendorName(String vendorName) {
        this.vendorName = vendorName;
    }

    public String getVendorVersion() {
        return vendorVersion;
    }

    public void setVendorVersion(String vendorVersion) {
        this.vendorVersion = vendorVersion;
    }

    public List<Integer> getSupportedLDAPVersions() {
        return supportedLDAPVersions;
    }

    public void setSupportedLDAPVersions(List<Integer> supportedLDAPVersions) {
        this.supportedLDAPVersions = supportedLDAPVersions;
    }

    public List<String> getNamingContexts() {
        return namingContexts;
    }

    public void setNamingContexts(List<String> namingContexts) {
        this.namingContexts = namingContexts;
    }

    public List<String> getSupportedAuthPasswordSchemes() {
        return supportedAuthPasswordSchemes;
    }

    public void setSupportedAuthPasswordSchemes(List<String> supportedAuthPasswordSchemes) {
        this.supportedAuthPasswordSchemes = supportedAuthPasswordSchemes;
    }

    public List<String> getSupportedControlOIDs() {
        return supportedControlOIDs;
    }

    public void setSupportedControlOIDs(List<String> supportedControlOIDs) {
        this.supportedControlOIDs = supportedControlOIDs;
    }

    public List<String> getSupportedExtendedOperations() {
        return supportedExtendedOperations;
    }

    public void setSupportedExtendedOperations(List<String> supportedExtendedOperations) {
        this.supportedExtendedOperations = supportedExtendedOperations;
    }

    public List<String> getSupportedFeatures() {
        return supportedFeatures;
    }

    public void setSupportedFeatures(List<String> supportedFeatures) {
        this.supportedFeatures = supportedFeatures;
    }

    public List<String> getSupportedSASLMechanisms() {
        return supportedSASLMechanisms;
    }

    public void setSupportedSASLMechanisms(List<String> supportedSASLMechanisms) {
        this.supportedSASLMechanisms = supportedSASLMechanisms;
    }

    public String getChangelogDN() {
        return changelogDN;
    }

    public void setChangelogDN(String changelogDN) {
        this.changelogDN = changelogDN;
    }

    public Long getFirstChangeNumber() {
        return firstChangeNumber;
    }

    public void setFirstChangeNumber(Long firstChangeNumber) {
        this.firstChangeNumber = firstChangeNumber;
    }

    public Long getLastChangeNumber() {
        return lastChangeNumber;
    }

    public void setLastChangeNumber(Long lastChangeNumber) {
        this.lastChangeNumber = lastChangeNumber;
    }

    public Long getLastPurgedChangeNumber() {
        return lastPurgedChangeNumber;
    }

    public void setLastPurgedChangeNumber(Long lastPurgedChangeNumber) {
        this.lastPurgedChangeNumber = lastPurgedChangeNumber;
    }

    public List<String> getAltServerURIs() {
        return altServerURIs;
    }

    public void setAltServerURIs(List<String> altServerURIs) {
        this.altServerURIs = altServerURIs;
    }

    public String getSubschemaSubentryDN() {
        return subschemaSubentryDN;
    }

    public void setSubschemaSubentryDN(String subschemaSubentryDN) {
        this.subschemaSubentryDN = subschemaSubentryDN;
    }

    // Unboundid MonitoringEntry Class로 가져올 수 있는 LDAP Server Status
    public String getDn() {
        return dn;
    }

    public void setDn(String dn) {
        this.dn = dn;
    }

    public String getMonitorClass() {
        return monitorClass;
    }

    public void setMonitorClass(String monitorClass) {
        this.monitorClass = monitorClass;
    }

    public String getMonitorName() {
        return monitorName;
    }

    public void setMonitorName(String monitorName) {
        this.monitorName = monitorName;
    }

    public String getMonitorDisplayName() {
        return monitorDisplayName;
    }

    public void setMonitorDisplayName(String monitorDisplayName) {
        this.monitorDisplayName = monitorDisplayName;
    }

    public String getMonitorDescription() {
        return monitorDescription;
    }

    public void setMonitorDescription(String monitorDescription) {
        this.monitorDescription = monitorDescription;
    }

    public Map<String, String> getMonitorAttributes() {
        return monitorAttributes;
    }

    public void setMonitorAttributes(Map<String, String> monitorAttributes) {
        this.monitorAttributes = monitorAttributes;
    }

    // ./status와 ldap3 라이브러리에서 얻을 수 있던 정보를 SpringBoot에 추가
    public String getServerRunningStatus() { return serverRunningStatus; }
    public void setServerRunningStatus(String serverRunningStatus) { this.serverRunningStatus = serverRunningStatus; }

    public int getOpenSockets() { return openSockets; }
    public void setOpenSockets(int openSockets) { this.openSockets = openSockets; }

    public long getBytesTransmitted() { return bytesTransmitted; }
    public void setBytesTransmitted(long bytesTransmitted) { this.bytesTransmitted = bytesTransmitted; }

    public long getBytesReceived() { return bytesReceived; }
    public void setBytesReceived(long bytesReceived) { this.bytesReceived = bytesReceived; }

    public int getMessagesTransmitted() { return messagesTransmitted; }
    public void setMessagesTransmitted(int messagesTransmitted) { this.messagesTransmitted = messagesTransmitted; }

    public int getMessagesReceived() { return messagesReceived; }
    public void setMessagesReceived(int messagesReceived) { this.messagesReceived = messagesReceived; }

    public long getServerUptimeSeconds() { return serverUptimeSeconds; }
    public void setServerUptimeSeconds(long serverUptimeSeconds) { this.serverUptimeSeconds = serverUptimeSeconds; }

    public Map<String, Integer> getOperationCounts() { return operationCounts; }
    public void setOperationCounts(Map<String, Integer> operationCounts) { this.operationCounts = operationCounts; }
}

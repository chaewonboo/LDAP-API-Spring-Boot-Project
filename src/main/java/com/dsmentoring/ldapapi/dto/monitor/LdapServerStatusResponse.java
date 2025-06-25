package com.dsmentoring.ldapapi.dto.monitor;

import org.springframework.beans.factory.annotation.Value;

import java.util.Map;

public class LdapServerStatusResponse {

    private String ldapStatus;
    private String hostIp;
    private int ldapPort;
    private String ldapVersion;
    private String startupTime;
    private String uptimeFormatted;

    private String osInfo;
    private String hostname;
    private String installPath;
    private Map<String, String> dbPaths;
    private String javaVersion;
    private String javaHome;

    @Value("${ldap.base-dn}")
    private String suffix;
    private int entryCount;
    private int currentConnections;
    private int maxConnections;
    private int totalConnections;
    private int pendingRequests;
    private int maxPendingRequests;
    private int rejectedRequests;

    private Map<String, Integer> operationCounts;
    private Map<String, Double> operationResponseTimes;

    private String replicationStatus;

    public LdapServerStatusResponse() {
    }

    public LdapServerStatusResponse(
            String ldapStatus,
            String hostIp,
            int ldapPort,
            String ldapVersion,
            String startupTime,
            String uptimeFormatted,
            String osInfo,
            String hostname,
            String installPath,
            Map<String, String> dbPaths,
            String javaVersion,
            String javaHome,
            String suffix,
            int entryCount,
            int currentConnections,
            int maxConnections,
            int totalConnections,
            int pendingRequests,
            int maxPendingRequests,
            int rejectedRequests,
            Map<String, Integer> operationCounts,
            Map<String, Double> operationResponseTimes,
            String replicationStatus) {
        this.ldapStatus = ldapStatus;
        this.hostIp = hostIp;
        this.ldapPort = ldapPort;
        this.ldapVersion = ldapVersion;
        this.startupTime = startupTime;
        this.uptimeFormatted = uptimeFormatted;
        this.osInfo = osInfo;
        this.hostname = hostname;
        this.installPath = installPath;
        this.dbPaths = dbPaths;
        this.javaVersion = javaVersion;
        this.javaHome = javaHome;
        this.suffix = suffix;
        this.entryCount = entryCount;
        this.currentConnections = currentConnections;
        this.maxConnections = maxConnections;
        this.totalConnections = totalConnections;
        this.pendingRequests = pendingRequests;
        this.maxPendingRequests = maxPendingRequests;
        this.rejectedRequests = rejectedRequests;
        this.operationCounts = operationCounts;
        this.operationResponseTimes = operationResponseTimes;
        this.replicationStatus = replicationStatus;
    }

    // 모든 getter / setter (자동 생성 가능)
    public String getLdapStatus() {
        return ldapStatus;
    }

    public void setLdapStatus(String ldapStatus) {
        this.ldapStatus = ldapStatus;
    }

    public String getHostIp() {
        return hostIp;
    }

    public void setHostIp(String hostIp) {
        this.hostIp = hostIp;
    }

    public int getLdapPort() {
        return ldapPort;
    }

    public void setLdapPort(int ldapPort) {
        this.ldapPort = ldapPort;
    }

    public String getLdapVersion() {
        return ldapVersion;
    }

    public void setLdapVersion(String ldapVersion) {
        this.ldapVersion = ldapVersion;
    }

    public String getStartupTime() {
        return startupTime;
    }

    public void setStartupTime(String startupTime) {
        this.startupTime = startupTime;
    }

    public String getUptimeFormatted() {
        return uptimeFormatted;
    }

    public void setUptimeFormatted(String uptimeFormatted) {
        this.uptimeFormatted = uptimeFormatted;
    }

    public String getOsInfo() {
        return osInfo;
    }

    public void setOsInfo(String osInfo) {
        this.osInfo = osInfo;
    }

    public String getHostname() {
        return hostname;
    }

    public void setHostname(String hostname) {
        this.hostname = hostname;
    }

    public String getInstallPath() {
        return installPath;
    }

    public void setInstallPath(String installPath) {
        this.installPath = installPath;
    }

    public Map<String, String> getDbPaths() {
        return dbPaths;
    }

    public void setDbPaths(Map<String, String> dbPaths) {
        this.dbPaths = dbPaths;
    }

    public String getJavaVersion() {
        return javaVersion;
    }

    public void setJavaVersion(String javaVersion) {
        this.javaVersion = javaVersion;
    }

    public String getJavaHome() {
        return javaHome;
    }

    public void setJavaHome(String javaHome) {
        this.javaHome = javaHome;
    }

    public String getSuffix() {
        return suffix;
    }

    public void setSuffix(String suffix) {
        this.suffix = suffix;
    }

    public int getEntryCount() {
        return entryCount;
    }

    public void setEntryCount(int entryCount) {
        this.entryCount = entryCount;
    }

    public int getCurrentConnections() {
        return currentConnections;
    }

    public void setCurrentConnections(int currentConnections) {
        this.currentConnections = currentConnections;
    }

    public int getMaxConnections() {
        return maxConnections;
    }

    public void setMaxConnections(int maxConnections) {
        this.maxConnections = maxConnections;
    }

    public int getTotalConnections() {
        return totalConnections;
    }

    public void setTotalConnections(int totalConnections) {
        this.totalConnections = totalConnections;
    }

    public int getPendingRequests() {
        return pendingRequests;
    }

    public void setPendingRequests(int pendingRequests) {
        this.pendingRequests = pendingRequests;
    }

    public int getMaxPendingRequests() {
        return maxPendingRequests;
    }

    public void setMaxPendingRequests(int maxPendingRequests) {
        this.maxPendingRequests = maxPendingRequests;
    }

    public int getRejectedRequests() {
        return rejectedRequests;
    }

    public void setRejectedRequests(int rejectedRequests) {
        this.rejectedRequests = rejectedRequests;
    }

    public Map<String, Integer> getOperationCounts() {
        return operationCounts;
    }

    public void setOperationCounts(Map<String, Integer> operationCounts) {
        this.operationCounts = operationCounts;
    }

    public Map<String, Double> getOperationResponseTimes() {
        return operationResponseTimes;
    }

    public void setOperationResponseTimes(Map<String, Double> operationResponseTimes) {
        this.operationResponseTimes = operationResponseTimes;
    }

    public String getReplicationStatus() {
        return replicationStatus;
    }

    public void setReplicationStatus(String replicationStatus) {
        this.replicationStatus = replicationStatus;
    }
}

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

    // getter function
    public String getLdapStatus() {
        return ldapStatus;
    }

    public String getHostIp() {
        return hostIp;
    }

    public int getLdapPort() {
        return ldapPort;
    }

    public String getLdapVersion() {
        return ldapVersion;
    }

    public String getStartupTime() {
        return startupTime;
    }

    public String getUptimeFormatted() {
        return uptimeFormatted;
    }

    public String getOsInfo() {
        return osInfo;
    }

    public String getHostname() {
        return hostname;
    }

    public String getInstallPath() {
        return installPath;
    }

    public Map<String, String> getDbPaths() {
        return dbPaths;
    }

    public String getJavaVersion() {
        return javaVersion;
    }

    public String getJavaHome() {
        return javaHome;
    }

    public String getSuffix() {
        return suffix;
    }

    public int getEntryCount() {
        return entryCount;
    }

    public int getCurrentConnections() {
        return currentConnections;
    }

    public int getMaxConnections() {
        return maxConnections;
    }

    public int getTotalConnections() {
        return totalConnections;
    }

    public int getPendingRequests() {
        return pendingRequests;
    }

    public int getMaxPendingRequests() {
        return maxPendingRequests;
    }

    public int getRejectedRequests() {
        return rejectedRequests;
    }

    public Map<String, Integer> getOperationCounts() {
        return operationCounts;
    }

    public Map<String, Double> getOperationResponseTimes() {
        return operationResponseTimes;
    }

    public String getReplicationStatus() {
        return replicationStatus;
    }
}

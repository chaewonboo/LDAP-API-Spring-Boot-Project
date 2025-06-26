package com.dsmentoring.ldapapi.service.monitor;

import com.dsmentoring.ldapapi.dto.monitor.LdapServerStatusResponse;
import com.unboundid.ldap.sdk.*;
import com.unboundid.ldap.sdk.unboundidds.monitors.MonitorEntry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.util.*;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.ZoneId;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;

@Service
public class LdapServerStatusService {
        @Autowired
        private LDAPConnection ldapConnection;

        @Value("${ldap.host}")
        private String ldapHost;

        @Value("${ldap.port}")
        private int ldapPort;

        @Value("${ldap.directory}")
        private String ldapPath;

        @Value("${ldap.base-dn}")
        private String baseDN;

        public LdapServerStatusResponse getLdapServerStatus() throws LDAPException {
                RootDSE rootDSE = ldapConnection.getRootDSE();

                // Monitor 정보 검색
                SearchResult searchResult = ldapConnection.search("cn=monitor", SearchScope.SUB, "(objectClass=*)");
                Map<String, String> attrs = new HashMap<>();
                for (SearchResultEntry e : searchResult.getSearchEntries()) {
                        for (Attribute attr : e.getAttributes()) {
                                attrs.put(attr.getName(), attr.getValue());
                        }
                }

                // LDAP 기본 정보
                // LDAP 버전 정보
                String vendor = rootDSE.getVendorName() + " " + rootDSE.getVendorVersion();
                List<String> namingContexts = Arrays.asList(rootDSE.getNamingContextDNs());

                // LDAP 실행 상태
                String ldapStatus = ldapConnection.isConnected() ? "ENABLE" : "DISABLE";

                // LDAP 시작 시간
                String rawStartTime = attrs.getOrDefault("startTime", "N/A");

                // LDAP 시작 시간 및 현재 시간과 차이 계산식
                ZonedDateTime startDateTime;
                String formattedStartupTime = "N/A";
                String formattedUptime = "N/A";
                try {
                        DateTimeFormatter ldapFormat = DateTimeFormatter.ofPattern("yyyyMMddHHmmssX");
                        startDateTime = ZonedDateTime.parse(rawStartTime, ldapFormat.withZone(ZoneId.of("UTC")));

                        formattedStartupTime = startDateTime.withZoneSameInstant(ZoneId.of("Asia/Seoul"))
                                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

                        Duration uptime = Duration.between(startDateTime, ZonedDateTime.now(ZoneId.of("Asia/Seoul")));
                        formattedUptime = formatUptime(uptime.getSeconds());
                } catch (Exception e) {
                        // 실패시 그대로 N/A
                }

                // 시스템 정보 수집
                // OS 정보
                String osInfo = getOSInfo();
                // Host 이름 정보
                String hostname = getHostName();

                // Java 버전
                String javaVersion = System.getProperty("java.version");
                // Java 설치 경로
                String javaHome = System.getProperty("java.home");

                // suffix (RDN) 추적
                String suffix = namingContexts.stream()
                                .filter(dn -> dn.toLowerCase().contains(baseDN))
                                .findFirst()
                                .orElse(namingContexts.get(0)); // 기본 fallback

                // entry Count 계산
                int entryCount = 0;
                try {
                        SearchResult countResult = ldapConnection.search(suffix, SearchScope.SUB, "(objectClass=*)",
                                        "dn");
                        entryCount = countResult.getEntryCount();
                } catch (LDAPSearchException e) {
                        entryCount = 0;
                }

                // 현재 / 최대 / 총 연결 수
                int currentConnections = getInt(attrs, "currentConnections");
                int maxConnections = getInt(attrs, "maxConnections");
                int totalConnections = getInt(attrs, "totalConnections");

                // 현재 / 최대 / 거부 작업 대기 요청 수
                // Work Que Entry Pending, maxPending, Rejected Request 계산
                int pendingRequests = 0;
                int maxPendingRequests = 0;
                int rejectedRequests = 0;

                try {
                        Entry workQueueEntry = ldapConnection.getEntry("cn=Work Queue,cn=monitor");
                        if (workQueueEntry != null) {
                                pendingRequests = getInt(workQueueEntry, "ds-pending-ops");
                                maxPendingRequests = getInt(workQueueEntry, "ds-max-pending-ops");
                                rejectedRequests = getInt(workQueueEntry, "ds-rejected-ops");
                        }
                } catch (Exception e) {
                        // 무시하고 기본값 유지
                }

                String statsDn = String.format("cn=LDAP Connection Handler 0.0.0.0 port %d Statistics,cn=monitor",
                                ldapPort);
                // String statsDn = String.format("cn=LDAP Connection Handler %s port %d
                // Statistics,cn=monitor", ldapHost, ldapPort);
                Entry statisticsEntry = ldapConnection.getEntry(statsDn);
                Map<String, String> opAttrs = new HashMap<>();
                if (statisticsEntry != null) {
                        for (Attribute attr : statisticsEntry.getAttributes()) {
                                opAttrs.put(attr.getName(), attr.getValue());
                        }
                }

                // Operation Count
                Map<String, Integer> opCounts = new LinkedHashMap<>();
                opCounts.put("Add", getInt(opAttrs, "ds-mon-add-operations-total-count"));
                opCounts.put("Bind", getInt(opAttrs, "ds-mon-bind-operations-total-count"));
                opCounts.put("Compare", getInt(opAttrs, "ds-mon-compare-operations-total-count"));
                opCounts.put("Delete", getInt(opAttrs, "ds-mon-delete-operations-total-count"));
                opCounts.put("Modify", getInt(opAttrs, "ds-mon-mod-operations-total-count"));
                opCounts.put("Modify DN", getInt(opAttrs, "ds-mon-moddn-operations-total-count"));
                opCounts.put("Search", getInt(opAttrs, "ds-mon-search-operations-total-count"));
                int allOps = opCounts.values().stream().mapToInt(i -> i).sum();
                opCounts.put("All", allOps);

                // 평균 응답 시간
                Map<String, Double> avgTimes = new LinkedHashMap<>();

                avgTimes.put("Add", safeDivide(
                                getDouble(opAttrs, "ds-mon-resident-time-add-operations-total-time"),
                                opCounts.get("Add")));
                avgTimes.put("Bind", safeDivide(
                                getDouble(opAttrs, "ds-mon-resident-time-bind-operations-total-time"),
                                opCounts.get("Bind")));
                avgTimes.put("Compare", safeDivide(
                                getDouble(opAttrs, "ds-mon-resident-time-compare-operations-total-time"),
                                opCounts.get("Compare")));
                avgTimes.put("Delete", safeDivide(
                                getDouble(opAttrs, "ds-mon-resident-time-delete-operations-total-time"),
                                opCounts.get("Delete")));
                avgTimes.put("Modify", safeDivide(
                                getDouble(opAttrs, "ds-mon-resident-time-mod-operations-total-time"),
                                opCounts.get("Modify")));
                avgTimes.put("Modify DN", safeDivide(
                                getDouble(opAttrs, "ds-mon-resident-time-moddn-operations-total-time"),
                                opCounts.get("Modify DN")));
                avgTimes.put("Search", safeDivide(
                                getDouble(opAttrs, "ds-mon-resident-time-search-operations-total-time"),
                                opCounts.get("Search")));

                // All 평균은 전체 시간 합 ÷ 전체 건수로 계산
                double totalTimeSum = getDouble(opAttrs, "ds-mon-resident-time-add-operations-total-time") +
                                getDouble(opAttrs, "ds-mon-resident-time-bind-operations-total-time") +
                                getDouble(opAttrs, "ds-mon-resident-time-compare-operations-total-time") +
                                getDouble(opAttrs, "ds-mon-resident-time-delete-operations-total-time") +
                                getDouble(opAttrs, "ds-mon-resident-time-mod-operations-total-time") +
                                getDouble(opAttrs, "ds-mon-resident-time-moddn-operations-total-time") +
                                getDouble(opAttrs, "ds-mon-resident-time-search-operations-total-time");

                avgTimes.put("All", safeDivide(totalTimeSum, opCounts.get("All")));

                String replicationStatus = "DISABLE";
                try {
                        for (SearchResultEntry entry : searchResult.getSearchEntries()) {
                                if (entry.getDN().toLowerCase().contains("replication")) {
                                        for (Attribute attr : entry.getAttributes()) {
                                                if (attr.getName().equalsIgnoreCase("ds-server-id") || attr.getName()
                                                                .equalsIgnoreCase("replication-server-id")) {
                                                        replicationStatus = "ENABLE";
                                                        break;
                                                }
                                        }
                                }
                        }
                } catch (Exception ignored) {
                }

                return new LdapServerStatusResponse(
                                // 서버 정보
                                ldapStatus, // 안됨
                                ldapHost,
                                ldapPort,
                                vendor,
                                formattedStartupTime,
                                formattedUptime,
                                osInfo,
                                hostname,
                                ldapPath,
                                Map.of("userDSM", ldapPath + "/db", "userRoot", ldapPath + "/db"),
                                javaVersion,
                                javaHome,
                                // 모니터 정보
                                suffix,
                                entryCount,
                                currentConnections,
                                maxConnections,
                                totalConnections,
                                pendingRequests,
                                maxPendingRequests,
                                rejectedRequests,
                                // Operation Processing Time
                                opCounts,
                                avgTimes,
                                // Replication 정보
                                replicationStatus);
        }

        private String formatUptime(long seconds) {
                long d = seconds / 86400;
                long h = (seconds % 86400) / 3600;
                long m = (seconds % 3600) / 60;
                long s = seconds % 60;
                return String.format("%d일 %d시간 %d분 %d초", d, h, m, s);
        }

        private String getHostName() {
                try {
                        return InetAddress.getLocalHost().getHostName();
                } catch (Exception e) {
                        return "Unknown";
                }
        }

        private String getOSInfo() {
                try {
                        Process proc = Runtime.getRuntime().exec("uname -srvmo");
                        BufferedReader reader = new BufferedReader(new InputStreamReader(proc.getInputStream()));
                        return reader.readLine();
                } catch (Exception e) {
                        return System.getProperty("os.name");
                }
        }

        private int getInt(Entry entry, String attrName) {
                try {
                        String val = entry.getAttributeValue(attrName);
                        return val != null ? Integer.parseInt(val) : 0;
                } catch (Exception e) {
                        return 0;
                }
        }

        private int getInt(Map<String, String> map, String key) {
                try {
                        return map.containsKey(key) ? Integer.parseInt(map.get(key)) : 0;
                } catch (Exception e) {
                        return 0;
                }
        }

        private double getDouble(Map<String, String> map, String key) {
                try {
                        return map.containsKey(key) ? Double.parseDouble(map.get(key)) : 0.0;
                } catch (Exception e) {
                        return 0.0;
                }
        }

        private double safeDivide(double numerator, int denominator) {
                if (denominator == 0)
                        return 0.0;
                double result = numerator / denominator;
                return Double.parseDouble(String.format("%.3f", result));
        }
}

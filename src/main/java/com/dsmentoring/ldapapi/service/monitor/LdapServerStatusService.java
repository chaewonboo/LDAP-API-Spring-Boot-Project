package com.dsmentoring.ldapapi.service.monitor;

import com.dsmentoring.ldapapi.dto.monitor.LdapServerStatusResponse;
import com.unboundid.ldap.sdk.*;
import com.unboundid.ldap.sdk.unboundidds.monitors.MonitorEntry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.time.Duration;
import java.time.Instant;
import java.util.*;

import org.springframework.beans.factory.annotation.Value;

@Service
public class LdapServerStatusService {
        @Autowired
        private LDAPConnection ldapConnection;

        @Value("${ldap.host}")
        private String ldapHost;

        @Value("${ldap.port}")
        private int ldapPort;

        public LdapServerStatusResponse getLdapServerStatus() throws LDAPException {
                RootDSE rootDSE = ldapConnection.getRootDSE();

                // Monitor 정보 검색
                SearchResult searchResult = ldapConnection.search("cn=monitor", SearchScope.SUB, "(objectClass=*)");
                if (searchResult.getEntryCount() == 0) {
                        throw new LDAPException(ResultCode.NO_SUCH_OBJECT, "LDAP 모니터링 정보를 찾을 수 없습니다.");
                }
                Entry entry = searchResult.getSearchEntries().get(0);
                MonitorEntry monitorEntry = MonitorEntry.decode(entry);
                Map<String, String> attrs = new HashMap<>();
                monitorEntry.getMonitorAttributes().forEach((k, v) -> attrs.put(k, v.getStringValue()));

                // LDAP 기본 정보
                String vendor = rootDSE.getVendorName() + " " + rootDSE.getVendorVersion();
                List<String> namingContexts = Arrays.asList(rootDSE.getNamingContextDNs());

                // LDAP 실행 상태
                String ldapStatus = attrs.getOrDefault("serverRunningStatus", "DISABLE");

                // LDAP 기동 시간
                long uptimeSeconds = attrs.containsKey("serverUptime") ? Long.parseLong(attrs.get("serverUptime")) : 0;
                String formattedUptime = formatUptime(uptimeSeconds);

                // LDAP 기동 시작 시간 계산
                Instant bootTime = Instant.now().minus(Duration.ofSeconds(uptimeSeconds));
                String formattedBootTime = bootTime.toString().replace("T", " ").substring(0, 19);

                // 시스템 정보 수집
                String hostname = getHostName();
                String osInfo = getOSInfo();
                String javaVersion = System.getProperty("java.version");
                String javaHome = System.getProperty("java.home");

                // Operation Count
                Map<String, Integer> opCounts = new LinkedHashMap<>();
                opCounts.put("Add", getInt(attrs, "addOperations"));
                opCounts.put("Bind", getInt(attrs, "bindOperations"));
                opCounts.put("Compare", getInt(attrs, "compareOperations"));
                opCounts.put("Delete", getInt(attrs, "deleteOperations"));
                opCounts.put("Modify", getInt(attrs, "modifyOperations"));
                opCounts.put("Modify DN", getInt(attrs, "modifyDNOperations"));
                opCounts.put("Search", getInt(attrs, "searchOperations"));
                int allOps = opCounts.values().stream().mapToInt(i -> i).sum();
                opCounts.put("All", allOps);

                // 평균 응답 시간
                Map<String, Double> avgTimes = new LinkedHashMap<>();
                avgTimes.put("Add", getDouble(attrs, "addAverageTime"));
                avgTimes.put("Bind", getDouble(attrs, "bindAverageTime"));
                avgTimes.put("Compare", getDouble(attrs, "compareAverageTime"));
                avgTimes.put("Delete", getDouble(attrs, "deleteAverageTime"));
                avgTimes.put("Modify", getDouble(attrs, "modifyAverageTime"));
                avgTimes.put("Modify DN", getDouble(attrs, "modifyDNAverageTime"));
                avgTimes.put("Search", getDouble(attrs, "searchAverageTime"));
                avgTimes.put("All", getDouble(attrs, "overallAverageResponseTime"));

                return new LdapServerStatusResponse(
                                ldapStatus,
                                ldapHost, // @Value 주입으로 수정
                                ldapPort, // @Value 주입으로 수정
                                vendor,
                                formattedBootTime,
                                formattedUptime,
                                osInfo,
                                hostname,
                                "/opt/wbchae/ChakanLDAP",
                                Map.of("userDSM", "/opt/wbchae/ChakanLDAP/db", "userRoot", "/opt/wbchae/ChakanLDAP/db"),
                                javaVersion,
                                javaHome,
                                namingContexts.get(0),
                                getInt(attrs, "entriesReturned"),
                                getInt(attrs, "currentConnections"),
                                getInt(attrs, "maxConnections"),
                                getInt(attrs, "totalConnections"),
                                0, 0, 0,
                                opCounts,
                                avgTimes,
                                "DISABLE");
        }

        private String formatUptime(long seconds) {
                long d = seconds / 86400;
                long h = (seconds % 86400) / 3600;
                long m = (seconds % 3600) / 60;
                long s = seconds % 60;
                return String.format("%d일 %d시간 %d분 %d초", d, h, m, s);
        }

        private String getHostIP() {
                try {
                        return InetAddress.getLocalHost().getHostAddress();
                } catch (Exception e) {
                        return "Unknown";
                }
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
}

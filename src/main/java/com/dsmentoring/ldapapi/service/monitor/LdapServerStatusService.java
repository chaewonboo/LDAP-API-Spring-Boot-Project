package com.dsmentoring.ldapapi.service.monitor;

import com.dsmentoring.ldapapi.dto.monitor.LdapServerStatusResponse;
import com.unboundid.ldap.sdk.*;
import com.unboundid.ldap.sdk.unboundidds.monitors.MonitorEntry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.Arrays;
import java.util.stream.Collectors;
import java.util.Collections;

import java.util.HashMap;
import java.util.Map;

@Service
public class LdapServerStatusService {
    @Autowired
    private LDAPConnection ldapConnection;

    public LdapServerStatusResponse getLdapServerStatus() throws LDAPException {
        RootDSE rootDSE = ldapConnection.getRootDSE();

        // Monitor 정보 검색용 코드
        String baseDN = "cn=monitor";
        SearchRequest searchRequest = new SearchRequest(baseDN, SearchScope.SUB, "(objectClass=*)");
        SearchResult searchResult = ldapConnection.search(searchRequest);

        if (searchResult.getEntryCount() == 0) {
            throw new LDAPException(ResultCode.NO_SUCH_OBJECT, "LDAP 모니터링 정보를 찾을 수 없습니다.");
        }

        Entry entry = searchResult.getSearchEntries().get(0);
        MonitorEntry monitorEntry = MonitorEntry.decode(entry);

        Map<String, String> monitorAttributes = new HashMap<>();
        monitorEntry.getMonitorAttributes().forEach((key, value) -> monitorAttributes.put(key, value.getStringValue()));

        // ./status와 ldap3 라이브러리에서 얻을 수 있던 정보를 SpringBoot에 추가
        String serverRunningStatus = monitorAttributes.getOrDefault("serverRunningStatus", "Unknown");
        int openSockets = monitorAttributes.containsKey("openSockets") ? Integer.parseInt(monitorAttributes.get("openSockets")) : 0;
        long bytesTransmitted = monitorAttributes.containsKey("bytesTransmitted") ? Long.parseLong(monitorAttributes.get("bytesTransmitted")) : 0;
        long bytesReceived = monitorAttributes.containsKey("bytesReceived") ? Long.parseLong(monitorAttributes.get("bytesReceived")) : 0;
        int messagesTransmitted = monitorAttributes.containsKey("messagesTransmitted") ? Integer.parseInt(monitorAttributes.get("messagesTransmitted")) : 0;
        int messagesReceived = monitorAttributes.containsKey("messagesReceived") ? Integer.parseInt(monitorAttributes.get("messagesReceived")) : 0;
        long serverUptimeSeconds = monitorAttributes.containsKey("serverUptime") ? Long.parseLong(monitorAttributes.get("serverUptime")) : 0;

        Map<String, Integer> operationCounts = new HashMap<>();
        operationCounts.put("Search", monitorAttributes.containsKey("searchOperations")
                ? Integer.parseInt(monitorAttributes.get("searchOperations"))
                : 0);
        operationCounts.put("Bind", monitorAttributes.containsKey("bindOperations")
                ? Integer.parseInt(monitorAttributes.get("bindOperations"))
                : 0);
        operationCounts.put("Modify", monitorAttributes.containsKey("modifyOperations")
                ? Integer.parseInt(monitorAttributes.get("modifyOperations"))
                : 0);
        operationCounts.put("Add", monitorAttributes.containsKey("addOperations")
                ? Integer.parseInt(monitorAttributes.get("addOperations"))
                : 0);
        operationCounts.put("Delete", monitorAttributes.containsKey("deleteOperations")
                ? Integer.parseInt(monitorAttributes.get("deleteOperations"))
                : 0);

        return new LdapServerStatusResponse(
                rootDSE.getVendorName(),
                rootDSE.getVendorVersion(),
                Arrays.stream(rootDSE.getSupportedLDAPVersions())
                        .boxed()
                        .collect(Collectors.toList()),
                Arrays.asList(rootDSE.getNamingContextDNs()),
                Arrays.asList(rootDSE.getSupportedAuthPasswordSchemeNames()),
                Arrays.asList(rootDSE.getSupportedControlOIDs()),
                Arrays.asList(rootDSE.getSupportedExtendedOperationOIDs()),
                Arrays.asList(rootDSE.getSupportedFeatureOIDs()),
                Arrays.asList(rootDSE.getSupportedSASLMechanismNames()),
                rootDSE.getChangelogDN(),
                rootDSE.getFirstChangeNumber(),
                rootDSE.getLastChangeNumber(),
                rootDSE.getLastPurgedChangeNumber(),
                rootDSE.getAltServerURIs() != null ?
                        Arrays.asList(rootDSE.getAltServerURIs()) :
                        Collections.emptyList(),
                rootDSE.getSubschemaSubentryDN(),
                monitorEntry.getDN(),
                monitorEntry.getMonitorClass(),
                monitorEntry.getMonitorName(),
                monitorEntry.getMonitorDisplayName(),
                monitorEntry.getMonitorDescription(),
                monitorAttributes,
                serverRunningStatus,  // 실행 상태
                openSockets,  // 열린 소켓 수
                bytesTransmitted,  // 전송된 바이트
                bytesReceived,  // 수신된 바이트
                messagesTransmitted,  // 전송된 메시지 수
                messagesReceived,  // 수신된 메시지 수
                serverUptimeSeconds,  // 서버 업타임 (초)
                operationCounts  // 연산 횟수 정보
        );
    }
}

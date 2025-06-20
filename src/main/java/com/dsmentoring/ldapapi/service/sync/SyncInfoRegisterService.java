package com.dsmentoring.ldapapi.service.sync;

import com.dsmentoring.ldapapi.dto.entry.LdapAddEntryRequest;
import com.dsmentoring.ldapapi.dto.sync.SyncInfoRegisterRequest;
import com.dsmentoring.ldapapi.service.entry.LdapAddEntryService;
import com.unboundid.ldap.sdk.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class SyncInfoRegisterService {

    @Autowired
    private LdapAddEntryService ldapAddEntryService;

    @Autowired
    private LDAPConnection ldapConnection;

    public String registerSyncEntry(SyncInfoRegisterRequest request) throws Exception {
        // 1. 상위 OU 생성, 뒤에 o=dsmentoring 도 자동 입력하도록 수정
        String configParentDn = "ou=syncConfigs,o=dsmentoring";
        // String mappingParentDn = "ou=syncMapping,o=dsmentoring";

        createOuIfNotExists(configParentDn, "syncConfigs");
        // createOuIfNotExists(mappingParentDn, "syncMapping");

        // 2. 동기화 설정 Entry 등록
        // "systemName=정부디렉토리,ou=syncConfigs,o=dsmentoring" 생성
        String mainDn = "systemName=" + request.getSystemName() + "," + configParentDn;
        LdapAddEntryRequest entryRequest = new LdapAddEntryRequest();
        entryRequest.setDistinguishedName(mainDn);
        entryRequest.setObjectClassInput(List.of("top", "organizationalUnit", "syncSystem"));

        Map<String, List<String>> ouAttributes = new HashMap<>();
        ouAttributes.put("ou", List.of(request.getSystemName())); // 또는 다른 구분용 값
        ouAttributes.put("objectClass", List.of("top", "organizationalUnit", "syncSystem")); // 중복으로 들어가도 문제 없음
        entryRequest.setAttributeValue(ouAttributes); // null 방지
        // 아니야 objectClass에 systemName=이 들어가야해

        String resultMain = ldapAddEntryService.addLdapEntry(entryRequest);
        // 여기까지 하면 "systemName=정부디렉토리,ou=syncConfigs,o=dsmentoring" 생성됨

        // 3. 매핑 정보 Entry 등록 → systemMapping=정부디렉토리,ou=syncMapping,o=dsmentoring

        String mappingDn = "system=싱크정보" + "," + mainDn;
        LdapAddEntryRequest systemRequest = new LdapAddEntryRequest();
        systemRequest.setDistinguishedName(mappingDn);
        systemRequest.setObjectClassInput(List.of("top", "syncConfig"));

        Map<String, List<String>> attributes = new HashMap<>();
        String now = LocalDateTime.now().toString();
        attributes.put("systemName", List.of(request.getSystemName()));
        attributes.put("dbType", List.of(request.getDbType()));
        attributes.put("cron", List.of(request.getCron()));
        attributes.put("isActive", List.of(request.getIsActive().toString()));
        attributes.put("createdAt", List.of(now));
        attributes.put("updatedAt", List.of(now));
        if ("ldap".equalsIgnoreCase(request.getDbType())) {
            if (request.getTargetBaseDn() == null || request.getTargetBaseDn().isBlank()) {
                throw new IllegalArgumentException("LDAP 동기화는 targetBaseDn이 필요합니다.");
            }
            attributes.put("targetBaseDn", List.of(request.getTargetBaseDn()));
            attributes.put("dbHost", List.of(request.getDbHost()));
            attributes.put("dbPort", List.of(request.getDbPort()));
            attributes.put("dbUser", List.of(request.getDbUser()));
            attributes.put("dbPassword", List.of(request.getDbPassword()));
        } else {
            if (request.getDbVersion() != null) {
                attributes.put("dbVersion", List.of(request.getDbVersion()));
            }
            attributes.put("dbHost", List.of(request.getDbHost()));
            attributes.put("dbPort", List.of(request.getDbPort()));
            attributes.put("dbName", List.of(request.getDbName()));
            attributes.put("dbUser", List.of(request.getDbUser()));
            attributes.put("dbPassword", List.of(request.getDbPassword()));
            attributes.put("dbDriver", List.of(request.getDbDriver()));
        }

        systemRequest.setAttributeValue(attributes);
        String resultSystem = ldapAddEntryService.addLdapEntry(systemRequest);
        return resultMain + "\n" + resultSystem;
    }

    // 부모 DN이 존재하는지 확인
    private boolean isDnExists(String dn) {
        try {
            return ldapConnection.getEntry(dn) != null;
        } catch (LDAPException e) {
            return false;
        }
    }

    // 부모 DN 생성
    private void createOuIfNotExists(String dn, String ouName) throws LDAPException {
        if (!isDnExists(dn)) {
            // "ou=syncConfigs,o=dsmentoring" 이게 존재 하지 않으면 생성
            List<Attribute> attributes = new ArrayList<>();
            // 기존 ouName에 syncConfigs, syncMapping 이 들어갔음
            attributes.add(new Attribute("objectClass", "organizationalUnit"));
            attributes.add(new Attribute("ou", ouName));

            AddRequest addRequest = new AddRequest(dn, attributes);
            ldapConnection.add(addRequest);

            System.out.println("OU 생성 완료: " + dn);
        }
    }
}

package com.dsmentoring.ldapapi.service.sync;

import com.dsmentoring.ldapapi.dto.entry.LdapAddEntryRequest;
import com.dsmentoring.ldapapi.dto.sync.SyncRegisterRequest;
import com.dsmentoring.ldapapi.service.entry.LdapAddEntryService;
import com.unboundid.ldap.sdk.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class SyncRegisterService {

    @Autowired
    private LdapAddEntryService ldapAddEntryService;

    @Autowired
    private LDAPConnection ldapConnection;

    public String registerSyncEntry(SyncRegisterRequest request) throws Exception {
        // 1. 상위 OU 생성, 뒤에 o=dsmentoring 도 자동 입력하도록 수정
        String configParentDn = "ou=syncConfigs,o=dsmentoring";
        String mappingParentDn = "ou=syncMapping,o=dsmentoring";

        createOuIfNotExists(configParentDn, "syncConfigs");
        createOuIfNotExists(mappingParentDn, "syncMapping");

        // 2. 동기화 설정 Entry 등록
        // "systemName=정부디렉토리,ou=syncConfigs,o=dsmentoring" 생성
        String mainDn = "systemName=" + request.getSystemName() + "," + configParentDn;
        LdapAddEntryRequest entryRequest = new LdapAddEntryRequest();
        entryRequest.setDistinguishedName(mainDn);
        entryRequest.setObjectClassInput(List.of("top"));
        // 여기까지 하면 "systemName=정부디렉토리,ou=syncConfigs,o=dsmentoring" 생성됨

        Map<String, List<String>> attributes = new HashMap<>();
        attributes.put("systemName", List.of(request.getSystemName()));
        attributes.put("dbType", List.of(request.getDbType()));
        attributes.put("cron", List.of(request.getCron()));
        attributes.put("isActive", List.of(request.getIsActive().toString()));
        if (request.getDbVersion() != null) {
            attributes.put("dbVersion", List.of(request.getDbVersion()));
        }
        attributes.put("dbHost", List.of(request.getDbHost()));
        attributes.put("dbPort", List.of(request.getDbPort()));
        attributes.put("dbName", List.of(request.getDbName()));
        attributes.put("dbUser", List.of(request.getDbUser()));
        attributes.put("dbPassword", List.of(request.getDbPassword()));
        attributes.put("dbDriver", List.of(request.getDbDriver()));

        String now = LocalDateTime.now().toString();
        attributes.put("createdAt", List.of(now));
        attributes.put("updatedAt", List.of(now));
        entryRequest.setAttributeValue(attributes);
        String resultMain = ldapAddEntryService.addLdapEntry(entryRequest);
        System.out.println("나 여기 못 들어왔어요!!!!!!!!!!!!!!!!!!!");
        // 3. 매핑 정보 Entry 등록 → systemMapping=정부디렉토리,ou=syncMapping,o=dsmentoring
        if (request.getMappingAttributes() != null && !request.getMappingAttributes().isEmpty()) {
            System.out.println("나 여기 들어왔어요!!!!!!!!!!!!!!!!!!!");
            String mappingDn = "systemMapping=" + request.getSystemName() + "," + mappingParentDn;
            LdapAddEntryRequest mappingRequest = new LdapAddEntryRequest();
            mappingRequest.setDistinguishedName(mappingDn);
            mappingRequest.setObjectClassInput(List.of("top", "syncMapping"));

            Map<String, List<String>> mappingAttrs = new HashMap<>();
            for (Map.Entry<String, String> map : request.getMappingAttributes().entrySet()) {
                mappingAttrs.put(map.getKey(), List.of(map.getValue()));
            }
            mappingAttrs.put("createdAt", List.of(now));
            mappingAttrs.put("updatedAt", List.of(now));
            mappingRequest.setAttributeValue(mappingAttrs);

            String resultMapping = ldapAddEntryService.addLdapEntry(mappingRequest);
            return resultMain + "\n" + resultMapping;
        }

        return resultMain;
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

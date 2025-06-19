package com.dsmentoring.ldapapi.service.sync;

import com.dsmentoring.ldapapi.dto.attribute.LdapDeleteAttributeAllRequest;
import com.dsmentoring.ldapapi.dto.attribute.LdapReplaceAttributeRequest;
import com.dsmentoring.ldapapi.dto.sync.SyncInitializeRequest;
import com.dsmentoring.ldapapi.service.attribute.LdapDeleteAttributeAllService;
import com.dsmentoring.ldapapi.service.attribute.LdapReplaceAttributeService;
import com.dsmentoring.ldapapi.service.entry.LdapSearchEntryService;
import com.dsmentoring.ldapapi.dto.entry.LdapSearchEntryRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class SyncInitializeService {

    private static final Set<String> REQUIRED_ATTRIBUTES = Set.of(
            "cron", "dbType", "objectClass", "systemName", "system");

    @Autowired
    private LdapSearchEntryService ldapSearchEntryService;

    @Autowired
    private LdapDeleteAttributeAllService deleteService;

    @Autowired
    private LdapReplaceAttributeService replaceService;

    public String initializeSyncEntry(String dn) throws Exception {
        // 1. 기존 속성 조회
        LdapSearchEntryRequest searchRequest = new LdapSearchEntryRequest();
        searchRequest.setSearchBase(dn);
        searchRequest.setSearchFilter("(objectClass=*)");
        searchRequest.setAttributesInput(List.of("*"));

        List<Map<String, Object>> results = ldapSearchEntryService.searchLdapEntries(searchRequest);
        if (results.isEmpty()) {
            throw new IllegalArgumentException("해당 DN의 엔트리를 찾을 수 없습니다: " + dn);
        }

        Map<String, Object> attrs = (Map<String, Object>) results.get(0).get("attributes");

        // 2. 삭제할 속성만 추출
        List<String> toDelete = new ArrayList<>();
        for (String key : attrs.keySet()) {
            if (!REQUIRED_ATTRIBUTES.contains(key)) {
                toDelete.add(key);
            }
        }

        // 3. 삭제 요청
        if (!toDelete.isEmpty()) {
            LdapDeleteAttributeAllRequest deleteRequest = new LdapDeleteAttributeAllRequest();
            deleteRequest.setDn(dn);
            deleteRequest.setAttributes(toDelete);
            deleteService.deleteAttributesFromEntry(deleteRequest);
        }

        // 4. 필수 속성 기본값으로 대체
        List<Map<String, String>> defaultAttributes = List.of(
                Map.of("cron", "시간정보 없음"),
                Map.of("dbType", "DB정보 없음"),
                Map.of("system", "싱크정보"));

        LdapReplaceAttributeRequest replaceRequest = new LdapReplaceAttributeRequest();
        replaceRequest.setDn(dn);
        replaceRequest.setAttributes(defaultAttributes);
        replaceService.replaceAttributesInEntry(replaceRequest);

        return "초기화 완료! 삭제된 속성 수: " + toDelete.size();
    }
}

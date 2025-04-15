package com.dsmentoring.ldapapi.service.sync;

import com.dsmentoring.ldapapi.dto.entry.LdapAddEntryRequest;
import com.dsmentoring.ldapapi.dto.sync.SyncMapRegisterRequest;
import com.dsmentoring.ldapapi.service.entry.LdapAddEntryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class SyncMapRegisterService {

    @Autowired
    private LdapAddEntryService ldapAddEntryService;

    public String registerSyncMap(SyncMapRegisterRequest request) throws Exception {
        String parentDn = "systemName=" + request.getSystemName() + ",ou=syncConfigs,o=dsmentoring";
        String entryDn = request.getMapType() + "=매핑정보," + parentDn;

        // ✅ mapType에 따라 objectClass 매핑
        String objectClass;
        switch (request.getMapType()) {
            case "userMap" -> objectClass = "syncUserMapObject";
            case "orgMap" -> objectClass = "syncOrgMapObject";
            default -> throw new IllegalArgumentException("알 수 없는 mapType: " + request.getMapType());
        }

        LdapAddEntryRequest entryRequest = new LdapAddEntryRequest();
        entryRequest.setDistinguishedName(entryDn);
        entryRequest.setObjectClassInput(List.of("top", objectClass)); // ✅ 수정된 objectClass

        Map<String, List<String>> attributes = new HashMap<>();
        for (Map.Entry<String, String> map : request.getMappingAttributes().entrySet()) {
            attributes.put(map.getKey(), List.of(map.getValue()));
        }

        String now = LocalDateTime.now().toString();
        attributes.put("createdAt", List.of(now));
        attributes.put("updatedAt", List.of(now));

        // ✅ RDN에 사용된 attribute도 반드시 포함 (예: userMap=매핑정보)
        attributes.put(request.getMapType(), List.of("매핑정보"));
        attributes.put("systemName", List.of(request.getSystemName()));

        entryRequest.setAttributeValue(attributes);

        return ldapAddEntryService.addLdapEntry(entryRequest);
    }
}

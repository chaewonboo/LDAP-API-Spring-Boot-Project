package com.dsmentoring.ldapapi.service.sync;

import com.dsmentoring.ldapapi.dto.entry.LdapSearchEntryRequest;
import com.dsmentoring.ldapapi.service.entry.LdapSearchEntryService;
import com.unboundid.ldap.sdk.LDAPException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class SyncSearchService {

    @Autowired
    private LdapSearchEntryService ldapSearchEntryService;

    public List<Map<String, Object>> searchAllSyncEntries() throws LDAPException {
        LdapSearchEntryRequest request = new LdapSearchEntryRequest();
        request.setSearchBase("ou=syncConfigs,o=dsmentoring");
        request.setSearchFilter("(objectClass=syncConfig)");

        // ✅ DB 연결 정보도 포함하여 검색하도록 수정
        request.setAttributesInput(List.of(
                "systemName", "dbType", "dbVersion", "cron", "isActive",
                "createdAt", "updatedAt", // 기존 필드
                "dbHost", "dbPort", "dbName", "dbUser", "dbPassword", "dbDriver" // 추가된 DB 정보 필드
        ));

        return ldapSearchEntryService.searchLdapEntries(request);
    }
}

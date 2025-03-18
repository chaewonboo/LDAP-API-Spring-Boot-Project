package com.dsmentoring.ldapapi.service.entry;

import com.dsmentoring.ldapapi.dto.entry.LdapSearchEntryRequest;
import com.unboundid.ldap.sdk.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// UnboundID 클라이언트를 사용해 LDAP 서버와 상호작용하는 로직을 구현
@Service
public class LdapSearchEntryService {
    // Spring Bean을 자동으로 주입하는 Annotation
    @Autowired
    private LDAPConnection ldapConnection;

    public List<Map<String, Object>> searchLdapEntries(LdapSearchEntryRequest request) throws LDAPException {
        List<Map<String, Object>> results = new ArrayList<>();

        SearchRequest searchRequest = new SearchRequest(
                request.getSearchBase(),
                // unboundid 내에 자체적으로 있는 Parameter를 SUB값으로 고정
                SearchScope.SUB,
                request.getSearchFilter(),
                request.getAttributesInput().toArray(new String[0])
        );

        SearchResult searchResult = ldapConnection.search(searchRequest);

        // For문 searchResult.getSearchEntries() 반환 타입: Collection<SearchResultEntry>
        for (SearchResultEntry entry : searchResult.getSearchEntries()) {
            Map<String, Object> entryMap = new HashMap<>();
            entryMap.put("dn", entry.getDN());

            Map<String, String> attributesMap = new HashMap<>();
            for (Attribute attribute : entry.getAttributes()) {
                attributesMap.put(attribute.getName(), attribute.getValue());
            }
            entryMap.put("attributes", attributesMap);
            
            // List에 최종값 저장
            results.add(entryMap);
        }

        return results;
    }
}

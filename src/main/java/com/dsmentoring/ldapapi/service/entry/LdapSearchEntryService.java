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

    @Autowired
    private LDAPConnection ldapConnection;

    public List<Map<String, Object>> searchLdapEntries(LdapSearchEntryRequest request) throws LDAPException {
        List<Map<String, Object>> results = new ArrayList<>();

        SearchRequest searchRequest = new SearchRequest(
                request.getSearchBase(),
                SearchScope.SUB,
                request.getSearchFilter(),
                request.getAttributesInput().toArray(new String[0])
        );

        SearchResult searchResult = ldapConnection.search(searchRequest);

        for (SearchResultEntry entry : searchResult.getSearchEntries()) {
            Map<String, Object> entryMap = new HashMap<>();
            entryMap.put("dn", entry.getDN());

            Map<String, Object> attributesMap = new HashMap<>();
            for (Attribute attribute : entry.getAttributes()) {
                String[] values = attribute.getValues();
                if (values.length == 1) {
                    attributesMap.put(attribute.getName(), values[0]);
                } else {
                    attributesMap.put(attribute.getName(), List.of(values));
                }
            }

            entryMap.put("attributes", attributesMap);
            results.add(entryMap);
        }

        return results;
    }
}

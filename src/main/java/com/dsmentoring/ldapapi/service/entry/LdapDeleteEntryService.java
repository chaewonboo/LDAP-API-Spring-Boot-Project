package com.dsmentoring.ldapapi.service.entry;

import com.dsmentoring.ldapapi.dto.entry.LdapDeleteEntryRequest;
import com.unboundid.ldap.sdk.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class LdapDeleteEntryService {

    @Autowired
    private LDAPConnection ldapConnection;

    public String deleteLdapEntry(LdapDeleteEntryRequest request) throws LDAPException {
        String baseDN = request.getDistinguishedName();
        boolean includeSubtree = request.isIncludeSubtree();

        List<String> dnsToDelete = new ArrayList<>();

        if (includeSubtree) {
            // 하위 엔트리 포함 삭제를 위해 서브트리 검색
            SearchRequest searchRequest = new SearchRequest(
                    baseDN,
                    SearchScope.SUB,
                    Filter.createPresenceFilter("objectClass"), // 모든 objectClass 대상
                    "dn");
            SearchResult result = ldapConnection.search(searchRequest);

            // 하위 → 상위 순서로 삭제해야 하므로 역순 정렬
            result.getSearchEntries().stream()
                    .map(SearchResultEntry::getDN)
                    .sorted(Comparator.comparingInt(dn -> -dn.split(",").length)) // 하위 DN 먼저
                    .forEach(dnsToDelete::add);
        } else {
            dnsToDelete.add(baseDN);
        }

        // 실제 삭제
        for (String dn : dnsToDelete) {
            try {
                LDAPResult deleteResult = ldapConnection.delete(new DeleteRequest(dn));
                if (deleteResult.getResultCode() != ResultCode.SUCCESS) {
                    throw new LDAPException(deleteResult);
                }
            } catch (LDAPException e) {
                throw e;
            }
        }

        return "삭제 성공: " + dnsToDelete.size() + "개 엔트리";
    }
}

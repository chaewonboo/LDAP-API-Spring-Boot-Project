package com.dsmentoring.ldapapi.service.sync;

import com.dsmentoring.ldapapi.dto.entry.LdapDeleteEntryRequest;
import com.dsmentoring.ldapapi.dto.sync.SyncDeleteRequest;
import com.dsmentoring.ldapapi.service.entry.LdapDeleteEntryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SyncDeleteService {

    @Autowired
    private LdapDeleteEntryService ldapDeleteEntryService;

    public String deleteSyncEntry(SyncDeleteRequest request) throws Exception {
        // 기존 Entry 삭제 요청 형식으로 변환
        LdapDeleteEntryRequest deleteRequest = new LdapDeleteEntryRequest();
        deleteRequest.setDistinguishedName(request.getDistinguishedName());
        deleteRequest.setIncludeSubtree(request.isIncludeSubtree());

        // LDAP Entry 삭제 서비스 호출
        return ldapDeleteEntryService.deleteLdapEntry(deleteRequest);
    }
}

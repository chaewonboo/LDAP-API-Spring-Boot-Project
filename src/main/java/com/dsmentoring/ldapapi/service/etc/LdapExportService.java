package com.dsmentoring.ldapapi.service.etc;

import com.dsmentoring.ldapapi.dto.etc.LdapExportRequest;
import com.unboundid.ldap.sdk.*;
import com.unboundid.ldif.LDIFWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.List;

@Service
public class LdapExportService {

    @Autowired
    private LDAPConnection ldapConnection;

    public String exportLdapToLDIF(LdapExportRequest request) {
        String baseDN = request.getBaseDN();
        String outputFilePath = request.getOutputFilePath();
        String filter = request.getFilter() != null && !request.getFilter().trim().isEmpty()
                ? request.getFilter()
                : "(objectClass=*)";

        String scopeInput = request.getScope() != null ? request.getScope().toUpperCase() : "BASE";
        SearchScope scope;

        switch (scopeInput) {
            case "SUB":
                scope = SearchScope.SUB;
                break;
            case "ONE":
                scope = SearchScope.ONE;
                break;
            case "BASE":
            default:
                scope = SearchScope.BASE;
                break;
        }

        List<String> attributes = request.getAttributes();

        try {
            File outputFile = new File(outputFilePath);
            try (OutputStream outputStream = new FileOutputStream(outputFile);
                    LDIFWriter ldifWriter = new LDIFWriter(outputStream)) {

                SearchRequest searchRequest;
                if (attributes != null && !attributes.isEmpty()) {
                    String[] attrArray = attributes.toArray(new String[0]);
                    searchRequest = new SearchRequest(baseDN, scope, filter, attrArray);
                } else {
                    // null을 전달하면 모든 속성을 가져옴
                    searchRequest = new SearchRequest(baseDN, scope, filter);
                }

                SearchResult searchResult = ldapConnection.search(searchRequest);
                List<SearchResultEntry> entries = searchResult.getSearchEntries();

                if (entries.isEmpty()) {
                    return "검색된 LDAP 엔트리가 없습니다. (DN: " + baseDN + ")";
                }

                for (SearchResultEntry entry : entries) {
                    ldifWriter.writeEntry(entry);
                }

                ldifWriter.flush();
            }

            return "LDAP 데이터를 LDIF 파일로 내보냈습니다: " + outputFilePath;

        } catch (Exception e) {
            e.printStackTrace();
            return "LDAP 데이터를 내보내는 중 오류 발생: " + e.getMessage();
        }
    }
}

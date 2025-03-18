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

        try {
            // LDIFWriter를 사용해 LDIF 파일로 변환
            File outputFile = new File(outputFilePath);
            try (OutputStream outputStream = new FileOutputStream(outputFile);
                 LDIFWriter ldifWriter = new LDIFWriter(outputStream)) {
                // LDAP 검색 요청
                SearchRequest searchRequest = new SearchRequest(baseDN, SearchScope.SUB, "(objectClass=*)");
                SearchResult searchResult = ldapConnection.search(searchRequest);

                // 검색 결과 개수 로그 출력
                // System.out.println("검색된 LDAP 엔트리 개수: " + searchResult.getEntryCount());

                List<SearchResultEntry> entries = searchResult.getSearchEntries();
                if (entries.isEmpty()) {
                    return "검색된 LDAP 엔트리가 없습니다. (DN: " + baseDN + ")";
                }

                for (SearchResultEntry entry : searchResult.getSearchEntries()) {
                    // Entry 정보를 LDIF 파일에 쓰기
                    ldifWriter.writeEntry(entry);
                }
                // 파일 비어있는 문제 해결을 위해 즉시기록 설정
                ldifWriter.flush();
            }

            return "LDAP 데이터를 LDIF 파일로 내보냈습니다: " + outputFilePath;

        } catch (Exception e) {
            e.printStackTrace();
            return "LDAP 데이터를 내보내는 중 오류 발생: " + e.getMessage();
        }
    }
}

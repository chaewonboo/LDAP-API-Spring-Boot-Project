package com.dsmentoring.ldapapi.service.etc;

import com.dsmentoring.ldapapi.dto.etc.LdapExportRequest;
import com.unboundid.ldap.sdk.*;
import com.unboundid.ldif.LDIFWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.charset.StandardCharsets;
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
        boolean decodeBase64 = request.isDecodeBase64();
        boolean download = request.isDownload();

        if ((outputFilePath == null || outputFilePath.trim().isEmpty()) && !download) {
            return "outputFilePath 또는 download=true 중 하나는 반드시 설정되어야 합니다.";
        }

        try {
            File outputFile = new File(outputFilePath);

            SearchRequest searchRequest;
            if (attributes != null && !attributes.isEmpty()) {
                searchRequest = new SearchRequest(baseDN, scope, filter, attributes.toArray(new String[0]));
            } else {
                searchRequest = new SearchRequest(baseDN, scope, filter);
            }

            SearchResult searchResult = ldapConnection.search(searchRequest);
            List<SearchResultEntry> entries = searchResult.getSearchEntries();

            if (entries.isEmpty()) {
                return "검색된 LDAP 엔트리가 없습니다. (DN: " + baseDN + ")";
            }

            if (download) {
                // 다운로드용 구현 (e.g., 응답 스트림 반환이 필요한 경우 별도 controller에서 처리)
                // 여기선 파일로 저장은 하지 않음
                return "다운로드 모드는 컨트롤러에서 별도로 처리해야 합니다.";
            }

            if (!decodeBase64) {
                // LDIFWriter 사용 (기본 동작: 자동 base64 처리 포함)
                try (OutputStream outputStream = new FileOutputStream(outputFile);
                        LDIFWriter ldifWriter = new LDIFWriter(outputStream)) {
                    for (SearchResultEntry entry : entries) {
                        ldifWriter.writeEntry(entry);
                    }
                    ldifWriter.flush();
                }
            } else {
                // 직접 평문 출력
                try (OutputStreamWriter writer = new OutputStreamWriter(new FileOutputStream(outputFile),
                        StandardCharsets.UTF_8);
                        BufferedWriter bufferedWriter = new BufferedWriter(writer)) {

                    for (SearchResultEntry entry : entries) {
                        bufferedWriter.write("dn: " + entry.getDN());
                        bufferedWriter.newLine();

                        for (Attribute attr : entry.getAttributes()) {
                            for (String value : attr.getValues()) {
                                bufferedWriter.write(attr.getName() + ": " + value);
                                bufferedWriter.newLine();
                            }
                        }

                        bufferedWriter.newLine();
                    }
                    bufferedWriter.flush();
                }
            }

            return "LDAP 데이터를 LDIF 파일로 내보냈습니다: " + outputFilePath;

        } catch (Exception e) {
            e.printStackTrace();
            return "LDAP 데이터를 내보내는 중 오류 발생: " + e.getMessage();
        }
    }

    // 다운로드용 바이트 배열 반환
    public byte[] exportLdifToBytes(LdapExportRequest request) throws Exception {
        String baseDN = request.getBaseDN();
        String filter = (request.getFilter() != null && !request.getFilter().trim().isEmpty())
                ? request.getFilter()
                : "(objectClass=*)";

        String scopeInput = request.getScope() != null ? request.getScope().toUpperCase() : "BASE";
        SearchScope scope = switch (scopeInput) {
            case "SUB" -> SearchScope.SUB;
            case "ONE" -> SearchScope.ONE;
            default -> SearchScope.BASE;
        };

        List<String> attributes = request.getAttributes();
        boolean decodeBase64 = request.isDecodeBase64();

        SearchRequest searchRequest = (attributes != null && !attributes.isEmpty())
                ? new SearchRequest(baseDN, scope, filter, attributes.toArray(new String[0]))
                : new SearchRequest(baseDN, scope, filter);

        SearchResult searchResult = ldapConnection.search(searchRequest);
        List<SearchResultEntry> entries = searchResult.getSearchEntries();

        if (entries.isEmpty()) {
            throw new Exception("검색된 LDAP 엔트리가 없습니다. (DN: " + baseDN + ")");
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        if (!decodeBase64) {
            try (LDIFWriter writer = new LDIFWriter(baos)) {
                for (SearchResultEntry entry : entries) {
                    writer.writeEntry(entry);
                }
                writer.flush();
            }
        } else {
            try (BufferedWriter bufferedWriter = new BufferedWriter(
                    new OutputStreamWriter(baos, StandardCharsets.UTF_8))) {
                for (SearchResultEntry entry : entries) {
                    bufferedWriter.write("dn: " + entry.getDN());
                    bufferedWriter.newLine();
                    for (Attribute attr : entry.getAttributes()) {
                        for (String value : attr.getValues()) {
                            bufferedWriter.write(attr.getName() + ": " + value);
                            bufferedWriter.newLine();
                        }
                    }
                    bufferedWriter.newLine();
                }
                bufferedWriter.flush();
            }
        }

        return baos.toByteArray();
    }

}

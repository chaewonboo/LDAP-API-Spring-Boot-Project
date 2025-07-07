package com.dsmentoring.ldapapi.service.etc;

import com.dsmentoring.ldapapi.dto.etc.LdapImportRequest;
import com.unboundid.ldap.sdk.*;
import com.unboundid.ldif.LDIFReader;
import com.unboundid.ldif.LDIFException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import org.springframework.web.multipart.MultipartFile;

@Service
public class LdapImportService {
    @Autowired
    private LDAPConnection ldapConnection;

    public String importLdapFromLDIF(LdapImportRequest request) {
        String inputFilePath = request.getInputFilePath();
        File ldifFile = new File(inputFilePath);

        if (!ldifFile.exists()) {
            return "파일을 찾을 수 없습니다: " + inputFilePath;
        }

        try (InputStream inputStream = new FileInputStream(ldifFile);
                LDIFReader ldifReader = new LDIFReader(inputStream)) {

            int entryCount = 0;
            while (true) {
                try {
                    Entry entry = ldifReader.readEntry();
                    if (entry == null)
                        break;

                    // LDAP 서버에 엔트리 추가
                    AddRequest addRequest = new AddRequest(entry);
                    LDAPResult result = ldapConnection.add(addRequest);

                    if (result.getResultCode() == ResultCode.SUCCESS) {
                        entryCount++;
                    } else {
                        System.out.println("엔트리 추가 실패: " + result.getDiagnosticMessage());
                    }
                } catch (LDIFException e) {
                    System.out.println("LDIF 파일을 읽는 중 오류 발생: " + e.getMessage());
                    break;
                }
            }

            return "총 " + entryCount + "개의 엔트리가 LDAP에 추가되었습니다.";

        } catch (Exception e) {
            e.printStackTrace();
            return "LDAP 데이터를 불러오는 중 오류 발생: " + e.getMessage();
        }
    }

    // 브라우저 OS 기준으로 Import 파일 추가 기능
    public String importLdapFromMultipart(MultipartFile file) {
        try (InputStream inputStream = file.getInputStream();
                LDIFReader ldifReader = new LDIFReader(inputStream)) {

            int entryCount = 0;
            while (true) {
                try {
                    Entry entry = ldifReader.readEntry();
                    if (entry == null)
                        break;

                    AddRequest addRequest = new AddRequest(entry);
                    LDAPResult result = ldapConnection.add(addRequest);

                    if (result.getResultCode() == ResultCode.SUCCESS) {
                        entryCount++;
                    } else {
                        System.out.println("엔트리 추가 실패: " + result.getDiagnosticMessage());
                    }
                } catch (LDIFException e) {
                    System.out.println("LDIF 파싱 중 오류 발생: " + e.getMessage());
                    break;
                }
            }

            return "총 " + entryCount + "개의 엔트리가 브라우저 업로드를 통해 추가되었습니다.";

        } catch (Exception e) {
            e.printStackTrace();
            return "파일 업로드 처리 중 오류 발생: " + e.getMessage();
        }
    }
}

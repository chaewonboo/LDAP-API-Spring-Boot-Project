package com.dsmentoring.ldapapi.service.log;

import com.dsmentoring.ldapapi.dto.log.LdapLogContentResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;

@Service
public class LdapLogContentService {

    @Value("${ldap.directory}/logs")
    private String logDirectory;

    public LdapLogContentResponse readLogFile(String type, String filename) throws IOException {
        // type을 무시하고 logs/filename 구조만 사용
        Path filePath = Paths.get(logDirectory, filename);

        // 파일 존재 여부 확인
        if (!Files.exists(filePath)) {
            throw new IOException("파일이 존재하지 않습니다: " + filePath.toString());
        }

        // 파일 읽기 (UTF-8 보장)
        String content = Files.readString(filePath, StandardCharsets.UTF_8);

        return new LdapLogContentResponse(filename, content);
    }
}

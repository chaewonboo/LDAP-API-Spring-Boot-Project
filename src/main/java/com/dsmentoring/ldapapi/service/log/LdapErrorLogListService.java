package com.dsmentoring.ldapapi.service.log;

import com.dsmentoring.ldapapi.dto.log.LdapAuditLogListResponse;
import com.dsmentoring.ldapapi.dto.log.LdapErrorLogListResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class LdapErrorLogListService {
    @Value("${ldap.log.directory}")
    private String logDirectory;

    // LDAP Access 로그 파일 목록을 조회하는 메서드
    public LdapErrorLogListResponse getErrorLogFiles() {
        File directory = new File(logDirectory);

        // 디렉토리가 존재하지 않으면 빈 목록 반환
        if (!directory.exists() || !directory.isDirectory()) {
            return new LdapErrorLogListResponse(new ArrayList<>());
        }

        // logs 폴더에 제대로 들어가 있는지 디버깅
        // System.out.println(Arrays.stream(directory.listFiles()).filter(File::isFile).map(File::getName).collect(Collectors.toList()));

        Pattern errorLogPattern = Pattern.compile("^errors(\\.\\d{14}Z)?$");

        List<String> logFiles = Arrays.stream(directory.listFiles())
                .filter(file -> file.isFile() && errorLogPattern.matcher(file.getName()).matches())
                .map(File::getName)
                .sorted()
                .collect(Collectors.toList());


        return new LdapErrorLogListResponse(logFiles);
    }
}

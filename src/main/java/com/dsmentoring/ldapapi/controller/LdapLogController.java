package com.dsmentoring.ldapapi.controller;

import com.dsmentoring.ldapapi.service.log.LdapReplicationLogListService;
import com.dsmentoring.ldapapi.dto.log.LdapReplicationLogListResponse;
import com.dsmentoring.ldapapi.dto.log.LdapErrorLogListResponse;
import com.dsmentoring.ldapapi.service.log.LdapErrorLogListService;
import com.dsmentoring.ldapapi.dto.log.LdapAuditLogListResponse;
import com.dsmentoring.ldapapi.service.log.LdapAuditLogListService;
import com.dsmentoring.ldapapi.dto.log.LdapAccessLogListResponse;
import com.dsmentoring.ldapapi.service.log.LdapAccessLogListService;
import com.dsmentoring.ldapapi.dto.log.LdapLogContentResponse;
import com.dsmentoring.ldapapi.service.log.LdapLogContentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/ldap/logs")
public class LdapLogController {
    @Autowired
    private LdapAccessLogListService ldapAccessLogListService;

    @Autowired
    private LdapAuditLogListService ldapAuditLogListService;

    @Autowired
    private LdapErrorLogListService ldapErrorLogListService;

    @Autowired
    private LdapReplicationLogListService ldapReplicationLogListService;

    @Autowired
    private LdapLogContentService ldapLogContentService;

    // LDAP Access 로그 목록 조회 API
    @GetMapping("/access_log_list")
    public ResponseEntity<LdapAccessLogListResponse> getAccessLogs() {
        try {
            LdapAccessLogListResponse response = ldapAccessLogListService.getAccessLogFiles();
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(new LdapAccessLogListResponse());
        }
    }

    @GetMapping("/audit_log_list")
    public ResponseEntity<LdapAuditLogListResponse> getAuditLogs() {
        try {
            LdapAuditLogListResponse response = ldapAuditLogListService.getAuditLogFiles();
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(new LdapAuditLogListResponse());
        }
    }

    @GetMapping("/error_log_list")
    public ResponseEntity<LdapErrorLogListResponse> getErrorLogs() {
        try {
            LdapErrorLogListResponse response = ldapErrorLogListService.getErrorLogFiles();
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(new LdapErrorLogListResponse());
        }
    }

    @GetMapping("/replication_log_list")
    public ResponseEntity<LdapReplicationLogListResponse> getReplicationLogs() {
        try {
            LdapReplicationLogListResponse response = ldapReplicationLogListService.getReplicationLogFiles();
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(new LdapReplicationLogListResponse());
        }
    }

    @GetMapping("/content")
    public ResponseEntity<LdapLogContentResponse> getLogContent(
            @RequestParam String type,
            @RequestParam String filename) {
        try {
            LdapLogContentResponse response = ldapLogContentService.readLogFile(type, filename);
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            return ResponseEntity.status(500).body(new LdapLogContentResponse(filename, "파일 읽기 실패: " + e.getMessage()));
        }
    }
}

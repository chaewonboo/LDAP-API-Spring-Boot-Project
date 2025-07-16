package com.dsmentoring.ldapapi.controller;

import com.dsmentoring.ldapapi.dto.sync.SyncInfoRegisterRequest;
import com.dsmentoring.ldapapi.service.sync.SyncInfoRegisterService;
import com.dsmentoring.ldapapi.service.sync.SyncSearchService;
import com.dsmentoring.ldapapi.dto.sync.SyncRunRequest;
import com.dsmentoring.ldapapi.service.sync.SyncExecuteService;
import com.dsmentoring.ldapapi.scheduler.SyncScheduler;
import com.dsmentoring.ldapapi.dto.sync.SyncMapRegisterRequest;
import com.dsmentoring.ldapapi.service.sync.SyncMapRegisterService;
import com.dsmentoring.ldapapi.service.sync.SyncConfigUpdateService;
import com.dsmentoring.ldapapi.dto.attribute.LdapReplaceAttributeRequest;
import com.dsmentoring.ldapapi.dto.sync.SyncInitializeRequest;
import com.dsmentoring.ldapapi.service.sync.SyncInitializeService;
import com.dsmentoring.ldapapi.dto.sync.SyncLogRequest;
import com.dsmentoring.ldapapi.service.sync.SyncLogService;
import com.dsmentoring.ldapapi.dto.sync.SyncDeleteRequest;
import com.dsmentoring.ldapapi.service.sync.SyncDeleteService;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.io.IOException;

@RestController
@RequestMapping("/ldap/sync")
public class LdapSyncController {

    @Autowired
    private SyncInfoRegisterService syncRegisterService;

    @Autowired
    private SyncSearchService syncSearchService;

    @Autowired
    private SyncExecuteService syncExecuteService;

    @Autowired
    private SyncScheduler syncScheduler;

    @Autowired
    private SyncMapRegisterService syncMapRegisterService;

    @Autowired
    private SyncConfigUpdateService syncConfigUpdateService;

    @Autowired
    private SyncInitializeService syncInitializeService;

    @Autowired
    private SyncLogService syncLogService;

    @Autowired
    private SyncDeleteService syncDeleteService;

    private static final Logger logger = LoggerFactory.getLogger(LdapSyncController.class);

    @PostMapping("/register")
    public ResponseEntity<String> registerSync(@RequestBody SyncInfoRegisterRequest request) {
        try {
            String result = syncRegisterService.registerSyncEntry(request);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("등록 실패: " + e.getMessage());
        }
    }

    @PostMapping("/map_register")
    public ResponseEntity<String> registerMapping(@RequestBody SyncMapRegisterRequest request) {
        try {
            String result = syncMapRegisterService.registerSyncMap(request);
            return ResponseEntity.ok("매핑 등록 성공: " + result);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("매핑 등록 실패: " + e.getMessage());
        }
    }

    @GetMapping("/list")
    public ResponseEntity<List<Map<String, Object>>> listSyncConfigs() {
        try {
            List<Map<String, Object>> entries = syncSearchService.searchAllSyncEntries();
            return ResponseEntity.ok(entries);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(null);
        }
    }

    @PostMapping("/run")
    public ResponseEntity<String> runSync(@RequestBody SyncRunRequest request) {
        String systemName = request.getSystemName();
        boolean runNow = request.isRunNow(); // boolean 타입

        // log 파일명 설정
        String safeName = systemName.replaceAll("[^a-zA-Z0-9가-힣_\\-]", "_");
        MDC.put("systemName", safeName);

        try {
            if (runNow) {
                syncExecuteService.syncToDatabase(systemName);
            }

            syncScheduler.scheduleSingleJob(systemName);
            String message = (runNow ? "즉시 실행 + " : "") + "스케줄 등록 완료!";
            logger.info("[{}] runSync 실행 결과: {}", systemName, message);
            return ResponseEntity.ok(message);
        } catch (Exception e) {
            logger.error("[{}] runSync 실행 실패: {}", systemName, e.getMessage(), e);
            return ResponseEntity.status(500).body("실행 실패: " + e.getMessage());
        } finally {
            MDC.clear();
        }
    }

    @PostMapping("/update-config")
    public ResponseEntity<String> updateAndResync(@RequestBody @Valid LdapReplaceAttributeRequest request)
            throws Exception {
        String result = syncConfigUpdateService.updateAndReschedule(request);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/initialize")
    public ResponseEntity<String> initializeSync(@RequestBody SyncInitializeRequest request) {
        try {
            String result = syncInitializeService.initializeSyncEntry(request.getDn());
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("초기화 실패: " + e.getMessage());
        }
    }

    @PostMapping("/log")
    public ResponseEntity<String> getSyncLog(@RequestBody SyncLogRequest request) {
        String systemName = request.getSystemName();
        try {
            String logContent = syncLogService.readSyncLog(systemName);
            return ResponseEntity.ok(logContent);
        } catch (IOException e) {
            logger.error("[{}] 로그 파일 읽기 실패: {}", systemName, e.getMessage());
            return ResponseEntity.status(500).body("로그 파일을 읽을 수 없습니다: " + e.getMessage());
        }
    }

    @PostMapping("/delete")
    public String deleteSync(@RequestBody SyncDeleteRequest request) throws Exception {
        return syncDeleteService.deleteSyncEntry(request);
    }
}

package com.dsmentoring.ldapapi.controller;

import com.dsmentoring.ldapapi.dto.sync.SyncRegisterRequest;
import com.dsmentoring.ldapapi.service.sync.SyncRegisterService;
import com.dsmentoring.ldapapi.service.sync.SyncSearchService;
import com.dsmentoring.ldapapi.dto.sync.SyncRunRequest;
import com.dsmentoring.ldapapi.service.sync.SyncExecuteService;
import com.dsmentoring.ldapapi.scheduler.SyncScheduler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/ldap/sync")
public class LdapSyncController {

    @Autowired
    private SyncRegisterService syncRegisterService;

    @Autowired
    private SyncSearchService syncSearchService;

    @Autowired
    private SyncExecuteService syncExecuteService;

    @Autowired
    private SyncScheduler syncScheduler;

    @PostMapping("/register")
    public ResponseEntity<String> registerSync(@RequestBody SyncRegisterRequest request) {
        try {
            String result = syncRegisterService.registerSyncEntry(request);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("등록 실패: " + e.getMessage());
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

        try {
            if (runNow) {
                syncExecuteService.syncToDatabase(systemName);
            }

            syncScheduler.scheduleSingleJob(systemName);
            return ResponseEntity.ok((runNow ? "즉시 실행 + " : "") + "스케줄 등록 완료!");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("실행 실패: " + e.getMessage());
        }
    }
}

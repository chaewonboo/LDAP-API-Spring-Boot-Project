package com.dsmentoring.ldapapi.controller;

import com.dsmentoring.ldapapi.dto.entry.*;
import com.dsmentoring.ldapapi.service.entry.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;


import java.util.List;
import java.util.Map;

// LDAP 검색 기능을 REST API 엔드포인트로 설정
@RestController
@RequestMapping("/ldap/entry")
public class LdapEntryController {
   
    // LDAP Entry 용 Service 선언
    @Autowired
    private LdapSearchEntryService ldapSearchEntryService;

    @Autowired
    private LdapAddEntryService ldapAddEntryService;

    @Autowired
    private LdapModifyDNEntryService ldapModifyDNEntryService;

    @Autowired
    private LdapDeleteEntryService ldapDeleteEntryService;

    @Autowired
    private LdapCopyEntryService ldapCopyEntryService;

    @Autowired
    private LdapMoveEntryService ldapMoveEntryService;

    @PostMapping("/search_entry")
    public ResponseEntity<List<Map<String, Object>>> searchLdapEntry(@RequestBody LdapSearchEntryRequest request) {
        try {
            List<Map<String, Object>> results = ldapSearchEntryService.searchLdapEntries(request);
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(null);
        }
    }

    @PostMapping("/add_entry")
    public ResponseEntity<String> addLdapEntry(@Valid @RequestBody LdapAddEntryRequest request) {
        try {
            String result = ldapAddEntryService.addLdapEntry(request);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }

    @PostMapping("/modify_dn_entry")
    public ResponseEntity<String> modifyLdapEntryDN(@Valid @RequestBody LdapModifyDNEntryRequest request) {
        try {
            String result = ldapModifyDNEntryService.ldapModifyDNEntry(request);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }

    @DeleteMapping("/delete_entry")
    public ResponseEntity<String> deleteLdapEntry(@Valid @RequestBody LdapDeleteEntryRequest request) {
        try {
            String result = ldapDeleteEntryService.deleteLdapEntry(request);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }

    @PostMapping("/copy_entry")
    public ResponseEntity<String> copyLdapEntry(@Valid @RequestBody LdapCopyEntryRequest request) {
        try {
            String result = ldapCopyEntryService.copyLdapEntry(request);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }

    @PostMapping("/move_entry")
    public ResponseEntity<String> moveLdapEntry(@Valid @RequestBody LdapMoveEntryRequest request) {
        try {
            String result = ldapMoveEntryService.moveLdapEntry(request);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }
}

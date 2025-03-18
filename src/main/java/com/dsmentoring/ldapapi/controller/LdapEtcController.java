package com.dsmentoring.ldapapi.controller;

import com.dsmentoring.ldapapi.dto.etc.LdapImportRequest;
import com.dsmentoring.ldapapi.service.etc.LdapImportService;
import com.dsmentoring.ldapapi.dto.etc.LdapExportRequest;
import com.dsmentoring.ldapapi.service.etc.LdapExportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ldap/etc")
public class LdapEtcController {
    @Autowired
    private LdapExportService ldapExportService;

    @Autowired
    private LdapImportService ldapImportService;


    @PostMapping("/export_ldif")
    public ResponseEntity<String> exportLdap(@RequestBody LdapExportRequest request) {
        String result = ldapExportService.exportLdapToLDIF(request);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/import_ldif")
    public ResponseEntity<String> importLdap(@RequestBody LdapImportRequest request) {
        try {
            String response = ldapImportService.importLdapFromLDIF(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("LDAP 가져오기 실패: " + e.getMessage());
        }
    }
}

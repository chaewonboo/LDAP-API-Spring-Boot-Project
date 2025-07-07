package com.dsmentoring.ldapapi.controller;

import com.dsmentoring.ldapapi.dto.etc.LdapImportRequest;
import com.dsmentoring.ldapapi.service.etc.LdapImportService;
import com.dsmentoring.ldapapi.dto.etc.LdapExportRequest;
import com.dsmentoring.ldapapi.service.etc.LdapExportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.io.OutputStream;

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

    @PostMapping("/export_ldif_download")
    public void exportLdapDownload(@RequestBody LdapExportRequest request, HttpServletResponse response) {
        try {
            byte[] data = ldapExportService.exportLdifToBytes(request);

            response.setContentType("text/plain");
            response.setHeader("Content-Disposition", "attachment; filename=\"exported_ldap.ldif\"");
            response.setContentLength(data.length);

            OutputStream out = response.getOutputStream();
            out.write(data);
            out.flush();
            out.close();
        } catch (Exception e) {
            try {
                response.sendError(500, "다운로드 실패: " + e.getMessage());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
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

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

import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.RequestParam;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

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

    @Operation(summary = "LDIF 파일 업로드로 LDAP Import", description = "브라우저에서 업로드한 LDIF 파일을 기반으로 LDAP에 데이터를 가져옵니다.")
    @PostMapping(value = "/import_ldif_upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> importLdapUpload(
            @Parameter(description = "업로드할 LDIF 파일", content = @Content(mediaType = MediaType.APPLICATION_OCTET_STREAM_VALUE, schema = @Schema(type = "string", format = "binary"))) @RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("업로드된 파일이 없습니다.");
        }

        try {
            String result = ldapImportService.importLdapFromMultipart(file);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("업로드 가져오기 실패: " + e.getMessage());
        }
    }
}

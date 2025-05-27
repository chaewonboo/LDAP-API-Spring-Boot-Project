package com.dsmentoring.ldapapi.controller;

import com.dsmentoring.ldapapi.dto.attribute.LdapAddAttributeRequest;
import com.dsmentoring.ldapapi.dto.attribute.LdapReplaceAttributeRequest;
import com.dsmentoring.ldapapi.dto.attribute.LdapDeleteAttributeAllRequest;
import com.dsmentoring.ldapapi.dto.attribute.LdapSearchAttributeSchemaRequest;
import com.dsmentoring.ldapapi.dto.attribute.LdapSearchAttributeSchemaResponse;
import com.dsmentoring.ldapapi.dto.attribute.LdapDeleteAttributeRequest;
import com.dsmentoring.ldapapi.service.attribute.LdapAddAttributeService;
import com.dsmentoring.ldapapi.service.attribute.LdapDeleteAttributeAllService;
import com.dsmentoring.ldapapi.service.attribute.LdapReplaceAttributeService;
import com.dsmentoring.ldapapi.service.attribute.LdapSearchAttributeSchemaService;
import com.dsmentoring.ldapapi.service.attribute.LdapDeleteAttributeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ldap/attribute")
public class LdapAttributeController {
    @Autowired
    private LdapAddAttributeService ldapAddAttributeService;

    @Autowired
    private LdapReplaceAttributeService ldapReplaceService;

    @Autowired
    private LdapDeleteAttributeAllService ldapDeleteService;

    @Autowired
    private LdapDeleteAttributeService ldapDeleteAttributeService;

    @Autowired
    private LdapSearchAttributeSchemaService ldapSearchAttributeSchemaService;

    @PostMapping("/add_attributes")
    public ResponseEntity<String> addAttributes(@RequestBody LdapAddAttributeRequest request) {
        try {
            String result = ldapAddAttributeService.addAttributesToEntry(request);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("오류 발생: " + e.getMessage());
        }
    }

    @PostMapping("/replace_attributes")
    public ResponseEntity<String> replaceAttributes(@RequestBody LdapReplaceAttributeRequest request) {
        try {
            String result = ldapReplaceService.replaceAttributesInEntry(request);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("오류 발생: " + e.getMessage());
        }
    }

    @PostMapping("/delete_all_attributes")
    public ResponseEntity<String> deleteAttributes(@RequestBody LdapDeleteAttributeAllRequest request) {
        try {
            String result = ldapDeleteService.deleteAttributesFromEntry(request);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("오류 발생: " + e.getMessage());
        }
    }

    @PostMapping("/delete_attributes")
    public ResponseEntity<String> deleteAttributesWithValues(@RequestBody LdapDeleteAttributeRequest request) {
        try {
            String result = ldapDeleteAttributeService.deleteAttributesWithValues(request);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("오류 발생: " + e.getMessage());
        }
    }

    @PostMapping("/search_entry_attributes")
    public ResponseEntity<LdapSearchAttributeSchemaResponse> getAttributesForEntry(
            @RequestBody LdapSearchAttributeSchemaRequest request) {
        try {
            LdapSearchAttributeSchemaResponse response = ldapSearchAttributeSchemaService.getAttributesForEntry(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(null);
        }
    }
}

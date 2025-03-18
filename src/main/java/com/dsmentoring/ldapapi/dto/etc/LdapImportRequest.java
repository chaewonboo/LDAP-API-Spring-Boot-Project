package com.dsmentoring.ldapapi.dto.etc;

public class LdapImportRequest {
    private String inputFilePath;

    public LdapImportRequest() {}

    public LdapImportRequest(String inputFilePath) {
        this.inputFilePath = inputFilePath;
    }

    // Getter & Setter Function

    public String getInputFilePath() {
        return inputFilePath;
    }

    public void setInputFilePath(String inputFilePath) {
        this.inputFilePath = inputFilePath;
    }
}

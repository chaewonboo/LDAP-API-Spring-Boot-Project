package com.dsmentoring.ldapapi.dto.etc;

public class LdapExportRequest {
    private String baseDN;
    private String outputFilePath;

    public LdapExportRequest() {}

    public LdapExportRequest(String baseDN, String outputFilePath) {
        this.baseDN = baseDN;
        this.outputFilePath = outputFilePath;
    }

    // Get & Set Function
    public String getBaseDN() {
        return baseDN;
    }

    public void setBaseDN(String baseDN) {
        this.baseDN = baseDN;
    }

    public String getOutputFilePath() {
        return outputFilePath;
    }

    public void setOutputFilePath(String outputFilePath) {
        this.outputFilePath = outputFilePath;
    }
}

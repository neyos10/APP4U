package com.example.yourapplication4inscription.models;

import com.google.gson.annotations.SerializedName;

public class User {
    @SerializedName("id")
    private int id;
    
    @SerializedName("name")
    private String name;
    
    @SerializedName("email")
    private String email;
    
    @SerializedName("password")
    private String password;
    
    @SerializedName("bac_document")
    private String bacDocument;
    
    @SerializedName("cin_document")
    private String cinDocument;

    @SerializedName("bac_document_status")
    private String bacDocumentStatus;

    @SerializedName("cin_document_status")
    private String cinDocumentStatus;

    @SerializedName("application_status")
    private String applicationStatus;

    // Getters and Setters

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getBacDocument() { return bacDocument; }
    public void setBacDocument(String bacDocument) { this.bacDocument = bacDocument; }

    public String getCinDocument() { return cinDocument; }
    public void setCinDocument(String cinDocument) { this.cinDocument = cinDocument; }

    public String getBacDocumentStatus() { return bacDocumentStatus; }
    public void setBacDocumentStatus(String bacDocumentStatus) { this.bacDocumentStatus = bacDocumentStatus; }

    public String getCinDocumentStatus() { return cinDocumentStatus; }
    public void setCinDocumentStatus(String cinDocumentStatus) { this.cinDocumentStatus = cinDocumentStatus; }

    public String getApplicationStatus() { return applicationStatus; }
    public void setApplicationStatus(String applicationStatus) { this.applicationStatus = applicationStatus; }
}

package com.tya.lostandfound;

public class Claim {
    public String id;
    public String reportId;
    public String itemName;
    public String claimantId;
    public String claimantName;
    public String claimantPhone;
    public String proof;
    public String claimDate;
    public String status;
    public long createdAt;

    public Claim() {} // wajib ada untuk Firestore
}
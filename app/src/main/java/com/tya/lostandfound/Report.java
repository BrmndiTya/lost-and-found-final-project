package com.tya.lostandfound;

public class Report {
    public String id;
    public String type;        // "Lost" atau "Found"
    public String itemName;
    public String category;
    public String description;
    public String date;        // buat ditampilkan, misal 18-12-2026
    public long dateMillis;    // buat filter SeekBar
    public boolean hidePhone;  // checkbox privacy
    public boolean resolved; // true = sudah dikembalikan
    public String phone;
    public String userId;
    public String userName;
    public long createdAt;

    public Report() {} // wajib ada untuk Firestore
}
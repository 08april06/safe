package com.example.SAFE.model;

public class Donation {
    private String donorName;
    private int amount;
    private String donationDate;
    private String targetType;

    // Getter & Setter
    public String getDonorName() { return donorName; }
    public void setDonorName(String donorName) { this.donorName = donorName; }
    public int getAmount() { return amount; }
    public void setAmount(int amount) { this.amount = amount; }
    public String getDonationDate() { return donationDate; }
    public void setDonationDate(String donationDate) { this.donationDate = donationDate; }
    public String getTargetType() { return targetType; }
    public void setTargetType(String targetType) { this.targetType = targetType; }

    // 마이페이지 표시 로직
    public String getTargetName() {
        if ("firefighter".equals(targetType)) {
            return "소방관";
        } else if ("police".equals(targetType)) {
            return "경찰관";
        }
        return "미지정";
    }
}
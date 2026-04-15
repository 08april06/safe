package com.example.SAFE.model;

public class CheeringMessage {

    private String sender;
    private String message;
    private String targetType;
    // ★ HTML 오류 해결을 위해 sentDate -> messageDate로 변경 ★
    private String messageDate;

    public CheeringMessage() {
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public String getSender() {
        return sender;
    }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getTargetType() { return targetType; }
    public void setTargetType(String targetType) { this.targetType = targetType; }

    // ★ Getter/Setter 이름 변경 ★
    public String getMessageDate() { return messageDate; }
    public void setMessageDate(String messageDate) { this.messageDate = messageDate; }
}
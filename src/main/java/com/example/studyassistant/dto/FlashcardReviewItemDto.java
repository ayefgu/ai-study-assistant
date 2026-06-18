package com.example.studyassistant.dto;

public class FlashcardReviewItemDto {

    private String front;
    private String back;
    private String status;

    public FlashcardReviewItemDto() {
    }

    public String getFront() {
        return front;
    }

    public String getBack() {
        return back;
    }

    public String getStatus() {
        return status;
    }

    public void setFront(String front) {
        this.front = front;
    }

    public void setBack(String back) {
        this.back = back;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
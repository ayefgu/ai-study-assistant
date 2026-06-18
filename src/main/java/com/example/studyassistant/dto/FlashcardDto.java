package com.example.studyassistant.dto;

import java.io.Serializable;

public class FlashcardDto implements Serializable {

    private Long id;
    private String front;
    private String back;
    private String status = "new";

    public FlashcardDto() {
    }

    public FlashcardDto(Long id, String front, String back, String status) {
        this.id = id;
        this.front = front;
        this.back = back;
        this.status = status;
    }

    public Long getId() {
        return id;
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

    public void setId(Long id) {
        this.id = id;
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
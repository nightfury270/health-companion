package com.smarthealth.dto.response;
import java.util.Objects;


/**
 * Message response DTO
 * 
 * @author Smart Health Team
 */
public class MessageResponse {

    private String message;

    public MessageResponse(String message) {
        this.message = message;
    }

    // Default constructor    public MessageResponse() {}
    // Constructor with parameters    public MessageResponse(String message) {        this.message = message;    }
    // Getters and Setters    public String getMessage() {        return message;    }    public void setMessage(String message) {        this.message = message;    }
    // equals, hashCode, and toString methods    @Override    public boolean equals(Object o) {        if (this == o) return true;        if (o == null || getClass() != o.getClass()) return false;        MessageResponse that = (MessageResponse) o;        return java.util.Objects.equals(message, that.message);    }
    @Override    public int hashCode() {        return java.util.Objects.hash(message);    }
    @Override    public String toString() {        return "MessageResponse{" +                "message='" + message + "'" +                '}';    }
}
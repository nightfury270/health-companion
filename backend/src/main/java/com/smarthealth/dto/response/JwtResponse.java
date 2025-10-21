package com.smarthealth.dto.response;

import java.util.Objects;
import java.util.List;

/**
 * JWT response DTO
 * 
 * @author Smart Health Team
 */
public class JwtResponse {

    private String token;
    private String type = "Bearer";
    private Long id;
    private String username;
    private String email;
    private List<String> roles;

    public JwtResponse(String token, Long id, String username, String email, List<String> roles) {
        this.token = token;
        this.id = id;
        this.username = username;
        this.email = email;
        this.roles = roles;
    }

    // Default constructor    public JwtResponse() {}
    // Constructor with parameters    public JwtResponse(String token, Long id, String username, String email, List<String> roles) {        this.token = token;        this.id = id;        this.username = username;        this.email = email;        this.roles = roles;    }
    // Getters and Setters    public String getToken() {        return token;    }    public void setToken(String token) {        this.token = token;    }    public Long getId() {        return id;    }    public void setId(Long id) {        this.id = id;    }    public String getUsername() {        return username;    }    public void setUsername(String username) {        this.username = username;    }    public String getEmail() {        return email;    }    public void setEmail(String email) {        this.email = email;    }    public List<String> getRoles() {        return roles;    }    public void setRoles(List<String> roles) {        this.roles = roles;    }
    // equals, hashCode, and toString methods    @Override    public boolean equals(Object o) {        if (this == o) return true;        if (o == null || getClass() != o.getClass()) return false;        JwtResponse that = (JwtResponse) o;        return java.util.Objects.equals(token, that.token) &&
               java.util.Objects.equals(id, that.id) &&
               java.util.Objects.equals(username, that.username) &&
               java.util.Objects.equals(email, that.email) &&
               Objects.equals(roles, that.roles);    }
    @Override    public int hashCode() {        return java.util.Objects.hash(token, id, username, email, roles);    }
    @Override    public String toString() {        return "JwtResponse{" +                "token='" + token + "'" + "\n" +                "id='" + id + "'" + "\n" +                "username='" + username + "'" + "\n" +                "email='" + email + "'" + "\n" +                "roles='" + roles + "'" +                '}';    }
}
package com.example.campustrade.dto;

import com.fasterxml.jackson.annotation.JsonAlias;

public class UserRegisterDTO {

    private String username;
    private String password;
    @JsonAlias("studentId")
    private String studentNo;
    private String phone;
    private String email;
    private String avatar;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getStudentNo() { return studentNo; }
    public void setStudentNo(String studentNo) { this.studentNo = studentNo; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }
}

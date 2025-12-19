package com.example.ICT_final_assingments.dto;

public class User_loginDTO
{
    private String username;
    private String password;

    public User_loginDTO(){}

    public User_loginDTO(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}

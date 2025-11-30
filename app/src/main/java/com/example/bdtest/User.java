package com.example.bdtest;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
/**
 * Модель данных пользователя для хранения в Firebase Realtime Database.
 */
public class User {
    private String name;
    private String email;
    private String registrationDate;
    // Обязательный пустой конструктор для Firebase
    public User() {}
    public User(String name, String email) {
        this.name = name;
        this.email = email;
        this.registrationDate = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.getDefault()).format(new Date());
    }
    // Геттеры и сеттеры
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getRegistrationDate() { return registrationDate; }
    public void setRegistrationDate(String registrationDate) { this.registrationDate = registrationDate; }
}
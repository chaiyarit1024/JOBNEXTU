// ตรวจสอบให้แน่ใจว่า package name ถูกต้องตามโครงสร้างไฟล์
package com.example.jobnextu.DB;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Entity Class ที่ใช้เป็นแม่แบบสำหรับตาราง "users_table" ในฐานข้อมูล Room
 * แต่ละ Object ของคลาสนี้จะแทน 1 แถว (row) ในตาราง
 */
@Entity(tableName = "users_table")
public class User {

    // --- Fields (เทียบเท่ากับ Columns ในตาราง) ---

    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "username")
    private String username;

    @NonNull
    @ColumnInfo(name = "password")
    private String password;

    @ColumnInfo(name = "full_name")
    private String fullName;

    @ColumnInfo(name = "university")
    private String university;

    @ColumnInfo(name = "email")
    private String email;

    // --- Constructor ---

    /**
     * Constructor หลักสำหรับสร้าง User ใหม่
     * @param username ชื่อผู้ใช้ (ต้องไม่ซ้ำกัน)
     * @param password รหัสผ่าน
     */
    public User(@NonNull String username, @NonNull String password) {
        this.username = username;
        this.password = password;
        // กำหนดค่าเริ่มต้นให้กับข้อมูลโปรไฟล์
        this.fullName = "New User";
        this.university = "Not Set";
        this.email = "Not Set";
    }

    // --- Getters (สำหรับดึงข้อมูล) ---

    @NonNull
    public String getUsername() {
        return username;
    }

    @NonNull
    public String getPassword() {
        return password;
    }

    public String getFullName() {
        return fullName;
    }

    public String getUniversity() {
        return university;
    }

    public String getEmail() {
        return email;
    }


    // --- Setters (สำหรับแก้ไขข้อมูล) ---
    // Room จะใช้ Constructor และ Setters เหล่านี้ในการสร้างและอัปเดต Object

    public void setUsername(@NonNull String username) {
        this.username = username;
    }

    public void setPassword(@NonNull String password) {
        this.password = password;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public void setUniversity(String university) {
        this.university = university;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
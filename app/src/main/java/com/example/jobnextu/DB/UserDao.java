package com.example.jobnextu.DB;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.jobnextu.DB.User;

/**
 * DAO (Data Access Object) สำหรับตาราง User
 * Interface นี้เป็นที่สำหรับประกาศเมธอดทั้งหมดที่ใช้ในการเข้าถึงข้อมูลในตาราง "users_table"
 * Room จะสร้างโค้ดสำหรับเมธอดเหล่านี้ให้โดยอัตโนมัติ
 */
@Dao
public interface UserDao {

    /**
     * คำสั่งสำหรับเพิ่ม User ใหม่ลงในฐานข้อมูล
     * OnConflictStrategy.IGNORE: หากพยายาม insert User ที่มี username (Primary Key)
     * ซ้ำกับที่มีอยู่แล้วในฐานข้อมูล การ insert ครั้งนี้จะถูกละเลยไปเฉยๆ โดยไม่ทำให้แอป crash
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insert(User user);

    /**
     * คำสั่งสำหรับอัปเดตข้อมูลของ User ที่มีอยู่แล้ว
     * Room จะใช้ Primary Key (username) จาก Object 'user' ที่ส่งเข้ามา
     * เพื่อค้นหาและอัปเดตแถวที่ถูกต้องในตาราง
     */
    @Update
    void update(User user);

    /**
     * คำสั่งสำหรับค้นหา User ด้วย username
     * @param username Username ที่ต้องการค้นหา
     * @return Object ของ User ที่ตรงกับ username ที่ระบุ หรือ null หากไม่พบ
     */
    @Query("SELECT * FROM users_table WHERE username = :username LIMIT 1")
    User findByUsername(String username);

    /**
     * คำสั่งสำหรับนับจำนวน User ที่มี Username ตรงกับที่ระบุ
     * (เผื่อไว้ใช้สำหรับฟีเจอร์สมัครสมาชิกในอนาคต เพื่อตรวจสอบว่า Username ซ้ำหรือไม่)
     * @param username Username ที่ต้องการตรวจสอบ
     * @return จำนวน User ที่พบ (ควรจะเป็น 0 หรือ 1)
     */
    @Query("SELECT COUNT(*) FROM users_table WHERE username = :username")
    int countUsersWithUsername(String username);

}
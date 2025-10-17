package com.example.jobnextu.Repository; // ระบุแพ็กเกจให้ถูกต้องตามโครงสร้างโปรเจกต์

import android.app.Application; // ใช้เพื่อเข้าถึง Context ของแอปพลิเคชัน
import com.example.jobnextu.DB.AppDatabase; // นำเข้าฐานข้อมูลหลัก (Room Database)
import com.example.jobnextu.DB.UserDao; // DAO สำหรับตาราง User
import com.example.jobnextu.DB.User; // Entity ของตาราง User

/**
 * Repository ชั้นกลางสำหรับจัดการข้อมูลผู้ใช้ (User)
 * ทำหน้าที่ติดต่อกับ UserDao โดยไม่ให้ UI เรียกฐานข้อมูลโดยตรง
 * เพื่อรักษาหลักการของสถาปัตยกรรมแบบ MVVM
 */
public class UserRepository {

    private final UserDao mUserDao; // ตัวแปรอ้างอิงถึง DAO สำหรับตาราง User

    /**
     * Constructor สำหรับสร้าง UserRepository
     * จะถูกเรียกใน Activity/Fragment เพื่อเชื่อมต่อฐานข้อมูล
     * @param application ใช้เพื่อเข้าถึง Application context (ปลอดภัยกว่าใช้ Activity context)
     */
    public UserRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application); // ดึงอินสแตนซ์ของ Room Database
        mUserDao = db.userDao(); // ดึง DAO ของ User ออกมาเก็บไว้
    }

    /**
     * ดึงข้อมูลผู้ใช้จากฐานข้อมูลตาม username
     * ใช้สำหรับหน้า Login หรือหน้า Profile
     * @param username ชื่อผู้ใช้ (Primary Key)
     * @param callback Callback สำหรับรับข้อมูลกลับไปหลังจาก query เสร็จ
     */
    public void findUserByUsername(String username, final JobRepository.OnDataReceivedCallback<User> callback) {
        // ทำงานบน Background Thread เพื่อไม่ให้บล็อก UI
        AppDatabase.databaseWriteExecutor.execute(() -> {
            User user = mUserDao.findByUsername(username); // ดึงข้อมูลผู้ใช้จากฐานข้อมูล
            callback.onDataReceived(user); // ส่งข้อมูลกลับผ่าน callback
        });
    }

    /**
     * อัปเดตข้อมูลของผู้ใช้ในฐานข้อมูล
     * ใช้ในหน้า EditProfileActivity
     * @param user Object ผู้ใช้ที่มีข้อมูลใหม่
     */
    public void updateUser(User user) {
        // ทำงานบน Thread แยกเพื่อป้องกันการค้างของ UI
        AppDatabase.databaseWriteExecutor.execute(() -> {
            mUserDao.update(user); // เรียกใช้ DAO เพื่ออัปเดตข้อมูลในตาราง User
        });
    }
}

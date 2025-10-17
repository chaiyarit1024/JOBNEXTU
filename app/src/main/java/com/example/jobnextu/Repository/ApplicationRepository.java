// ตรวจสอบให้แน่ใจว่า package name ถูกต้องตามโครงสร้างไฟล์
package com.example.jobnextu.Repository;

import android.app.Application;

import com.example.jobnextu.DB.AppDatabase;
import com.example.jobnextu.DB.ApplicationDao;
import com.example.jobnextu.Model.ApplicationWithJob;

import java.util.List;

/**
 * Repository สำหรับจัดการข้อมูล Application (ใบสมัคร) ทั้งหมด
 * ทำหน้าที่เป็นคนกลางระหว่าง UI และแหล่งข้อมูล (Data Source) ซึ่งในที่นี้คือ Room Database
 */
public class ApplicationRepository {

    private final ApplicationDao mApplicationDao;

    /**
     * Constructor
     * @param application Application context ซึ่งจำเป็นสำหรับการสร้าง Instance ของ Database
     */
    public ApplicationRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        mApplicationDao = db.applicationDao();
    }

    /**
     * ดึงข้อมูลใบสมัครทั้งหมดของผู้ใช้ พร้อมกับข้อมูลของงานนั้นๆ (JOIN)
     * @param username Username ของผู้ใช้
     * @param callback Callback ที่จะถูกเรียกเมื่อดึงข้อมูลเสร็จสิ้น
     */
    public void getApplicationsWithJobsForUser(String username, final JobRepository.OnDataReceivedCallback<List<ApplicationWithJob>> callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            // เรียกใช้คำสั่งจาก DAO
            List<ApplicationWithJob> data = mApplicationDao.getApplicationsWithJobsForUser(username);
            // ส่งข้อมูลกลับผ่าน Callback
            callback.onDataReceived(data);
        });
    }

    // หมายเหตุ: เราไม่จำเป็นต้องสร้างเมธอดสำหรับ insert, update, หรือ count ใน Repository นี้
    // เพราะคำสั่งเหล่านั้นมักจะถูกเรียกใช้โดยตรงและไม่จำเป็นต้องส่งข้อมูลกลับมาผ่าน Callback
    // อย่างไรก็ตาม หากต้องการให้โค้ดเป็นระเบียบมากขึ้น ก็สามารถสร้างเมธอดห่อหุ้มไว้ที่นี่ได้เช่นกัน
}
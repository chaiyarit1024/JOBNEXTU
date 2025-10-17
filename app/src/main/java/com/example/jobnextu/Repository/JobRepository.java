package com.example.jobnextu.Repository; // ระบุแพ็กเกจให้ถูกต้องตามโครงสร้างโปรเจกต์

import android.app.Application; // ใช้เพื่อเข้าถึง Context ระดับ Application
import com.example.jobnextu.DB.AppDatabase; // ฐานข้อมูลหลักของแอป
import com.example.jobnextu.DB.JobDao; // DAO สำหรับตาราง Job
import com.example.jobnextu.Model.Job; // โมเดลของตาราง Job
import java.util.List; // ใช้กับ List ของงานหลายรายการ

/**
 * Repository ชั้นกลางระหว่าง UI (Activity/Fragment) กับฐานข้อมูล (Room)
 * ทำหน้าที่จัดการการเข้าถึงข้อมูลของตาราง "jobs_table"
 * และเรียกใช้งาน DAO ผ่าน Thread ที่เหมาะสม (Background Thread)
 */
public class JobRepository {

    private final JobDao mJobDao; // ตัวแปรอ้างอิงถึง DAO สำหรับเข้าถึงตาราง Job

    /**
     * Constructor หลักของ Repository
     * สร้างอินสแตนซ์ของฐานข้อมูลและ DAO เพื่อใช้งาน
     * @param application ใช้เพื่อเข้าถึง context ของแอป (ปลอดภัยกว่าใช้ Activity)
     */
    public JobRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application); // ดึงอินสแตนซ์ของ Room Database
        mJobDao = db.jobDao(); // ดึง DAO ของ Job มาเก็บไว้ในตัวแปร
    }

    /**
     * ดึงข้อมูลงานทั้งหมดจากฐานข้อมูล
     * ทำงานบน Background Thread และส่งผลกลับผ่าน Callback
     * @param callback Callback ที่จะรับค่าหลังจากดึงข้อมูลเสร็จ
     */
    public void getAllJobs(final OnDataReceivedCallback<List<Job>> callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> callback.onDataReceived(mJobDao.getAllJobs()));
    }

    /**
     * ค้นหางานตาม ID (ใช้ในหน้ารายละเอียดงาน)
     * @param id รหัสงาน (Primary Key)
     * @param callback Callback สำหรับส่งข้อมูลกลับ
     */
    public void findJobById(int id, final OnDataReceivedCallback<Job> callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> callback.onDataReceived(mJobDao.findById(id)));
    }

    /**
     * เพิ่มงานใหม่เข้าในฐานข้อมูล
     * ใช้เมื่อผู้ใช้โพสต์งานจากหน้า PostJobFragment
     * @param job ข้อมูลงานใหม่ที่ต้องการเพิ่ม
     */
    public void insert(Job job) {
        AppDatabase.databaseWriteExecutor.execute(() -> mJobDao.insert(job));
    }

    /**
     * อัปเดตข้อมูลงานที่มีอยู่
     * ใช้ในหน้า EditJobActivity
     * @param job ข้อมูลงานที่แก้ไขแล้ว
     */
    public void update(Job job) {
        AppDatabase.databaseWriteExecutor.execute(() -> mJobDao.update(job));
    }

    /**
     * ลบงานออกจากฐานข้อมูล
     * ใช้ใน PostedJobsFragment เมื่อผู้ใช้ลบงานที่ตนเองโพสต์
     * @param job งานที่ต้องการลบ
     */
    public void delete(Job job) {
        AppDatabase.databaseWriteExecutor.execute(() -> mJobDao.delete(job));
    }

    /**
     * ดึงรายการงานที่ผู้ใช้สมัครไว้ทั้งหมด
     * ใช้สำหรับแสดงในหน้า “AppliedJobsFragment”
     * @param username ชื่อผู้ใช้ของผู้สมัคร
     * @param callback Callback สำหรับส่ง List<Job> กลับ
     */
    public void getAppliedJobsForUser(String username, final OnDataReceivedCallback<List<Job>> callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> callback.onDataReceived(mJobDao.getAppliedJobsForUser(username)));
    }

    /**
     * ดึงรายการงานที่ผู้ใช้เป็นผู้โพสต์เอง
     * ใช้ในหน้า “PostedJobsFragment”
     * @param username ชื่อผู้ใช้ของเจ้าของงาน
     * @param callback Callback สำหรับส่ง List<Job> กลับ
     */
    public void getPostedJobsForUser(String username, final OnDataReceivedCallback<List<Job>> callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> callback.onDataReceived(mJobDao.getPostedJobsForUser(username)));
    }

    /**
     * ค้นหางานตามชื่อ (ใช้ในระบบค้นหา)
     * @param query คำค้น เช่น “พนักงาน”, “Part-time”
     * @param callback Callback สำหรับส่ง List<Job> กลับ
     */
    public void searchJobsByTitle(String query, final OnDataReceivedCallback<List<Job>> callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            String searchQuery = "%" + query + "%"; // ใช้ wildcard เพื่อค้นหาแบบ partial match
            callback.onDataReceived(mJobDao.searchJobsByTitle(searchQuery));
        });
    }

    /**
     * อินเทอร์เฟซ Callback สำหรับส่งข้อมูลกลับหลังจาก query เสร็จ
     * ใช้แทน LiveData/Flow เพื่อความยืดหยุ่นและเรียบง่าย
     * @param <T> ชนิดของข้อมูลที่ส่งกลับ (เช่น List<Job> หรือ Job เดียว)
     */
    public interface OnDataReceivedCallback<T> {
        void onDataReceived(T data);
    }
}

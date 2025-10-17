package com.example.jobnextu.DB;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;

import com.example.jobnextu.Model.Application;
import com.example.jobnextu.Model.ApplicationWithJob;

import java.util.List;

/**
 * DAO (Data Access Object) สำหรับตาราง Application
 * Interface นี้เป็นที่สำหรับประกาศเมธอดทั้งหมดที่ใช้ในการเข้าถึงข้อมูลในตาราง "applications_table"
 * Room จะสร้างโค้ดสำหรับเมธอดเหล่านี้ให้โดยอัตโนมัติ
 */
@Dao
public interface ApplicationDao {

    /**
     * คำสั่งสำหรับเพิ่มใบสมัครใหม่ลงในฐานข้อมูล
     * OnConflictStrategy.REPLACE: หากมีใบสมัครที่มี Primary Key ซ้ำกัน, ให้เขียนทับของเดิม
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Application application);

    /**
     * คำสั่งสำหรับดึงใบสมัครทั้งหมดของงานชิ้นหนึ่ง (jobId)
     * @param jobId ID ของงานที่ต้องการค้นหาใบสมัคร
     * @return รายการ (List) ของใบสมัครทั้งหมดสำหรับงานนั้นๆ
     */
    @Query("SELECT * FROM applications_table WHERE job_id = :jobId ORDER BY id DESC")
    List<Application> getApplicationsForJob(int jobId);

    /**
     * คำสั่งสำหรับนับจำนวนใบสมัครของผู้ใช้คนหนึ่งสำหรับงานชิ้นหนึ่ง
     * ใช้สำหรับตรวจสอบว่าเคยสมัครไปแล้วหรือยัง
     * @param username Username ของผู้ใช้
     * @param jobId ID ของงาน
     * @return จำนวนใบสมัครที่พบ (ควรจะเป็น 0 หรือ 1)
     */
    @Query("SELECT COUNT(*) FROM applications_table WHERE applicant_username = :username AND job_id = :jobId")
    int countApplicationByUserAndJob(String username, int jobId);

    /**
     * คำสั่งสำหรับอัปเดตสถานะของใบสมัครด้วย ID ของใบสมัคร
     * @param applicationId ID ของใบสมัครที่ต้องการอัปเดต
     * @param status สถานะใหม่ ("Accepted" หรือ "Rejected")
     */
    @Query("UPDATE applications_table SET status = :status WHERE id = :applicationId")
    void updateStatus(int applicationId, String status);

    /**
     * คำสั่งสำหรับดึงข้อมูลใบสมัครทั้งหมดของผู้ใช้ พร้อมกับข้อมูลของงานนั้นๆ (JOIN)
     * @Transaction ทำให้แน่ใจว่าการดึงข้อมูลจาก 2 ตารางนี้จะเกิดขึ้นพร้อมกันอย่างสมบูรณ์
     * @param username Username ของผู้ใช้ที่สมัคร
     * @return รายการของ ApplicationWithJob
     */
    @Transaction
    @Query("SELECT * FROM applications_table WHERE applicant_username = :username ORDER BY id DESC")
    List<ApplicationWithJob> getApplicationsWithJobsForUser(String username);
}
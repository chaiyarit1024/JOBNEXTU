// ตรวจสอบให้แน่ใจว่า package name ถูกต้องตามโครงสร้างไฟล์
package com.example.jobnextu.Model;

import androidx.room.Embedded;
import androidx.room.Relation;

/**
 * POJO (Plain Old Java Object) สำหรับเก็บข้อมูลที่มีความสัมพันธ์กัน
 * ระหว่างตาราง Application และตาราง Job
 *
 * คลาสนี้ไม่ได้เป็นตารางในฐานข้อมูล แต่ใช้เป็น "ผลลัพธ์" ของคำสั่ง Query ที่มีการ JOIN ข้อมูล
 */
public class ApplicationWithJob {

    /**
     * @Embedded บอกให้ Room นำคอลัมน์ทั้งหมดของ Application Entity
     * มาใส่ไว้ในผลลัพธ์ของ Query นี้โดยตรง
     */
    @Embedded
    public Application application;

    /**
     * @Relation สร้างความสัมพันธ์ระหว่าง 2 ตาราง
     * - parentColumn: คือชื่อคอลัมน์ใน Entity ที่ถูก @Embedded (ในที่นี้คือ 'job_id' จาก Application)
     * - entityColumn: คือชื่อคอลัมน์ใน Entity ที่จะนำมาเชื่อม (ในที่นี้คือ 'id' จาก Job)
     *
     * Room จะทำการค้นหา Job ที่มี 'id' ตรงกับ 'job_id' ของ Application
     * แล้วนำผลลัพธ์มาใส่ในฟิลด์ 'job' นี้โดยอัตโนมัติ
     */
    @Relation(
            parentColumn = "job_id",
            entityColumn = "id"
    )
    public Job job;
}
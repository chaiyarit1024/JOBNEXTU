package com.example.jobnextu.Model; // กำหนดแพ็กเกจให้ตรงกับโครงสร้างของโปรเจกต์

import androidx.room.ColumnInfo; // ใช้ระบุชื่อคอลัมน์ในฐานข้อมูล
import androidx.room.Entity; // ใช้ระบุว่าเป็น Entity (ตาราง)
import androidx.room.ForeignKey; // ใช้กำหนด Foreign Key ระหว่างตาราง
import androidx.room.PrimaryKey; // ใช้ระบุ Primary Key ของตาราง

import com.example.jobnextu.DB.User; // นำเข้า Entity ของ User เพื่อเชื่อม foreign key

/**
 * Entity Class ที่ใช้เป็นแม่แบบสำหรับตาราง "applications_table"
 * เก็บข้อมูลใบสมัครแต่ละใบของผู้ใช้
 */
@Entity(
        tableName = "applications_table", // ตั้งชื่อตารางในฐานข้อมูล
        foreignKeys = {
                // Foreign Key เชื่อมกับตาราง User (applicant_username → username)
                @ForeignKey(
                        entity = User.class, // ตารางต้นทาง (User)
                        parentColumns = "username", // คอลัมน์ในตาราง User
                        childColumns = "applicant_username", // คอลัมน์ในตารางนี้
                        onDelete = ForeignKey.CASCADE // ถ้าผู้ใช้ถูกลบ → ลบใบสมัครทั้งหมดของเขาด้วย
                ),
                // Foreign Key เชื่อมกับตาราง Job (job_id → id)
                @ForeignKey(
                        entity = Job.class, // ตารางต้นทาง (Job)
                        parentColumns = "id", // คอลัมน์ในตาราง Job
                        childColumns = "job_id", // คอลัมน์ในตารางนี้
                        onDelete = ForeignKey.CASCADE // ถ้างานถูกลบ → ลบใบสมัครทั้งหมดของงานนั้นด้วย
                )
        }
)
public class Application {

    @PrimaryKey(autoGenerate = true) // คีย์หลักของตารางและให้ Room สร้างอัตโนมัติ
    private int id;

    @ColumnInfo(name = "applicant_username", index = true) // สร้าง index เพื่อค้นหาได้เร็วขึ้น
    private String applicantUsername; // ชื่อผู้ใช้ที่ส่งใบสมัคร (username ของผู้สมัคร)

    @ColumnInfo(name = "job_id", index = true) // สร้าง index สำหรับค้นหาใบสมัครตามงาน
    private int jobId; // รหัสของงานที่ผู้สมัครเลือกสมัคร

    @ColumnInfo(name = "applicant_name") // ระบุชื่อคอลัมน์ใน DB
    private String applicantName; // ชื่อเต็มของผู้สมัคร

    @ColumnInfo(name = "applicant_phone") // ระบุชื่อคอลัมน์
    private String applicantPhone; // เบอร์โทรศัพท์ของผู้สมัคร

    @ColumnInfo(name = "applicant_message") // ระบุชื่อคอลัมน์
    private String applicantMessage; // ข้อความแนะนำตัวหรือเหตุผลที่สมัคร

    // สถานะของใบสมัคร: “Pending”, “Accepted”, “Rejected”
    @ColumnInfo(name = "status", defaultValue = "Pending") // มีค่าเริ่มต้นเป็น Pending
    private String status;

    /**
     * Constructor หลักสำหรับสร้างใบสมัครใหม่
     * จะใช้เมื่อผู้ใช้กรอกฟอร์มสมัครงาน
     */
    public Application(String applicantUsername, int jobId, String applicantName, String applicantPhone, String applicantMessage) {
        this.applicantUsername = applicantUsername; // เซ็ตชื่อผู้สมัคร
        this.jobId = jobId; // เซ็ต ID งานที่สมัคร
        this.applicantName = applicantName; // เซ็ตชื่อเต็ม
        this.applicantPhone = applicantPhone; // เซ็ตเบอร์โทร
        this.applicantMessage = applicantMessage; // เซ็ตข้อความสมัคร
        this.status = "Pending"; // ตั้งสถานะเริ่มต้นเป็น “รอพิจารณา”
    }

    // --- Getters (อ่านค่า) ---
    public int getId() { return id; } // คืนค่า id
    public String getApplicantUsername() { return applicantUsername; } // คืนค่า username ของผู้สมัคร
    public int getJobId() { return jobId; } // คืนค่า id งานที่สมัคร
    public String getApplicantName() { return applicantName; } // คืนค่าชื่อผู้สมัคร
    public String getApplicantPhone() { return applicantPhone; } // คืนค่าเบอร์โทร
    public String getApplicantMessage() { return applicantMessage; } // คืนค่าข้อความแนะนำตัว
    public String getStatus() { return status; } // คืนค่าสถานะของใบสมัคร

    // --- Setters (แก้ไขค่า) ---
    public void setId(int id) { this.id = id; } // ตั้งค่า id (Room จะจัดการอัตโนมัติ)
    public void setStatus(String status) { this.status = status; } // เปลี่ยนสถานะของใบสมัคร
}

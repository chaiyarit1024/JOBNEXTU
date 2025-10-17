package com.example.jobnextu.Model; // ระบุแพ็กเกจของคลาสให้อยู่ในโฟลเดอร์ Model

import androidx.room.ColumnInfo; // ใช้กำหนดชื่อคอลัมน์ในฐานข้อมูล
import androidx.room.Entity; // ระบุว่าคลาสนี้เป็น Entity (ตารางในฐานข้อมูล)
import androidx.room.Ignore; // ใช้บอกให้ Room ละเว้น constructor ที่ไม่ต้องการ map
import androidx.room.PrimaryKey; // ใช้กำหนดคอลัมน์ Primary Key ของตาราง

/**
 * Entity สำหรับตาราง "jobs_table"
 * ใช้เก็บข้อมูลงานที่ผู้ใช้โพสต์ในระบบ JobNextU
 */
@Entity(tableName = "jobs_table")
public class Job {

    @PrimaryKey(autoGenerate = true) // Primary Key โดยให้ Room สร้างค่า id อัตโนมัติ
    private int id;

    @ColumnInfo(name = "job_title") // ชื่อคอลัมน์ในฐานข้อมูล
    private String title; // ชื่อตำแหน่งงาน

    @ColumnInfo(name = "company_name") // ชื่อคอลัมน์ใน DB
    private String company; // ชื่อบริษัทหรือสถานที่ทำงาน

    @ColumnInfo(name = "job_wage") // ชื่อคอลัมน์
    private String wage; // ค่าจ้างหรือรายได้

    @ColumnInfo(name = "latitude") // พิกัดละติจูดของสถานที่ทำงาน
    private double latitude;

    @ColumnInfo(name = "longitude") // พิกัดลองจิจูดของสถานที่ทำงาน
    private double longitude;

    @ColumnInfo(name = "author_username") // ชื่อผู้ใช้ที่โพสต์งานนี้
    private String authorUsername;

    @ColumnInfo(name = "job_type", defaultValue = "Part-time") // ประเภทงาน (ค่าเริ่มต้นคือพาร์ทไทม์)
    private String jobType;

    @Ignore // บอก Room ว่าไม่ต้องใช้ constructor นี้ในการสร้าง object จากฐานข้อมูล
    public Job() {} // Constructor ว่าง ใช้สำหรับตอนสร้าง object ชั่วคราว

    /**
     * Constructor หลัก ใช้ตอนสร้างข้อมูลงานใหม่
     * @param title ชื่อของงาน
     * @param company ชื่อบริษัท/องค์กร
     * @param wage ค่าจ้าง
     * @param latitude พิกัดละติจูดของสถานที่ทำงาน
     * @param longitude พิกัดลองจิจูดของสถานที่ทำงาน
     * @param authorUsername ผู้โพสต์งาน
     * @param jobType ประเภทงาน เช่น Full-time / Part-time
     */
    public Job(String title, String company, String wage, double latitude, double longitude, String authorUsername, String jobType) {
        this.title = title; // เซ็ตชื่อของงาน
        this.company = company; // เซ็ตชื่อบริษัท
        this.wage = wage; // เซ็ตค่าจ้าง
        this.latitude = latitude; // เซ็ตละติจูด
        this.longitude = longitude; // เซ็ตลองจิจูด
        this.authorUsername = authorUsername; // เซ็ตชื่อผู้โพสต์
        this.jobType = jobType; // เซ็ตประเภทของงาน
    }

    // --- Getter และ Setter สำหรับเข้าถึง/แก้ไขค่าฟิลด์ต่าง ๆ ---

    public int getId() { return id; } // คืนค่า id ของงาน
    public void setId(int id) { this.id = id; } // เซ็ตค่า id (Room จะจัดการให้เวลา insert)

    public String getTitle() { return title; } // คืนค่าชื่อของงาน
    public void setTitle(String title) { this.title = title; } // ตั้งค่าชื่อของงาน

    public String getCompany() { return company; } // คืนชื่อบริษัท
    public void setCompany(String company) { this.company = company; } // ตั้งชื่อบริษัท

    public String getWage() { return wage; } // คืนค่าจ้าง
    public void setWage(String wage) { this.wage = wage; } // ตั้งค่าค่าจ้าง

    public double getLatitude() { return latitude; } // คืนค่าละติจูด
    public void setLatitude(double latitude) { this.latitude = latitude; } // ตั้งค่าละติจูด

    public double getLongitude() { return longitude; } // คืนค่าลองจิจูด
    public void setLongitude(double longitude) { this.longitude = longitude; } // ตั้งค่าลองจิจูด

    public String getAuthorUsername() { return authorUsername; } // คืนค่าชื่อผู้โพสต์งาน
    public void setAuthorUsername(String authorUsername) { this.authorUsername = authorUsername; } // ตั้งค่าชื่อผู้โพสต์งาน

    public String getJobType() { return jobType; } // คืนค่าประเภทงาน
    public void setJobType(String jobType) { this.jobType = jobType; } // ตั้งค่าประเภทงาน
}

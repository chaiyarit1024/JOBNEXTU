package com.example.jobnextu.DB;

import android.content.Context;
import androidx.annotation.NonNull; // ใช้เพื่อระบุว่าพารามิเตอร์หรือค่าที่ส่งกลับต้องไม่เป็น null
import androidx.room.Database; // ใช้ประกาศว่า class นี้คือ Database ของ Room
import androidx.room.Room; // ใช้สร้าง instance ของฐานข้อมูล
import androidx.room.RoomDatabase; // คลาสแม่ของ Room Database
import androidx.sqlite.db.SupportSQLiteDatabase; // ใช้สำหรับ callback ตอนสร้างฐานข้อมูล

// นำเข้า Entity (ตาราง) และ DAO (Data Access Object)
import com.example.jobnextu.Model.Application;
import com.example.jobnextu.Model.Job;
import com.example.jobnextu.DB.User;
import com.example.jobnextu.DB.JobDao;
import com.example.jobnextu.DB.UserDao;
import com.example.jobnextu.DB.ApplicationDao;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors; // ใช้สำหรับรันงานใน background thread

/**
 * คลาสหลักของฐานข้อมูล Room สำหรับแอป JobNextU
 * ✅ รวมทุก Entity (ตาราง)
 * ✅ รวมทุก DAO
 * ✅ มี Callback ตอนสร้างฐานข้อมูลครั้งแรก
 */
@Database(entities = {Job.class, User.class, Application.class}, version = 4, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    // ---------- ประกาศ DAO ----------
    // ใช้เชื่อมต่อกับแต่ละตารางผ่าน DAO (Data Access Object)
    public abstract JobDao jobDao();               // สำหรับตาราง Job
    public abstract UserDao userDao();             // สำหรับตาราง User
    public abstract ApplicationDao applicationDao(); // สำหรับตาราง Application (ใบสมัคร)

    // ---------- Singleton Pattern ----------
    // ใช้เพื่อให้ฐานข้อมูลนี้มีเพียง "หนึ่ง instance" เท่านั้นในระบบ
    private static volatile AppDatabase INSTANCE;

    // กำหนดจำนวน Thread ที่ใช้สำหรับเขียนข้อมูลใน Background
    private static final int NUMBER_OF_THREADS = 4;

    // สร้าง Thread Pool สำหรับรันคำสั่งฐานข้อมูลแบบ asynchronous
    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    /**
     * ---------- ฟังก์ชัน getDatabase() ----------
     * ใช้สำหรับสร้างหรือดึงฐานข้อมูลเดิมกลับมา (Singleton)
     * @param context Context ปัจจุบัน (มักเป็น Application Context)
     * @return Instance ของ AppDatabase
     */
    public static AppDatabase getDatabase(final Context context) {
        // ตรวจสอบว่ามี instance แล้วหรือยัง
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) { // ป้องกันการสร้างซ้ำพร้อมกันหลาย thread
                if (INSTANCE == null) {
                    // ใช้ Room.databaseBuilder เพื่อสร้างฐานข้อมูล
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(), // ใช้ Application Context เพื่อป้องกัน memory leak
                                    AppDatabase.class,               // คลาสฐานข้อมูล
                                    "jobnextu_database"              // ชื่อไฟล์ฐานข้อมูล
                            )
                            .addCallback(sRoomDatabaseCallback) // เพิ่ม Callback ตอนฐานข้อมูลถูกสร้าง
                            .fallbackToDestructiveMigration()   // ลบข้อมูลเก่าเมื่อ version เปลี่ยน (ไม่แนะนำใน production)
                            .build();                           // สร้าง instance
                }
            }
        }
        return INSTANCE; // คืน instance ที่มีอยู่แล้ว
    }

    /**
     * ---------- Callback ตอนสร้างฐานข้อมูลครั้งแรก ----------
     * ฟังก์ชันนี้จะถูกเรียกแค่ “ครั้งเดียว” ตอนที่ฐานข้อมูลถูกสร้างใหม่
     * (เช่น หลังจากติดตั้งแอปครั้งแรก)
     */
    private static final RoomDatabase.Callback sRoomDatabaseCallback = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);

            // ใช้ Thread Pool เพื่อรันคำสั่งใน Background
            databaseWriteExecutor.execute(() -> {
                // ดึง DAO ที่ต้องใช้
                UserDao userDao = INSTANCE.userDao();
                JobDao jobDao = INSTANCE.jobDao();

                // ---------- เพิ่มข้อมูลเริ่มต้นในตาราง User ----------
                // ผู้ใช้ประเภทนักศึกษา
                User studentUser = new User("student", "1234");
                studentUser.setFullName("Somsak Jaidee");
                userDao.insert(studentUser);

                // ผู้ใช้ประเภทผู้ดูแลระบบ
                User adminUser = new User("admin", "8888");
                adminUser.setFullName("Administrator");
                userDao.insert(adminUser);

                // ---------- เพิ่มข้อมูลเริ่มต้นในตาราง Job ----------
                // งานที่โพสต์โดย "admin"
                jobDao.insert(new Job(
                        "ผู้ช่วยสอนวิชา Data Science",          // ชื่อตำแหน่งงาน
                        "คณะวิศวกรรมศาสตร์",                   // ชื่อบริษัท / สถานที่
                        "฿150 / ชม.",                            // ค่าจ้าง
                        13.7649,                                 // ละติจูด (พิกัดแผนที่)
                        100.5383,                                // ลองจิจูด
                        "admin",                                 // ผู้โพสต์งาน
                        "Part-time"                              // ประเภทงาน
                ));

                jobDao.insert(new Job(
                        "พนักงานร้านกาแฟ",                     // ชื่อตำแหน่ง
                        "Starbucks @ Siam Paragon",              // สถานที่ทำงาน
                        "฿50 / ชม.",                             // ค่าจ้าง
                        13.7462,                                 // ละติจูด
                        100.5347,                                // ลองจิจูด
                        "admin",                                 // ผู้โพสต์
                        "Part-time"                              // ประเภทงาน
                ));
            });
        }
    };
}

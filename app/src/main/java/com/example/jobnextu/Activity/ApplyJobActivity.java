package com.example.jobnextu.Activity;

// นำเข้า class ที่จำเป็นทั้งหมด
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.jobnextu.DB.AppDatabase;
import com.example.jobnextu.databinding.ActivityApplyJobBinding;
import com.example.jobnextu.DB.User;

public class ApplyJobActivity extends AppCompatActivity {

    // ---------- ส่วนประกาศตัวแปรหลัก ----------

    // ใช้สำหรับเชื่อมกับ layout ผ่าน ViewBinding (แทน findViewById)
    private ActivityApplyJobBinding binding;

    // ใช้เชื่อมต่อกับฐานข้อมูล (Room Database)
    private AppDatabase db;

    // เก็บข้อมูลของงานและผู้ใช้ที่เข้าสู่ระบบ
    private int jobId;               // รหัสงานที่ผู้ใช้จะสมัคร
    private String jobTitle;         // ชื่อตำแหน่งงาน
    private String currentUsername;  // ชื่อผู้ใช้ที่เข้าสู่ระบบปัจจุบัน

    // ---------- ค่าคงที่ของ SharedPreferences ----------
    private static final String PREFS_NAME = "JobNextULoginPrefs"; // ชื่อไฟล์เก็บข้อมูลล็อกอิน
    private static final String KEY_LOGGED_IN_USERNAME = "loggedInUsername"; // key สำหรับชื่อผู้ใช้

    // ---------- เริ่มต้นเมื่อ Activity ถูกสร้าง ----------
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // ผูก layout XML กับคลาสนี้ด้วย ViewBinding
        binding = ActivityApplyJobBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // เรียกใช้งานฐานข้อมูลหลักของแอป (Room Database)
        db = AppDatabase.getDatabase(getApplicationContext());

        // ตั้งค่า Toolbar ให้มีปุ่มย้อนกลับ
        setupToolbar();

        // --- ขั้นตอนที่ 1: รับข้อมูลจากหน้า JobDetailActivity ---
        // รับรหัสงานที่ส่งมาผ่าน Intent (ถ้าไม่มีจะได้ -1)
        jobId = getIntent().getIntExtra("JOB_ID", -1);
        // รับชื่อตำแหน่งงานจาก Intent
        jobTitle = getIntent().getStringExtra("JOB_TITLE");
        // ดึงชื่อผู้ใช้ที่กำลังล็อกอินจาก SharedPreferences
        currentUsername = getCurrentLoggedInUsername();

        // ตรวจสอบว่าข้อมูลที่จำเป็นครบหรือไม่
        if (jobId == -1 || jobTitle == null || currentUsername == null) {
            // ถ้าไม่ครบ ให้แจ้งเตือนและปิดหน้า
            Toast.makeText(this, "Error: Invalid job data.", Toast.LENGTH_SHORT).show();
            finish();
            return; // ออกจากฟังก์ชันทันที
        }

        // แสดงชื่อตำแหน่งงานบนหน้าจอ เช่น “Applying for: Graphic Designer”
        binding.applyJobTitleTextView.setText("Applying for: " + jobTitle);

        // --- ขั้นตอนที่ 2: โหลดข้อมูลโปรไฟล์ของผู้ใช้มาแสดงในฟอร์ม ---
        loadInitialData();

        // --- ขั้นตอนที่ 3: เมื่อกดปุ่ม "Submit" จะไปยังหน้าตรวจสอบข้อมูล ---
        binding.submitApplicationButton.setOnClickListener(v -> proceedToReview());
    }

    // ---------- ฟังก์ชันตั้งค่า Toolbar ----------
    private void setupToolbar() {
        // กำหนด Toolbar จาก layout เป็น Toolbar หลักของ Activity
        setSupportActionBar(binding.toolbar);

        // ถ้ามี ActionBar ให้เปิดปุ่มย้อนกลับ (ลูกศรซ้ายบน)
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    // ---------- ฟังก์ชันดึงชื่อผู้ใช้จาก SharedPreferences ----------
    private String getCurrentLoggedInUsername() {
        // เปิดไฟล์ SharedPreferences ที่เก็บชื่อผู้ใช้ไว้
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        // คืนค่าชื่อผู้ใช้ ถ้าไม่มีจะได้ค่า null
        return prefs.getString(KEY_LOGGED_IN_USERNAME, null);
    }

    /**
     * ---------- ฟังก์ชันโหลดข้อมูลเริ่มต้นของผู้ใช้ ----------
     * ใช้เพื่อดึงชื่อเต็มของผู้ใช้จากฐานข้อมูล
     * แล้วนำไปแสดงในช่อง “ชื่อผู้สมัคร”
     */
    private void loadInitialData() {
        // ใช้ Thread แยก (background thread) เพื่อไม่ให้บล็อกหน้าจอ
        AppDatabase.databaseWriteExecutor.execute(() -> {

            // ค้นหาผู้ใช้ในฐานข้อมูลตามชื่อผู้ใช้ที่ล็อกอิน
            User user = db.userDao().findByUsername(currentUsername);

            // กลับมาอัปเดตข้อมูลบนหน้าจอ (UI Thread)
            runOnUiThread(() -> {
                if (user != null) {
                    // ถ้าพบผู้ใช้ ให้แสดงชื่อเต็มในช่องกรอกชื่อ
                    binding.applyNameEditText.setText(user.getFullName());
                }
            });
        });
    }

    /**
     * ---------- ฟังก์ชันเมื่อผู้ใช้กดปุ่ม "Submit" ----------
     * รวบรวมข้อมูลจากฟอร์มและส่งไปยังหน้า ReviewApplicationActivity
     */
    private void proceedToReview() {
        // ดึงค่าที่ผู้ใช้กรอกจากช่อง input ทั้งหมด
        String name = binding.applyNameEditText.getText().toString().trim();
        String phone = binding.applyPhoneEditText.getText().toString().trim();
        String message = binding.applyMessageEditText.getText().toString().trim();

        // ตรวจสอบว่ากรอกชื่อและเบอร์โทรครบหรือยัง
        if (name.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "กรุณากรอกชื่อและเบอร์โทรศัพท์", Toast.LENGTH_SHORT).show();
            return; // หยุดไม่ให้ไปต่อ
        }

        // สร้าง Intent เพื่อไปยังหน้า ReviewApplicationActivity
        Intent intent = new Intent(ApplyJobActivity.this, ReviewApplicationActivity.class);

        // ใส่ข้อมูลทั้งหมดที่ต้องใช้ในการตรวจสอบลงใน Intent
        intent.putExtra("JOB_ID", jobId);
        intent.putExtra("JOB_TITLE", jobTitle);
        intent.putExtra("USERNAME", currentUsername);
        intent.putExtra("APPLICANT_NAME", name);
        intent.putExtra("APPLICANT_PHONE", phone);
        intent.putExtra("APPLICANT_MESSAGE", message);

        // เริ่มหน้า ReviewApplicationActivity พร้อมส่งข้อมูลไปด้วย
        startActivity(intent);
    }

    // ---------- จัดการปุ่มย้อนกลับบน Toolbar ----------
    @Override
    public boolean onSupportNavigateUp() {
        // ปิด Activity นี้และกลับไปหน้าก่อนหน้า
        finish();
        return true;
    }
}

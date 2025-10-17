package com.example.jobnextu.Activity; // ระบุแพ็กเกจให้ตรงกับโครงสร้างของโปรเจกต์

import android.content.Intent; // สำหรับส่งต่อข้อมูลระหว่าง Activity
import android.os.Bundle; // สำหรับรับ/ส่งสถานะของ Activity
import android.widget.Toast; // ใช้แสดงข้อความแจ้งเตือนชั่วคราวบนหน้าจอ

import androidx.appcompat.app.AppCompatActivity; // Activity หลักที่ใช้ AppCompat รองรับ Toolbar

// นำเข้า class ที่จำเป็นสำหรับฐานข้อมูลและ ViewBinding
import com.example.jobnextu.DB.AppDatabase; // Room Database ของแอป
import com.example.jobnextu.databinding.ActivityReviewApplicationBinding; // ViewBinding ของ layout review application
import com.example.jobnextu.Model.Application; // โมเดลข้อมูลใบสมัครงาน (Entity)

public class ReviewApplicationActivity extends AppCompatActivity {

    // ---------- ส่วนประกาศตัวแปรหลัก ----------
    private ActivityReviewApplicationBinding binding; // ใช้เข้าถึง View ต่าง ๆ ใน layout โดยไม่ต้องใช้ findViewById()
    private AppDatabase db; // ตัวแปรเชื่อมต่อฐานข้อมูล Room

    @Override
    protected void onCreate(Bundle savedInstanceState) { // เริ่มต้นเมื่อ Activity ถูกสร้าง
        super.onCreate(savedInstanceState);

        // ผูก layout XML กับคลาสนี้ด้วย ViewBinding
        binding = ActivityReviewApplicationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // เชื่อมต่อกับฐานข้อมูลหลักของแอป
        db = AppDatabase.getDatabase(getApplicationContext());

        // ---------- ตั้งค่า Toolbar ----------
        setSupportActionBar(binding.toolbar); // กำหนด toolbar จาก layout ให้เป็น Toolbar หลักของ Activity
        if (getSupportActionBar() != null) { // ตรวจสอบว่ามี ActionBar อยู่หรือไม่
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // แสดงปุ่มย้อนกลับ (Back Arrow)
        }

        // ---------- ขั้นตอนที่ 1: รับข้อมูลทั้งหมดจากหน้า ApplyJobActivity ----------
        Intent intent = getIntent(); // ดึง Intent ที่ส่งมาจากหน้า ApplyJobActivity

        int jobId = intent.getIntExtra("JOB_ID", -1); // รหัสงาน
        String jobTitle = intent.getStringExtra("JOB_TITLE"); // ชื่อตำแหน่งงาน
        String username = intent.getStringExtra("USERNAME"); // ชื่อผู้ใช้ที่ล็อกอินอยู่
        String applicantName = intent.getStringExtra("APPLICANT_NAME"); // ชื่อผู้สมัคร
        String applicantPhone = intent.getStringExtra("APPLICANT_PHONE"); // เบอร์โทรศัพท์ผู้สมัคร
        String applicantMessage = intent.getStringExtra("APPLICANT_MESSAGE"); // ข้อความเพิ่มเติม

        // ---------- ขั้นตอนที่ 2: แสดงข้อมูลบนหน้าจอ ----------
        binding.reviewJobTitleTextView.setText(jobTitle); // แสดงชื่อตำแหน่งงานที่กำลังสมัคร
        binding.reviewNameTextView.setText(applicantName); // แสดงชื่อผู้สมัคร
        binding.reviewPhoneTextView.setText(applicantPhone); // แสดงเบอร์โทรศัพท์

        // ถ้ามีข้อความเพิ่มเติม → แสดงข้อความ, ถ้าไม่มีให้แสดงขีด "-"
        if (applicantMessage != null && !applicantMessage.isEmpty()) {
            binding.reviewMessageTextView.setText(applicantMessage);
        } else {
            binding.reviewMessageTextView.setText("-"); // ถ้าไม่ได้เขียนข้อความไว้ แสดงเครื่องหมายขีดแทน
        }

        // ---------- ขั้นตอนที่ 3: ตั้งค่าปุ่ม “ยืนยันการสมัคร (Confirm)” ----------
        binding.confirmApplicationButton.setOnClickListener(v -> {
            // เมื่อผู้ใช้กดปุ่ม → เรียกฟังก์ชัน submitFinalApplication() เพื่อบันทึกข้อมูลลงฐานข้อมูล
            submitFinalApplication(username, jobId, applicantName, applicantPhone, applicantMessage);
        });
    }

    /**
     * ---------- ฟังก์ชันบันทึกใบสมัครลงฐานข้อมูล ----------
     * เมื่อผู้ใช้กดยืนยัน ระบบจะสร้างอ็อบเจกต์ Application และบันทึกลง Room Database
     */
    private void submitFinalApplication(String username, int jobId, String name, String phone, String message) {

        // สร้างอ็อบเจกต์ Application ใหม่เพื่อเก็บข้อมูลใบสมัคร
        Application finalApplication = new Application(username, jobId, name, phone, message);

        // ใช้ Thread แยก (Background Thread) เพื่อเขียนข้อมูลลงฐานข้อมูล
        AppDatabase.databaseWriteExecutor.execute(() -> {

            // เรียกใช้ DAO เพื่อ insert ข้อมูลใบสมัคร
            db.applicationDao().insert(finalApplication);

            // กลับมาทำงานใน Main Thread เพื่อแสดงผลบน UI
            runOnUiThread(() -> {
                // แสดง Toast แจ้งว่าการสมัครสำเร็จ
                Toast.makeText(this, "ส่งใบสมัครสำเร็จ!", Toast.LENGTH_LONG).show();

                // ---------- กลับไปหน้า MainActivity ----------
                // FLAG_ACTIVITY_CLEAR_TOP → ล้าง Activity ทั้งหมดที่อยู่เหนือ MainActivity
                // FLAG_ACTIVITY_SINGLE_TOP → ถ้า MainActivity ยังอยู่ใน Stack จะไม่สร้างใหม่
                Intent mainIntent = new Intent(this, MainActivity.class);
                mainIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);

                // เปิดหน้า MainActivity
                startActivity(mainIntent);

                // ปิดหน้า ReviewApplicationActivity เพื่อไม่ให้กดย้อนกลับได้
                finish();
            });
        });
    }

    /**
     * ---------- ฟังก์ชันเมื่อกดปุ่ม Back บน Toolbar ----------
     */
    @Override
    public boolean onSupportNavigateUp() {
        finish(); // ปิดหน้านี้และกลับไปหน้า ApplyJobActivity
        return true;
    }
}

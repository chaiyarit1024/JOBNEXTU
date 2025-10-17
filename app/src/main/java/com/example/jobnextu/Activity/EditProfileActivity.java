// ตรวจสอบให้แน่ใจว่า package name ถูกต้องตามโครงสร้างไฟล์ในโปรเจกต์
package com.example.jobnextu.Activity;

// ----- ส่วน import -----
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.jobnextu.DB.AppDatabase;
import com.example.jobnextu.databinding.ActivityEditProfileBinding;
import com.example.jobnextu.DB.User;

// ----- คลาสหลักสำหรับหน้าแก้ไขโปรไฟล์ผู้ใช้ -----
public class EditProfileActivity extends AppCompatActivity {

    // ---------- ส่วนประกาศตัวแปรหลัก ----------

    // ใช้ ViewBinding เพื่อเข้าถึง View ต่าง ๆ ใน layout XML ได้โดยไม่ต้องใช้ findViewById()
    private ActivityEditProfileBinding binding;

    // ตัวแปรฐานข้อมูล (Room Database)
    private AppDatabase db;

    // เก็บข้อมูลของผู้ใช้ที่ล็อกอินอยู่ในขณะนี้ (เป็น Object ของ User)
    private User currentUser;

    // ชื่อผู้ใช้ที่ล็อกอินอยู่ปัจจุบัน (เก็บมาจาก SharedPreferences)
    private String currentUsername;

    // ---------- ค่าคงที่สำหรับ SharedPreferences ----------
    private static final String PREFS_NAME = "JobNextULoginPrefs";      // ชื่อไฟล์เก็บข้อมูลล็อกอิน
    private static final String KEY_LOGGED_IN_USERNAME = "loggedInUsername"; // ชื่อ key สำหรับชื่อผู้ใช้

    // ---------- ฟังก์ชันหลัก เมื่อ Activity ถูกสร้าง ----------
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // ผูก layout XML กับคลาสนี้ด้วย ViewBinding
        binding = ActivityEditProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // ดึง instance ของฐานข้อมูลหลักของแอป (Room)
        db = AppDatabase.getDatabase(getApplicationContext());

        // ตั้งค่า Toolbar ด้านบนของหน้า ให้มีปุ่มย้อนกลับ (Back)
        setupToolbar();

        // --- ขั้นตอนที่ 1: ดึงชื่อผู้ใช้ที่กำลังล็อกอินอยู่จาก SharedPreferences ---
        currentUsername = getCurrentLoggedInUsername();

        // --- ขั้นตอนที่ 2: ตรวจสอบว่าพบชื่อผู้ใช้หรือไม่ ---
        if (currentUsername != null) {
            // ถ้ามีชื่อผู้ใช้ → โหลดข้อมูลโปรไฟล์จากฐานข้อมูลมาแสดง
            loadUserProfile();
        } else {
            // ถ้าไม่มี → แสดงข้อความแจ้งเตือนและปิดหน้านี้
            Toast.makeText(this, "Error: Could not find user.", Toast.LENGTH_SHORT).show();
            finish();
        }

        // --- ขั้นตอนที่ 3: ตั้งค่าการทำงานของปุ่ม “Save” ---
        binding.saveProfileButton.setOnClickListener(v -> saveUserProfile());
    }

    /**
     * ---------- ฟังก์ชัน setupToolbar ----------
     * ใช้ตั้งค่า Toolbar บนสุดของหน้าให้สามารถกดย้อนกลับได้
     */
    private void setupToolbar() {
        setSupportActionBar(binding.toolbar); // กำหนด toolbar จาก layout ให้เป็น Toolbar หลักของ Activity

        // ตรวจสอบว่ามี ActionBar หรือไม่ แล้วค่อยเปิดปุ่มย้อนกลับ
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);  // แสดงปุ่มลูกศรย้อนกลับ
            getSupportActionBar().setDisplayShowTitleEnabled(true); // แสดงชื่อ Activity บน Toolbar
        }
    }

    /**
     * ---------- ฟังก์ชัน getCurrentLoggedInUsername ----------
     * ใช้เพื่อดึงชื่อผู้ใช้ที่ล็อกอินอยู่จาก SharedPreferences
     */
    private String getCurrentLoggedInUsername() {
        // เปิดไฟล์ SharedPreferences ด้วยชื่อ PREFS_NAME
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        // คืนค่าชื่อผู้ใช้ที่ถูกเก็บไว้ ถ้าไม่มีจะได้ค่า null
        return prefs.getString(KEY_LOGGED_IN_USERNAME, null);
    }

    /**
     * ---------- ฟังก์ชัน loadUserProfile ----------
     * ใช้โหลดข้อมูลโปรไฟล์ของผู้ใช้จากฐานข้อมูลมาแสดงในช่องกรอก
     */
    private void loadUserProfile() {
        // ใช้ Thread แยก (background thread) เพื่อไม่ให้บล็อก UI
        AppDatabase.databaseWriteExecutor.execute(() -> {
            // ดึงข้อมูลผู้ใช้จากฐานข้อมูล โดยใช้ชื่อผู้ใช้เป็นเงื่อนไข
            currentUser = db.userDao().findByUsername(currentUsername);

            // อัปเดตข้อมูลบนหน้าจอใน Main Thread (UI Thread)
            runOnUiThread(() -> {
                if (currentUser != null) {
                    // แสดงข้อมูลของผู้ใช้ในช่องกรอกต่าง ๆ
                    binding.editFullNameEditText.setText(currentUser.getFullName());
                    binding.editUniversityEditText.setText(currentUser.getUniversity());
                    binding.editEmailEditText.setText(currentUser.getEmail());
                }
            });
        });
    }

    /**
     * ---------- ฟังก์ชัน saveUserProfile ----------
     * เมื่อผู้ใช้กดปุ่ม Save → ระบบจะอัปเดตข้อมูลในฐานข้อมูล
     */
    private void saveUserProfile() {
        // ดึงค่าที่ผู้ใช้กรอกใหม่จาก EditText แต่ละช่อง
        String fullName = binding.editFullNameEditText.getText().toString().trim();
        String university = binding.editUniversityEditText.getText().toString().trim();
        String email = binding.editEmailEditText.getText().toString().trim();

        // ตรวจสอบว่ามี currentUser ที่จะอัปเดตหรือไม่
        if (currentUser != null) {
            // อัปเดตค่าที่ผู้ใช้กรอกใหม่เข้าไปใน Object currentUser
            currentUser.setFullName(fullName);
            currentUser.setUniversity(university);
            currentUser.setEmail(email);

            // บันทึกข้อมูลกลับเข้าสู่ฐานข้อมูลใน Thread แยก
            AppDatabase.databaseWriteExecutor.execute(() -> {
                // เรียก DAO เพื่ออัปเดตข้อมูลผู้ใช้
                db.userDao().update(currentUser);

                // กลับมาที่ Main Thread เพื่อแจ้งผลลัพธ์
                runOnUiThread(() -> {
                    Toast.makeText(this, "บันทึกโปรไฟล์สำเร็จ!", Toast.LENGTH_SHORT).show();
                    finish(); // ปิดหน้านี้และกลับไปหน้าโปรไฟล์
                });
            });
        } else {
            // ถ้า currentUser เป็น null → ไม่สามารถบันทึกได้
            Toast.makeText(this, "Error: Could not save profile.", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * ---------- ฟังก์ชัน onSupportNavigateUp ----------
     * เมื่อผู้ใช้กดปุ่มย้อนกลับบน Toolbar → ปิดหน้านี้
     */
    @Override
    public boolean onSupportNavigateUp() {
        finish(); // ปิด Activity ปัจจุบัน
        return true;
    }
}

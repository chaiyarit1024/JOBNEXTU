package com.example.jobnextu.Activity; // กำหนดแพ็กเกจของคลาสให้ตรงกับโครงสร้างโปรเจกต์

import android.content.Context; // ใช้สำหรับเข้าถึงทรัพยากรบริบท (เช่น SharedPreferences)
import android.content.Intent;  // ใช้สร้าง Intent เพื่อเปิด Activity อื่น
import android.content.SharedPreferences; // สำหรับเก็บ/อ่านสถานะการล็อกอิน
import android.os.Bundle; // สำหรับรับ/ส่งสถานะของ Activity
import android.text.Editable; // ใช้กับ TextWatcher (afterTextChanged เป็นต้น)
import android.text.TextWatcher; // ใช้ดักจับการพิมพ์ใน EditText
import android.view.KeyEvent; // ใช้ตรวจจับปุ่มกดบนคีย์บอร์ด (เช่น DEL)
import android.widget.EditText; // ช่องกรอกตัวอักษร (OTP 4 หลัก)
import android.widget.Toast; // แสดงข้อความสั้น ๆ บนหน้าจอ

import androidx.appcompat.app.AppCompatActivity; // Base class ของ Activity แบบ AppCompat

import com.example.jobnextu.databinding.ActivityLoginBinding; // ViewBinding ของ layout activity_login.xml
import com.example.jobnextu.Repository.UserRepository; // ชั้นกลางติดต่อฐานข้อมูลผู้ใช้

public class LoginActivity extends AppCompatActivity { // คลาสหลักของหน้าเข้าสู่ระบบ

    private ActivityLoginBinding binding; // ตัวแปร ViewBinding เพื่อเข้าถึงวิวใน layout
    private UserRepository userRepository; // ตัวเชื่อมต่อข้อมูลผู้ใช้ (DAO/DB ผ่าน Repository)

    private static final String PREFS_NAME = "JobNextULoginPrefs"; // ชื่อไฟล์ SharedPreferences
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn"; // คีย์บอกสถานะล็อกอินแล้วหรือยัง
    private static final String KEY_LOGGED_IN_USERNAME = "loggedInUsername"; // คีย์เก็บชื่อผู้ใช้ที่ล็อกอิน
    private SharedPreferences sharedPreferences; // ออบเจ็กต์ SharedPreferences สำหรับอ่าน/เขียนค่า
    private EditText[] otpEditTexts; // อาร์เรย์เก็บช่อง OTP ทั้ง 4 ช่อง

    @Override
    protected void onCreate(Bundle savedInstanceState) { // เมธอดเริ่มต้นเมื่อ Activity สร้างขึ้น
        super.onCreate(savedInstanceState); // เรียกใช้งานของคลาสแม่
        binding = ActivityLoginBinding.inflate(getLayoutInflater()); // สร้าง ViewBinding จาก layout
        setContentView(binding.getRoot()); // แสดงผล layout ผ่าน root view

        userRepository = new UserRepository(getApplication()); // สร้าง Repository สำหรับค้นหาผู้ใช้
        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE); // เปิดไฟล์ SharedPreferences

        if (isUserLoggedIn()) { // ตรวจสอบว่าผู้ใช้ล็อกอินค้างอยู่หรือไม่
            navigateToMain(); // ถ้าล็อกอินอยู่แล้ว → ไปหน้า Main ทันที
            return; // จบการทำงาน onCreate ไม่ต้องเซ็ตลิสเนอร์อื่น
        }

        initViewsAndListeners(); // ตั้งค่ามุมมองและตัวดักจับเหตุการณ์ต่าง ๆ
    }

    private boolean isUserLoggedIn() { // เช็คสถานะล็อกอินจาก SharedPreferences
        return sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false); // ถ้าไม่มีค่าให้คืน false
    }

    private void navigateToMain() { // ไปหน้า MainActivity
        Intent intent = new Intent(LoginActivity.this, MainActivity.class); // สร้าง Intent ไป MainActivity
        startActivity(intent); // เริ่ม Activity ใหม่
        finish(); // ปิดหน้า Login เพื่อไม่ให้กดย้อนกลับกลับมาหน้านี้
    }

    private void initViewsAndListeners() { // เมธอดรวมสำหรับผูกวิวและลิสเนอร์
        otpEditTexts = new EditText[]{ // กำหนดอาร์เรย์ OTP 4 ช่อง
                binding.otpEditText1, binding.otpEditText2, binding.otpEditText3, binding.otpEditText4
        };
        setupOtpListeners(); // ตั้งค่าการย้ายโฟกัส/ลบถอยหลังของ OTP
        binding.loginButton.setOnClickListener(v -> handleLogin()); // กดปุ่ม Login → ตรวจสอบเข้าสู่ระบบ
    }

    private void setupOtpListeners() { // ตั้งค่า behavior ให้ช่อง OTP ทั้ง 4 ช่อง
        for (int i = 0; i < otpEditTexts.length; i++) { // วนผ่านทุกช่อง
            final int currentIndex = i; // เก็บ index ปัจจุบันไว้ใช้ใน inner class
            otpEditTexts[currentIndex].addTextChangedListener(new TextWatcher() { // ใส่ TextWatcher ให้ช่องนี้
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {} // ไม่ใช้
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {} // ไม่ใช้
                @Override
                public void afterTextChanged(Editable s) { // หลังพิมพ์เสร็จ
                    if (s.length() == 1 && currentIndex < otpEditTexts.length - 1) { // ถ้ามี 1 ตัวและยังไม่ใช่ช่องสุดท้าย
                        otpEditTexts[currentIndex + 1].requestFocus(); // ย้ายโฟกัสไปช่องถัดไปอัตโนมัติ
                    }
                }
            });
            otpEditTexts[currentIndex].setOnKeyListener((v, keyCode, event) -> { // ดักจับปุ่มบนคีย์บอร์ด
                if (keyCode == KeyEvent.KEYCODE_DEL && event.getAction() == KeyEvent.ACTION_DOWN) { // ถ้ากดลบ (DEL)
                    if (otpEditTexts[currentIndex].getText().toString().isEmpty() && currentIndex > 0) { // ถ้าช่องนี้ว่างและไม่ใช่อันแรก
                        otpEditTexts[currentIndex - 1].requestFocus(); // ย้ายโฟกัสกลับช่องก่อนหน้า
                    }
                }
                return false; // คืน false เพื่อให้ระบบประมวลผลเหตุการณ์ต่อไปตามปกติ
            });
        }
    }

    private void handleLogin() { // เมธอดเมื่อกดปุ่มเข้าสู่ระบบ
        String enteredUsername = binding.usernameEditText.getText().toString().trim(); // อ่านชื่อผู้ใช้จากช่องกรอก
        String enteredPassword = getPasswordFromOtpFields(); // อ่านรหัสผ่านจาก 4 ช่อง OTP รวมกัน

        if (enteredUsername.isEmpty() || enteredPassword.length() < 4) { // ตรวจสอบความครบถ้วนขั้นต่ำ
            Toast.makeText(this, "กรุณากรอกข้อมูลให้ครบถ้วน", Toast.LENGTH_SHORT).show(); // แจ้งเตือนให้กรอกให้ครบ
            return; // ไม่ไปต่อ
        }

        userRepository.findUserByUsername(enteredUsername, user -> { // ค้นผู้ใช้จากฐานข้อมูลแบบ async (ผ่าน callback)
            runOnUiThread(() -> { // กลับมาอัปเดต UI ใน main thread
                if (user != null && user.getPassword().equals(enteredPassword)) { // ถ้าพบผู้ใช้และรหัสผ่านตรง
                    saveLoginState(user.getUsername()); // เก็บสถานะล็อกอินและชื่อผู้ใช้
                    navigateToMain(); // ไปหน้า Main
                } else { // กรณีชื่อผู้ใช้ไม่เจอหรือรหัสไม่ตรง
                    Toast.makeText(LoginActivity.this, "Username หรือ Password ไม่ถูกต้อง", Toast.LENGTH_SHORT).show(); // แจ้งเตือน
                }
            });
        });
    }

    private String getPasswordFromOtpFields() { // รวมข้อความจากช่อง OTP 4 ช่องให้เป็นรหัสผ่านเดียว
        StringBuilder passwordBuilder = new StringBuilder(); // ตัวช่วยต่อสตริงอย่างมีประสิทธิภาพ
        for (EditText editText : otpEditTexts) { // วนทุกช่อง
            passwordBuilder.append(editText.getText().toString()); // ต่อข้อความจากแต่ละช่อง
        }
        return passwordBuilder.toString(); // คืนรหัสผ่านที่รวมแล้ว
    }

    private void saveLoginState(String username) { // บันทึกสถานะล็อกอินลง SharedPreferences
        SharedPreferences.Editor editor = sharedPreferences.edit(); // ขอ editor เพื่อแก้ไขค่า
        editor.putBoolean(KEY_IS_LOGGED_IN, true); // ตั้งสถานะว่าเข้าสู่ระบบแล้ว
        editor.putString(KEY_LOGGED_IN_USERNAME, username); // เก็บชื่อผู้ใช้ปัจจุบัน
        editor.apply(); // เขียนค่าแบบ async (แนะนำกว่าคำสั่ง commit สำหรับ UI)
    }
}

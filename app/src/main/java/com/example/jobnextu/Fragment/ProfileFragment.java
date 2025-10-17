package com.example.jobnextu.Fragment; // กำหนดแพ็กเกจให้ตรงกับโครงสร้างโปรเจกต์

import android.content.Context; // ใช้สำหรับเข้าถึง SharedPreferences
import android.content.Intent; // ใช้สำหรับเปิด Activity อื่นและส่งค่าไปด้วย
import android.content.SharedPreferences; // ใช้เก็บ/อ่านสถานะการล็อกอินและข้อมูลผู้ใช้
import android.os.Bundle; // สำหรับจัดการสถานะของ Fragment
import android.view.LayoutInflater; // สำหรับ inflate layout ให้เป็น View
import android.view.View; // ตัวแทนขององค์ประกอบ UI
import android.view.ViewGroup; // คอนเทนเนอร์ของ View ใน Fragment
// ... (imports) // หมายเหตุ: มี import อื่น ๆ ในไฟล์จริงที่ไม่แสดงตรงนี้
import androidx.annotation.NonNull; // ระบุว่าค่าหรือพารามิเตอร์ห้ามเป็น null
import androidx.annotation.Nullable; // ระบุว่าสามารถเป็น null ได้
import androidx.fragment.app.Fragment; // คลาสแม่ของ Fragment

import com.example.jobnextu.Activity.EditProfileActivity; // Activity สำหรับแก้ไขโปรไฟล์
import com.example.jobnextu.Activity.LoginActivity; // Activity หน้าเข้าสู่ระบบ
import com.example.jobnextu.Repository.UserRepository; // ชั้นกลางติดต่อฐานข้อมูลผู้ใช้
import com.example.jobnextu.databinding.FragmentProfileBinding; // ViewBinding ของ fragment_profile.xml

public class ProfileFragment extends Fragment { // สร้างคลาส Fragment แสดงโปรไฟล์ผู้ใช้

    private FragmentProfileBinding binding; // ตัวแปร ViewBinding สำหรับเข้าถึง View ใน layout
    private UserRepository userRepository; // ตัวแปร Repository สำหรับดึงข้อมูลผู้ใช้จาก DB
    private static final String PREFS_NAME = "JobNextULoginPrefs"; // ชื่อไฟล์ SharedPreferences ที่เก็บสถานะล็อกอิน
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn"; // คีย์บูลีนบอกสถานะว่าล็อกอินอยู่หรือไม่
    private static final String KEY_LOGGED_IN_USERNAME = "loggedInUsername"; // คีย์ชื่อผู้ใช้ที่ล็อกอินปัจจุบัน

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) { // เรียกตอนสร้าง View ของ Fragment
        binding = FragmentProfileBinding.inflate(inflater, container, false); // ผูก ViewBinding กับ layout ของ Fragment
        userRepository = new UserRepository(requireActivity().getApplication()); // สร้าง Repository โดยใช้ Application context
        return binding.getRoot(); // คืนค่า root view เพื่อให้ระบบแสดงผล
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) { // เรียกหลังจาก View ถูกสร้างเสร็จ
        super.onViewCreated(view, savedInstanceState); // เรียกของคลาสแม่
        binding.editProfileButton.setOnClickListener(v -> { // ตั้งคลิกให้ปุ่ม "แก้ไขโปรไฟล์"
            startActivity(new Intent(getActivity(), EditProfileActivity.class)); // เปิดหน้า EditProfileActivity
        });
        binding.logoutButton.setOnClickListener(v -> performLogout()); // ตั้งคลิกให้ปุ่ม "ออกจากระบบ" → เรียกเมธอดออกจากระบบ
    }

    @Override
    public void onResume() { // เรียกทุกครั้งเมื่อ Fragment กลับมาอยู่หน้าโฟกัส
        super.onResume(); // เรียกของคลาสแม่
        loadUserProfile(); // โหลดข้อมูลโปรไฟล์ล่าสุดมาแสดง
    }

    private void loadUserProfile() { // เมธอดโหลดข้อมูลโปรไฟล์ผู้ใช้จากฐานข้อมูล
        if (getActivity() == null) return; // ถ้า Activity หายไป (เช่น ถูกปิด) ให้หยุดทำงานเพื่อกัน NPE
        SharedPreferences prefs = getActivity().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE); // เปิด SharedPreferences สำหรับอ่านข้อมูลล็อกอิน
        String username = prefs.getString(KEY_LOGGED_IN_USERNAME, null); // ดึงชื่อผู้ใช้ที่ล็อกอินอยู่ (ถ้าไม่มีจะได้ null)

        if (username != null) { // ถ้ามีชื่อผู้ใช้
            userRepository.findUserByUsername(username, user -> { // ดึงข้อมูลผู้ใช้จาก DB แบบ async ผ่าน Repository
                if (user != null && getActivity() != null) { // เช็คว่าพบผู้ใช้และ Activity ยังไม่ถูกทำลาย
                    getActivity().runOnUiThread(() -> { // กลับมาอัปเดต UI บน Main Thread
                        if (binding != null) { // เช็คว่า ViewBinding ยังใช้งานได้
                            binding.profileNameTextView.setText(user.getFullName()); // แสดงชื่อเต็มผู้ใช้
                            binding.universityTextView.setText(user.getUniversity()); // แสดงมหาวิทยาลัย/สังกัด
                            binding.emailTextView.setText(user.getEmail()); // แสดงอีเมล
                        }
                    });
                }
            });
        }
    }

    private void performLogout() { // เมธอดสำหรับออกจากระบบ
        if (getActivity() == null) return; // ป้องกันกรณี Activity หาย
        SharedPreferences sharedPreferences = getActivity().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE); // เปิด SharedPreferences
        SharedPreferences.Editor editor = sharedPreferences.edit(); // สร้าง editor เพื่อแก้ไขค่า
        editor.putBoolean(KEY_IS_LOGGED_IN, false); // เซ็ตสถานะว่า "ไม่ได้ล็อกอิน"
        editor.remove(KEY_LOGGED_IN_USERNAME); // ลบชื่อผู้ใช้ที่ล็อกอินออก
        editor.apply(); // บันทึกการเปลี่ยนแปลงแบบ async

        Intent intent = new Intent(getActivity(), LoginActivity.class); // สร้าง Intent ไปหน้า Login
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK); // เคลียร์ back stack ทั้งหมด แล้วเริ่ม task ใหม่
        startActivity(intent); // เปิดหน้า LoginActivity
        getActivity().finish(); // ปิด Activity ปัจจุบัน (โฮสต์ของ Fragment นี้)
    }

    @Override
    public void onDestroyView() { // เรียกเมื่อ View ของ Fragment ถูกทำลาย
        super.onDestroyView(); // เรียกของคลาสแม่
        binding = null; // เคลียร์ ViewBinding เพื่อป้องกัน Memory Leak
    }
}

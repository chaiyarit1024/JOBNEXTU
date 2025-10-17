// ตรวจสอบให้แน่ใจว่า package name ถูกต้องตามโครงสร้างไฟล์ในโปรเจกต์
package com.example.jobnextu.Activity;

import android.Manifest; // ใช้สำหรับขอสิทธิ์การแจ้งเตือน (Android 13 ขึ้นไป)
import android.content.pm.PackageManager; // ใช้ตรวจสอบสิทธิ์ของแอป
import android.os.Build; // ใช้ตรวจสอบเวอร์ชันของระบบ Android
import android.os.Bundle; // สำหรับเก็บสถานะของ Activity

// นำเข้า class ที่เกี่ยวกับ Activity และ Fragment
import androidx.activity.result.ActivityResultLauncher; // ใช้เปิด Activity สำหรับขอผลลัพธ์ (เช่น ขอ permission)
import androidx.activity.result.contract.ActivityResultContracts; // ใช้กำหนดรูปแบบการขอสิทธิ์
import androidx.appcompat.app.AppCompatActivity; // Base class ของ Activity แบบ AppCompat
import androidx.core.content.ContextCompat; // ใช้ตรวจสอบสิทธิ์ (permission)
import androidx.fragment.app.Fragment; // ตัวแทนของหน้าย่อย (Fragment)
import androidx.fragment.app.FragmentManager; // จัดการ Fragment หลายตัว
import androidx.fragment.app.FragmentTransaction; // ใช้สลับ/แทนที่ Fragment

// import ทรัพยากรและ fragment ต่าง ๆ ที่ใช้ในหน้า Main
import com.example.jobnextu.R;
import com.example.jobnextu.databinding.ActivityMainBinding;
import com.example.jobnextu.Fragment.HomeFragment;
import com.example.jobnextu.Fragment.MyJobsFragment;
import com.example.jobnextu.Fragment.PostJobFragment;
import com.example.jobnextu.Fragment.ProfileFragment;
// --- ลบ SavedJobsFragment ออกแล้ว เพราะไม่ได้ใช้ ---
// import com.example.jobnextu.fragment.SavedJobsFragment;
import com.example.jobnextu.utils.NotificationHelper; // คลาสช่วยสร้าง Notification Channel

// ----- คลาสหลักของแอป MainActivity -----
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding; // ใช้ ViewBinding แทน findViewById()

    // ตัวแปร launcher สำหรับขอสิทธิ์การแจ้งเตือน (Notification Permission)
    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                // ถ้าผู้ใช้กดอนุญาตหรือปฏิเสธ ยังไม่ต้องทำอะไรเพิ่มเติม
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) { // ฟังก์ชันเริ่มต้นเมื่อ Activity ถูกสร้าง
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater()); // ผูก layout กับ ViewBinding
        setContentView(binding.getRoot()); // แสดงผล layout ของหน้า Main

        // สร้าง Notification Channel สำหรับ Android 8.0+ (จำเป็นสำหรับแสดง Notification)
        NotificationHelper.createNotificationChannel(this);

        // ขอสิทธิ์การแจ้งเตือน (เฉพาะ Android 13+)
        askNotificationPermission();

        // ตั้งค่าการทำงานของ Bottom Navigation (เมนูด้านล่าง)
        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId(); // รับ id ของเมนูที่ถูกเลือก

            if (itemId == R.id.nav_home) { // ถ้ากดเมนู "Home"
                loadFragment(new HomeFragment()); // โหลดหน้า HomeFragment
            } else if (itemId == R.id.nav_post_job) { // ถ้ากดเมนู "Post Job"
                loadFragment(new PostJobFragment()); // โหลดหน้าโพสต์งาน
            }
            // --- ลบ case nav_saved ออก เนื่องจากไม่ได้ใช้แล้ว ---
            // else if (itemId == R.id.nav_saved) {
            //     loadFragment(new SavedJobsFragment());
            // }
            else if (itemId == R.id.nav_my_jobs) { // ถ้ากดเมนู "My Jobs"
                loadFragment(new MyJobsFragment()); // โหลดหน้ารายการงานของฉัน
            } else if (itemId == R.id.nav_profile) { // ถ้ากดเมนู "Profile"
                loadFragment(new ProfileFragment()); // โหลดหน้าโปรไฟล์
            }

            return true; // คืนค่า true เพื่อบอกว่าการเลือกเมนูสำเร็จ
        });

        // --- แสดงหน้า Home เป็นหน้าแรก เมื่อเปิดแอปครั้งแรก ---
        if (savedInstanceState == null) {
            binding.bottomNavigation.setSelectedItemId(R.id.nav_home); // กำหนด tab เริ่มต้น = Home
        }
    }

    /**
     * ฟังก์ชันสำหรับขอสิทธิ์การแจ้งเตือน
     * (เฉพาะ Android 13 ขึ้นไป)
     */
    private void askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) { // ถ้าเป็น Android 13 หรือใหม่กว่า
            // ตรวจสอบว่ามีสิทธิ์ POST_NOTIFICATIONS แล้วหรือยัง
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                // ถ้ายังไม่มีสิทธิ์ → ขอสิทธิ์จากผู้ใช้
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        }
    }

    /**
     * ฟังก์ชันโหลด Fragment เข้าใน container หลัก
     * @param fragment Fragment ที่ต้องการแสดงผล
     */
    private void loadFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager(); // ดึงตัวจัดการ Fragment
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction(); // เริ่มต้นการทำธุรกรรม Fragment
        fragmentTransaction.replace(R.id.fragment_container, fragment); // แทนที่ Fragment เดิมด้วย Fragment ใหม่
        fragmentTransaction.commit(); // ยืนยันและแสดงผล Fragment
    }
}

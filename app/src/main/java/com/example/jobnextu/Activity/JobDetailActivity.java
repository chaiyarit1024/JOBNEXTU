// ตรวจสอบให้แน่ใจว่า package name ถูกต้องตามโครงสร้างไฟล์
package com.example.jobnextu.Activity; // ระบุแพ็กเกจของคลาสนี้ให้ตรงกับโครงสร้างโปรเจกต์

import android.content.Context; // ใช้งาน Context (เช่นสำหรับ SharedPreferences)
import android.content.Intent; // ใช้สร้าง Intent เพื่อเปิด Activity อื่น
import android.content.SharedPreferences; // ใช้เก็บ/อ่านค่าล็อกอินจาก SharedPreferences
import android.os.Bundle; // สำหรับรับ/ส่งสถานะของ Activity (เช่น savedInstanceState)
import android.view.View; // สำหรับควบคุมการแสดงผล View (VISIBLE/GONE)
import android.widget.Toast; // แสดงข้อความแบบสั้น ๆ บนหน้าจอ

import androidx.annotation.NonNull; // ใส่ annotation บอกว่าไม่รับค่า null
import androidx.appcompat.app.AppCompatActivity; // Base class สำหรับ Activity ที่ใช้ AppCompat

import com.example.jobnextu.R; // อ้างอิงทรัพยากร (strings, styles, ฯลฯ)
// แก้ไข import ให้ถูกต้องตามโครงสร้างใหม่
import com.example.jobnextu.DB.AppDatabase; // อ้างอิง Room Database ของแอป
import com.example.jobnextu.databinding.ActivityJobDetailBinding; // ViewBinding ของ layout activity_job_detail.xml
import com.example.jobnextu.Model.Job; // โมเดลงาน (Entity/POJO)
import com.example.jobnextu.Repository.JobRepository; // ชั้น Repository สำหรับงาน (ติดต่อ DAO/DB)
import com.google.android.gms.maps.CameraUpdateFactory; // ใช้ขยับ/ซูมกล้องแผนที่
import com.google.android.gms.maps.GoogleMap; // อ็อบเจ็กต์แผนที่จาก Google Maps
import com.google.android.gms.maps.OnMapReadyCallback; // Callback เมื่อแผนที่พร้อมใช้งาน
import com.google.android.gms.maps.model.LatLng; // โครงสร้างสำหรับเก็บพิกัดละติจูด-ลองจิจูด
import com.google.android.gms.maps.model.MarkerOptions; // ตัวเลือกสำหรับปักหมุดบนแผนที่
import com.google.android.material.dialog.MaterialAlertDialogBuilder; // Dialog สไตล์ Material Design

public class JobDetailActivity extends AppCompatActivity implements OnMapReadyCallback { // Activity แสดงรายละเอียดงาน และ implements แผนที่พร้อมใช้งาน

    private ActivityJobDetailBinding binding; // ตัวแปร ViewBinding เพื่อเข้าถึง View ใน layout
    private JobRepository jobRepository; // Repository สำหรับดึง/ลบงานจากฐานข้อมูล
    private GoogleMap googleMap; // ตัวแปรเก็บอ็อบเจ็กต์ GoogleMap เมื่อพร้อมใช้งาน
    private Job currentJob; // เก็บงานปัจจุบันที่กำลังแสดงอยู่
    private String currentLoggedInUsername; // ชื่อผู้ใช้ที่ล็อกอินปัจจุบัน (ใช้ตรวจสิทธิ์เจ้าของโพสต์)

    private static final String PREFS_NAME = "JobNextULoginPrefs"; // ชื่อไฟล์ SharedPreferences
    private static final String KEY_LOGGED_IN_USERNAME = "loggedInUsername"; // คีย์สำหรับอ่าน username

    @Override
    protected void onCreate(Bundle savedInstanceState) { // เมธอดเริ่มต้นเมื่อ Activity ถูกสร้าง
        super.onCreate(savedInstanceState); // เรียกใช้งาน onCreate ของคลาสแม่
        binding = ActivityJobDetailBinding.inflate(getLayoutInflater()); // สร้าง ViewBinding จาก layout
        setContentView(binding.getRoot()); // แสดงผล layout ผ่าน root ของ binding
        jobRepository = new JobRepository(getApplication()); // สร้าง Repository สำหรับใช้งานกับ DB

        binding.mapView.onCreate(savedInstanceState); // ส่งสถานะให้ MapView เพื่อจัดการ lifecycle
        binding.mapView.getMapAsync(this); // ขอให้ระบบเรียก onMapReady เมื่อแผนที่พร้อม
        setupToolbar(); // ตั้งค่า Toolbar (ปุ่ม back / ชื่อเรื่อง)

        currentLoggedInUsername = getCurrentLoggedInUsername(); // อ่านชื่อผู้ใช้ที่ล็อกอินจาก SharedPreferences
        int jobId = getIntent().getIntExtra("JOB_ID", -1); // อ่านค่า JOB_ID จาก Intent (ค่าเริ่มต้น -1 คือไม่พบ)

        if (jobId != -1 && currentLoggedInUsername != null) { // ตรวจสอบว่ามีทั้ง jobId และชื่อผู้ใช้
            loadJobDetails(jobId); // โหลดรายละเอียดงานจากฐานข้อมูล
        } else { // ถ้าไม่มีข้อมูลพอ
            Toast.makeText(this, "Error: Could not load job details.", Toast.LENGTH_SHORT).show(); // แจ้งเตือนข้อผิดพลาด
            finish(); // ปิดหน้าปัจจุบัน
        }

        binding.deleteJobButton.setOnClickListener(v -> showDeleteConfirmationDialog()); // เมื่อกดปุ่มลบ แสดงกล่องยืนยัน
    }

    private String getCurrentLoggedInUsername() { // เมธอดอ่านชื่อผู้ใช้จาก SharedPreferences
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE); // เปิดไฟล์ prefs
        return prefs.getString(KEY_LOGGED_IN_USERNAME, null); // คืนค่า username (หรือ null ถ้าไม่มี)
    }

    private void setupToolbar() { // เมธอดตั้งค่า Toolbar
        setSupportActionBar(binding.toolbar); // กำหนด toolbar จาก layout เป็น ActionBar
        if (getSupportActionBar() != null) { // เช็คว่าได้ ActionBar จริงหรือไม่
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // แสดงปุ่มย้อนกลับบนซ้าย
            getSupportActionBar().setDisplayShowTitleEnabled(false); // ไม่แสดง title บน ActionBar (ใช้ CollapsingToolbar แทน)
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap map) { // Callback เมื่อ Map พร้อมใช้งาน
        this.googleMap = map; // เก็บอ็อบเจ็กต์แผนที่ไว้ใช้งาน
        googleMap.getUiSettings().setAllGesturesEnabled(false); // ปิด gesture ทั้งหมด (ป้องกันการเลื่อน/ซูมโดยผู้ใช้)
        googleMap.getUiSettings().setZoomControlsEnabled(true); // เปิดปุ่ม + / - สำหรับซูม
    }

    private void loadJobDetails(int jobId) { // เมธอดโหลดรายละเอียดงานตาม ID
        jobRepository.findJobById(jobId, job -> { // เรียก Repository หา Job ตาม id แบบ async (ผ่าน callback)
            runOnUiThread(() -> { // กลับมาอัปเดต UI บน Main Thread
                if (job != null) { // ถ้าพบงาน
                    displayJobDetails(job); // แสดงข้อมูลบนหน้าจอ
                } else { // ถ้าไม่พบงาน
                    Toast.makeText(this, "ไม่พบข้อมูลงาน", Toast.LENGTH_SHORT).show(); // แจ้งเตือน
                    finish(); // ปิดหน้า
                }
            });
        });
    }

    private void displayJobDetails(Job job) { // เมธอดแสดงรายละเอียดงานบน UI
        this.currentJob = job; // เก็บงานปัจจุบันไว้ในตัวแปรฟิลด์
        binding.jobTitleTextView.setText(job.getTitle()); // แสดงชื่อตำแหน่งงาน
        binding.companyNameTextView.setText(job.getCompany()); // แสดงชื่อบริษัท
        binding.collapsingToolbar.setTitle(job.getTitle()); // ตั้ง title ที่ CollapsingToolbar

        // ***** แก้ไขส่วนนี้ *****
        // จัดรูปแบบค่าจ้างก่อนแสดงผล
        String formattedWage = "฿ " + job.getWage() + " / ชม";
        binding.wageInfoTextView.setText(formattedWage); // แสดงค่าตอบแทน/เงินเดือน

        binding.locationInfoTextView.setText("On Map"); // แสดงข้อความบอกตำแหน่งดูบนแผนที่
        binding.typeInfoTextView.setText(job.getJobType()); // แสดงประเภทงาน (Full-time/Part-time ฯลฯ)

        if (currentLoggedInUsername.equals(job.getAuthorUsername())) { // ถ้าผู้ใช้ปัจจุบันเป็นเจ้าของโพสต์
            binding.bottomActionLayout.setVisibility(View.VISIBLE); // แสดงแถบปุ่มล่าง
            binding.deleteJobButton.setVisibility(View.VISIBLE); // แสดงปุ่มลบ
            binding.applyButton.setText("View Applicants"); // เปลี่ยนปุ่มหลักให้เป็นดูผู้สมัคร
            binding.applyButton.setOnClickListener(v -> { // ตั้งคลิกปุ่มเพื่อไปดูผู้สมัคร
                Intent intent = new Intent(JobDetailActivity.this, ApplicantsActivity.class); // สร้าง Intent ไปหน้า Applicants
                intent.putExtra("JOB_ID", currentJob.getId()); // ส่ง job id ไปด้วย
                startActivity(intent); // เปิดหน้า ApplicantsActivity
            });
        } else { // ถ้าไม่ใช่เจ้าของโพสต์ (เป็นผู้สมัครทั่วไป)
            binding.bottomActionLayout.setVisibility(View.VISIBLE); // แสดงแถบปุ่มล่าง
            binding.deleteJobButton.setVisibility(View.GONE); // ซ่อนปุ่มลบ (ไม่มีสิทธิ์)
            binding.applyButton.setText(R.string.job_detail_apply_button); // ตั้งข้อความปุ่มเป็น “Apply”
            checkIfAlreadyApplied(job.getId()); // ตรวจสอบว่าผู้ใช้นี้สมัครไปแล้วหรือยัง
            binding.applyButton.setOnClickListener(v -> { // ตั้งคลิกปุ่มไปหน้า Apply
                Intent intent = new Intent(JobDetailActivity.this, ApplyJobActivity.class); // Intent ไปหน้า ApplyJobActivity
                intent.putExtra("JOB_ID", currentJob.getId()); // ส่ง job id ไป
                intent.putExtra("JOB_TITLE", currentJob.getTitle()); // ส่งชื่อชื่องานไป
                startActivity(intent); // เปิดหน้า ApplyJobActivity
            });
        }

        if (googleMap != null) { // ถ้าแผนที่พร้อมใช้งานแล้ว
            LatLng jobLocation = new LatLng(job.getLatitude(), job.getLongitude()); // สร้างพิกัดจาก lat/lng ของงาน
            googleMap.clear(); // ล้างหมุดเก่าออก
            googleMap.addMarker(new MarkerOptions().position(jobLocation).title(job.getTitle())); // ปักหมุดชื่อชื่องาน ณ ตำแหน่ง
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(jobLocation, 15f)); // เลื่อนกล้องไปตำแหน่งและซูมระดับ 15
        }
    }

    private void checkIfAlreadyApplied(int jobId) { // เมธอดตรวจสอบว่า user นี้สมัครงานนี้แล้วหรือยัง
        AppDatabase.databaseWriteExecutor.execute(() -> { // รันงานบน background thread
            int count = AppDatabase.getDatabase(getApplicationContext()) // เข้าถึงฐานข้อมูล
                    .applicationDao() // เข้าถึง DAO ของใบสมัคร
                    .countApplicationByUserAndJob(currentLoggedInUsername, jobId); // นับจำนวนใบสมัครของ user สำหรับงานนี้
            runOnUiThread(() -> { // กลับมาอัปเดต UI ใน main thread
                if (count > 0) { // ถ้าเคยสมัครแล้ว
                    binding.applyButton.setEnabled(false); // ปิดปุ่มสมัคร
                    binding.applyButton.setText("Applied"); // แสดงข้อความว่า "Applied"
                    binding.applyButton.setAlpha(0.5f); // ทำให้ปุ่มจางลง
                } else { // ยังไม่เคยสมัคร
                    binding.applyButton.setEnabled(true); // เปิดให้กดได้
                    binding.applyButton.setAlpha(1.0f); // ความทึบปกติ
                }
            });
        });
    }

    private void showDeleteConfirmationDialog() {
        new MaterialAlertDialogBuilder(this) // << ลบ Theme ออก
                .setTitle("Confirm Deletion")
                .setMessage("Are you sure you want to delete this job post?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> deleteJob())
                .show();
    }

    private void deleteJob() { // เมธอดลบงานปัจจุบันออกจากฐานข้อมูล
        if (currentJob != null) { // เช็คว่ามีข้อมูลงานในตัวแปร
            jobRepository.delete(currentJob); // เรียก Repository เพื่อลบงาน
            Toast.makeText(this, "Job post deleted.", Toast.LENGTH_SHORT).show(); // แจ้งผลลัพธ์
            finish(); // ปิดหน้าและกลับ
        }
    }

    @Override public boolean onSupportNavigateUp() { finish(); return true; } // จัดการปุ่ม back บน Toolbar → ปิดหน้าแล้วคืน true
    @Override protected void onResume() { super.onResume(); binding.mapView.onResume(); } // lifecycle: แจ้ง MapView เมื่อ Activity กลับมาโฟกัส
    @Override protected void onPause() { super.onPause(); binding.mapView.onPause(); } // lifecycle: แจ้ง MapView เมื่อ Activity พัก
    @Override protected void onDestroy() { super.onDestroy(); binding.mapView.onDestroy(); } // lifecycle: แจ้ง MapView เมื่อ Activity ถูกทำลาย
    @Override public void onLowMemory() { super.onLowMemory(); binding.mapView.onLowMemory(); } // lifecycle: แจ้ง MapView เมื่อหน่วยความจำต่ำ
    @Override protected void onSaveInstanceState(@NonNull Bundle outState) { // lifecycle: บันทึกสถานะเมื่อระบบจะทำลาย Activity ชั่วคราว
        super.onSaveInstanceState(outState); // เรียกเมธอดของคลาสแม่ก่อน
        binding.mapView.onSaveInstanceState(outState); // ส่งต่อสถานะให้ MapView เก็บด้วย
    }
}
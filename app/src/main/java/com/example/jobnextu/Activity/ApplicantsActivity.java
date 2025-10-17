package com.example.jobnextu.Activity;

// นำเข้าแพ็กเกจที่จำเป็นสำหรับ Activity, View, RecyclerView และฐานข้อมูล
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

// นำเข้า Adapter, Database, และ Model ที่เกี่ยวข้องกับผู้สมัครงาน
import com.example.jobnextu.Adapter.ApplicantsAdapter;
import com.example.jobnextu.DB.AppDatabase;
import com.example.jobnextu.databinding.ActivityApplicantsBinding;
import com.example.jobnextu.Model.Application;

import java.util.List;

// คลาสหลักของ Activity ที่แสดงรายชื่อผู้สมัครงาน
public class ApplicantsActivity extends AppCompatActivity {

    // ตัวแปรสำหรับ binding layout ด้วย ViewBinding
    private ActivityApplicantsBinding binding;

    // ตัวแปรสำหรับอ้างอิงฐานข้อมูล (Room Database)
    private AppDatabase db;

    // ตัวแปรเก็บรหัสของงาน (Job ID) ที่จะใช้ในการดึงข้อมูลผู้สมัคร
    private int jobId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // ผูก layout กับคลาสนี้ด้วย ViewBinding
        binding = ActivityApplicantsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // เรียกใช้งานฐานข้อมูลผ่าน Singleton ของ AppDatabase
        db = AppDatabase.getDatabase(getApplicationContext());

        // ตั้งค่า Toolbar ให้สามารถแสดงปุ่มย้อนกลับ (Back Arrow)
        setSupportActionBar(binding.toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // รับค่ารหัสงาน (JOB_ID) ที่ถูกส่งมาจากหน้าก่อนหน้า
        // ถ้าไม่มีจะได้ค่าเริ่มต้นเป็น -1
        jobId = getIntent().getIntExtra("JOB_ID", -1);

        // ตั้งค่า LayoutManager ให้กับ RecyclerView เพื่อจัดเรียงรายการในแนวตั้ง
        binding.applicantsRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        // เรียกฟังก์ชันโหลดข้อมูลผู้สมัครงาน
        loadApplicants();
    }

    // ฟังก์ชันสำหรับดึงข้อมูลผู้สมัครจากฐานข้อมูล
    private void loadApplicants() {

        // ใช้ Thread แยกจาก UI Thread เพื่อป้องกันการกระตุกของหน้าจอ
        AppDatabase.databaseWriteExecutor.execute(() -> {

            // ดึงข้อมูลผู้สมัครทั้งหมดของงานที่เลือกจาก DAO
            List<Application> applicants = db.applicationDao().getApplicationsForJob(jobId);

            // อัปเดต UI ใน Thread หลัก (Main Thread)
            runOnUiThread(() -> {

                // ถ้าไม่มีผู้สมัครเลย
                if (applicants.isEmpty()) {
                    // แสดงข้อความ “ไม่มีข้อมูล” และซ่อน RecyclerView
                    binding.emptyStateTextView.setVisibility(View.VISIBLE);
                    binding.applicantsRecyclerView.setVisibility(View.GONE);
                }
                // ถ้ามีผู้สมัคร
                else {
                    // ซ่อนข้อความ “ไม่มีข้อมูล” และแสดง RecyclerView
                    binding.emptyStateTextView.setVisibility(View.GONE);
                    binding.applicantsRecyclerView.setVisibility(View.VISIBLE);

                    // สร้าง Adapter เพื่อแสดงข้อมูลใน RecyclerView
                    ApplicantsAdapter adapter = new ApplicantsAdapter(applicants);

                    // ผูก Adapter เข้ากับ RecyclerView
                    binding.applicantsRecyclerView.setAdapter(adapter);
                }
            });
        });
    }

    // ฟังก์ชันเมื่อกดปุ่มลูกศรย้อนกลับที่ Toolbar
    @Override
    public boolean onSupportNavigateUp() {
        // ปิด Activity นี้และกลับไปหน้าเดิม
        finish();
        return true;
    }
}

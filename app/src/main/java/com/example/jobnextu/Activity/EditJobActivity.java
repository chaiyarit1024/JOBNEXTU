package com.example.jobnextu.Activity;

// นำเข้า class และ library ที่จำเป็น
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.jobnextu.databinding.ActivityEditJobBinding;
import com.example.jobnextu.Model.Job;
import com.example.jobnextu.Repository.JobRepository;

public class EditJobActivity extends AppCompatActivity {

    // ---------- ส่วนประกาศตัวแปรหลัก ----------
    private ActivityEditJobBinding binding; // ใช้สำหรับเชื่อม ViewBinding กับ layout XML
    private JobRepository jobRepository;    // ใช้ติดต่อกับฐานข้อมูลผ่าน Repository
    private Job currentJob;                 // เก็บข้อมูลงานปัจจุบันที่ต้องการแก้ไข
    private int jobId;                      // เก็บรหัสของงานที่ส่งมาจากหน้าก่อนหน้า

    // ---------- เมธอดหลักของ Activity ----------
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // ผูก layout XML เข้ากับคลาสนี้ผ่าน ViewBinding
        binding = ActivityEditJobBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // สร้าง instance ของ JobRepository เพื่อใช้ติดต่อกับฐานข้อมูล
        jobRepository = new JobRepository(getApplication());

        // ดึงค่า JOB_ID ที่ส่งมาจาก Intent (หน้าอื่นที่เปิดหน้านี้มา)
        jobId = getIntent().getIntExtra("JOB_ID", -1);

        // ตรวจสอบว่า jobId ถูกต้องหรือไม่
        if (jobId == -1) {
            // ถ้าไม่มีหรือผิดพลาด ให้แจ้งเตือนและปิดหน้านี้
            Toast.makeText(this, "Invalid Job ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // โหลดข้อมูลงานจากฐานข้อมูลตาม jobId ที่ได้รับมา
        loadJobData();

        // ตั้งค่า event ให้ปุ่ม “Save” เมื่อถูกกดจะเรียกฟังก์ชัน saveJobChanges()
        binding.saveJobButton.setOnClickListener(v -> saveJobChanges());
    }

    /**
     * ---------- ฟังก์ชันโหลดข้อมูลงาน ----------
     * ใช้ jobId ที่ได้มา ค้นหางานจากฐานข้อมูล และนำมาแสดงบนหน้าจอ
     */
    private void loadJobData() {
        // เรียกใช้ Repository เพื่อค้นหางานตาม jobId (แบบ asynchronous)
        jobRepository.findJobById(jobId, job -> {
            if (job != null) {
                // ถ้าพบงานในฐานข้อมูล ให้นำมาบันทึกไว้ในตัวแปร currentJob
                this.currentJob = job;

                // อัปเดต UI ต้องทำใน Thread หลักเท่านั้น
                runOnUiThread(() -> {
                    // TODO: นำข้อมูลของ job ไปใส่ในช่อง EditText แต่ละช่อง
                    // เช่น:
                    // binding.editJobTitleEditText.setText(job.getTitle());
                    // binding.editJobDescriptionEditText.setText(job.getDescription());
                    // binding.editJobSalaryEditText.setText(String.valueOf(job.getSalary()));
                });
            } else {
                // ถ้าไม่พบงาน ให้แจ้งเตือนและปิดหน้า
                runOnUiThread(() -> {
                    Toast.makeText(this, "Job not found", Toast.LENGTH_SHORT).show();
                    finish();
                });
            }
        });
    }

    /**
     * ---------- ฟังก์ชันบันทึกการแก้ไขข้อมูลงาน ----------
     * ดึงค่าที่ผู้ใช้กรอกจากฟอร์ม แล้วอัปเดตกลับไปยังฐานข้อมูล
     */
    private void saveJobChanges() {
        // TODO: ดึงข้อมูลใหม่จาก EditText ที่ผู้ใช้กรอก
        // ตัวอย่าง:
        // String newTitle = binding.editJobTitleEditText.getText().toString().trim();
        // String newDesc = binding.editJobDescriptionEditText.getText().toString().trim();
        // double newSalary = Double.parseDouble(binding.editJobSalaryEditText.getText().toString().trim());

        // อัปเดตค่าลงในอ็อบเจกต์ currentJob
        // currentJob.setTitle(newTitle);
        // currentJob.setDescription(newDesc);
        // currentJob.setSalary(newSalary);

        // เรียก Repository เพื่ออัปเดตข้อมูลงานในฐานข้อมูล
        jobRepository.update(currentJob); // (ต้องแน่ใจว่า Repository มีเมธอด update แล้ว)

        // แจ้งเตือนผู้ใช้ว่าบันทึกสำเร็จ
        Toast.makeText(this, "Job updated successfully!", Toast.LENGTH_SHORT).show();

        // ปิด Activity นี้และกลับไปหน้าก่อนหน้า
        finish();
    }
}

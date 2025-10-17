// ตรวจสอบให้แน่ใจว่า package name ถูกต้องตามโครงสร้างโปรเจกต์
package com.example.jobnextu.Adapter;

import android.content.Context; // ใช้สำหรับเรียก context เช่นเปิด Activity ใหม่
import android.content.Intent; // ใช้สำหรับส่งข้อมูลไปยัง Activity อื่น
import android.view.LayoutInflater; // ใช้แปลง (inflate) layout XML ให้เป็น View Object
import android.view.View; // ใช้ควบคุมการมองเห็นของ element (VISIBLE / GONE)
import android.view.ViewGroup; // เป็น container หลักของ item แต่ละแถวใน RecyclerView

import androidx.annotation.NonNull; // ใช้กำหนดว่า parameter ไม่ควรเป็น null
import androidx.recyclerview.widget.RecyclerView; // ใช้สำหรับสร้างรายการข้อมูลแบบเลื่อน

import com.example.jobnextu.Activity.JobDetailActivity; // หน้ารายละเอียดของงาน
import com.example.jobnextu.databinding.ListItemJobBinding; // ViewBinding ของ layout list_item_job.xml
import com.example.jobnextu.Model.Job; // โมเดลข้อมูลของงาน (Entity)

import java.util.List; // ใช้เก็บข้อมูลงานทั้งหมดในรูปแบบ List

/**
 * Adapter สำหรับ RecyclerView ที่ใช้แสดง "รายการงานทั้งหมด"
 * แต่ละแถวจะแสดงข้อมูลชื่อบริษัท, ชื่อตำแหน่ง, และค่าจ้าง
 */
public class JobAdapter extends RecyclerView.Adapter<JobAdapter.JobViewHolder> {

    // ---------- ตัวแปรหลัก ----------
    private final List<Job> jobList; // รายการงานทั้งหมดที่ดึงมาจากฐานข้อมูล

    /**
     * Constructor สำหรับ JobAdapter
     * @param jobList รายการของงานที่จะแสดง
     */
    public JobAdapter(List<Job> jobList) {
        this.jobList = jobList; // เก็บรายการงานไว้ใช้ใน Adapter
    }

    /**
     * ถูกเรียกเมื่อ RecyclerView ต้องการสร้าง ViewHolder ใหม่
     * ใช้สำหรับสร้าง layout ของแต่ละแถวในรายการ
     * @return ViewHolder ใหม่ที่ถูกสร้างขึ้น
     */
    @NonNull
    @Override
    public JobViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // ใช้ ViewBinding เพื่อ inflate layout XML (list_item_job.xml)
        ListItemJobBinding binding = ListItemJobBinding.inflate(
                LayoutInflater.from(parent.getContext()), // ใช้ Context จาก parent
                parent, // ViewGroup ที่จะเป็น parent ของ layout
                false // ไม่แนบ layout เข้ากับ parent ทันที (ระบบจะจัดการเอง)
        );

        // คืนค่า ViewHolder ที่สร้างใหม่
        return new JobViewHolder(binding);
    }

    /**
     * ถูกเรียกเมื่อ RecyclerView ต้องการผูกข้อมูลเข้ากับ ViewHolder
     * (จะถูกเรียกซ้ำเมื่อมีการเลื่อนรายการ)
     * @param holder ViewHolder ที่จะใช้แสดงข้อมูล
     * @param position ตำแหน่งของข้อมูลใน List
     */
    @Override
    public void onBindViewHolder(@NonNull JobViewHolder holder, int position) {
        // ดึงข้อมูลของงานที่ตำแหน่งปัจจุบันจาก jobList
        Job currentJob = jobList.get(position);

        // เรียกเมธอด bind() เพื่อให้ ViewHolder แสดงผลข้อมูล
        holder.bind(currentJob);
    }

    /**
     * คืนค่าจำนวนรายการทั้งหมดที่อยู่ใน List
     * ใช้บอก RecyclerView ว่าต้องแสดงกี่แถว
     */
    @Override
    public int getItemCount() {
        return jobList.size();
    }

    /**
     * ---------- คลาสภายใน ViewHolder ----------
     * ใช้เก็บ View ของแต่ละแถวใน RecyclerView
     * และกำหนดวิธีการผูกข้อมูล (binding) เข้ากับ View
     */
    public static class JobViewHolder extends RecyclerView.ViewHolder {

        // ใช้ ViewBinding เพื่อเข้าถึง View ใน layout ได้โดยตรง (ไม่ต้อง findViewById)
        private final ListItemJobBinding binding;

        /**
         * Constructor สำหรับ ViewHolder
         * @param binding ViewBinding ของ layout list_item_job.xml
         */
        public JobViewHolder(@NonNull ListItemJobBinding binding) {
            super(binding.getRoot()); // เรียก constructor ของ ViewHolder พร้อมกำหนด root view
            this.binding = binding;
        }

        /**
         * ฟังก์ชันผูกข้อมูลจาก Object Job เข้ากับ View บนหน้าจอ
         * @param job Object งานที่ต้องการแสดง
         */
        public void bind(final Job job) {
            // ใช้ binding เพื่อเข้าถึง UI Components โดยตรง
            binding.jobTitleTextView.setText(job.getTitle()); // แสดงชื่อตำแหน่งงาน
            binding.companyNameTextView.setText(job.getCompany()); // แสดงชื่อบริษัท

            // ***** แก้ไขส่วนนี้ *****
            // จัดรูปแบบค่าจ้างก่อนแสดงผล
            String formattedWage = "฿ " + job.getWage() + " / ชม";
            binding.wageTextView.setText(formattedWage); // แสดงค่าจ้าง / เงินเดือน

            // ---------- จัดการการคลิกที่รายการงาน ----------
            itemView.setOnClickListener(v -> {
                Context context = itemView.getContext(); // ดึง Context ปัจจุบันจาก itemView

                // สร้าง Intent เพื่อเปิดหน้า JobDetailActivity
                Intent intent = new Intent(context, JobDetailActivity.class);

                // ส่งค่า "JOB_ID" ไปพร้อม Intent (เพื่อให้หน้า JobDetail รู้ว่างานไหนถูกคลิก)
                intent.putExtra("JOB_ID", job.getId());

                // เริ่มต้นเปิด Activity ใหม่
                context.startActivity(intent);
            });
        }
    }
}
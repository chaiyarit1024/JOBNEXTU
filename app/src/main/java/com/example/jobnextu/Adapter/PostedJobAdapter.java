// ตรวจสอบให้แน่ใจว่า package name ถูกต้องตามโครงสร้างโปรเจกต์
package com.example.jobnextu.Adapter;

import android.content.Context; // ใช้เพื่อเปิด Activity หรือเข้าถึง resource ต่าง ๆ
import android.content.Intent; // ใช้สำหรับส่งข้อมูลข้าม Activity
import android.view.ContextMenu; // ใช้สร้างเมนูแบบคลิกขวา/กดค้าง
import android.view.LayoutInflater; // ใช้แปลง (inflate) layout XML ให้เป็น View
import android.view.Menu; // ใช้เพิ่ม item ใน context menu
import android.view.MenuItem; // ใช้จัดการเมนูย่อยใน context menu
import android.view.View; // ตัวแทนขององค์ประกอบใน UI
import android.view.ViewGroup; // ตัว container ของแต่ละ item ใน RecyclerView

import androidx.annotation.NonNull; // ระบุว่าพารามิเตอร์หรือค่าที่ส่งกลับต้องไม่เป็น null
import androidx.recyclerview.widget.RecyclerView; // ใช้แสดงรายการข้อมูลแบบเลื่อนในแนวตั้งหรือแนวนอน

// import Activity ที่เกี่ยวข้องกับการดูและแก้ไขงาน
import com.example.jobnextu.Activity.ApplicantsActivity; // หน้าแสดงรายชื่อผู้สมัครของงานนั้น ๆ
import com.example.jobnextu.Activity.EditJobActivity; // หน้าแก้ไขข้อมูลงานที่โพสต์ไว้

// ViewBinding ของ layout list_item_job.xml
import com.example.jobnextu.databinding.ListItemJobBinding;

// โมเดลข้อมูลของ "งาน"
import com.example.jobnextu.Model.Job;

import java.util.List; // ใช้เก็บข้อมูลงานในรูปแบบ List

/**
 * Adapter สำหรับ RecyclerView ที่แสดงรายการ "งานที่โพสต์โดยผู้ใช้ (เจ้าของงาน)"
 * สามารถคลิกเพื่อดูผู้สมัคร หรือกดค้างเพื่อแสดงเมนู "Edit / Delete"
 */
public class PostedJobAdapter extends RecyclerView.Adapter<PostedJobAdapter.PostedJobViewHolder> {

    // ---------- ตัวแปรหลัก ----------
    private final List<Job> jobList; // รายการงานทั้งหมดที่โพสต์ไว้
    private final OnJobActionCallback callback; // callback เพื่อส่ง Event กลับไปยัง Fragment

    /**
     * ---------- Interface Callback ----------
     * ใช้สำหรับส่ง Event กลับไปให้ Fragment หลัก (เช่น MyJobsFragment)
     * เพื่อให้จัดการลบงานได้ เช่น แสดง Dialog ยืนยัน หรือลบจากฐานข้อมูล
     */
    public interface OnJobActionCallback {
        void onJobDelete(Job job);
    }

    /**
     * ---------- Constructor ----------
     * @param jobList รายการงานทั้งหมด
     * @param callback ตัว callback สำหรับส่ง event (ใช้ตอนกด Delete)
     */
    public PostedJobAdapter(List<Job> jobList, OnJobActionCallback callback) {
        this.jobList = jobList;
        this.callback = callback;
    }

    /**
     * ---------- สร้าง ViewHolder ----------
     * เรียกเมื่อ RecyclerView ต้องการแถวใหม่
     */
    @NonNull
    @Override
    public PostedJobViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // ใช้ ViewBinding เพื่อผูก layout list_item_job.xml
        ListItemJobBinding binding = ListItemJobBinding.inflate(
                LayoutInflater.from(parent.getContext()), // ใช้ Context จาก parent
                parent, // ตัว container ของ view
                false // ไม่แนบกับ parent ทันที
        );
        return new PostedJobViewHolder(binding);
    }

    /**
     * ---------- ผูกข้อมูลกับ ViewHolder ----------
     * @param holder ViewHolder ของแต่ละแถว
     * @param position ตำแหน่งของรายการใน List
     */
    @Override
    public void onBindViewHolder(@NonNull PostedJobViewHolder holder, int position) {
        holder.bind(jobList.get(position)); // เรียกเมธอด bind เพื่อแสดงข้อมูล
    }

    /**
     * ---------- คืนค่าจำนวนรายการทั้งหมด ----------
     */
    @Override
    public int getItemCount() {
        return jobList.size();
    }

    /**
     * ---------- ViewHolder Class ----------
     * เก็บ View ของแต่ละแถวใน RecyclerView
     * และจัดการ Context Menu (แก้ไข / ลบ)
     */
    public class PostedJobViewHolder extends RecyclerView.ViewHolder implements View.OnCreateContextMenuListener {

        private final ListItemJobBinding binding; // ViewBinding ของแถวนี้

        /**
         * Constructor สำหรับ ViewHolder
         * @param binding ViewBinding ของ layout แถวงาน
         */
        public PostedJobViewHolder(@NonNull ListItemJobBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            // ผูก Listener สำหรับ Context Menu (คลิกค้างจะเรียก onCreateContextMenu)
            itemView.setOnCreateContextMenuListener(this);
        }

        /**
         * ผูกข้อมูลงาน (Job) เข้ากับ View
         * @param job งานแต่ละรายการ
         */
        public void bind(final Job job) {
            // แสดงข้อมูลหลักของงาน
            binding.jobTitleTextView.setText(job.getTitle()); // ชื่อตำแหน่งงาน
            binding.companyNameTextView.setText(job.getCompany()); // ชื่อบริษัท

            // ***** แก้ไขส่วนนี้ *****
            // จัดรูปแบบค่าจ้างก่อนแสดงผล
            String formattedWage = "฿ " + job.getWage() + " / ชม";
            binding.wageTextView.setText(formattedWage); // ค่าจ้าง

            binding.jobStatusTextView.setVisibility(View.GONE); // ซ่อนสถานะ (ไม่ได้ใช้ในหน้านี้)

            // ---------- คลิกที่แถว เพื่อดูรายชื่อผู้สมัครของงานนี้ ----------
            itemView.setOnClickListener(v -> {
                Context context = itemView.getContext(); // ดึง Context ปัจจุบัน
                Intent intent = new Intent(context, ApplicantsActivity.class); // เปิดหน้า ApplicantsActivity
                intent.putExtra("JOB_ID", job.getId()); // ส่ง ID ของงานไปด้วย
                context.startActivity(intent);
            });

            // ---------- คลิกค้างเพื่อแสดง Context Menu (Edit / Delete) ----------
            itemView.setOnLongClickListener(v -> {
                v.showContextMenu(); // แสดงเมนู
                return true; // คืนค่า true เพื่อบอกว่า event ถูกจัดการแล้ว
            });
        }

        /**
         * ---------- สร้าง Context Menu เมื่อกดค้างที่รายการ ----------
         */
        @Override
        public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
            // กำหนดหัวข้อของเมนู
            menu.setHeaderTitle("Select Action");

            // เพิ่มเมนูย่อย “Edit” และ “Delete”
            MenuItem edit = menu.add(Menu.NONE, 1, 1, "Edit");
            MenuItem delete = menu.add(Menu.NONE, 2, 2, "Delete");

            // ผูก Listener สำหรับการคลิกแต่ละเมนู
            edit.setOnMenuItemClickListener(this::onEditMenuClick);
            delete.setOnMenuItemClickListener(this::onDeleteMenuClick);
        }

        /**
         * ---------- เมื่อกดเมนู “Edit” ----------
         * เปิดหน้า EditJobActivity พร้อมส่ง ID ของงานไป
         */
        private boolean onEditMenuClick(MenuItem item) {
            int position = getAdapterPosition(); // หาตำแหน่งของรายการที่ถูกกด
            if (position != RecyclerView.NO_POSITION) {
                Job job = jobList.get(position); // ดึงงานที่ตำแหน่งนั้น
                Context context = itemView.getContext(); // ดึง Context
                Intent intent = new Intent(context, EditJobActivity.class); // เปิดหน้าแก้ไขงาน
                intent.putExtra("JOB_ID", job.getId()); // ส่ง ID งานไป
                context.startActivity(intent);
            }
            return true;
        }

        /**
         * ---------- เมื่อกดเมนู “Delete” ----------
         * ส่ง Event กลับไปให้ Fragment ผ่าน Callback
         * Fragment จะจัดการต่อ เช่น แสดง Dialog ยืนยันก่อนลบจริง
         */
        private boolean onDeleteMenuClick(MenuItem item) {
            int position = getAdapterPosition(); // ตำแหน่งรายการใน List
            if (position != RecyclerView.NO_POSITION) {
                Job job = jobList.get(position); // ดึงงานที่ต้องการลบ
                callback.onJobDelete(job); // เรียก callback ไปยัง Fragment
            }
            return true;
        }
    }
}
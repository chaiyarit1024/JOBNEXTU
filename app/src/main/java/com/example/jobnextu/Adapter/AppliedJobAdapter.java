// ตรวจสอบให้แน่ใจว่า package name ถูกต้องตามโครงสร้างโปรเจกต์
package com.example.jobnextu.Adapter;

import android.content.Context; // ใช้เพื่อเรียก Context เช่น เปิด Activity ใหม่
import android.content.Intent; // ใช้สำหรับส่งข้อมูลไปยัง Activity อื่น
import android.view.LayoutInflater; // ใช้สร้าง View จาก XML layout
import android.view.View; // ใช้ควบคุมการมองเห็น (VISIBLE / GONE)
import android.view.ViewGroup; // ใช้เป็น container ของแต่ละ item ใน RecyclerView

import androidx.annotation.NonNull; // ระบุว่าพารามิเตอร์ไม่ควรเป็น null
import androidx.core.content.ContextCompat; // ใช้เรียกสีจาก resource อย่างปลอดภัย
import androidx.recyclerview.widget.RecyclerView; // ใช้แสดงรายการข้อมูลแบบเลื่อน

import com.example.jobnextu.R; // เรียกใช้ทรัพยากร เช่น สี, string, id ต่าง ๆ
import com.example.jobnextu.Activity.JobDetailActivity; // Activity หน้ารายละเอียดงาน
import com.example.jobnextu.databinding.ListItemJobBinding; // ViewBinding ของ layout list_item_job.xml
import com.example.jobnextu.Model.ApplicationWithJob; // โมเดลที่รวมข้อมูล Application + Job เข้าด้วยกัน

import java.util.List; // ใช้สำหรับเก็บข้อมูลเป็นลิสต์

/**
 * Adapter สำหรับ RecyclerView ที่แสดง "รายการงานที่ผู้ใช้สมัครแล้ว"
 * สามารถแสดงสถานะของใบสมัคร เช่น Pending, Accepted, Rejected
 */
public class AppliedJobAdapter extends RecyclerView.Adapter<AppliedJobAdapter.AppliedJobViewHolder> {

    // ---------- ตัวแปรหลัก ----------
    private final List<ApplicationWithJob> applicationList; // รายการข้อมูลใบสมัคร (ที่มีข้อมูลงานด้วย)

    // ---------- Constructor ----------
    public AppliedJobAdapter(List<ApplicationWithJob> applicationList) {
        this.applicationList = applicationList; // รับลิสต์ใบสมัครจาก Activity และเก็บไว้ในตัวแปร
    }

    // ---------- สร้าง ViewHolder ----------
    @NonNull
    @Override
    public AppliedJobViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // ใช้ ViewBinding เพื่อผูก layout กับ ViewHolder
        ListItemJobBinding binding = ListItemJobBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new AppliedJobViewHolder(binding);
    }

    // ---------- ผูกข้อมูลกับ View ----------
    @Override
    public void onBindViewHolder(@NonNull AppliedJobViewHolder holder, int position) {
        // ดึงข้อมูล ApplicationWithJob แต่ละรายการตามตำแหน่ง
        ApplicationWithJob currentApplication = applicationList.get(position);

        // ส่งข้อมูลไปให้ ViewHolder เพื่อจัดการแสดงผล
        holder.bind(currentApplication);
    }

    // ---------- คืนค่าจำนวนรายการใน RecyclerView ----------
    @Override
    public int getItemCount() {
        return applicationList.size(); // คืนจำนวนใบสมัครทั้งหมด
    }

    /**
     * ---------- คลาสภายใน ViewHolder ----------
     * จัดการการแสดงผลของแต่ละรายการใน RecyclerView
     */
    public static class AppliedJobViewHolder extends RecyclerView.ViewHolder {

        private final ListItemJobBinding binding; // ผูก ViewBinding ของ layout แต่ละ item

        // ---------- Constructor ----------
        public AppliedJobViewHolder(@NonNull ListItemJobBinding binding) {
            super(binding.getRoot()); // เรียก constructor ของ ViewHolder
            this.binding = binding;
        }

        /**
         * ผูกข้อมูลจาก Object ApplicationWithJob เข้ากับ View
         * @param applicationWithJob อ็อบเจ็กต์ที่รวมข้อมูล Job + Application
         */
        public void bind(final ApplicationWithJob applicationWithJob) {

            // ---------- ส่วนแสดงข้อมูลของ "งาน" ----------
            // ดึงข้อมูลจาก Object Job ที่อยู่ใน ApplicationWithJob
            binding.jobTitleTextView.setText(applicationWithJob.job.getTitle()); // ชื่อตำแหน่งงาน
            binding.companyNameTextView.setText(applicationWithJob.job.getCompany()); // ชื่อบริษัท

            // ***** แก้ไขส่วนนี้ *****
            // จัดรูปแบบค่าจ้างก่อนแสดงผล
            String formattedWage = "฿ " + applicationWithJob.job.getWage() + " / ชม";
            binding.wageTextView.setText(formattedWage); // ค่าจ้าง/เงินเดือน


            // ---------- ส่วนแสดง "สถานะใบสมัคร" ----------
            // ดึงสถานะจาก Object Application ที่ซ้อนอยู่ใน ApplicationWithJob
            String status = applicationWithJob.application.getStatus();

            // แสดง TextView สำหรับสถานะใบสมัคร
            binding.jobStatusTextView.setVisibility(View.VISIBLE);
            binding.jobStatusTextView.setText(status.toUpperCase()); // แปลงให้เป็นตัวพิมพ์ใหญ่ เช่น "ACCEPTED"

            // ---------- เปลี่ยนสีข้อความตามสถานะ ----------
            int statusColor;
            switch (status) {
                case "Accepted":
                    // ถ้าได้รับการตอบรับ → สีฟ้า
                    statusColor = ContextCompat.getColor(itemView.getContext(), R.color.secondary_vibrant_blue);
                    break;
                case "Rejected":
                    // ถ้าถูกปฏิเสธ → สีชมพู
                    statusColor = ContextCompat.getColor(itemView.getContext(), R.color.primary_gradient_end_pink);
                    break;
                default: // Pending
                    // ถ้ายังไม่ได้รับการตอบกลับ → สีเทา
                    statusColor = ContextCompat.getColor(itemView.getContext(), R.color.text_secondary_gray);
                    break;
            }

            // ตั้งค่าสีข้อความของสถานะ
            binding.jobStatusTextView.setTextColor(statusColor);

            // ---------- เมื่อคลิกรายการงาน ----------
            itemView.setOnClickListener(v -> {
                Context context = itemView.getContext(); // ดึง Context ปัจจุบัน
                Intent intent = new Intent(context, JobDetailActivity.class); // สร้าง Intent ไปหน้า JobDetail
                intent.putExtra("JOB_ID", applicationWithJob.job.getId()); // ส่ง ID ของงานไปด้วย
                context.startActivity(intent); // เปิดหน้า JobDetailActivity
            });
        }
    }
}
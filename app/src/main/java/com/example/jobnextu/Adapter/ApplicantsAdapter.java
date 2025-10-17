// ตรวจสอบให้แน่ใจว่า package name ถูกต้องตามโครงสร้างไฟล์ในโปรเจกต์
package com.example.jobnextu.Adapter;

import android.content.pm.PackageManager; // ใช้ตรวจสอบ permission
import android.graphics.Color; // ใช้จัดการสี (แต่ในโค้ดนี้ใช้ ContextCompat แทน)
import android.view.LayoutInflater; // ใช้แปลง layout XML ให้เป็น View Object
import android.view.View; // ใช้ควบคุมการมองเห็นของ element
import android.view.ViewGroup; // กล่องรวม View ที่อยู่ใน RecyclerView
import android.Manifest; // ใช้ตรวจสอบสิทธิ์ POST_NOTIFICATIONS

import androidx.annotation.NonNull; // ระบุว่าไม่ควรเป็น null
import androidx.core.app.ActivityCompat; // ใช้ตรวจสอบ permission runtime
import androidx.core.content.ContextCompat; // ใช้เรียกสีจาก resource อย่างปลอดภัย
import androidx.recyclerview.widget.RecyclerView; // คลาสหลักสำหรับแสดงรายการแบบเลื่อน

import com.example.jobnextu.R; // ใช้เรียก resource ต่าง ๆ เช่น สี, string
import com.example.jobnextu.DB.AppDatabase; // Room Database ของแอป
import com.example.jobnextu.databinding.ListItemApplicantBinding; // ViewBinding ของ layout รายการผู้สมัคร
import com.example.jobnextu.Model.Application; // โมเดลข้อมูลผู้สมัคร
import com.example.jobnextu.utils.NotificationHelper; // คลาสช่วยส่ง Notification

import java.util.List; // ใช้เก็บรายการผู้สมัครเป็น List

/**
 * Adapter สำหรับ RecyclerView ที่แสดงรายชื่อผู้สมัครงาน
 * จัดการการแสดงผลข้อมูลใบสมัครแต่ละรายการ
 * และปุ่มสำหรับเจ้าของงาน (Accept / Reject)
 */
public class ApplicantsAdapter extends RecyclerView.Adapter<ApplicantsAdapter.ApplicantViewHolder> {

    // เก็บรายการใบสมัครทั้งหมด
    private final List<Application> applicationList;

    // ---------- Constructor ----------
    public ApplicantsAdapter(List<Application> applicationList) {
        this.applicationList = applicationList; // รับ List<Application> จาก Activity มาเก็บไว้
    }

    // ---------- สร้าง ViewHolder ----------
    @NonNull
    @Override
    public ApplicantViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // ใช้ ViewBinding เพื่อผูก layout (list_item_applicant.xml)
        ListItemApplicantBinding binding = ListItemApplicantBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ApplicantViewHolder(binding); // ส่ง binding เข้าไปใน ViewHolder
    }

    // ---------- ผูกข้อมูลกับ View ----------
    @Override
    public void onBindViewHolder(@NonNull ApplicantViewHolder holder, int position) {
        // ดึงใบสมัครตามตำแหน่งในลิสต์
        Application application = applicationList.get(position);
        // ส่งข้อมูลไปยังฟังก์ชัน bind() ใน ViewHolder เพื่อแสดงผล
        holder.bind(application);
    }

    // ---------- คืนค่าจำนวนรายการใน RecyclerView ----------
    @Override
    public int getItemCount() {
        return applicationList.size();
    }

    // ---------- คลาสภายใน ViewHolder ----------
    class ApplicantViewHolder extends RecyclerView.ViewHolder {
        private final ListItemApplicantBinding binding; // ผูก ViewBinding ของแต่ละรายการ

        public ApplicantViewHolder(@NonNull ListItemApplicantBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        /**
         * ผูกข้อมูลจาก Object Application เข้ากับ View
         * @param application Object ใบสมัคร
         */
        void bind(Application application) {
            // แสดงชื่อ, เบอร์โทรศัพท์ และข้อความของผู้สมัคร
            binding.applicantNameTextView.setText(application.getApplicantName());
            binding.applicantPhoneTextView.setText("Phone: " + application.getApplicantPhone());
            binding.applicantMessageTextView.setText(application.getApplicantMessage());

            // อัปเดตสถานะเริ่มต้นของ UI ตามค่าปัจจุบัน (Pending/Accepted/Rejected)
            updateStatusUI(application.getStatus());

            // ตั้งค่าเมื่อกดปุ่ม "Accept"
            binding.acceptButton.setOnClickListener(v ->
                    updateApplicationStatus(application, "Accepted"));

            // ตั้งค่าเมื่อกดปุ่ม "Reject"
            binding.rejectButton.setOnClickListener(v ->
                    updateApplicationStatus(application, "Rejected"));
        }

        /**
         * อัปเดตสถานะของใบสมัครในฐานข้อมูล และอัปเดต UI ทันที
         * @param application ใบสมัครที่ต้องการอัปเดต
         * @param newStatus สถานะใหม่ ("Accepted" หรือ "Rejected")
         */
        private void updateApplicationStatus(Application application, String newStatus) {
            // ใช้ Thread แยกเพื่อทำงานกับฐานข้อมูล
            AppDatabase.databaseWriteExecutor.execute(() -> {

                // (1) อัปเดตสถานะในฐานข้อมูลผ่าน DAO
                AppDatabase.getDatabase(itemView.getContext())
                        .applicationDao()
                        .updateStatus(application.getId(), newStatus);

                // (2) อัปเดตค่าภายในอ็อบเจ็กต์ application ที่อยู่ใน List ด้วย
                application.setStatus(newStatus);

                // (3) สร้าง Notification แจ้งผู้ใช้
                String notifTitle = "อัปเดตสถานะใบสมัคร";
                // แปลงข้อความสถานะเป็นภาษาไทยเพื่อแสดงใน Notification
                String newStatusThai = newStatus.equals("Accepted") ? "ยอมรับ" : "ปฏิเสธ";
                String notifMessage = "ใบสมัครงานของคุณได้รับการ '" + newStatusThai + "'";

                // (4) ตรวจสอบ Permission ก่อนส่ง Notification (Android 13+ ต้องขอสิทธิ์)
                if (ActivityCompat.checkSelfPermission(itemView.getContext(),
                        Manifest.permission.POST_NOTIFICATIONS)
                        == PackageManager.PERMISSION_GRANTED) {
                    // ส่งการแจ้งเตือนผ่าน NotificationHelper
                    NotificationHelper.sendNotification(
                            itemView.getContext(),
                            notifTitle,
                            notifMessage,
                            application.getId()
                    );
                }

                // (5) กลับมาทำงานบน Main Thread เพื่ออัปเดต UI ของแถวนี้
                itemView.post(() -> updateStatusUI(newStatus));
            });
        }

        /**
         * อัปเดต UI ให้ตรงกับสถานะของใบสมัคร
         * @param status สถานะ ("Pending", "Accepted", "Rejected")
         */
        private void updateStatusUI(String status) {
            if (status == null) {
                status = "Pending"; // ถ้าไม่มีค่า ให้ถือว่าอยู่ระหว่างรอ
            }

            switch (status) {
                case "Accepted":
                    // ซ่อนปุ่ม Accept/Reject และแสดงข้อความสถานะเป็น “Accepted”
                    binding.actionButtonsLayout.setVisibility(View.GONE);
                    binding.statusTextView.setVisibility(View.VISIBLE);
                    binding.statusTextView.setText(R.string.applicants_status_accepted);
                    binding.statusTextView.setTextColor(ContextCompat.getColor(
                            itemView.getContext(), R.color.secondary_vibrant_blue)); // สีฟ้า
                    break;

                case "Rejected":
                    // ซ่อนปุ่ม Accept/Reject และแสดงข้อความสถานะเป็น “Rejected”
                    binding.actionButtonsLayout.setVisibility(View.GONE);
                    binding.statusTextView.setVisibility(View.VISIBLE);
                    binding.statusTextView.setText(R.string.applicants_status_rejected);
                    binding.statusTextView.setTextColor(ContextCompat.getColor(
                            itemView.getContext(), R.color.primary_gradient_end_pink)); // สีชมพู
                    break;

                default: // Pending (ยังไม่ตอบรับ)
                    // แสดงปุ่ม Accept/Reject และซ่อนข้อความสถานะ
                    binding.actionButtonsLayout.setVisibility(View.VISIBLE);
                    binding.statusTextView.setVisibility(View.GONE);
                    break;
            }
        }
    }
}

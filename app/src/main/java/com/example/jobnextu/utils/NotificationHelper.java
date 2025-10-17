package com.example.jobnextu.utils; // กำหนดแพ็กเกจของคลาสให้อยู่ในโฟลเดอร์ utils

import android.Manifest; // ใช้ตรวจสอบสิทธิ์การแจ้งเตือน (Android 13+)
import android.app.NotificationChannel; // ใช้สร้างช่องทางการแจ้งเตือน (Channel)
import android.app.NotificationManager; // จัดการการแจ้งเตือนทั้งหมดในระบบ
import android.content.Context; // ใช้เข้าถึงบริการระบบของแอป
import android.content.pm.PackageManager; // ใช้ตรวจสอบสิทธิ์ที่ผู้ใช้อนุญาต
import android.os.Build; // ใช้ตรวจสอบเวอร์ชัน Android
import androidx.core.app.ActivityCompat; // ใช้ตรวจสอบ permission runtime
import androidx.core.app.NotificationCompat; // ใช้สร้าง notification แบบรองรับทุกเวอร์ชัน
import androidx.core.app.NotificationManagerCompat; // ใช้แสดง notification
import com.example.jobnextu.R; // ใช้เพื่อเรียกใช้ทรัพยากร เช่น ไอคอน (ic_work_outline)

/**
 * Utility Class สำหรับจัดการระบบ Notification ของแอป
 * ประกอบด้วย 2 ฟังก์ชันหลัก:
 * 1. createNotificationChannel() → สร้างช่องทางแจ้งเตือน
 * 2. sendNotification() → ส่งข้อความแจ้งเตือน
 */
public class NotificationHelper {

    // --- ค่าคงที่สำหรับช่องทางการแจ้งเตือน (Notification Channel) ---
    private static final String CHANNEL_ID = "JOB_STATUS_CHANNEL"; // ID สำหรับ Channel (ต้องไม่ซ้ำ)
    private static final String CHANNEL_NAME = "Job Status Updates"; // ชื่อของ Channel ที่จะปรากฏใน Settings
    private static final String CHANNEL_DESC = "Notifications for job application status changes"; // คำอธิบายช่องทาง

    /**
     * ฟังก์ชันสำหรับสร้าง Notification Channel
     * (จำเป็นสำหรับ Android 8.0 (API 26) ขึ้นไป)
     */
    public static void createNotificationChannel(Context context) {
        // ตรวจสอบว่าเวอร์ชัน Android เป็น 8.0 (Oreo) หรือสูงกว่า
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // สร้างช่องทางใหม่ โดยระบุ ID, ชื่อ และระดับความสำคัญ
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_DEFAULT
            );

            // ตั้งคำอธิบายของ Channel
            channel.setDescription(CHANNEL_DESC);

            // ดึง NotificationManager จากระบบ
            NotificationManager manager = context.getSystemService(NotificationManager.class);

            // ลงทะเบียนช่องทางนี้กับระบบ (ถ้ามีอยู่แล้ว ระบบจะข้าม)
            manager.createNotificationChannel(channel);
        }
    }

    /**
     * ฟังก์ชันสำหรับสร้างและส่ง Notification หนึ่งรายการ
     * @param context Context ของแอป
     * @param title หัวข้อของการแจ้งเตือน
     * @param message ข้อความเนื้อหา
     * @param notificationId ID สำหรับแยกแต่ละการแจ้งเตือน (ป้องกันการทับซ้อน)
     */
    public static void sendNotification(Context context, String title, String message, int notificationId) {
        // --- สร้าง Notification ด้วย Builder ---
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_work_outline) // ไอคอนเล็กที่จะแสดงใน Notification bar
                .setContentTitle(title) // หัวข้อของการแจ้งเตือน
                .setContentText(message) // ข้อความหลัก
                .setPriority(NotificationCompat.PRIORITY_DEFAULT) // ระดับความสำคัญ (แสดงแบบปกติ)
                .setAutoCancel(true); // กดแล้วให้ Notification หายไปอัตโนมัติ

        // --- ใช้ NotificationManagerCompat เพื่อแสดงผล ---
        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);

        // ตรวจสอบสิทธิ์ก่อนส่ง (เฉพาะ Android 13+ ที่ต้องขอ POST_NOTIFICATIONS)
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED) {
            // ส่ง Notification ไปยังระบบ โดยใช้ notificationId แยกแต่ละรายการ
            notificationManager.notify(notificationId, builder.build());
        }
    }
}

// ตรวจสอบให้แน่ใจว่า package name ถูกต้องตามโครงสร้างโปรเจกต์
package com.example.jobnextu.Adapter;

import androidx.annotation.NonNull; // ใช้เพื่อบอกว่า parameter หรือ return จะไม่เป็น null
import androidx.fragment.app.Fragment; // ใช้แทนหน้าจอย่อยภายใน Activity
import androidx.viewpager2.adapter.FragmentStateAdapter; // Adapter สำหรับ ViewPager2 ที่ใช้ Fragment เป็นหน้า

// นำเข้า Fragment ย่อยที่ใช้ในแต่ละแท็บ
import com.example.jobnextu.Fragment.AppliedJobsFragment; // หน้าแสดง "งานที่สมัคร"
import com.example.jobnextu.Fragment.PostedJobsFragment;  // หน้าแสดง "งานที่โพสต์"

/**
 * Adapter สำหรับ ViewPager2 ใน MyJobsFragment
 * ทำหน้าที่ควบคุมว่าแต่ละ "แท็บ" จะแสดง Fragment ไหน
 * เช่น แท็บแรก → "Posted Jobs", แท็บที่สอง → "Applied Jobs"
 */
public class MyJobsPagerAdapter extends FragmentStateAdapter {

    // ---------- ค่าคงที่ ----------
    // จำนวนแท็บทั้งหมดที่ ViewPager2 ต้องจัดการ (2 แท็บ)
    private static final int NUM_TABS = 2;

    /**
     * ---------- Constructor ----------
     * @param fragment Fragment แม่ (Host) ที่จะเป็นเจ้าของ ViewPager2
     * เช่น MyJobsFragment เป็น Host ของ Adapter นี้
     */
    public MyJobsPagerAdapter(@NonNull Fragment fragment) {
        super(fragment); // เรียก constructor ของ FragmentStateAdapter
    }

    /**
     * ---------- ฟังก์ชันสร้าง Fragment สำหรับแต่ละตำแหน่งใน ViewPager ----------
     * ถูกเรียกเมื่อ ViewPager2 ต้องการแสดงแท็บใหม่
     * @param position ตำแหน่งแท็บ (เริ่มจาก 0)
     * @return Fragment ที่จะถูกแสดงในแท็บนั้น
     */
    @NonNull
    @Override
    public Fragment createFragment(int position) {
        // ใช้ switch เพื่อระบุว่า position ไหนแสดง Fragment ไหน
        switch (position) {
            case 0:
                // ---------- แท็บแรก ----------
                // หน้า "งานที่ฉันโพสต์" (เจ้าของงานดูโพสต์ของตัวเอง)
                return new PostedJobsFragment();

            case 1:
                // ---------- แท็บที่สอง ----------
                // หน้า "งานที่ฉันสมัคร" (ผู้ใช้ดูงานที่ตัวเองสมัครไว้)
                return new AppliedJobsFragment();

            default:
                // กรณี position ผิด (ไม่ควรเกิดขึ้น)
                return new Fragment(); // ส่ง Fragment ว่างกลับไปเพื่อป้องกันแอป crash
        }
    }

    /**
     * ---------- ฟังก์ชันบอกจำนวนแท็บทั้งหมด ----------
     * บอก ViewPager2 ว่ามีกี่หน้าที่ต้องจัดการ
     * @return จำนวนแท็บทั้งหมด
     */
    @Override
    public int getItemCount() {
        return NUM_TABS; // จำนวนแท็บทั้งหมดคือ 2 (Posted / Applied)
    }
}

// ตรวจสอบให้แน่ใจว่า package name ถูกต้องตามโครงสร้างโปรเจกต์
package com.example.jobnextu.Fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.jobnextu.Adapter.CategoryAdapter; // Adapter สำหรับแสดงหมวดหมู่งาน
import com.example.jobnextu.Adapter.JobAdapter; // Adapter สำหรับแสดงรายการงาน
import com.example.jobnextu.databinding.FragmentHomeBinding; // ViewBinding ของ fragment_home.xml
import com.example.jobnextu.Model.Job; // โมเดลงาน (Entity)
import com.example.jobnextu.Repository.JobRepository; // Repository สำหรับเข้าถึงข้อมูลงานในฐานข้อมูล

import java.util.ArrayList;
import java.util.List;

/**
 * Fragment หน้าหลัก (Home)
 * แสดงหมวดหมู่ของงาน และรายการงานทั้งหมดในระบบ
 */
public class HomeFragment extends Fragment {

    // ---------- View Binding ----------
    private FragmentHomeBinding binding; // ใช้เข้าถึง view ต่างๆ ใน layout โดยไม่ต้อง findViewById()

    // ---------- Repository & Adapter ----------
    private JobRepository jobRepository; // ดึงข้อมูลงานจากฐานข้อมูล Room
    private JobAdapter jobAdapter; // Adapter สำหรับรายการงาน
    private CategoryAdapter categoryAdapter; // Adapter สำหรับหมวดหมู่งาน

    // ---------- ข้อมูลในหน้านี้ ----------
    private final List<Job> jobList = new ArrayList<>(); // รายการงานทั้งหมด
    private final List<String> categoryList = new ArrayList<>(); // รายการหมวดหมู่ (เช่น Tutor, Cafe, ...)

    // ---------- สร้าง View ของ Fragment ----------
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // ผูก ViewBinding กับ layout fragment_home.xml
        binding = FragmentHomeBinding.inflate(inflater, container, false);

        // สร้าง instance ของ Repository เพื่อเข้าถึงฐานข้อมูล
        jobRepository = new JobRepository(requireActivity().getApplication());

        // คืนค่า View หลักของ Fragment (binding.getRoot() คือ root layout)
        return binding.getRoot();
    }

    // ---------- หลังจาก View ถูกสร้างเสร็จ ----------
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupRecyclerViews(); // เรียกเมธอดตั้งค่า RecyclerView ทั้ง 2 ตัว
    }

    // ---------- เรียกเมื่อ Fragment กลับมาทำงานอีกครั้ง ----------
    @Override
    public void onResume() {
        super.onResume();
        loadJobsFromDatabase(); // โหลดข้อมูลงานจากฐานข้อมูล
        loadCategories();       // โหลดหมวดหมู่แบบกำหนดเอง
    }

    /**
     * ---------- ตั้งค่า RecyclerView ทั้งสองตัว ----------
     * - categoriesRecyclerView : แสดงหมวดหมู่แนวนอน
     * - jobsRecyclerView : แสดงรายการงานแนวตั้ง
     */
    private void setupRecyclerViews() {

        // ---------- ตั้งค่า RecyclerView สำหรับหมวดหมู่ ----------
        // ใช้ LayoutManager แบบแนวนอน
        binding.categoriesRecyclerView.setLayoutManager(
                new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false)
        );

        // สร้าง Adapter สำหรับหมวดหมู่ (categoryList เริ่มต้นเป็น Array ว่าง)
        categoryAdapter = new CategoryAdapter(categoryList);
        binding.categoriesRecyclerView.setAdapter(categoryAdapter);

        // ---------- ตั้งค่า RecyclerView สำหรับงาน ----------
        binding.jobsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // สร้าง Adapter สำหรับรายการงาน (jobList เริ่มต้นเป็น Array ว่าง)
        jobAdapter = new JobAdapter(jobList);
        binding.jobsRecyclerView.setAdapter(jobAdapter);
    }

    /**
     * ---------- โหลดรายการหมวดหมู่ ----------
     * กำหนดรายการหมวดหมู่คงที่เพื่อแสดงด้านบนของหน้าหลัก
     */
    private void loadCategories() {
        categoryList.clear(); // เคลียร์ข้อมูลเดิมก่อน
        categoryList.add("Tutor");
        categoryList.add("Event Staff");
        categoryList.add("Cafe");
        categoryList.add("Assistant");
        categoryList.add("Graphic");
        categoryList.add("Part-time");

        // แจ้งให้ Adapter รีเฟรชข้อมูลใหม่
        categoryAdapter.notifyDataSetChanged();
    }

    /**
     * ---------- โหลดข้อมูลงานจากฐานข้อมูล ----------
     * ดึงข้อมูลงานทั้งหมดจาก JobRepository แล้วอัปเดต UI
     */
    private void loadJobsFromDatabase() {
        // ใช้ Repository เพื่อดึงข้อมูลงานทั้งหมด (ทำงานใน Background Thread)
        jobRepository.getAllJobs(loadedJobs -> {
            // เมื่อโหลดเสร็จ ให้กลับมาอัปเดต UI บน Main Thread
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    if (binding != null) {
                        // เคลียร์ข้อมูลเก่า
                        jobList.clear();

                        // เพิ่มข้อมูลใหม่ที่โหลดมา
                        jobList.addAll(loadedJobs);

                        // แจ้ง Adapter ให้รีเฟรชข้อมูล
                        jobAdapter.notifyDataSetChanged();

                        // ตรวจสอบว่ามีข้อมูลงานหรือไม่ (แสดงข้อความ "ไม่มีงาน" ถ้าไม่มี)
                        checkEmptyState();
                    }
                });
            }
        });
    }

    /**
     * ---------- ตรวจสอบสถานะข้อมูล ----------
     * ถ้าไม่มีงานในระบบ → ซ่อน RecyclerView แล้วแสดงข้อความเปล่า
     */
    private void checkEmptyState() {
        if (jobList.isEmpty()) {
            binding.jobsRecyclerView.setVisibility(View.GONE); // ซ่อนรายการงาน
            binding.emptyStateTextView.setVisibility(View.VISIBLE); // แสดงข้อความ “ไม่มีข้อมูลงาน”
        } else {
            binding.jobsRecyclerView.setVisibility(View.VISIBLE);
            binding.emptyStateTextView.setVisibility(View.GONE);
        }
    }

    /**
     * ---------- ทำความสะอาด ViewBinding ----------
     * ป้องกัน Memory Leak เมื่อ Fragment ถูกทำลาย
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null; // ปล่อย reference ของ ViewBinding
    }
}

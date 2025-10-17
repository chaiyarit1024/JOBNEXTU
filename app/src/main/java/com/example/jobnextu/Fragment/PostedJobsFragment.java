// ตรวจสอบให้แน่ใจว่า package name ถูกต้องตามโครงสร้างโปรเจกต์
package com.example.jobnextu.Fragment;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.jobnextu.R; // ใช้เพื่อเรียก resource เช่น theme, string, layout
import com.example.jobnextu.Adapter.PostedJobAdapter; // Adapter สำหรับแสดงงานที่โพสต์แล้ว
import com.example.jobnextu.databinding.FragmentPostedJobsBinding; // ViewBinding ของ fragment_posted_jobs.xml
import com.example.jobnextu.Model.Job; // Model ของงาน (Entity)
import com.example.jobnextu.Repository.JobRepository; // Repository สำหรับเข้าถึงฐานข้อมูล
import com.google.android.material.dialog.MaterialAlertDialogBuilder; // ใช้แสดง Dialog แบบ Material Design

import java.util.ArrayList;
import java.util.List;

/**
 * Fragment สำหรับแสดงรายการงานที่ผู้ใช้คนปัจจุบันได้ "โพสต์" ไว้
 * implements PostedJobAdapter.OnJobActionCallback เพื่อรับ Event การลบงานจาก Adapter
 */
public class PostedJobsFragment extends Fragment implements PostedJobAdapter.OnJobActionCallback {

    // ---------- ตัวแปรหลัก ----------
    private FragmentPostedJobsBinding binding; // ใช้ ViewBinding เพื่อเข้าถึง View โดยตรง
    private JobRepository jobRepository; // ใช้ติดต่อฐานข้อมูลผ่าน Repository
    private PostedJobAdapter postedJobAdapter; // Adapter สำหรับ RecyclerView
    private final List<Job> postedJobList = new ArrayList<>(); // รายการงานที่โพสต์แล้ว

    // ---------- SharedPreferences สำหรับจำข้อมูลผู้ใช้ที่ล็อกอินอยู่ ----------
    private static final String PREFS_NAME = "JobNextULoginPrefs"; // ชื่อไฟล์ SharedPreferences
    private static final String KEY_LOGGED_IN_USERNAME = "loggedInUsername"; // key สำหรับเก็บ username

    // ---------- สร้าง View ของ Fragment ----------
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // ผูก ViewBinding กับ layout fragment_posted_jobs.xml
        binding = FragmentPostedJobsBinding.inflate(inflater, container, false);

        // สร้าง instance ของ Repository สำหรับเข้าถึง JobDao
        jobRepository = new JobRepository(requireActivity().getApplication());

        // คืนค่า root view ของ binding ให้ระบบแสดงผล
        return binding.getRoot();
    }

    // ---------- หลังจาก View ถูกสร้างเสร็จ ----------
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupRecyclerView(); // ตั้งค่า RecyclerView
    }

    // ---------- เรียกเมื่อ Fragment กลับมาทำงานอีกครั้ง ----------
    @Override
    public void onResume() {
        super.onResume();
        loadPostedJobs(); // โหลดข้อมูลงานที่ผู้ใช้โพสต์จากฐานข้อมูล
    }

    /**
     * ---------- ตั้งค่า RecyclerView ----------
     * สร้าง Adapter และกำหนด LayoutManager เป็นแนวตั้ง
     */
    private void setupRecyclerView() {
        // กำหนด layout แนวตั้งให้ RecyclerView
        binding.postedJobsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // สร้าง Adapter พร้อมส่ง Callback (this = Fragment)
        postedJobAdapter = new PostedJobAdapter(postedJobList, this);

        // ผูก Adapter เข้ากับ RecyclerView
        binding.postedJobsRecyclerView.setAdapter(postedJobAdapter);
    }

    /**
     * ---------- โหลดข้อมูลงานที่ผู้ใช้โพสต์ ----------
     * ดึงจากฐานข้อมูลผ่าน Repository แล้วอัปเดต RecyclerView
     */
    private void loadPostedJobs() {
        // ป้องกัน null ถ้า Fragment หลุดออกจาก Activity
        if (getActivity() == null) return;

        // แสดง ProgressBar ระหว่างโหลด
        showLoading(true);

        // ดึง username ของผู้ใช้ปัจจุบันจาก SharedPreferences
        SharedPreferences prefs = getActivity().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String username = prefs.getString(KEY_LOGGED_IN_USERNAME, null);

        // ถ้ามี username → ดึงข้อมูลงานที่โพสต์โดยผู้ใช้นั้น
        if (username != null) {
            jobRepository.getPostedJobsForUser(username, loadedJobs -> {
                // กลับมาที่ Main Thread เพื่ออัปเดต UI
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        if (binding != null) {
                            showLoading(false); // ซ่อน ProgressBar
                            postedJobList.clear(); // ล้างข้อมูลเก่า
                            postedJobList.addAll(loadedJobs); // เพิ่มข้อมูลใหม่
                            postedJobAdapter.notifyDataSetChanged(); // รีเฟรช UI
                            checkEmptyState(); // ตรวจสอบว่ามีข้อมูลหรือไม่
                        }
                    });
                }
            });
        } else {
            // กรณีไม่พบ username → แสดง empty state
            if (binding != null) {
                showLoading(false);
                checkEmptyState();
            }
        }
    }

    /**
     * ---------- ตรวจสอบว่ามีข้อมูลงานหรือไม่ ----------
     * ถ้าไม่มีให้แสดงข้อความ “ไม่มีงานที่โพสต์”
     */
    private void checkEmptyState() {
        if (postedJobList.isEmpty()) {
            binding.postedJobsRecyclerView.setVisibility(View.GONE);
            binding.emptyStateTextView.setVisibility(View.VISIBLE);
        } else {
            binding.postedJobsRecyclerView.setVisibility(View.VISIBLE);
            binding.emptyStateTextView.setVisibility(View.GONE);
        }
    }

    /**
     * ---------- แสดง / ซ่อน ProgressBar ----------
     * ใช้ตอนโหลดข้อมูลจากฐานข้อมูล
     */
    private void showLoading(boolean isLoading) {
        if (binding != null) {
            // แสดง ProgressBar ถ้า isLoading = true
            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            // ซ่อน RecyclerView ระหว่างโหลด
            binding.postedJobsRecyclerView.setVisibility(isLoading ? View.GONE : View.VISIBLE);
            // ซ่อนข้อความว่างระหว่างโหลด
            binding.emptyStateTextView.setVisibility(View.GONE);
        }
    }

    /**
     * ---------- Callback เมื่อผู้ใช้เลือก “Delete” ----------
     * เมธอดนี้ถูกเรียกจาก PostedJobAdapter
     * @param job งานที่ต้องการลบ
     */
    @Override
    public void onJobDelete(Job job) {
        new MaterialAlertDialogBuilder(requireContext()) // << ลบ Theme ออก
                .setTitle("Confirm Deletion")
                .setMessage("Are you sure you want to delete '" + job.getTitle() + "'?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> {
                    deleteJobFromDatabase(job);
                })
                .show();
    }

    /**
     * ---------- ลบงานออกจากฐานข้อมูล ----------
     * แล้วโหลดข้อมูลใหม่เพื่อรีเฟรช RecyclerView
     */
    private void deleteJobFromDatabase(Job job) {
        jobRepository.delete(job); // ลบงานจากฐานข้อมูล (ใน Background Thread)
        Toast.makeText(getContext(), "Job deleted successfully.", Toast.LENGTH_SHORT).show();
        loadPostedJobs(); // โหลดข้อมูลใหม่หลังลบเสร็จ
    }

    /**
     * ---------- ทำความสะอาด ViewBinding ----------
     * ป้องกัน Memory Leak เมื่อ Fragment ถูกทำลาย
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null; // ปล่อย reference ของ binding ออก
    }
}

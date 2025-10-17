package com.example.jobnextu.Fragment;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.jobnextu.Adapter.AppliedJobAdapter; // Adapter ที่ใช้แสดงรายการงานที่สมัครแล้ว
import com.example.jobnextu.databinding.FragmentAppliedJobsBinding; // ViewBinding ของ fragment_applied_jobs.xml
import com.example.jobnextu.Model.ApplicationWithJob; // Model ที่รวมข้อมูลใบสมัคร + รายละเอียดงาน (JOIN)
import com.example.jobnextu.Repository.ApplicationRepository; // Repository สำหรับติดต่อฐานข้อมูล Application
import com.example.jobnextu.Repository.JobRepository; // (import นี้อาจไม่ได้ใช้แล้ว)

import java.util.ArrayList;
import java.util.List;

/**
 * Fragment แสดงรายการ "งานที่ผู้ใช้สมัครไว้แล้ว"
 * ดึงข้อมูลจากฐานข้อมูลผ่าน Repository และแสดงใน RecyclerView
 */
public class AppliedJobsFragment extends Fragment {

    // ---------- ตัวแปรหลักสำหรับ ViewBinding ----------
    private FragmentAppliedJobsBinding binding; // ใช้เข้าถึง view โดยตรงโดยไม่ต้อง findViewById()

    // ---------- Repository และ Adapter ----------
    private ApplicationRepository applicationRepository; // ใช้ดึงข้อมูลงานที่สมัครจากฐานข้อมูล
    private AppliedJobAdapter appliedJobAdapter; // Adapter สำหรับ RecyclerView
    private final List<ApplicationWithJob> appliedJobList = new ArrayList<>(); // เก็บรายการงานที่ดึงมาจากฐานข้อมูล

    // ---------- SharedPreferences สำหรับจำข้อมูลผู้ใช้ที่ล็อกอินอยู่ ----------
    private static final String PREFS_NAME = "JobNextULoginPrefs"; // ชื่อไฟล์ Preferences
    private static final String KEY_LOGGED_IN_USERNAME = "loggedInUsername"; // key ที่ใช้ดึงชื่อผู้ใช้

    // ---------- ฟังก์ชันสร้าง View ของ Fragment ----------
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // ผูก ViewBinding กับ layout ของ fragment_applied_jobs.xml
        binding = FragmentAppliedJobsBinding.inflate(inflater, container, false);

        // สร้าง instance ของ Repository เพื่อเรียกใช้ฐานข้อมูล
        applicationRepository = new ApplicationRepository(requireActivity().getApplication());

        // คืนค่า View หลักของ Fragment
        return binding.getRoot();
    }

    // ---------- ฟังก์ชันหลังจาก View ถูกสร้างแล้ว ----------
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupRecyclerView(); // ตั้งค่า RecyclerView ตอนโหลดครั้งแรก
    }

    // ---------- ฟังก์ชันเมื่อ Fragment ถูกเปิดอีกครั้ง ----------
    @Override
    public void onResume() {
        super.onResume();
        loadAppliedJobs(); // โหลดข้อมูลงานที่ผู้ใช้สมัครไว้ทุกครั้งที่กลับมาหน้านี้
    }

    /**
     * ---------- ตั้งค่า RecyclerView ----------
     * กำหนด layout เป็นแนวตั้ง (Linear)
     * สร้าง Adapter และผูกกับ RecyclerView
     */
    private void setupRecyclerView() {
        binding.appliedJobsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        // สร้าง Adapter พร้อมรายการว่างเริ่มต้น
        appliedJobAdapter = new AppliedJobAdapter(appliedJobList);
        // ผูก Adapter เข้ากับ RecyclerView
        binding.appliedJobsRecyclerView.setAdapter(appliedJobAdapter);
    }

    /**
     * ---------- โหลดข้อมูลงานที่ผู้ใช้สมัครไว้ ----------
     * ดึงข้อมูลจาก Repository แบบ JOIN (Application + Job)
     * แล้วอัปเดตใน RecyclerView
     */
    private void loadAppliedJobs() {
        if (getActivity() == null) return; // ป้องกันกรณี Fragment หลุดออกจาก Activity

        // ดึงชื่อผู้ใช้ที่ล็อกอินอยู่จาก SharedPreferences
        SharedPreferences prefs = getActivity().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String username = prefs.getString(KEY_LOGGED_IN_USERNAME, null);

        if (username != null) {
            // ใช้ Repository เพื่อดึงข้อมูลงานที่ผู้ใช้สมัครไว้ทั้งหมด
            applicationRepository.getApplicationsWithJobsForUser(username, loadedData -> {
                // กลับมาทำงานบน Main Thread เพื่ออัปเดต UI
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        if (binding != null) {
                            // ล้างข้อมูลเก่า
                            appliedJobList.clear();

                            // เพิ่มข้อมูลใหม่ที่โหลดมาจากฐานข้อมูล
                            appliedJobList.addAll(loadedData);

                            // แจ้ง Adapter ให้รีเฟรชข้อมูลบนหน้าจอ
                            appliedJobAdapter.notifyDataSetChanged();

                            // ตรวจสอบว่ามีข้อมูลหรือไม่ ถ้าไม่มีให้แสดงข้อความ "ไม่มีข้อมูลงานที่สมัคร"
                            checkEmptyState();
                        }
                    });
                }
            });
        }
    }

    /**
     * ---------- ตรวจสอบว่ามีข้อมูลหรือไม่ ----------
     * ถ้าไม่มีงานที่สมัครไว้ → แสดงข้อความเปล่า (empty state)
     */
    private void checkEmptyState() {
        if (appliedJobList.isEmpty()) {
            // ถ้าไม่มีข้อมูล ให้ซ่อน RecyclerView แล้วแสดงข้อความ
            binding.appliedJobsRecyclerView.setVisibility(View.GONE);
            binding.emptyStateTextView.setVisibility(View.VISIBLE);
        } else {
            // ถ้ามีข้อมูล ให้แสดงรายการงาน แล้วซ่อนข้อความเปล่า
            binding.appliedJobsRecyclerView.setVisibility(View.VISIBLE);
            binding.emptyStateTextView.setVisibility(View.GONE);
        }
    }

    /**
     * ---------- ทำความสะอาด ViewBinding ----------
     * เรียกเมื่อ Fragment ถูกทำลาย View เพื่อป้องกัน Memory Leak
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null; // ปล่อย reference ของ ViewBinding ออก
    }
}

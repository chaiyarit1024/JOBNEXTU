// ตรวจสอบให้แน่ใจว่า package name ถูกต้องตามโครงสร้างไฟล์
package com.example.jobnextu.Fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.jobnextu.Adapter.MyJobsPagerAdapter;
import com.example.jobnextu.databinding.FragmentMyJobsBinding;
import com.google.android.material.tabs.TabLayoutMediator;

public class MyJobsFragment extends Fragment {

    // --- View Binding ---
    private FragmentMyJobsBinding binding;
    private MyJobsPagerAdapter pagerAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMyJobsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 1. สร้าง Instance ของ PagerAdapter
        pagerAdapter = new MyJobsPagerAdapter(this);

        // 2. ตั้งค่า Adapter ให้กับ ViewPager2
        binding.viewPager.setAdapter(pagerAdapter);

        // 3. เชื่อม TabLayout เข้ากับ ViewPager2
        // TabLayoutMediator จะจัดการทุกอย่างให้เราโดยอัตโนมัติ
        new TabLayoutMediator(binding.tabLayout, binding.viewPager, (tab, position) -> {
            // กำหนดข้อความที่จะแสดงบนแต่ละแท็บ
            if (position == 0) {
                tab.setText("Posted Jobs");
            } else {
                tab.setText("Applied Jobs");
            }
        }).attach(); // <--- อย่าลืมเรียก .attach()
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // เคลียร์ binding เพื่อป้องกัน Memory Leaks
        binding = null;
    }
}
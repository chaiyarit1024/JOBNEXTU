// ตรวจสอบให้แน่ใจว่า package name ถูกต้องตามโครงสร้างจริงของโปรเจกต์
package com.example.jobnextu.Adapter;

// package com.example.jobnextu.adapter; // <- เป็นเวอร์ชันเก่าที่ถูกคอมเมนต์ไว้ เผื่อโครงสร้างเดิมของไฟล์

import android.view.LayoutInflater; // ใช้แปลง (inflate) layout XML ให้เป็น View Object
import android.view.ViewGroup; // เป็น container หลักของแต่ละ item ใน RecyclerView
import android.widget.Toast; // ใช้แสดงข้อความสั้น ๆ บนหน้าจอ (popup)

import androidx.annotation.NonNull; // ใช้เพื่อบอกว่า method หรือ parameter ต้องไม่เป็น null
import androidx.recyclerview.widget.RecyclerView; // ใช้สำหรับสร้างรายการแบบเลื่อน (list)

import com.example.jobnextu.databinding.ListItemCategoryBinding; // ViewBinding ของ layout "list_item_category.xml"

import java.util.List; // ใช้เก็บข้อมูลหมวดหมู่ทั้งหมดใน List

/**
 * Adapter สำหรับ RecyclerView ที่ใช้แสดง "หมวดหมู่ของงาน" (เช่น IT, การตลาด, ช่าง, บัญชี ฯลฯ)
 * - ใช้ข้อมูลแบบ List<String>
 * - แสดงชื่อหมวดหมู่แต่ละอันในรูปแบบรายการ
 */
public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {

    // ---------- ตัวแปรหลัก ----------
    private final List<String> categoryList; // รายชื่อหมวดหมู่ทั้งหมด (เช่น ["IT", "Design", "Accounting"])

    // ---------- Constructor ----------
    public CategoryAdapter(List<String> categoryList) {
        this.categoryList = categoryList; // รับ List<String> จาก Activity/Fragment มาบันทึกไว้
    }

    // ---------- สร้าง ViewHolder ----------
    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // ใช้ ViewBinding เพื่อผูก layout XML (list_item_category.xml) เข้ากับโค้ด
        ListItemCategoryBinding binding = ListItemCategoryBinding.inflate(
                LayoutInflater.from(parent.getContext()), // ใช้ context ของ parent
                parent, // ตัว container ที่จะใส่ View ลงไป
                false   // ไม่ให้แนบกับ parent ทันที (ระบบจะจัดการให้เอง)
        );

        // สร้าง ViewHolder ใหม่ โดยส่ง binding เข้าไป
        return new CategoryViewHolder(binding);
    }

    // ---------- ผูกข้อมูลกับ View ----------
    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        // ดึงชื่อหมวดหมู่ตามลำดับตำแหน่ง
        String categoryName = categoryList.get(position);

        // ส่งชื่อหมวดหมู่ไปให้ ViewHolder แสดงผล
        holder.bind(categoryName);
    }

    // ---------- คืนค่าจำนวนหมวดหมู่ทั้งหมด ----------
    @Override
    public int getItemCount() {
        return categoryList.size(); // จำนวนข้อมูลใน RecyclerView
    }

    /**
     * ---------- คลาสภายใน ViewHolder ----------
     * ใช้เก็บ View ของแต่ละรายการ (item) และจัดการการแสดงผล
     */
    public static class CategoryViewHolder extends RecyclerView.ViewHolder {

        private final ListItemCategoryBinding binding; // ผูก ViewBinding ของแต่ละ item

        // ---------- Constructor ----------
        public CategoryViewHolder(@NonNull ListItemCategoryBinding binding) {
            super(binding.getRoot()); // เรียก constructor ของ ViewHolder พร้อมกำหนด root view
            this.binding = binding;
        }

        /**
         * ฟังก์ชันแสดงผลข้อมูลของหมวดหมู่ลงใน View
         * @param categoryName ชื่อหมวดหมู่ เช่น "IT" หรือ "Design"
         */
        public void bind(String categoryName) {
            // แสดงชื่อหมวดหมู่ใน TextView
            binding.categoryNameTextView.setText(categoryName);

            // ---------- เพิ่มการทำงานเมื่อคลิกที่รายการ ----------
            itemView.setOnClickListener(v -> {
                // แสดง Toast แจ้งชื่อหมวดหมู่ที่ถูกคลิก
                Toast.makeText(itemView.getContext(), "Selected: " + categoryName, Toast.LENGTH_SHORT).show();
            });
        }
    }
}

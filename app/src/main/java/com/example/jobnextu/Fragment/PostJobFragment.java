package com.example.jobnextu.Fragment; // กำหนดแพ็กเกจให้ตรงกับโครงสร้างโปรเจกต์

import android.Manifest; // ใช้สำหรับขอสิทธิ์ตำแหน่ง (ACCESS_FINE_LOCATION)
import android.content.Context; // ใช้อ้างอิง context (เช่น SharedPreferences)
import android.content.SharedPreferences; // ใช้เก็บ/อ่านค่าผู้ใช้ที่ล็อกอิน
import android.content.pm.PackageManager; // ใช้ตรวจสอบสิทธิ์ runtime permission
import android.os.Bundle; // สำหรับวงจรชีวิต Fragment (เก็บ/กู้สถานะ)
import android.view.LayoutInflater; // ใช้ inflate layout เป็น View
import android.view.View; // ตัวแทนองค์ประกอบ UI
import android.view.ViewGroup; // คอนเทนเนอร์ของ view ใน Fragment
import android.widget.Toast; // แสดงข้อความสั้น ๆ บนหน้าจอ

import androidx.activity.result.ActivityResultLauncher; // ตัวช่วยขอผลลัพธ์ (ขอ permission)
import androidx.activity.result.contract.ActivityResultContracts; // สัญญา/รูปแบบการขอ permission
import androidx.annotation.NonNull; // ระบุว่าอาร์กิวเมนต์/ค่าห้ามเป็น null
import androidx.annotation.Nullable; // ระบุว่าอาจเป็น null ได้
import androidx.core.content.ContextCompat; // ช่วยตรวจสอบสิทธิ์แบบสะดวก
import androidx.fragment.app.Fragment; // คลาสแม่ของ Fragment

import com.example.jobnextu.databinding.FragmentPostJobBinding; // ViewBinding ของ layout fragment_post_job.xml
import com.example.jobnextu.Model.Job; // โมเดลงาน (Entity)
import com.example.jobnextu.Repository.JobRepository; // ชั้นกลางติดต่อฐานข้อมูลงาน
import com.google.android.gms.location.FusedLocationProviderClient; // คลาสดึงตำแหน่งล่าสุดของอุปกรณ์
import com.google.android.gms.location.LocationServices; // ตัวช่วยสร้าง FusedLocationProviderClient
import com.google.android.gms.maps.CameraUpdateFactory; // ใช้ขยับ/ซูมกล้องบนแผนที่
import com.google.android.gms.maps.GoogleMap; // อ็อบเจ็กต์แผนที่
import com.google.android.gms.maps.OnMapReadyCallback; // callback เมื่อแผนที่พร้อมใช้งาน
import com.google.android.gms.maps.model.LatLng; // โครงสร้างเก็บละติจูด/ลองจิจูด
import com.google.android.gms.maps.model.Marker; // หมุดบนแผนที่
import com.google.android.gms.maps.model.MarkerOptions; // ตัวเลือกตอนสร้างหมุด

public class PostJobFragment extends Fragment implements OnMapReadyCallback { // Fragment สำหรับโพสต์งาน และรับ callback เมื่อแผนที่พร้อม

    // --- View Binding & System Services ---
    private FragmentPostJobBinding binding; // ใช้เข้าถึงวิวต่าง ๆ ใน layout โดยตรง
    private JobRepository jobRepository; // ตัวเชื่อมต่อฐานข้อมูลงาน
    private GoogleMap googleMap; // อ้างอิงแผนที่ Google Map
    private FusedLocationProviderClient fusedLocationProviderClient; // ตัวดึงตำแหน่งปัจจุบันของอุปกรณ์

    // --- Data ---
    private LatLng pinnedLocation; // ตัวแปรเก็บพิกัดหมุดล่าสุดที่ผู้ใช้กำหนด

    // --- ActivityResultLauncher สำหรับขอ Permission ---
    private final ActivityResultLauncher<String> requestPermissionLauncher = // ประกาศตัวเรียกขอสิทธิ์
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> { // ระบุว่าจะขอสิทธิ์แบบใด และรับผลลัพธ์
                if (isGranted) { // ถ้าอนุญาตแล้ว
                    getDeviceLocation(); // ดึงตำแหน่งอุปกรณ์ทันที
                } else { // ถ้าไม่อนุญาต
                    Toast.makeText(getContext(), "Permission denied. Unable to get location.", Toast.LENGTH_SHORT).show(); // แจ้งเตือนผู้ใช้
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) { // สร้าง view ของ Fragment
        binding = FragmentPostJobBinding.inflate(inflater, container, false); // ผูก ViewBinding กับ layout
        jobRepository = new JobRepository(requireActivity().getApplication()); // สร้าง Repository เพื่อใช้งาน DB

        binding.mapView.onCreate(savedInstanceState); // แจ้ง MapView ว่า onCreate (ต้องส่ง savedInstanceState ด้วย)
        binding.mapView.getMapAsync(this); // ขอให้ MapView เตรียมแผนที่ และเรียก onMapReady เมื่อพร้อม

        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(requireActivity()); // สร้างตัวดึงตำแหน่งของอุปกรณ์
        return binding.getRoot(); // คืน root view ให้ระบบแสดงผล
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) { // เรียกหลังจาก view ถูกสร้างแล้ว
        super.onViewCreated(view, savedInstanceState); // เรียกของแม่
        binding.postJobButton.setOnClickListener(v -> saveJobToDatabase()); // คลิกปุ่มโพสต์งาน → บันทึกงาน
        binding.currentLocationButton.setOnClickListener(v -> getDeviceLocation()); // คลิกปุ่มตำแหน่งปัจจุบัน → ดึงตำแหน่งและปักหมุด
    }

    @Override
    public void onMapReady(@NonNull GoogleMap map) { // ถูกเรียกเมื่อ Google Map พร้อมใช้งาน
        googleMap = map; // เก็บอ้างอิงแผนที่ไว้ใช้งาน
        googleMap.getUiSettings().setZoomControlsEnabled(true); // เปิดปุ่มซูม +/-
        checkLocationPermission(); // ตรวจสิทธิ์การเข้าถึงตำแหน่ง และดำเนินการตามสิทธิ์

        googleMap.setOnMarkerDragListener(new GoogleMap.OnMarkerDragListener() { // ตั้ง listener เวลาดึง/ลากหมุด
            @Override public void onMarkerDragStart(@NonNull Marker marker) {} // ไม่ทำอะไรตอนเริ่มลาก
            @Override public void onMarkerDrag(@NonNull Marker marker) {} // ไม่ทำอะไรระหว่างลาก
            @Override
            public void onMarkerDragEnd(@NonNull Marker marker) { // เมื่อปล่อยหมุดหลังลากเสร็จ
                pinnedLocation = marker.getPosition(); // อัปเดตพิกัดหมุดล่าสุด
                Toast.makeText(getContext(), "Location Set!", Toast.LENGTH_SHORT).show(); // แจ้งผู้ใช้ว่าตั้งตำแหน่งแล้ว
            }
        });
    }

    private void checkLocationPermission() { // ตรวจสอบสิทธิ์ตำแหน่งละเอียด (GPS)
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) { // ถ้ามีสิทธิ์แล้ว
            getDeviceLocation(); // ดึงตำแหน่งเลย
        } else { // ถ้ายังไม่มีสิทธิ์
            requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION); // ขอสิทธิ์จากผู้ใช้
        }
    }

    private void getDeviceLocation() { // ดึงตำแหน่งล่าสุดของอุปกรณ์ และปักหมุดบนแผนที่
        if (googleMap == null) return; // ถ้าแผนที่ยังไม่พร้อม ไม่ต้องทำต่อ
        try { // ครอบด้วย try เผื่อเกิด SecurityException
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) { // ตรวจสิทธิ์อีกครั้งเพื่อความปลอดภัย
                googleMap.setMyLocationEnabled(true); // แสดงจุดตำแหน่ง "ฉัน" บนแผนที่
                googleMap.getUiSettings().setMyLocationButtonEnabled(false); // ปิดปุ่ม my-location ใน UI ของแผนที่ (เราใช้ปุ่มของเราเอง)
                fusedLocationProviderClient.getLastLocation().addOnSuccessListener(requireActivity(), location -> { // ขอ Last Known Location แบบ async
                    if (location != null) { // ถ้าเจอตำแหน่ง
                        LatLng currentLatLng = new LatLng(location.getLatitude(), location.getLongitude()); // สร้างพิกัด LatLng
                        pinnedLocation = currentLatLng; // บันทึกพิกัดเป็นตำแหน่งปัจจุบัน
                        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15f)); // ขยับกล้องไปยังตำแหน่ง พร้อมซูม
                        googleMap.clear(); // ล้างหมุดเก่า
                        googleMap.addMarker(new MarkerOptions() // สร้างหมุดใหม่
                                .position(currentLatLng) // ตำแหน่งหมุด
                                .title("Job Location") // ชื่อหมุด
                                .draggable(true)); // อนุญาตให้ลากหมุดได้
                    }
                });
            }
        } catch (SecurityException e) { // จัดการกรณีสิทธิ์ผิดพลาด
            e.printStackTrace(); // พิมพ์ stack trace เพื่อดีบัก
        }
    }

    private void saveJobToDatabase() { // บันทึกข้อมูลงานจากฟอร์มลงฐานข้อมูล
        String title = binding.postJobTitleEditText.getText().toString().trim(); // อ่านชื่อตำแหน่งงานจากช่องกรอก
        String wage = binding.postJobWageEditText.getText().toString().trim(); // อ่านค่าจ้างจากช่องกรอก
        String company = "Student Posted"; // ตั้งชื่อบริษัท/ผู้โพสต์ (ตัวอย่าง) — อนาคตอาจเปลี่ยนเป็นชื่อผู้ใช้

        // ดึง Username ของผู้ใช้ที่กำลังล็อกอินจาก SharedPreferences
        SharedPreferences prefs = requireActivity().getSharedPreferences("JobNextULoginPrefs", Context.MODE_PRIVATE); // เปิดไฟล์ prefs
        String authorUsername = prefs.getString("loggedInUsername", null); // อ่านคีย์ loggedInUsername

        if (title.isEmpty() || wage.isEmpty() || pinnedLocation == null) { // ตรวจความครบถ้วนของข้อมูล
            Toast.makeText(getContext(), "กรุณากรอกข้อมูลให้ครบถ้วนและปักหมุดตำแหน่ง", Toast.LENGTH_SHORT).show(); // แจ้งเตือนถ้ายังไม่ครบ
            return; // ไม่ทำงานต่อ
        }

        if (authorUsername == null) { // ถ้าไม่มีชื่อผู้โพสต์ (กรณี prefs ว่าง)
            Toast.makeText(getContext(), "เกิดข้อผิดพลาด: ไม่สามารถระบุผู้โพสต์ได้", Toast.LENGTH_SHORT).show(); // แจ้งเตือน
            return; // ไม่ทำต่อ
        }

        String jobType = "Part-time"; // กำหนดประเภทงานเริ่มต้น (อาจทำเป็นตัวเลือกภายหลัง)
        // สร้างอ็อบเจ็กต์ Job ใหม่พร้อมข้อมูลที่จำเป็น
        Job newJob = new Job(title, company, wage, pinnedLocation.latitude, pinnedLocation.longitude, authorUsername, jobType); // ประกอบอ็อบเจ็กต์งาน

        // บันทึก newJob ลงฐานข้อมูลจริง ๆ ด้วย Repository
        jobRepository.insert(newJob);

        // แสดงข้อความสำเร็จให้ผู้ใช้
        Toast.makeText(getContext(), "โพสต์งานสำเร็จ!", Toast.LENGTH_SHORT).show(); // แจ้งผลลัพธ์ให้ผู้ใช้ทราบ

        if (binding != null) { // ถ้า view ยังอยู่
            binding.postJobTitleEditText.setText(""); // ล้างช่องชื่อ
            binding.postJobDescriptionEditText.setText(""); // ล้างช่องคำอธิบาย (ถ้าใช้)
            binding.postJobWageEditText.setText(""); // ล้างช่องค่าจ้าง
            binding.postJobTitleEditText.requestFocus(); // เลื่อนโฟกัสกลับไปที่ชื่อ
        }
    }

    // --- จัดการ Lifecycle ของ MapView (จำเป็นอย่างยิ่ง) ---
    @Override public void onResume() { super.onResume(); if (binding != null) binding.mapView.onResume(); } // ส่ง onResume ให้ MapView
    @Override public void onPause() { super.onPause(); if (binding != null) binding.mapView.onPause(); } // ส่ง onPause ให้ MapView
    @Override public void onDestroyView() { // เรียกเมื่อ view ของ Fragment ถูกทำลาย
        if (binding != null) { binding.mapView.onDestroy(); } // ทำลาย MapView เพื่อลด memory leak
        super.onDestroyView(); // เรียกของแม่
        binding = null; // ปล่อย reference ของ binding
    }
    @Override public void onLowMemory() { super.onLowMemory(); if (binding != null) binding.mapView.onLowMemory(); } // แจ้ง MapView เมื่อหน่วยความจำต่ำ
    @Override public void onSaveInstanceState(@NonNull Bundle outState) { // บันทึกสถานะเมื่อระบบจะทำลาย/หมุนจอ
        super.onSaveInstanceState(outState); // เรียกของแม่
        if (binding != null) { binding.mapView.onSaveInstanceState(outState); } // ให้ MapView เก็บสถานะด้วย
    }
}
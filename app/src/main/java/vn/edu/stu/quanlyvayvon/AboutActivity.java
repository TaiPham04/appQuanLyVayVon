package vn.edu.stu.quanlyvayvon;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.button.MaterialButton;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;


public class AboutActivity extends AppCompatActivity implements OnMapReadyCallback {

    private Toolbar toolbar;
    private TextView tvStudentName, tvClass, tvStudentId, tvEmail, tvPhone;
    private MaterialButton btnDial, btnCall;
    private GoogleMap mMap;

    // THAY ĐỔI THÔNG TIN CỦA BẠN Ở ĐÂY
    private static final String STUDENT_NAME = "Phạm Hữu Tài";
    private static final String CLASS_NAME = "D22_TH03";
    private static final String STUDENT_ID = "DH52201392";
    private static final String EMAIL = "dh52201392@student.stu.edu.vn";
    private static final String PHONE = "0366100xyz";

    // Tọa độ Trường ĐH Công nghệ Sài Gòn (STU)
    private static final double STU_LATITUDE = 10.738339;
    private static final double STU_LONGITUDE = 106.678326;

    private static final int REQUEST_CALL_PERMISSION = 101;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        initViews();
        setupToolbar();
        loadPersonalInfo();
        setupEventHandlers();
        setupMap();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        tvStudentName = findViewById(R.id.tvStudentName);
        tvClass = findViewById(R.id.tvClass);
        tvStudentId = findViewById(R.id.tvStudentId);
        tvEmail = findViewById(R.id.tvEmail);
        tvPhone = findViewById(R.id.tvPhone);
        btnDial = findViewById(R.id.btnDial);
        btnCall = findViewById(R.id.btnCall);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    private void loadPersonalInfo() {
        tvStudentName.setText(STUDENT_NAME);
        tvClass.setText(CLASS_NAME);
        tvStudentId.setText(STUDENT_ID);
        tvEmail.setText(EMAIL);
        tvPhone.setText(PHONE);
    }

    private void setupEventHandlers() {
        btnDial.setOnClickListener(v -> dialPhone());
        btnCall.setOnClickListener(v -> callPhone());
    }

    private void setupMap() {
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.mapFragment);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;

        // Tọa độ Trường ĐH Công nghệ Sài Gòn
        LatLng stuLocation = new LatLng(STU_LATITUDE, STU_LONGITUDE);

        // Thêm marker
        mMap.addMarker(new MarkerOptions()
                .position(stuLocation)
                .title("Trường ĐH Công nghệ Sài Gòn")
                .snippet("180 Cao Lỗ, P.4, Q.8, TP.HCM")
                .icon(BitmapDescriptorFactory.fromResource(R.drawable.maker_ok))
        );

        // Di chuyển camera đến vị trí STU
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(stuLocation, 16));

        // Tùy chọn: Bật các controls
        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.getUiSettings().setCompassEnabled(true);
    }

    private void dialPhone() {
        Intent intent = new Intent(Intent.ACTION_DIAL);
        intent.setData(Uri.parse("tel:" + PHONE));
        startActivity(intent);
    }

    private void callPhone() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CALL_PHONE}, REQUEST_CALL_PERMISSION);
        } else {
            makePhoneCall();
        }
    }

    private void makePhoneCall() {
        Intent intent = new Intent(Intent.ACTION_CALL);
        intent.setData(Uri.parse("tel:" + PHONE));
        try {
            startActivity(intent);
        } catch (SecurityException e) {
            Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CALL_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                makePhoneCall();
            } else {
                Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
package vn.edu.stu.quanlyvayvon;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import vn.edu.stu.quanlyvayvon.database.LoanDAO;
import vn.edu.stu.quanlyvayvon.database.LoanTypeDAO;
import vn.edu.stu.quanlyvayvon.models.Loan;
import vn.edu.stu.quanlyvayvon.models.LoanType;

public class LoanFormActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private ImageView imgLoan;
    private MaterialButton btnChooseImage, btnSave, btnExit;
    private TextInputEditText edtLoanId, edtCustomerName, edtAmount, edtInterestRate;
    private AutoCompleteTextView spinnerLoanType;

    private LoanDAO loanDAO;
    private LoanTypeDAO loanTypeDAO;
    private List<LoanType> loanTypeList;
    private ArrayAdapter<LoanType> loanTypeAdapter;

    private int currentLoanId = -1;
    private boolean isEditMode = false;
    private Bitmap selectedBitmap = null; // ĐỔI: String -> Bitmap
    private Uri photoUri;
    private String selectedImagePath = null; // Giữ lại để lưu file tạm

    private static final int REQUEST_PERMISSIONS = 100;

    private ActivityResultLauncher<Intent> galleryLauncher;
    private ActivityResultLauncher<Intent> cameraLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_loan_form);

        initViews();
        setupToolbar();
        setupActivityResultLaunchers();
        loadLoanTypes();
        checkEditMode();
        setupEventHandlers();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        imgLoan = findViewById(R.id.imgLoan);
        btnChooseImage = findViewById(R.id.btnChooseImage);
        btnSave = findViewById(R.id.btnSave);
        btnExit = findViewById(R.id.btnExit);
        edtLoanId = findViewById(R.id.edtLoanId);
        edtCustomerName = findViewById(R.id.edtCustomerName);
        edtAmount = findViewById(R.id.edtAmount);
        edtInterestRate = findViewById(R.id.edtInterestRate);
        spinnerLoanType = findViewById(R.id.spinnerLoanType);

        loanDAO = new LoanDAO(this);
        loanTypeDAO = new LoanTypeDAO(this);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    private void setupActivityResultLaunchers() {
        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri imageUri = result.getData().getData();
                        if (imageUri != null) {
                            handleGalleryImage(imageUri);
                        }
                    }
                });

        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        if (photoUri != null) {
                            handleCameraImage();
                        }
                    }
                });
    }

    private void loadLoanTypes() {
        loanTypeList = loanTypeDAO.getAll();
        loanTypeAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, loanTypeList);
        spinnerLoanType.setAdapter(loanTypeAdapter);
    }

    private void checkEditMode() {
        Intent intent = getIntent();
        if (intent.hasExtra("LOAN_ID")) {
            currentLoanId = intent.getIntExtra("LOAN_ID", -1);
            if (currentLoanId != -1) {
                isEditMode = true;
                loadLoanData();
            }
        }
    }

    private void loadLoanData() {
        Loan loan = loanDAO.getById(currentLoanId);
        if (loan != null) {
            edtLoanId.setText(String.valueOf(loan.getId()));
            edtCustomerName.setText(loan.getCustomerName());
            edtAmount.setText(String.valueOf(loan.getAmount()));
            edtInterestRate.setText(String.valueOf(loan.getInterestRate()));

            for (int i = 0; i < loanTypeList.size(); i++) {
                if (loanTypeList.get(i).getId() == loan.getLoanTypeId()) {
                    spinnerLoanType.setText(loanTypeList.get(i).getName(), false);
                    break;
                }
            }

            // Load ảnh từ BLOB
            byte[] imageData = loan.getImageData();
            if (imageData != null && imageData.length > 0) {
                selectedBitmap = BitmapFactory.decodeByteArray(imageData, 0, imageData.length);
                if (selectedBitmap != null) {
                    imgLoan.setImageBitmap(selectedBitmap);
                }
            }
        }
    }

    private void setupEventHandlers() {
        btnChooseImage.setOnClickListener(v -> showImagePickerDialog());
        btnSave.setOnClickListener(v -> handleSave());
        btnExit.setOnClickListener(v -> finish());
    }

    private void showImagePickerDialog() {
        String[] options = {"Camera", "Gallery"};
        new AlertDialog.Builder(this)
                .setTitle("Choose Image")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        checkPermissionsAndOpenCamera();
                    } else {
                        checkPermissionsAndOpenGallery();
                    }
                })
                .show();
    }

    private void checkPermissionsAndOpenCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA}, REQUEST_PERMISSIONS);
        } else {
            openCamera();
        }
    }

    private void checkPermissionsAndOpenGallery() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_MEDIA_IMAGES}, REQUEST_PERMISSIONS);
            } else {
                openGallery();
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, REQUEST_PERMISSIONS);
            } else {
                openGallery();
            }
        }
    }

    private void openCamera() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (intent.resolveActivity(getPackageManager()) != null) {
            File photoFile = createImageFile();
            if (photoFile != null) {
                photoUri = FileProvider.getUriForFile(this,
                        "vn.edu.stu.quanlyvayvon.fileprovider", photoFile);
                intent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri);
                cameraLauncher.launch(intent);
            }
        }
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryLauncher.launch(intent);
    }

    private File createImageFile() {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "LOAN_" + timeStamp;
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        try {
            File image = File.createTempFile(imageFileName, ".jpg", storageDir);
            selectedImagePath = image.getAbsolutePath();
            return image;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private void handleCameraImage() {
        selectedBitmap = BitmapFactory.decodeFile(selectedImagePath);
        if (selectedBitmap != null) {
            imgLoan.setImageBitmap(selectedBitmap);
        }
    }

    private void handleGalleryImage(Uri imageUri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(imageUri);
            selectedBitmap = BitmapFactory.decodeStream(inputStream);

            if (selectedBitmap != null) {
                imgLoan.setImageBitmap(selectedBitmap);
            }

            if (inputStream != null) inputStream.close();
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
        }
    }

    // Chuyển Bitmap sang byte[]
    private byte[] bitmapToByteArray(Bitmap bitmap) {
        if (bitmap == null) return null;
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, stream);
        return stream.toByteArray();
    }

    private void handleSave() {
        String customerName = edtCustomerName.getText().toString().trim();
        String amountStr = edtAmount.getText().toString().trim();
        String interestRateStr = edtInterestRate.getText().toString().trim();
        String loanTypeName = spinnerLoanType.getText().toString().trim();

        if (customerName.isEmpty()) {
            edtCustomerName.setError("Please enter customer name");
            edtCustomerName.requestFocus();
            return;
        }

        if (loanTypeName.isEmpty()) {
            Toast.makeText(this, "Please select loan type", Toast.LENGTH_SHORT).show();
            return;
        }

        if (amountStr.isEmpty()) {
            edtAmount.setError("Please enter loan amount");
            edtAmount.requestFocus();
            return;
        }

        if (interestRateStr.isEmpty()) {
            edtInterestRate.setError("Please enter interest rate");
            edtInterestRate.requestFocus();
            return;
        }

        double amount = Double.parseDouble(amountStr);
        double interestRate = Double.parseDouble(interestRateStr);

        int loanTypeId = -1;
        for (LoanType type : loanTypeList) {
            if (type.getName().equals(loanTypeName)) {
                loanTypeId = type.getId();
                break;
            }
        }

        if (loanTypeId == -1) {
            Toast.makeText(this, "Invalid loan type", Toast.LENGTH_SHORT).show();
            return;
        }

        // Chuyển Bitmap sang byte[]
        byte[] imageData = bitmapToByteArray(selectedBitmap);

        if (isEditMode) {
            Loan loan = new Loan(currentLoanId, customerName, loanTypeId, loanTypeName,
                    imageData, amount, interestRate);
            int result = loanDAO.update(loan);

            if (result > 0) {
                Toast.makeText(this, R.string.update_success, Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, R.string.error_update, Toast.LENGTH_SHORT).show();
            }
        } else {
            Loan loan = new Loan(customerName, loanTypeId, imageData, amount, interestRate);
            long result = loanDAO.insert(loan);

            if (result > 0) {
                Toast.makeText(this, R.string.add_success, Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, R.string.error_add, Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_PERMISSIONS) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Permission granted", Toast.LENGTH_SHORT).show();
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
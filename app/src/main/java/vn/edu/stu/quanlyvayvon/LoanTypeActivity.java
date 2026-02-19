package vn.edu.stu.quanlyvayvon;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;
import android.content.Intent;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

import vn.edu.stu.quanlyvayvon.adapters.LoanTypeAdapter;
import vn.edu.stu.quanlyvayvon.database.LoanTypeDAO;
import vn.edu.stu.quanlyvayvon.models.LoanType;

public class LoanTypeActivity extends AppCompatActivity {

    private TextInputEditText edtTypeId, edtTypeName;
    private MaterialButton btnClear, btnSave;
    private RecyclerView recyclerViewLoanType;
    private Toolbar toolbar;

    private LoanTypeDAO loanTypeDAO;
    private LoanTypeAdapter adapter;
    private List<LoanType> loanTypeList;

    private LoanType selectedLoanType; // Để lưu loại đang chọn để sửa
    private boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_loan_type);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Khởi tạo
        initViews();
        setupToolbar();
        setupRecyclerView();
        loadData();
        setupEventHandlers();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        edtTypeId = findViewById(R.id.edtTypeId);
        edtTypeName = findViewById(R.id.edtTypeName);
        btnClear = findViewById(R.id.btnClear);
        btnSave = findViewById(R.id.btnSave);
        recyclerViewLoanType = findViewById(R.id.recyclerViewLoanType);

        loanTypeDAO = new LoanTypeDAO(this);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    private void setupRecyclerView() {
        recyclerViewLoanType.setLayoutManager(new LinearLayoutManager(this));

        adapter = new LoanTypeAdapter(loanTypeList, new LoanTypeAdapter.OnItemClickListener() {
            @Override
            public void onEditClick(LoanType loanType) {
                handleEdit(loanType);
            }

            @Override
            public void onDeleteClick(LoanType loanType) {
                showDeleteConfirmDialog(loanType);
            }
        });

        recyclerViewLoanType.setAdapter(adapter);
    }

    private void loadData() {
        loanTypeList = loanTypeDAO.getAll();
        if (adapter != null) {
            adapter.updateData(loanTypeList);
        }
    }

    private void setupEventHandlers() {
        btnClear.setOnClickListener(v -> clearForm());
        btnSave.setOnClickListener(v -> handleSave());
    }

    private void handleSave() {
        String typeName = edtTypeName.getText().toString().trim();

        // Validation
        if (typeName.isEmpty()) {
            edtTypeName.setError(getString(R.string.error_empty_type_name));
            edtTypeName.requestFocus();
            return;
        }

        if (isEditMode && selectedLoanType != null) {
            // Cập nhật
            selectedLoanType.setName(typeName);
            int result = loanTypeDAO.update(selectedLoanType);

            if (result > 0) {
                Toast.makeText(this, R.string.update_success, Toast.LENGTH_SHORT).show();
                clearForm();
                loadData();
            } else {
                Toast.makeText(this, R.string.error_update, Toast.LENGTH_SHORT).show();
            }
        } else {
            // Thêm mới
            LoanType newLoanType = new LoanType(typeName);
            long result = loanTypeDAO.insert(newLoanType);

            if (result > 0) {
                Toast.makeText(this, R.string.add_success, Toast.LENGTH_SHORT).show();
                clearForm();
                loadData();
            } else {
                Toast.makeText(this, R.string.error_add, Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void handleEdit(LoanType loanType) {
        selectedLoanType = loanType;
        isEditMode = true;

        edtTypeId.setText(String.valueOf(loanType.getId()));
        edtTypeName.setText(loanType.getName());
        edtTypeName.requestFocus();

        btnSave.setText(R.string.edit);
    }

    private void showDeleteConfirmDialog(LoanType loanType) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_delete)
                .setMessage(R.string.confirm_delete_message)
                .setPositiveButton(R.string.yes, (dialog, which) -> {
                    handleDelete(loanType);
                })
                .setNegativeButton(R.string.no, null)
                .show();
    }

    private void handleDelete(LoanType loanType) {
        // Kiểm tra xem loại này có đang được sử dụng không
        if (loanTypeDAO.isUsedInLoan(loanType.getId())) {
            Toast.makeText(this, R.string.cannot_delete_used, Toast.LENGTH_LONG).show();
            return;
        }

        int result = loanTypeDAO.delete(loanType.getId());

        if (result > 0) {
            Toast.makeText(this, R.string.delete_success, Toast.LENGTH_SHORT).show();
            clearForm();
            loadData();
        } else {
            Toast.makeText(this, R.string.error_delete, Toast.LENGTH_SHORT).show();
        }
    }

    private void clearForm() {
        edtTypeId.setText("");
        edtTypeName.setText("");
        edtTypeName.setError(null);
        selectedLoanType = null;
        isEditMode = false;
        btnSave.setText(R.string.save);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.menu_loan_type) {
            // Đã ở màn hình này rồi
            return true;
        } else if (id == R.id.menu_loans) {
            startActivity(new Intent(this, LoanListActivity.class));
            return true;
        } else if (id == R.id.menu_about) {
            startActivity(new Intent(this, AboutActivity.class));
            return true;
        } else if (id == R.id.menu_logout) {
            logout();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void logout() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.menu_logout)
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton(R.string.yes, (dialog, which) -> {
                    Intent intent = new Intent(this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton(R.string.no, null)
                .show();
    }
}
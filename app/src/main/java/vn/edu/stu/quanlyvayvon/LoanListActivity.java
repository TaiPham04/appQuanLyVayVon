package vn.edu.stu.quanlyvayvon;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

import vn.edu.stu.quanlyvayvon.adapters.LoanAdapter;
import vn.edu.stu.quanlyvayvon.database.LoanDAO;
import vn.edu.stu.quanlyvayvon.models.Loan;

public class LoanListActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private RecyclerView recyclerViewLoan;
    private FloatingActionButton fabAddLoan;

    private LoanDAO loanDAO;
    private LoanAdapter adapter;
    private List<Loan> loanList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_loan_list);

        initViews();
        setupToolbar();
        setupRecyclerView();
        loadData();
        setupEventHandlers();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        recyclerViewLoan = findViewById(R.id.recyclerViewLoan);
        fabAddLoan = findViewById(R.id.fabAddLoan);

        loanDAO = new LoanDAO(this);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    private void setupRecyclerView() {
        recyclerViewLoan.setLayoutManager(new LinearLayoutManager(this));

        adapter = new LoanAdapter(loanList, new LoanAdapter.OnItemClickListener() {
            @Override
            public void onEditClick(Loan loan) {
                openLoanForm(loan);
            }

            @Override
            public void onDeleteClick(Loan loan) {
                showDeleteConfirmDialog(loan);
            }

            @Override
            public void onItemClick(Loan loan) {
                openLoanForm(loan);
            }
        });

        recyclerViewLoan.setAdapter(adapter);
    }

    private void loadData() {
        loanList = loanDAO.getAll();
        if (adapter != null) {
            adapter.updateData(loanList);
        }
    }

    private void setupEventHandlers() {
        fabAddLoan.setOnClickListener(v -> openLoanForm(null));
    }

    private void openLoanForm(Loan loan) {
        Intent intent = new Intent(this, LoanFormActivity.class);
        if (loan != null) {
            intent.putExtra("LOAN_ID", loan.getId());
        }
        startActivity(intent);
    }

    private void showDeleteConfirmDialog(Loan loan) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_delete)
                .setMessage(R.string.confirm_delete_message)
                .setPositiveButton(R.string.yes, (dialog, which) -> {
                    handleDelete(loan);
                })
                .setNegativeButton(R.string.no, null)
                .show();
    }

    private void handleDelete(Loan loan) {
        int result = loanDAO.delete(loan.getId());

        if (result > 0) {
            Toast.makeText(this, R.string.delete_success, Toast.LENGTH_SHORT).show();
            loadData();
        } else {
            Toast.makeText(this, R.string.error_delete, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData(); // Reload data khi quay lại màn hình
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
            startActivity(new Intent(this, LoanTypeActivity.class));
            return true;
        } else if (id == R.id.menu_loans) {
            // Đã ở màn hình này rồi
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
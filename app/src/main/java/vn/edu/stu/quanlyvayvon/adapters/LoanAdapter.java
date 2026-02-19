package vn.edu.stu.quanlyvayvon.adapters;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

import vn.edu.stu.quanlyvayvon.R;
import vn.edu.stu.quanlyvayvon.models.Loan;

public class LoanAdapter extends RecyclerView.Adapter<LoanAdapter.LoanViewHolder> {

    private List<Loan> loans;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onEditClick(Loan loan);
        void onDeleteClick(Loan loan);
        void onItemClick(Loan loan);
    }

    public LoanAdapter(List<Loan> loans, OnItemClickListener listener) {
        this.loans = loans;
        this.listener = listener;
    }

    @NonNull
    @Override
    public LoanViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_loan, parent, false);
        return new LoanViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LoanViewHolder holder, int position) {
        Loan loan = loans.get(position);
        holder.bind(loan, listener);
    }

    @Override
    public int getItemCount() {
        return loans.size();
    }

    public void updateData(List<Loan> newLoans) {
        this.loans = newLoans;
        notifyDataSetChanged();
    }

    static class LoanViewHolder extends RecyclerView.ViewHolder {
        ImageView imgLoan;
        TextView tvLoanId, tvCustomerName, tvLoanType, tvAmount, tvInterestRate;
        ImageButton btnEdit, btnDelete;

        public LoanViewHolder(@NonNull View itemView) {
            super(itemView);
            imgLoan = itemView.findViewById(R.id.imgLoan);
            tvLoanId = itemView.findViewById(R.id.tvLoanId);
            tvCustomerName = itemView.findViewById(R.id.tvCustomerName);
            tvLoanType = itemView.findViewById(R.id.tvLoanType);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            tvInterestRate = itemView.findViewById(R.id.tvInterestRate);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }

        public void bind(Loan loan, OnItemClickListener listener) {
            tvLoanId.setText("ID: " + loan.getId());
            tvCustomerName.setText(loan.getCustomerName());
            tvLoanType.setText(loan.getLoanTypeName());

            // Format số tiền
            NumberFormat formatter = NumberFormat.getInstance(new Locale("vi", "VN"));
            tvAmount.setText(formatter.format(loan.getAmount()) + "đ");
            tvInterestRate.setText(loan.getInterestRate() + "%");

            // Load ảnh từ BLOB
            if (loan.getImageData() != null && loan.getImageData().length > 0) {
                Bitmap bitmap = BitmapFactory.decodeByteArray(loan.getImageData(), 0, loan.getImageData().length);
                if (bitmap != null) {
                    imgLoan.setImageBitmap(bitmap);
                } else {
                    imgLoan.setImageResource(android.R.drawable.ic_menu_gallery);
                }
            } else {
                imgLoan.setImageResource(android.R.drawable.ic_menu_gallery);
            }

            // Click listeners
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(loan);
                }
            });

            btnEdit.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEditClick(loan);
                }
            });

            btnDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDeleteClick(loan);
                }
            });
        }
    }
}
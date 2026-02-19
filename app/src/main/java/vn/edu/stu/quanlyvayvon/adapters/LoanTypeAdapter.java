package vn.edu.stu.quanlyvayvon.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import vn.edu.stu.quanlyvayvon.R;
import vn.edu.stu.quanlyvayvon.models.LoanType;

public class LoanTypeAdapter extends RecyclerView.Adapter<LoanTypeAdapter.LoanTypeViewHolder> {

    private List<LoanType> loanTypes;
    private OnItemClickListener listener;

    // Interface để xử lý sự kiện click
    public interface OnItemClickListener {
        void onEditClick(LoanType loanType);
        void onDeleteClick(LoanType loanType);
    }

    public LoanTypeAdapter(List<LoanType> loanTypes, OnItemClickListener listener) {
        this.loanTypes = loanTypes;
        this.listener = listener;
    }

    @NonNull
    @Override
    public LoanTypeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_loan_type, parent, false);
        return new LoanTypeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LoanTypeViewHolder holder, int position) {
        LoanType loanType = loanTypes.get(position);
        holder.bind(loanType, listener);
    }

    @Override
    public int getItemCount() {
        return loanTypes.size();
    }

    // Cập nhật danh sách
    public void updateData(List<LoanType> newLoanTypes) {
        this.loanTypes = newLoanTypes;
        notifyDataSetChanged();
    }

    // ViewHolder
    static class LoanTypeViewHolder extends RecyclerView.ViewHolder {
        TextView tvTypeId, tvTypeName;
        ImageButton btnEdit, btnDelete;

        public LoanTypeViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTypeId = itemView.findViewById(R.id.tvTypeId);
            tvTypeName = itemView.findViewById(R.id.tvTypeName);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }

        public void bind(LoanType loanType, OnItemClickListener listener) {
            tvTypeId.setText("Type id: " + loanType.getId());
            tvTypeName.setText(loanType.getName());

            btnEdit.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEditClick(loanType);
                }
            });

            btnDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDeleteClick(loanType);
                }
            });
        }
    }
}
package vn.edu.stu.quanlyvayvon.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

import vn.edu.stu.quanlyvayvon.models.Loan;

public class LoanDAO {
    private DatabaseHelper dbHelper;

    public LoanDAO(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    // Thêm khoản vay
    public long insert(Loan loan) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_LOAN_CUSTOMER_NAME, loan.getCustomerName());
        values.put(DatabaseHelper.COLUMN_LOAN_TYPE_ID_FK, loan.getLoanTypeId());
        values.put(DatabaseHelper.COLUMN_LOAN_IMAGE_DATA, loan.getImageData());
        values.put(DatabaseHelper.COLUMN_LOAN_AMOUNT, loan.getAmount());
        values.put(DatabaseHelper.COLUMN_LOAN_INTEREST_RATE, loan.getInterestRate());

        long result = db.insert(DatabaseHelper.TABLE_LOAN, null, values);
        db.close();
        return result;
    }

    // Cập nhật khoản vay
    public int update(Loan loan) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_LOAN_CUSTOMER_NAME, loan.getCustomerName());
        values.put(DatabaseHelper.COLUMN_LOAN_TYPE_ID_FK, loan.getLoanTypeId());
        values.put(DatabaseHelper.COLUMN_LOAN_IMAGE_DATA, loan.getImageData());
        values.put(DatabaseHelper.COLUMN_LOAN_AMOUNT, loan.getAmount());
        values.put(DatabaseHelper.COLUMN_LOAN_INTEREST_RATE, loan.getInterestRate());

        int result = db.update(DatabaseHelper.TABLE_LOAN, values,
                DatabaseHelper.COLUMN_LOAN_ID + " = ?",
                new String[]{String.valueOf(loan.getId())});
        db.close();
        return result;
    }

    // Xóa khoản vay
    public int delete(int id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int result = db.delete(DatabaseHelper.TABLE_LOAN,
                DatabaseHelper.COLUMN_LOAN_ID + " = ?",
                new String[]{String.valueOf(id)});
        db.close();
        return result;
    }

    // Lấy tất cả khoản vay (có JOIN với LoanType để lấy tên loại)
    public List<Loan> getAll() {
        List<Loan> loans = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String query = "SELECT l.*, lt." + DatabaseHelper.COLUMN_LOAN_TYPE_NAME +
                " FROM " + DatabaseHelper.TABLE_LOAN + " l " +
                " INNER JOIN " + DatabaseHelper.TABLE_LOAN_TYPE + " lt " +
                " ON l." + DatabaseHelper.COLUMN_LOAN_TYPE_ID_FK +
                " = lt." + DatabaseHelper.COLUMN_LOAN_TYPE_ID +
                " ORDER BY l." + DatabaseHelper.COLUMN_LOAN_ID + " DESC";

        Cursor cursor = db.rawQuery(query, null);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOAN_ID));
                String customerName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOAN_CUSTOMER_NAME));
                int loanTypeId = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOAN_TYPE_ID_FK));
                String loanTypeName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOAN_TYPE_NAME));
                byte[] imageData = cursor.getBlob(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOAN_IMAGE_DATA));
                double amount = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOAN_AMOUNT));
                double interestRate = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOAN_INTEREST_RATE));

                Loan loan = new Loan(id, customerName, loanTypeId, loanTypeName, imageData, amount, interestRate);
                loans.add(loan);
            } while (cursor.moveToNext());

            cursor.close();
        }
        db.close();
        return loans;
    }

    // Lấy khoản vay theo ID
    public Loan getById(int id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Loan loan = null;

        String query = "SELECT l.*, lt." + DatabaseHelper.COLUMN_LOAN_TYPE_NAME +
                " FROM " + DatabaseHelper.TABLE_LOAN + " l " +
                " INNER JOIN " + DatabaseHelper.TABLE_LOAN_TYPE + " lt " +
                " ON l." + DatabaseHelper.COLUMN_LOAN_TYPE_ID_FK +
                " = lt." + DatabaseHelper.COLUMN_LOAN_TYPE_ID +
                " WHERE l." + DatabaseHelper.COLUMN_LOAN_ID + " = ?";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(id)});

        if (cursor != null && cursor.moveToFirst()) {
            String customerName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOAN_CUSTOMER_NAME));
            int loanTypeId = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOAN_TYPE_ID_FK));
            String loanTypeName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOAN_TYPE_NAME));
            byte[] imageData = cursor.getBlob(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOAN_IMAGE_DATA));
            double amount = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOAN_AMOUNT));
            double interestRate = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOAN_INTEREST_RATE));

            loan = new Loan(id, customerName, loanTypeId, loanTypeName, imageData, amount, interestRate);
            cursor.close();
        }
        db.close();
        return loan;
    }

    // Lấy danh sách khoản vay theo loại
    public List<Loan> getByLoanType(int loanTypeId) {
        List<Loan> loans = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String query = "SELECT l.*, lt." + DatabaseHelper.COLUMN_LOAN_TYPE_NAME +
                " FROM " + DatabaseHelper.TABLE_LOAN + " l " +
                " INNER JOIN " + DatabaseHelper.TABLE_LOAN_TYPE + " lt " +
                " ON l." + DatabaseHelper.COLUMN_LOAN_TYPE_ID_FK +
                " = lt." + DatabaseHelper.COLUMN_LOAN_TYPE_ID +
                " WHERE l." + DatabaseHelper.COLUMN_LOAN_TYPE_ID_FK + " = ?" +
                " ORDER BY l." + DatabaseHelper.COLUMN_LOAN_ID + " DESC";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(loanTypeId)});

        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOAN_ID));
                String customerName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOAN_CUSTOMER_NAME));
                String loanTypeName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOAN_TYPE_NAME));
                byte[] imageData = cursor.getBlob(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOAN_IMAGE_DATA));
                double amount = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOAN_AMOUNT));
                double interestRate = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOAN_INTEREST_RATE));

                Loan loan = new Loan(id, customerName, loanTypeId, loanTypeName, imageData, amount, interestRate);
                loans.add(loan);
            } while (cursor.moveToNext());

            cursor.close();
        }
        db.close();
        return loans;
    }
}
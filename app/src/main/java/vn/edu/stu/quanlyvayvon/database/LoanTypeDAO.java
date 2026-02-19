package vn.edu.stu.quanlyvayvon.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

import vn.edu.stu.quanlyvayvon.models.LoanType;

public class LoanTypeDAO {
    private DatabaseHelper dbHelper;

    public LoanTypeDAO(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    // Thêm loại khoản vay
    public long insert(LoanType loanType) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_LOAN_TYPE_NAME, loanType.getName());

        long result = db.insert(DatabaseHelper.TABLE_LOAN_TYPE, null, values);
        db.close();
        return result;
    }

    // Cập nhật loại khoản vay
    public int update(LoanType loanType) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_LOAN_TYPE_NAME, loanType.getName());

        int result = db.update(DatabaseHelper.TABLE_LOAN_TYPE, values,
                DatabaseHelper.COLUMN_LOAN_TYPE_ID + " = ?",
                new String[]{String.valueOf(loanType.getId())});
        db.close();
        return result;
    }

    // Xóa loại khoản vay
    public int delete(int id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int result = db.delete(DatabaseHelper.TABLE_LOAN_TYPE,
                DatabaseHelper.COLUMN_LOAN_TYPE_ID + " = ?",
                new String[]{String.valueOf(id)});
        db.close();
        return result;
    }

    // Lấy tất cả loại khoản vay
    public List<LoanType> getAll() {
        List<LoanType> loanTypes = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(DatabaseHelper.TABLE_LOAN_TYPE,
                null, null, null, null, null,
                DatabaseHelper.COLUMN_LOAN_TYPE_NAME + " ASC");

        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOAN_TYPE_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOAN_TYPE_NAME));

                loanTypes.add(new LoanType(id, name));
            } while (cursor.moveToNext());

            cursor.close();
        }
        db.close();
        return loanTypes;
    }

    // Lấy loại khoản vay theo ID
    public LoanType getById(int id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        LoanType loanType = null;

        Cursor cursor = db.query(DatabaseHelper.TABLE_LOAN_TYPE,
                null,
                DatabaseHelper.COLUMN_LOAN_TYPE_ID + " = ?",
                new String[]{String.valueOf(id)},
                null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOAN_TYPE_NAME));
            loanType = new LoanType(id, name);
            cursor.close();
        }
        db.close();
        return loanType;
    }

    // Kiểm tra xem loại khoản vay có đang được sử dụng không
    public boolean isUsedInLoan(int id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_LOAN,
                new String[]{DatabaseHelper.COLUMN_LOAN_ID},
                DatabaseHelper.COLUMN_LOAN_TYPE_ID_FK + " = ?",
                new String[]{String.valueOf(id)},
                null, null, null);

        boolean isUsed = cursor != null && cursor.getCount() > 0;
        if (cursor != null) {
            cursor.close();
        }
        db.close();
        return isUsed;
    }
}
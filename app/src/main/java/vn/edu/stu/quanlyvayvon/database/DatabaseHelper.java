package vn.edu.stu.quanlyvayvon.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "LoanManagement.db";
    private static final int DATABASE_VERSION = 3;

    private final Context context;
    private String databasePath;

    // Tên bảng
    public static final String TABLE_LOAN_TYPE = "LoanType";
    public static final String TABLE_LOAN = "Loan";

    // Cột của bảng LoanType
    public static final String COLUMN_LOAN_TYPE_ID = "id";
    public static final String COLUMN_LOAN_TYPE_NAME = "name";

    // Cột của bảng Loan
    public static final String COLUMN_LOAN_ID = "id";
    public static final String COLUMN_LOAN_CUSTOMER_NAME = "customer_name";
    public static final String COLUMN_LOAN_TYPE_ID_FK = "loan_type_id";
    public static final String COLUMN_LOAN_IMAGE_DATA = "image_data";
    public static final String COLUMN_LOAN_AMOUNT = "amount";
    public static final String COLUMN_LOAN_INTEREST_RATE = "interest_rate";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        this.context = context;
        this.databasePath = context.getDatabasePath(DATABASE_NAME).getPath();

        // Copy database từ assets nếu chưa tồn tại
        copyDatabaseFromAssets();
    }

    private void copyDatabaseFromAssets() {
        File dbFile = new File(databasePath);

        // Nếu database đã tồn tại thì không copy nữa
        if (dbFile.exists()) {
            return;
        }

        // Tạo thư mục nếu chưa có
        File dbDir = dbFile.getParentFile();
        if (dbDir != null && !dbDir.exists()) {
            dbDir.mkdirs();
        }

        try {
            // Copy database từ assets
            InputStream inputStream = context.getAssets().open(DATABASE_NAME);
            OutputStream outputStream = new FileOutputStream(databasePath);

            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }

            outputStream.flush();
            outputStream.close();
            inputStream.close();

        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("Error copying database from assets", e);
        }
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createLoanTable = "CREATE TABLE " + TABLE_LOAN + " (" +
                COLUMN_LOAN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_LOAN_CUSTOMER_NAME + " TEXT NOT NULL, " +
                COLUMN_LOAN_TYPE_ID_FK + " INTEGER NOT NULL, " +
                COLUMN_LOAN_IMAGE_DATA + " BLOB, " +
                COLUMN_LOAN_AMOUNT + " REAL NOT NULL, " +
                COLUMN_LOAN_INTEREST_RATE + " REAL NOT NULL, " +
                "FOREIGN KEY(" + COLUMN_LOAN_TYPE_ID_FK + ") REFERENCES " +
                TABLE_LOAN_TYPE + "(" + COLUMN_LOAN_TYPE_ID + ") ON DELETE CASCADE)";
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Xử lý khi nâng cấp database
        if (newVersion > oldVersion) {
            context.deleteDatabase(DATABASE_NAME);
            copyDatabaseFromAssets();
        }
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }
}
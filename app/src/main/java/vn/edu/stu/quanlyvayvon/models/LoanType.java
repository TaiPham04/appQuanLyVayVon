package vn.edu.stu.quanlyvayvon.models;

public class LoanType {
    private int id;
    private String name;

    // Constructor rỗng
    public LoanType() {
    }

    // Constructor đầy đủ
    public LoanType(int id, String name) {
        this.id = id;
        this.name = name;
    }

    // Constructor không có id (dùng khi thêm mới)
    public LoanType(String name) {
        this.name = name;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return name; // Dùng cho Spinner
    }
}
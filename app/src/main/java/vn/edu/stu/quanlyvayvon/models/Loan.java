package vn.edu.stu.quanlyvayvon.models;

public class Loan {
    private int id;
    private String customerName;
    private int loanTypeId;
    private String loanTypeName;
    private byte[] imageData;
    private double amount;
    private double interestRate;

    public Loan() {
    }

    // Constructor đầy đủ
    public Loan(int id, String customerName, int loanTypeId, String loanTypeName,
                byte[] imageData, double amount, double interestRate) {
        this.id = id;
        this.customerName = customerName;
        this.loanTypeId = loanTypeId;
        this.loanTypeName = loanTypeName;
        this.imageData = imageData;
        this.amount = amount;
        this.interestRate = interestRate;
    }

    // Constructor không có id
    public Loan(String customerName, int loanTypeId, byte[] imageData,
                double amount, double interestRate) {
        this.customerName = customerName;
        this.loanTypeId = loanTypeId;
        this.imageData = imageData;
        this.amount = amount;
        this.interestRate = interestRate;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public int getLoanTypeId() {
        return loanTypeId;
    }

    public void setLoanTypeId(int loanTypeId) {
        this.loanTypeId = loanTypeId;
    }

    public String getLoanTypeName() {
        return loanTypeName;
    }

    public void setLoanTypeName(String loanTypeName) {
        this.loanTypeName = loanTypeName;
    }

    public byte[] getImageData() {
        return imageData;
    }

    public void setImageData(byte[] imageData) {
        this.imageData = imageData;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public double getInterestRate() {
        return interestRate;
    }

    public void setInterestRate(double interestRate) {
        this.interestRate = interestRate;
    }
}
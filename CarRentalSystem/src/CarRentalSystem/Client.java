package CarRentalSystem;

public class Client {
    private String name;
    private String phone;
    private String licenseNumber;

    public Client(String name, String phone, String licenseNumber) {
        this.name = name;
        this.phone = phone;
        this.licenseNumber = licenseNumber;
    }

    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getLicenseNumber() { return licenseNumber; }

    public void setName(String name) { this.name = name; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setLicenseNumber(String licenseNumber) { this.licenseNumber = licenseNumber; }

    public void showInfo() {
        System.out.println("Клієнт: " + name + ", Телефон: " + phone + ", Посвідчення: " + licenseNumber);
    }
}
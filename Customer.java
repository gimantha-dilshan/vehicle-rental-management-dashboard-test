import java.io.Serializable;

// Lesson 03: Class, Object, Encapsulation, Constructors
public class Customer implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String nic;
    private String name;
    private String phone;
    private String licenseNo;

   public Customer(String nic, String name, String phone, String licenseNo) {

    if (!nic.matches("[0-9]+")) {
        throw new IllegalArgumentException("NIC can only contain numbers only");
    }

    if (!phone.matches("[0-9]+")) {
        throw new IllegalArgumentException("Phone number can only contain numbers only");
    }

    this.nic = nic;
    this.name = name;
    this.phone = phone;
    this.licenseNo = licenseNo;
       
    }

    public String getNIC() {
        return nic;
    }

    /** Kept as a compatibility alias; customer identity is the NIC. */
    public String getCustomerId() {
        return nic;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        if (!phone.matches("[0-9]+")) {
            throw new IllegalArgumentException("Phone number must contain numbers only!");
        }
        this.phone = phone;
    }
    
    public String getLicenseNo() {
        return licenseNo;
    }

    public void setLicenseNo(String licenseNo) {
        this.licenseNo = licenseNo;
    }

    public String toString() {
        return nic + " - " + name;
    }
}

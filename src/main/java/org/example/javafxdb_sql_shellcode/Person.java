package org.example.javafxdb_sql_shellcode;

import javafx.beans.property.*;

public class Person {

    private final IntegerProperty id;
    private final StringProperty firstName;
    private final StringProperty lastName;
    private final StringProperty email;
    private final StringProperty phone;
    private final StringProperty address;
    private final StringProperty password;
    private final StringProperty photoPath;

    public Person(int id, String firstName, String lastName,
                  String email, String phone, String address,
                  String password, String photoPath) {
        this.id        = new SimpleIntegerProperty(id);
        this.firstName = new SimpleStringProperty(firstName);
        this.lastName  = new SimpleStringProperty(lastName);
        this.email     = new SimpleStringProperty(email);
        this.phone     = new SimpleStringProperty(phone);
        this.address   = new SimpleStringProperty(address);
        this.password  = new SimpleStringProperty(password);
        this.photoPath = new SimpleStringProperty(photoPath);
    }

    public Person(String firstName, String lastName, String email,
                  String phone, String address, String password) {
        this(0, firstName, lastName, email, phone, address, password, null);
    }

    public int getId() { return id.get(); }
    public IntegerProperty idProperty() { return id; }

    public String getFirstName() { return firstName.get(); }
    public void setFirstName(String v) { firstName.set(v); }
    public StringProperty firstNameProperty() { return firstName; }

    public String getLastName() { return lastName.get(); }
    public void setLastName(String v) { lastName.set(v); }
    public StringProperty lastNameProperty() { return lastName; }

    public String getEmail() { return email.get(); }
    public void setEmail(String v) { email.set(v); }
    public StringProperty emailProperty() { return email; }

    public String getPhone() { return phone.get(); }
    public void setPhone(String v) { phone.set(v); }
    public StringProperty phoneProperty() { return phone; }

    public String getAddress() { return address.get(); }
    public void setAddress(String v) { address.set(v); }
    public StringProperty addressProperty() { return address; }

    public String getPassword() { return password.get(); }
    public void setPassword(String v) { password.set(v); }
    public StringProperty passwordProperty() { return password; }

    public String getPhotoPath() { return photoPath.get(); }
    public void setPhotoPath(String v) { photoPath.set(v); }
    public StringProperty photoPathProperty() { return photoPath; }

    @Override
    public String toString() {
        return String.format("[%d] %s %s | %s | %s | %s",
                getId(), getFirstName(), getLastName(),
                getEmail(), getPhone(), getAddress());
    }
}
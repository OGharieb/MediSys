package medisys.model.user;
import java.util.Set;

import medisys.model.enums.Identifiable;
import medisys.model.enums.Permission;
import medisys.model.enums.Role;


public abstract class User implements  Identifiable {
    private final String id;
    private String name;
    private String phone;
    private String username;
    private String password;

    public User(String id, String name, String phone, String username, String password) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.username = username;
        this.password = password;
    }

    public abstract Role getRole();  
    
    public abstract Set<Permission> getPermissions();
    
    public boolean hasPermission(Permission permission){
        return getPermissions().contains(permission);
    }

    @Override
    public String getId(){
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be blank");
        }
        this.name = name.trim();
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = (phone == null) ? "" : phone.trim();
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be blank");
        }
        this.username = username.trim();
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password cannot be blank");
        }
        this.password = password;
    }

    @Override
    public String toString() {
        return name + " (" + getRole() + ")";
    }


}
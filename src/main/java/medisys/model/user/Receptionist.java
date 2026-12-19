package medisys.model.user;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

import medisys.model.enums.Permission;
import medisys.model.enums.Role;

public class Receptionist extends User{


    private static final Set<Permission> PERMISSIONS = Collections.unmodifiableSet(
        EnumSet.of(Permission.MANAGE_PATIENTS,Permission.SCHEDULE_APPOINTMENTS));

    public Receptionist(String id, String name, String phone, String username, String password) {
        super(id, name, phone, username, password);
    }

    @Override
    public Role getRole(){
        return Role.RECEPTIONIST;
    }

    @Override
    public Set<Permission> getPermissions(){
        return PERMISSIONS;
    }

    
    



}
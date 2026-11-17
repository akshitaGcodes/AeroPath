package aeropath;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public class MedicalOfficer extends User 
{

    public MedicalOfficer(String username, String passwordHash) 
    {
        super(username, passwordHash, Role.MEDICAL_OFFICER);
    }

    //TO USE U WILL HAVE TO SET UP ISKE FUNCS PLUS CLASSES 
    @Override
    public Set<Permission> getPermissions() {
        return EnumSet.of(Permission.SUBMIT_REQUEST, Permission.VIEW_TELEMETRY);
    }

    @Override
    public List<String> getMenuOptions() {
        throw new UnsupportedOperationException("TODO LIKE OTHER ROLES");
    }
}

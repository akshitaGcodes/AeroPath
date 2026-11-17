package aeropath;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public class MaintenanceStaff extends User 
{

    public MaintenanceStaff(String username, String passwordHash) 
    {
        super(username, passwordHash, Role.MAINTENANCE_STAFF);
    }

    //useless - to do 
    @Override
    public Set<Permission> getPermissions() {
        return EnumSet.of(Permission.VIEW_TELEMETRY, Permission.MANAGE_MAINTENANCE);
    }

    @Override
    public List<String> getMenuOptions() {
        throw new UnsupportedOperationException("TODO");
    }
}

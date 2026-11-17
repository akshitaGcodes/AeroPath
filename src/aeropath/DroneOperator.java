package aeropath;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public class DroneOperator extends User 
{

    public DroneOperator(String username, String passwordHash) 
    {
        super(username, passwordHash, Role.DRONE_OPERATOR);
    }

    //to do / complete 
    @Override
    public Set<Permission> getPermissions() 
    {
        return EnumSet.of(Permission.DISPATCH_MISSION, Permission.VIEW_TELEMETRY, Permission.CONTROL_TELEMETRY);
    }

    @Override
    public List<String> getMenuOptions() 
    {
        throw new UnsupportedOperationException("TODO AGAIN :( ");
    }
}

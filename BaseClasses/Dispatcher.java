package aeropath;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public class Dispatcher extends User 
{

    public Dispatcher(String username, String passwordHash) 
    {
        super(username, passwordHash, Role.DISPATCHER);
    }

    @Override
    .//CHECK - ABHI KE LIYE ROUGH FROM AI 
    public Set<Permission> getPermissions() 
    {
        return EnumSet.of(Permission.SUBMIT_REQUEST, Permission.DISPATCH_MISSION,
                Permission.VIEW_TELEMETRY, Permission.CONTROL_TELEMETRY);
    }

    @Override
    public List<String> getMenuOptions() 
    {
        throw new UnsupportedOperationException("AGAIN TO DO PEOPLE");
    }
}

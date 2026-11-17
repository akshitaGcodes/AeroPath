package aeropath;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public class Admin extends User 
{

    public Admin(String username, String passwordHash) 
    {
        super(username, passwordHash, Role.ADMIN);
    }

    @Override
    public Set<Permission> getPermissions()
     { 
        return EnumSet.allOf(Permission.class); 
    }

    @Override
    public List<String> getMenuOptions() 
    {
        throw new UnsupportedOperationException("TO MAKE NOT MADE GUYS");
    }
}

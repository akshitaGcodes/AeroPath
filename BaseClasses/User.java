package aeropath;

import java.util.List;
import java.util.Set;

public abstract class User 
{

    private final String username;
    private final String passwordHash;
    private final Role role;

    protected User(String username, String passwordHash, Role role) 
    {
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    public String getUsername() 
    { 
        return username; 
    }
    public String getPasswordHash() 
    {
        return passwordHash; 
        }
    public Role getRole() 
    { 
        return role; 
    }

    public abstract Set<Permission> getPermissions();

    /** Menu entries for this role. */
    public abstract List<String> getMenuOptions();

    public boolean can(Permission permission) 
    {
         return getPermissions().contains(permission); 
    }

    @Override
    public String toString() 
    { 
        return username + " (" + role + ")"; 
    }
}

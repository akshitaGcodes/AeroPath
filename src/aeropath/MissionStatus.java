package aeropath;

/** CREATED -> DISPATCHED -> IN_FLIGHT -> DELIVERED -> COMPLETED, with ABORTED allowed from the early states. */
public enum MissionStatus 
{
    CREATED, DISPATCHED, IN_FLIGHT, DELIVERED, COMPLETED, ABORTED;

    public boolean canTransitionTo(MissionStatus next) {
        switch (this) 
        {
            case CREATED:   
              return next == DISPATCHED || next == ABORTED;
            case DISPATCHED: 
              return next == IN_FLIGHT || next == ABORTED;
            case IN_FLIGHT:  
              return next == DELIVERED || next == ABORTED;
            case DELIVERED:  
              return next == COMPLETED;
            default:         
              return false; // COMPLETED and ABORTED are terminal
        }
    }
}

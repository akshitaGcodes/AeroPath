package com.aeropath.model;

import aeropath;

public class EmergencyRequest
{

    private final String id;
    private final String itemName;
    private final double payloadKg;
    private final Priority priority;
    private final String destinationId;
    private final long submittedAtMillis;
    private final String submittedBy;

    public EmergencyRequest(String id, String itemName, double payloadKg, Priority priority,
                            String destinationId, long submittedAtMillis, String submittedBy) 
{
        this.id = id;
        this.itemName = itemName;
        this.payloadKg = payloadKg;
        this.priority = priority;
        this.destinationId = destinationId;
        this.submittedAtMillis = submittedAtMillis;
        this.submittedBy = submittedBy;
    }

    public String getId() 
    { 
      return id;
    }
    public String getItemName() 
    {
        return itemName; 
    }
    public double getPayloadKg() 
    {
        return payloadKg;
    }
    public Priority getPriority() 
    {
        return priority; 
    }
    public String getDestinationId() 
    {
        return destinationId;
    }
    public long getSubmittedAtMillis() 
    {
        return submittedAtMillis; 
    }
    public String getSubmittedBy() 
    {
        return submittedBy;
    }

    /**
     * P_score = W_priority * PRIORITY_SCALE + waitingSeconds. Higher score is served first.
     * The tier dominates, and waiting time ages a request upward so older requests are not starved.
     */
  //IDK ABOUT THIS FORMULA ; WE WIL HAVE TO WORK OUT SOME FORMULAS

    public double calculateScore(long nowMillis) 
    {
        double waitingSeconds = (nowMillis - submittedAtMillis) / 1000.0;
        return priority.getWeight() * Config.PRIORITY_SCALE + waitingSeconds;
    }

    @Override
    public String toString() {
        return id + " [" + priority + "] " + itemName + " -> " + destinationId + " (" + payloadKg + " kg)";
    }
}

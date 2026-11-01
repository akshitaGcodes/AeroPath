package aeropath;

public class Drone 
  {
    private final String id;
    private final String model;
    private final double maxPayloadKg;
    private double batteryPct;
    private final double speedKmph;
    private DroneStatus status;
    private final String baseLocationId;
    private double totalFlightHours;
    private int flightsSinceService;

    public Drone(String id, String model, double maxPayloadKg, double batteryPct, double speedKmph,
                 DroneStatus status, String baseLocationId, double totalFlightHours)
    {
        this.id = id;
        this.model = model;
        this.maxPayloadKg = maxPayloadKg;
        this.speedKmph = speedKmph;
        this.status = status;
        this.baseLocationId = baseLocationId;
        this.totalFlightHours = totalFlightHours;
        this.flightsSinceService = 0;
        setBattery(batteryPct);
    }

    public String getId() 
    { 
        return id; 
    }
    public String getModel() 
    {
        return model; 
    }
    public double getMaxPayloadKg() 
    {
        return maxPayloadKg; 
    }
    public double getBatteryPct() 
    {
        return batteryPct; 
    }
    public double getSpeedKmph()
    {
        return speedKmph; 
    }
    public DroneStatus getStatus() 
    {
        return status; 
    }
    public String getBaseLocationId() 
    {
        return baseLocationId; 
    }
    public double getTotalFlightHours() 
    {
        return totalFlightHours; 
    }
    public int getFlightsSinceService()
    {
        return flightsSinceService;
    }

    public void setStatus(DroneStatus status) 
    {
        this.status = status; 
    }

    /** Battery must be between 0 and 100. */
    public final void setBattery(double pct) 
    {
        if (pct < 0 || pct > 100) {
            throw new IllegalArgumentException("Battery must be between 0 and 100, got " + pct);
        }
        this.batteryPct = pct;
    }

    /** Battery Tracker. */
    public void drainBattery(double pct) 
    { 
      this.batteryPct = Math.max(0, this.batteryPct - pct); 
    }

    /** Assume siddha 100 ho jyagi :) */
    public void recharge() 
    {
      this.batteryPct = 100; 
    }

    public boolean canCarry(double kg) 
    {
      return kg <= maxPayloadKg; 
    }

    /** Call after a completed flight. */
    public void recordFlight(double hours) {
        this.totalFlightHours += hours;
        this.flightsSinceService++;
    }

    @Override
    public boolean needsService() 
    {
      //to do 
    }

    @Override
    public void performService() 
    {
       //to do 
    }

    @Override
    public String toString() 
    {
        return id + " (" + model + ", " + String.format("%.0f", batteryPct) + "%, " + status + ")";
    }
}

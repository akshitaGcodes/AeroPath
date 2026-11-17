package aeropath;

public enum Permission 
{
    SUBMIT_REQUEST,      // request ingestion
    DISPATCH_MISSION,    // dispatch / launch
    VIEW_TELEMETRY,      // live telemetry, read-only
    CONTROL_TELEMETRY,   // live telemetry, full (e.g. abort)
    MANAGE_MAINTENANCE,  // maintenance, full
    MANAGE_USERS         // user / system admin
}

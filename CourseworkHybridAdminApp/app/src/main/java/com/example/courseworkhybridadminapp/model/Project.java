package com.example.courseworkhybridadminapp.model;

/**
 * Model class representing a Project entity in the system.
 *
 * Conforms to Clean Architecture principles: this class contains only
 * data fields and accessors — no UI logic or database operations.
 *
 * Updated: Added 'projectCode' field as required by the coursework specification.
 * Sync fields (lastUpdated, syncStatus) are included for Firebase synchronisation (Phase 4).
 */
public class Project {

    // =====================================================================
    //  STATUS CONSTANTS — valid values for the 'status' field
    // =====================================================================
    public static final String STATUS_ACTIVE    = "Active";
    public static final String STATUS_COMPLETED = "Completed";
    public static final String STATUS_ON_HOLD   = "On Hold";

    public static final String SYNC_PENDING_UPLOAD = "PENDING_UPLOAD";
    public static final String SYNC_SYNCED         = "SYNCED";
    public static final String SYNC_PENDING_DELETE = "PENDING_DELETE";

    // =====================================================================
    //  REQUIRED FIELDS
    // =====================================================================
    private int    id;            // SQLite auto-increment primary key
    private String projectCode;   // User-defined project ID/code (e.g., "PROJ-001")
    private String name;          // Project name
    private String description;   // Project description
    private String startDate;     // Start date in "dd/MM/yyyy" format
    private String endDate;       // End date in "dd/MM/yyyy" format
    private String manager;       // Project manager / owner name
    private String status;        // One of STATUS_* constants above
    private double budget;        // Total project budget

    // =====================================================================
    //  OPTIONAL FIELDS
    // =====================================================================
    private String specialRequirements; // e.g., "Projector, Wi-Fi, Catering"
    private String clientDepartment;    // Client or department name
    private String customFields;        // Free-form additional data (stored as plain text)

    // =====================================================================
    //  SYNC FIELDS — managed internally for cloud synchronisation
    // =====================================================================
    private long   lastUpdated; // Unix timestamp (ms) of the last local modification
    private String syncStatus;  // One of SYNC_* constants above

    // =====================================================================
    //  FULL CONSTRUCTOR — used when reading records from the database
    // =====================================================================
    public Project(int id, String projectCode, String name, String description,
                   String startDate, String endDate, String manager, String status,
                   double budget, String specialRequirements, String clientDepartment,
                   String customFields, long lastUpdated, String syncStatus) {
        this.id                  = id;
        this.projectCode         = projectCode;
        this.name                = name;
        this.description         = description;
        this.startDate           = startDate;
        this.endDate             = endDate;
        this.manager             = manager;
        this.status              = status;
        this.budget              = budget;
        this.specialRequirements = specialRequirements;
        this.clientDepartment    = clientDepartment;
        this.customFields        = customFields;
        this.lastUpdated         = lastUpdated;
        this.syncStatus          = syncStatus;
    }

    // =====================================================================
    //  CONSTRUCTOR WITHOUT ID — used when creating a new project.
    //  SQLite will assign the ID automatically via AUTOINCREMENT.
    //  syncStatus defaults to PENDING_UPLOAD because the record has not
    //  yet been pushed to Firebase.
    // =====================================================================
    public Project(String projectCode, String name, String description,
                   String startDate, String endDate, String manager, String status,
                   double budget, String specialRequirements, String clientDepartment,
                   String customFields) {
        this.projectCode         = projectCode;
        this.name                = name;
        this.description         = description;
        this.startDate           = startDate;
        this.endDate             = endDate;
        this.manager             = manager;
        this.status              = status;
        this.budget              = budget;
        this.specialRequirements = specialRequirements;
        this.clientDepartment    = clientDepartment;
        this.customFields        = customFields;
        this.lastUpdated         = System.currentTimeMillis();
        this.syncStatus          = SYNC_PENDING_UPLOAD;
    }

    // =====================================================================
    //  GETTERS AND SETTERS
    // =====================================================================
    public int    getId()                              { return id; }
    public void   setId(int id)                        { this.id = id; }

    public String getProjectCode()                     { return projectCode; }
    public void   setProjectCode(String projectCode)   { this.projectCode = projectCode; }

    public String getName()                            { return name; }
    public void   setName(String name)                 { this.name = name; }

    public String getDescription()                     { return description; }
    public void   setDescription(String description)   { this.description = description; }

    public String getStartDate()                       { return startDate; }
    public void   setStartDate(String startDate)       { this.startDate = startDate; }

    public String getEndDate()                         { return endDate; }
    public void   setEndDate(String endDate)           { this.endDate = endDate; }

    public String getManager()                         { return manager; }
    public void   setManager(String manager)           { this.manager = manager; }

    public String getStatus()                          { return status; }
    public void   setStatus(String status)             { this.status = status; }

    public double getBudget()                          { return budget; }
    public void   setBudget(double budget)             { this.budget = budget; }

    public String getSpecialRequirements()             { return specialRequirements; }
    public void   setSpecialRequirements(String v)     { this.specialRequirements = v; }

    public String getClientDepartment()                { return clientDepartment; }
    public void   setClientDepartment(String v)        { this.clientDepartment = v; }

    public String getCustomFields()                    { return customFields; }
    public void   setCustomFields(String customFields) { this.customFields = customFields; }

    public long   getLastUpdated()                     { return lastUpdated; }
    public void   setLastUpdated(long lastUpdated)     { this.lastUpdated = lastUpdated; }

    public String getSyncStatus()                      { return syncStatus; }
    public void   setSyncStatus(String syncStatus)     { this.syncStatus = syncStatus; }
}
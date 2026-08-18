package com.example.courseworkhybridadminapp.model;

/**
 * Model class representing an Expense entity.
 * Updated with cloudId for Phase 7 (Two-Way Sync).
 */
public class Expense {

    // =====================================================================
    //  CONSTANTS — Valid values for dropdown fields
    // =====================================================================
    public static final String[] CURRENCIES = {"GBP", "EUR", "USD", "VND"};

    public static final String[] EXPENSE_TYPES = {
            "Travel", "Accommodation", "Food/Dining", "Entertainment",
            "Supplies", "Equipment", "Labour", "Marketing", "Other"
    };

    public static final String[] PAYMENT_METHODS = {
            "Credit Card", "Debit Card", "Cash", "Bank Transfer", "PayPal"
    };

    public static final String[] PAYMENT_STATUSES = {"Paid", "Pending", "Cancelled"};

    // =====================================================================
    //  SYNC STATUS CONSTANTS
    // =====================================================================
    public static final String SYNC_PENDING_UPLOAD = "PENDING_UPLOAD";
    public static final String SYNC_SYNCED         = "SYNCED";
    public static final String SYNC_PENDING_DELETE = "PENDING_DELETE";

    // =====================================================================
    //  FIELDS
    // =====================================================================
    private int    id;            // SQLite auto-increment primary key
    private String cloudId;       // ID from Firestore (Phase 7)
    private int    projectId;     // FK to Project
    private String title;         // Brief title or name of expense
    private double amount;        // Cost value
    private String currency;      // e.g., "GBP"
    private String expenseType;   // e.g., "Travel"
    private String date;          // Format: "dd/MM/yyyy"
    private String paymentMethod; // e.g., "Credit Card"
    private String claimant;      // Name of person who incurred the expense
    private String paymentStatus; // e.g., "Paid"
    private String description;   // Optional details
    private String location;      // Optional location/venue
    private String receiptPath;   // Optional path to receipt image

    private long   lastUpdated;   // Unix timestamp (ms)
    private String syncStatus;    // SYNC_* constant

    // =====================================================================
    //  FULL CONSTRUCTOR — used for reading from database
    // =====================================================================
    public Expense(int id, String cloudId, int projectId, String title, double amount,
                   String currency, String expenseType, String date,
                   String paymentMethod, String claimant, String paymentStatus,
                   String description, String location, String receiptPath,
                   long lastUpdated, String syncStatus) {
        this.id            = id;
        this.cloudId       = cloudId;
        this.projectId     = projectId;
        this.title         = title;
        this.amount        = amount;
        this.currency      = currency;
        this.expenseType   = expenseType;
        this.date          = date;
        this.paymentMethod = paymentMethod;
        this.claimant      = claimant;
        this.paymentStatus = paymentStatus;
        this.description   = description;
        this.location      = location;
        this.receiptPath   = receiptPath;
        this.lastUpdated   = lastUpdated;
        this.syncStatus    = syncStatus;
    }

    // =====================================================================
    //  CONSTRUCTOR WITHOUT ID & SYNC — used for creating new local records
    // =====================================================================
    public Expense(int projectId, String title, double amount,
                   String currency, String expenseType, String date,
                   String paymentMethod, String claimant, String paymentStatus,
                   String description, String location, String receiptPath) {
        this.cloudId       = null; // Local records don't have cloud ID yet
        this.projectId     = projectId;
        this.title         = title;
        this.amount        = amount;
        this.currency      = currency;
        this.expenseType   = expenseType;
        this.date          = date;
        this.paymentMethod = paymentMethod;
        this.claimant      = claimant;
        this.paymentStatus = paymentStatus;
        this.description   = description;
        this.location      = location;
        this.receiptPath   = receiptPath;
        this.lastUpdated   = System.currentTimeMillis();
        this.syncStatus    = SYNC_PENDING_UPLOAD;
    }

    // =====================================================================
    //  GETTERS AND SETTERS
    // =====================================================================
    public int    getId()                            { return id; }
    public void   setId(int id)                      { this.id = id; }

    public String getCloudId()                       { return cloudId; }
    public void   setCloudId(String cloudId)         { this.cloudId = cloudId; }

    public int    getProjectId()                     { return projectId; }
    public void   setProjectId(int projectId)        { this.projectId = projectId; }

    public String getTitle()                         { return title; }
    public void   setTitle(String title)             { this.title = title; }

    public double getAmount()                        { return amount; }
    public void   setAmount(double amount)           { this.amount = amount; }

    public String getCurrency()                      { return currency; }
    public void   setCurrency(String currency)       { this.currency = currency; }

    public String getExpenseType()                   { return expenseType; }
    public void   setExpenseType(String expenseType) { this.expenseType = expenseType; }

    public String getDate()                          { return date; }
    public void   setDate(String date)               { this.date = date; }

    public String getPaymentMethod()                 { return paymentMethod; }
    public void   setPaymentMethod(String v)         { this.paymentMethod = v; }

    public String getClaimant()                      { return claimant; }
    public void   setClaimant(String v)              { this.claimant = v; }

    public String getPaymentStatus()                 { return paymentStatus; }
    public void   setPaymentStatus(String v)         { this.paymentStatus = v; }

    public String getDescription()                   { return description; }
    public void   setDescription(String v)           { this.description = v; }

    public String getLocation()                      { return location; }
    public void   setLocation(String v)              { this.location = v; }

    public String getReceiptPath()                   { return receiptPath; }
    public void   setReceiptPath(String path)        { this.receiptPath = path; }

    public long   getLastUpdated()                   { return lastUpdated; }
    public void   setLastUpdated(long lastUpdated)   { this.lastUpdated = lastUpdated; }

    public String getSyncStatus()                    { return syncStatus; }
    public void   setSyncStatus(String syncStatus)   { this.syncStatus = syncStatus; }

    public String getCategory()                      { return expenseType; }
    public void   setCategory(String category)       { this.expenseType = category; }
}
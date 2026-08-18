package com.example.courseworkhybridadminapp.model;

/**
 * Model class representing the search and filter criteria for Projects.
 * This class encapsulates the various parameters used to perform advanced searches.
 */
public class SearchFilter {

    // Keyword for searching by name or description
    private String keyword;

    // Filter by project status: "Active", "Completed", "On Hold"
    private String status;

    // Filter by Project Manager/Owner name
    private String manager;

    // Filter by start date range
    // Format: "dd/MM/yyyy"
    private String startDateFrom;
    private String startDateTo;

    // Filter by budget range (null = no filter applied)
    private Double budgetMin;
    private Double budgetMax;

    // Empty constructor - used for manual initialization and setting individual fields
    public SearchFilter() {}

    /**
     * Checks if any filtering conditions are currently active.
     * This is used to determine whether to display a "filter active" indicator on the UI.
     *
     * @return true if at least one filter field has been populated.
     */
    public boolean isActive() {
        return (keyword      != null && !keyword.trim().isEmpty())
                || (status       != null && !status.isEmpty())
                || (manager      != null && !manager.trim().isEmpty())
                || startDateFrom != null
                || startDateTo   != null
                || budgetMin     != null
                || budgetMax     != null;
    }

    /**
     * Resets all filter parameters to null.
     */
    public void clear() {
        keyword      = null;
        status       = null;
        manager      = null;
        startDateFrom= null;
        startDateTo  = null;
        budgetMin    = null;
        budgetMax    = null;
    }

    // Getters & Setters
    public String  getKeyword()       { return keyword; }
    public void    setKeyword(String keyword)           { this.keyword = keyword; }

    public String  getStatus()        { return status; }
    public void    setStatus(String status)             { this.status = status; }

    public String  getManager()       { return manager; }
    public void    setManager(String manager)           { this.manager = manager; }

    public String  getStartDateFrom() { return startDateFrom; }
    public void    setStartDateFrom(String startDateFrom) { this.startDateFrom = startDateFrom; }

    public String  getStartDateTo()   { return startDateTo; }
    public void    setStartDateTo(String startDateTo)   { this.startDateTo = startDateTo; }

    public Double  getBudgetMin()     { return budgetMin; }
    public void    setBudgetMin(Double budgetMin)       { this.budgetMin = budgetMin; }

    public Double  getBudgetMax()     { return budgetMax; }
    public void    setBudgetMax(Double budgetMax)       { this.budgetMax = budgetMax; }
}
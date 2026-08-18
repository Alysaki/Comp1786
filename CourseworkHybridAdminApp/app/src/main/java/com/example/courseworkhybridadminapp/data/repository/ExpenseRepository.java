package com.example.courseworkhybridadminapp.data.repository;

import android.content.Context;
import android.util.Log;
import com.example.courseworkhybridadminapp.data.DatabaseHelper;
import com.example.courseworkhybridadminapp.model.Expense;
import com.example.courseworkhybridadminapp.model.Project;
import java.util.List;

/**
 * ExpenseRepository is the single source of truth for Expense data.
 *
 * Enforces business rules (e.g., amount validation, parent project existence)
 * before delegating persistence operations to DatabaseHelper.
 *
 * Return codes:
 *   > 0  : success
 *   -1   : generic database/system error
 *   -2   : business rule violation
 */
public class ExpenseRepository {

    private static final String TAG = "ExpenseRepository";
    private final DatabaseHelper dbHelper;

    public ExpenseRepository(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    // =====================================================================
    //  WRITE OPERATIONS
    // =====================================================================

    /**
     * Validates and inserts a new expense record.
     *
     * Business rules:
     *   1. Amount must be greater than zero.
     *   2. The parent project identified by projectId must exist.
     *
     * @param expense Expense to insert (id field is ignored).
     * @return New row ID on success, -2 on validation failure, -1 on DB error.
     */
    public long addExpense(Expense expense) {
        try {
            if (expense.getAmount() <= 0) {
                Log.w(TAG, "addExpense: amount must be > 0");
                return -2;
            }
            Project parent = dbHelper.getProjectById(expense.getProjectId());
            if (parent == null) {
                Log.w(TAG, "addExpense: parent project not found (ID="
                        + expense.getProjectId() + ")");
                return -2;
            }
            return dbHelper.insertExpense(expense);
        } catch (Exception e) {
            Log.e(TAG, "addExpense error: " + e.getMessage());
            return -1;
        }
    }

    /**
     * Validates and updates an existing expense record.
     *
     * @param expense Expense with updated values (must have a valid id).
     * @return Rows affected on success, -2 on validation failure, 0 on error.
     */
    public int editExpense(Expense expense) {
        try {
            if (expense.getAmount() <= 0) return -2;
            return dbHelper.updateExpense(expense);
        } catch (Exception e) {
            Log.e(TAG, "editExpense error: " + e.getMessage());
            return 0;
        }
    }

    /**
     * Deletes a single expense by its SQLite ID.
     *
     * @param expenseId The ID of the expense to delete.
     * @return true if deletion succeeded.
     */
    public boolean removeExpense(int expenseId) {
        try {
            return dbHelper.deleteExpense(expenseId);
        } catch (Exception e) {
            Log.e(TAG, "removeExpense error: " + e.getMessage());
            return false;
        }
    }

    // =====================================================================
    //  READ OPERATIONS
    // =====================================================================

    /**
     * Returns all expenses for the given project, sorted by date descending.
     *
     * @param projectId The parent project's SQLite ID.
     */
    public List<Expense> getExpensesByProject(int projectId) {
        return dbHelper.getExpensesByProject(projectId);
    }

    /**
     * Returns a single expense by its SQLite ID, or null if not found.
     *
     * @param id The expense's SQLite ID.
     */
    public Expense getExpenseById(int id) {
        return dbHelper.getExpenseById(id);
    }

    /**
     * Searches expenses within a project by keyword.
     * If keyword is empty, returns all expenses for the project.
     *
     * @param projectId The parent project's ID.
     * @param keyword   Search term matched against type, claimant, and description.
     */
    public List<Expense> searchExpenses(int projectId, String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getExpensesByProject(projectId);
        }
        return dbHelper.searchExpenses(projectId, keyword.trim());
    }

    /**
     * Calculates a budget summary for the given project by comparing the
     * project's budget against the sum of all its expenses.
     *
     * @param projectId The parent project's ID.
     * @return A BudgetSummary containing total budget, total spent, and remainder.
     */
    public BudgetSummary getBudgetSummary(int projectId) {
        double totalExpense = dbHelper.getTotalExpenseByProject(projectId);
        Project project     = dbHelper.getProjectById(projectId);
        double budget       = (project != null) ? project.getBudget() : 0.0;
        return new BudgetSummary(budget, totalExpense);
    }

    // =====================================================================
    //  SYNC HELPERS — used by FirebaseSyncManager
    // =====================================================================

    /** Returns all expenses (across all projects) awaiting upload to Firebase. */
    public List<Expense> getAllPendingUploadExpenses() {
        return dbHelper.getAllExpensesBySyncStatus(Expense.SYNC_PENDING_UPLOAD);
    }

    /** Marks an expense as successfully synchronised with Firebase. */
    public void markExpenseSynced(int expenseId) {
        dbHelper.markExpenseSynced(expenseId);
    }

    // =====================================================================
    //  INNER CLASS — BudgetSummary value object
    // =====================================================================

    /**
     * Immutable value object encapsulating budget vs. expenditure figures
     * for a single project. Calculated on demand — not persisted.
     */
    public static class BudgetSummary {
        public final double  totalBudget;   // Project's allocated budget
        public final double  totalExpense;  // Sum of all expense amounts
        public final double  remaining;     // Budget minus total expenses
        public final boolean isOverBudget;  // True if expenses exceed budget

        public BudgetSummary(double totalBudget, double totalExpense) {
            this.totalBudget  = totalBudget;
            this.totalExpense = totalExpense;
            this.remaining    = totalBudget - totalExpense;
            this.isOverBudget = totalExpense > totalBudget;
        }
    }

    /**
     * Checks if an expense with the given Firestore Document ID already exists locally.
     * Prevents duplicate insertion when pulling from the cloud.
     */
    public boolean doesExpenseExistByCloudId(String cloudId) {
        if (cloudId == null || cloudId.isEmpty()) return false;

        android.database.sqlite.SQLiteDatabase db = dbHelper.getReadableDatabase();
        android.database.Cursor cursor = db.query(DatabaseHelper.TABLE_EXPENSES,
                new String[]{DatabaseHelper.COL_EXP_ID},
                DatabaseHelper.COL_EXP_CLOUD_ID + " = ?",
                new String[]{cloudId}, null, null, null);

        boolean exists = (cursor != null && cursor.getCount() > 0);
        if (cursor != null) cursor.close();
        db.close();
        return exists;
    }
}
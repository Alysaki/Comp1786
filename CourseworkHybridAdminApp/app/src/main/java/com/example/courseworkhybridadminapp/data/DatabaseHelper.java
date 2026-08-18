package com.example.courseworkhybridadminapp.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.example.courseworkhybridadminapp.model.Expense;
import com.example.courseworkhybridadminapp.model.Project;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME    = "CourseworkAdmin.db";
    private static final int    DATABASE_VERSION = 5;


    //                 PROJECTS Table
    public static final String TABLE_PROJECTS       = "projects";
    public static final String COL_ID               = "id";
    public static final String COL_PROJECT_CODE     = "project_code";
    public static final String COL_NAME             = "name";
    public static final String COL_DESCRIPTION      = "description";
    public static final String COL_START_DATE       = "start_date";
    public static final String COL_END_DATE         = "end_date";
    public static final String COL_MANAGER          = "manager";
    public static final String COL_STATUS           = "status";
    public static final String COL_BUDGET           = "budget";
    public static final String COL_SPECIAL_REQ      = "special_requirements";
    public static final String COL_CLIENT_DEPT      = "client_department";
    public static final String COL_CUSTOM_FIELDS    = "custom_fields";
    public static final String COL_LAST_UPDATED     = "last_updated";
    public static final String COL_SYNC_STATUS      = "sync_status";


    //                   EXPENSES Table
    public static final String TABLE_EXPENSES         = "expenses";
    public static final String COL_EXP_ID             = "id";
    public static final String COL_EXP_CLOUD_ID       = "cloud_id";
    public static final String COL_EXP_PROJECT_ID     = "project_id";
    public static final String COL_EXP_TITLE          = "title";
    public static final String COL_EXP_AMOUNT         = "amount";
    public static final String COL_EXP_CURRENCY       = "currency";
    public static final String COL_EXP_TYPE           = "expense_type";
    public static final String COL_EXP_DATE           = "date";
    public static final String COL_EXP_PAYMENT_METHOD = "payment_method";
    public static final String COL_EXP_CLAIMANT       = "claimant";
    public static final String COL_EXP_PAYMENT_STATUS = "payment_status";
    public static final String COL_EXP_DESCRIPTION    = "description";
    public static final String COL_EXP_LOCATION       = "location";
    public static final String COL_EXP_RECEIPT_PATH   = "receipt_path";
    public static final String COL_EXP_LAST_UPDATED   = "last_updated";
    public static final String COL_EXP_SYNC_STATUS    = "sync_status";

    // Singleton
    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        createProjectsTable(db);
        createExpensesTable(db);
    }

    private void createProjectsTable(SQLiteDatabase db) { // create project table
        String sql = "CREATE TABLE " + TABLE_PROJECTS + " ("
                + COL_ID            + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_PROJECT_CODE  + " TEXT, "
                + COL_NAME          + " TEXT NOT NULL, "
                + COL_DESCRIPTION   + " TEXT NOT NULL, "
                + COL_START_DATE    + " TEXT NOT NULL, "
                + COL_END_DATE      + " TEXT NOT NULL, "
                + COL_MANAGER       + " TEXT NOT NULL, "
                + COL_STATUS        + " TEXT NOT NULL, "
                + COL_BUDGET        + " REAL NOT NULL, "
                + COL_SPECIAL_REQ   + " TEXT, "
                + COL_CLIENT_DEPT   + " TEXT, "
                + COL_CUSTOM_FIELDS + " TEXT, "
                + COL_LAST_UPDATED  + " INTEGER NOT NULL DEFAULT 0, "
                + COL_SYNC_STATUS   + " TEXT NOT NULL DEFAULT '" + Project.SYNC_PENDING_UPLOAD + "'"
                + ")";
        db.execSQL(sql);
    }

    private void createExpensesTable(SQLiteDatabase db) { // create expenses table
        String sql = "CREATE TABLE " + TABLE_EXPENSES + " ("
                + COL_EXP_ID             + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_EXP_CLOUD_ID       + " TEXT, "
                + COL_EXP_PROJECT_ID     + " INTEGER NOT NULL, "
                + COL_EXP_TITLE          + " TEXT NOT NULL, "
                + COL_EXP_AMOUNT         + " REAL NOT NULL, "
                + COL_EXP_CURRENCY       + " TEXT, "
                + COL_EXP_TYPE           + " TEXT, "
                + COL_EXP_DATE           + " TEXT NOT NULL, "
                + COL_EXP_PAYMENT_METHOD + " TEXT, "
                + COL_EXP_CLAIMANT       + " TEXT, "
                + COL_EXP_PAYMENT_STATUS + " TEXT, "
                + COL_EXP_DESCRIPTION    + " TEXT, "
                + COL_EXP_LOCATION       + " TEXT, "
                + COL_EXP_RECEIPT_PATH   + " TEXT, "
                + COL_EXP_LAST_UPDATED   + " INTEGER NOT NULL DEFAULT 0, "
                + COL_EXP_SYNC_STATUS    + " TEXT NOT NULL DEFAULT '" + Expense.SYNC_PENDING_UPLOAD + "', "
                + "FOREIGN KEY (" + COL_EXP_PROJECT_ID + ") REFERENCES " + TABLE_PROJECTS + "(" + COL_ID + ") ON DELETE CASCADE"
                + ")";
        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLE_PROJECTS + " ADD COLUMN " + COL_LAST_UPDATED + " INTEGER NOT NULL DEFAULT 0");
            db.execSQL("ALTER TABLE " + TABLE_PROJECTS + " ADD COLUMN " + COL_SYNC_STATUS + " TEXT NOT NULL DEFAULT '" + Project.SYNC_PENDING_UPLOAD + "'");
            db.execSQL("ALTER TABLE " + TABLE_EXPENSES + " ADD COLUMN " + COL_EXP_LAST_UPDATED + " INTEGER NOT NULL DEFAULT 0");
            db.execSQL("ALTER TABLE " + TABLE_EXPENSES + " ADD COLUMN " + COL_EXP_SYNC_STATUS + " TEXT NOT NULL DEFAULT '" + Expense.SYNC_PENDING_UPLOAD + "'");
        }
        if (oldVersion < 3) {
            db.execSQL("ALTER TABLE " + TABLE_PROJECTS + " ADD COLUMN " + COL_PROJECT_CODE + " TEXT");
        }
        if (oldVersion < 4) {
            db.execSQL("ALTER TABLE " + TABLE_EXPENSES + " ADD COLUMN " + COL_EXP_CURRENCY + " TEXT");
            db.execSQL("ALTER TABLE " + TABLE_EXPENSES + " ADD COLUMN " + COL_EXP_TYPE + " TEXT");
            db.execSQL("ALTER TABLE " + TABLE_EXPENSES + " ADD COLUMN " + COL_EXP_PAYMENT_METHOD + " TEXT");
            db.execSQL("ALTER TABLE " + TABLE_EXPENSES + " ADD COLUMN " + COL_EXP_CLAIMANT + " TEXT");
            db.execSQL("ALTER TABLE " + TABLE_EXPENSES + " ADD COLUMN " + COL_EXP_PAYMENT_STATUS + " TEXT");
            db.execSQL("ALTER TABLE " + TABLE_EXPENSES + " ADD COLUMN " + COL_EXP_DESCRIPTION + " TEXT");
            db.execSQL("ALTER TABLE " + TABLE_EXPENSES + " ADD COLUMN " + COL_EXP_LOCATION + " TEXT");
        }
        if (oldVersion < 5) {
            db.execSQL("ALTER TABLE " + TABLE_EXPENSES + " ADD COLUMN " + COL_EXP_CLOUD_ID + " TEXT"); // add cloud ID column
        }
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        if (!db.isReadOnly()) db.execSQL("PRAGMA foreign_keys = ON;");
    }



    public long insertProject(Project project) {
        SQLiteDatabase db = this.getWritableDatabase();
        long newId = db.insert(TABLE_PROJECTS, null, buildProjectValues(project));
        db.close();
        return newId;
    }

    public List<Project> getAllProjects() {
        List<Project> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_PROJECTS, null, null, null, null, null, COL_NAME + " ASC");
        if (cursor.moveToFirst()) {
            do { list.add(cursorToProject(cursor)); } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public Project getProjectById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_PROJECTS, null, COL_ID + " = ?", new String[]{String.valueOf(id)}, null, null, null);
        Project project = null;
        if (cursor.moveToFirst()) {
            project = cursorToProject(cursor);
        }
        cursor.close();
        db.close();
        return project;
    }

    public int updateProject(Project project) {
        SQLiteDatabase db = this.getWritableDatabase();
        project.setLastUpdated(System.currentTimeMillis());
        project.setSyncStatus(Project.SYNC_PENDING_UPLOAD);
        int rows = db.update(TABLE_PROJECTS, buildProjectValues(project), COL_ID + " = ?", new String[]{String.valueOf(project.getId())});
        db.close();
        return rows;
    }

    public boolean deleteProject(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        boolean success = db.delete(TABLE_PROJECTS, COL_ID + " = ?", new String[]{String.valueOf(id)}) > 0;
        db.close();
        return success;
    }

    public boolean resetDatabase() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EXPENSES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PROJECTS);
        onCreate(db);
        db.close();
        return true;
    }

    public List<Project> searchProjectsAdvanced(String keyword, String status, String manager, String dateFrom, String dateTo) {
        List<Project> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        StringBuilder selection = new StringBuilder("1=1");
        List<String> args = new ArrayList<>();

        if (keyword != null && !keyword.isEmpty()) {
            String like = "%" + keyword + "%";
            selection.append(" AND (")
                    .append(COL_PROJECT_CODE).append(" LIKE ? OR ")
                    .append(COL_NAME).append(" LIKE ? OR ")
                    .append(COL_DESCRIPTION).append(" LIKE ?)");
            args.add(like); args.add(like); args.add(like);
        }
        if (status != null && !status.isEmpty()) {
            selection.append(" AND ").append(COL_STATUS).append(" = ?");
            args.add(status);
        }
        if (manager != null && !manager.isEmpty()) {
            selection.append(" AND ").append(COL_MANAGER).append(" LIKE ?");
            args.add("%" + manager + "%");
        }
        if (dateFrom != null && !dateFrom.isEmpty()) {
            selection.append(" AND ").append(convertDateExpr(COL_END_DATE)).append(" >= ").append(convertDateExpr("?"));
            args.add(dateFrom);
        }
        if (dateTo != null && !dateTo.isEmpty()) {
            selection.append(" AND ").append(convertDateExpr(COL_START_DATE)).append(" <= ").append(convertDateExpr("?"));
            args.add(dateTo);
        }

        Cursor cursor = db.query(TABLE_PROJECTS, null, selection.toString(), args.toArray(new String[0]), null, null, COL_NAME + " ASC");
        if (cursor.moveToFirst()) {
            do { list.add(cursorToProject(cursor)); } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    private String convertDateExpr(String colOrParam) {
        return "SUBSTR(" + colOrParam + ",7,4)||'/'||SUBSTR(" + colOrParam + ",4,2)||'/'||SUBSTR(" + colOrParam + ",1,2)";
    }

    public List<Project> getProjectsBySyncStatus(String syncStatus) {
        List<Project> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_PROJECTS, null, COL_SYNC_STATUS + " = ?", new String[]{syncStatus}, null, null, COL_LAST_UPDATED + " ASC");
        if (cursor.moveToFirst()) {
            do { list.add(cursorToProject(cursor)); } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public void markProjectSynced(int projectId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_SYNC_STATUS, Project.SYNC_SYNCED);
        db.update(TABLE_PROJECTS, values, COL_ID + " = ?", new String[]{String.valueOf(projectId)});
        db.close();
    }


    public long insertExpense(Expense expense) {
        SQLiteDatabase db = this.getWritableDatabase();
        long newId = db.insert(TABLE_EXPENSES, null, buildExpenseValues(expense));
        db.close();
        return newId;
    }

    public List<Expense> getExpensesByProject(int projectId) {
        List<Expense> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_EXPENSES, null, COL_EXP_PROJECT_ID + " = ?", new String[]{String.valueOf(projectId)}, null, null, COL_EXP_DATE + " DESC");
        if (cursor.moveToFirst()) {
            do { list.add(cursorToExpense(cursor)); } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public Expense getExpenseById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_EXPENSES, null, COL_EXP_ID + " = ?", new String[]{String.valueOf(id)}, null, null, null);
        Expense expense = null;
        if (cursor.moveToFirst()) {
            expense = cursorToExpense(cursor);
        }
        cursor.close();
        db.close();
        return expense;
    }

    public int updateExpense(Expense expense) {
        SQLiteDatabase db = this.getWritableDatabase();
        expense.setLastUpdated(System.currentTimeMillis());
        expense.setSyncStatus(Expense.SYNC_PENDING_UPLOAD);
        int rows = db.update(TABLE_EXPENSES, buildExpenseValues(expense), COL_EXP_ID + " = ?", new String[]{String.valueOf(expense.getId())});
        db.close();
        return rows;
    }

    public boolean deleteExpense(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        boolean success = db.delete(TABLE_EXPENSES, COL_EXP_ID + " = ?", new String[]{String.valueOf(id)}) > 0;
        db.close();
        return success;
    }

    public double getTotalExpenseByProject(int projectId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + COL_EXP_AMOUNT + ") FROM " + TABLE_EXPENSES + " WHERE " + COL_EXP_PROJECT_ID + " = ?", new String[]{String.valueOf(projectId)});
        double total = 0.0;
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        db.close();
        return total;
    }

    public List<Expense> searchExpenses(int projectId, String keyword) {
        List<Expense> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String like = "%" + keyword + "%";
        String selection = COL_EXP_PROJECT_ID + " = ? AND (" + COL_EXP_TITLE + " LIKE ? OR " + COL_EXP_TYPE + " LIKE ? OR " + COL_EXP_DESCRIPTION + " LIKE ?)";
        Cursor cursor = db.query(TABLE_EXPENSES, null, selection, new String[]{String.valueOf(projectId), like, like, like}, null, null, COL_EXP_DATE + " DESC");
        if (cursor.moveToFirst()) {
            do { list.add(cursorToExpense(cursor)); } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public List<Expense> getAllExpensesBySyncStatus(String syncStatus) {
        List<Expense> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_EXPENSES, null, COL_EXP_SYNC_STATUS + " = ?", new String[]{syncStatus}, null, null, COL_EXP_LAST_UPDATED + " ASC");
        if (cursor.moveToFirst()) {
            do { list.add(cursorToExpense(cursor)); } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public void markExpenseSynced(int expenseId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_EXP_SYNC_STATUS, Expense.SYNC_SYNCED);
        db.update(TABLE_EXPENSES, values, COL_EXP_ID + " = ?", new String[]{String.valueOf(expenseId)});
        db.close();
    }


    private ContentValues buildProjectValues(Project p) {
        ContentValues v = new ContentValues();
        v.put(COL_PROJECT_CODE,  p.getProjectCode());
        v.put(COL_NAME,          p.getName());
        v.put(COL_DESCRIPTION,   p.getDescription());
        v.put(COL_START_DATE,    p.getStartDate());
        v.put(COL_END_DATE,      p.getEndDate());
        v.put(COL_MANAGER,       p.getManager());
        v.put(COL_STATUS,        p.getStatus());
        v.put(COL_BUDGET,        p.getBudget());
        v.put(COL_SPECIAL_REQ,   p.getSpecialRequirements());
        v.put(COL_CLIENT_DEPT,   p.getClientDepartment());
        v.put(COL_CUSTOM_FIELDS, p.getCustomFields());
        v.put(COL_LAST_UPDATED,  p.getLastUpdated());
        v.put(COL_SYNC_STATUS,   p.getSyncStatus());
        return v;
    }

    private ContentValues buildExpenseValues(Expense e) {
        ContentValues v = new ContentValues();
        v.put(COL_EXP_CLOUD_ID,       e.getCloudId()); // Lưu Cloud ID
        v.put(COL_EXP_PROJECT_ID,     e.getProjectId());
        v.put(COL_EXP_TITLE,          e.getTitle());
        v.put(COL_EXP_AMOUNT,         e.getAmount());
        v.put(COL_EXP_CURRENCY,       e.getCurrency());
        v.put(COL_EXP_TYPE,           e.getExpenseType());
        v.put(COL_EXP_DATE,           e.getDate());
        v.put(COL_EXP_PAYMENT_METHOD, e.getPaymentMethod());
        v.put(COL_EXP_CLAIMANT,       e.getClaimant());
        v.put(COL_EXP_PAYMENT_STATUS, e.getPaymentStatus());
        v.put(COL_EXP_DESCRIPTION,    e.getDescription());
        v.put(COL_EXP_LOCATION,       e.getLocation());
        v.put(COL_EXP_RECEIPT_PATH,   e.getReceiptPath());
        v.put(COL_EXP_LAST_UPDATED,   e.getLastUpdated());
        v.put(COL_EXP_SYNC_STATUS,    e.getSyncStatus());
        return v;
    }

    private Project cursorToProject(Cursor c) {
        return new Project(
                c.getInt(c.getColumnIndexOrThrow(COL_ID)),
                c.getString(c.getColumnIndexOrThrow(COL_PROJECT_CODE)),
                c.getString(c.getColumnIndexOrThrow(COL_NAME)),
                c.getString(c.getColumnIndexOrThrow(COL_DESCRIPTION)),
                c.getString(c.getColumnIndexOrThrow(COL_START_DATE)),
                c.getString(c.getColumnIndexOrThrow(COL_END_DATE)),
                c.getString(c.getColumnIndexOrThrow(COL_MANAGER)),
                c.getString(c.getColumnIndexOrThrow(COL_STATUS)),
                c.getDouble(c.getColumnIndexOrThrow(COL_BUDGET)),
                c.getString(c.getColumnIndexOrThrow(COL_SPECIAL_REQ)),
                c.getString(c.getColumnIndexOrThrow(COL_CLIENT_DEPT)),
                c.getString(c.getColumnIndexOrThrow(COL_CUSTOM_FIELDS)),
                c.getLong(c.getColumnIndexOrThrow(COL_LAST_UPDATED)),
                c.getString(c.getColumnIndexOrThrow(COL_SYNC_STATUS))
        );
    }

    private Expense cursorToExpense(Cursor c) {
        int cloudIdIndex = c.getColumnIndex(COL_EXP_CLOUD_ID);
        String cloudId = (cloudIdIndex != -1) ? c.getString(cloudIdIndex) : null;

        return new Expense(
                c.getInt(c.getColumnIndexOrThrow(COL_EXP_ID)),
                cloudId,
                c.getInt(c.getColumnIndexOrThrow(COL_EXP_PROJECT_ID)),
                c.getString(c.getColumnIndexOrThrow(COL_EXP_TITLE)),
                c.getDouble(c.getColumnIndexOrThrow(COL_EXP_AMOUNT)),
                c.getString(c.getColumnIndexOrThrow(COL_EXP_CURRENCY)),
                c.getString(c.getColumnIndexOrThrow(COL_EXP_TYPE)),
                c.getString(c.getColumnIndexOrThrow(COL_EXP_DATE)),
                c.getString(c.getColumnIndexOrThrow(COL_EXP_PAYMENT_METHOD)),
                c.getString(c.getColumnIndexOrThrow(COL_EXP_CLAIMANT)),
                c.getString(c.getColumnIndexOrThrow(COL_EXP_PAYMENT_STATUS)),
                c.getString(c.getColumnIndexOrThrow(COL_EXP_DESCRIPTION)),
                c.getString(c.getColumnIndexOrThrow(COL_EXP_LOCATION)),
                c.getString(c.getColumnIndexOrThrow(COL_EXP_RECEIPT_PATH)),
                c.getLong(c.getColumnIndexOrThrow(COL_EXP_LAST_UPDATED)),
                c.getString(c.getColumnIndexOrThrow(COL_EXP_SYNC_STATUS))
        );
    }
}

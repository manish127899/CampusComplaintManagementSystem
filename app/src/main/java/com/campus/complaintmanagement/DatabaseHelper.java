package com.campus.complaintmanagement;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * SQLite database helper for permanent local storage of campus complaints.
 * Provides full CRUD operations, unique ID generation, status counts, and search/filter queries.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "campus_complaints.db";
    private static final int DATABASE_VERSION = 1;

    // Table and Column Names
    public static final String TABLE_COMPLAINTS = "complaints";
    public static final String COL_ROW_ID = "id";
    public static final String COL_COMPLAINT_ID = "complaintId";
    public static final String COL_STUDENT_NAME = "studentName";
    public static final String COL_ENROLLMENT_NUMBER = "enrollmentNumber";
    public static final String COL_DEPARTMENT = "department";
    public static final String COL_SEMESTER = "semester";
    public static final String COL_CATEGORY = "category";
    public static final String COL_SUBJECT = "subject";
    public static final String COL_DESCRIPTION = "description";
    public static final String COL_COMPLAINT_DATE = "complaintDate";
    public static final String COL_STATUS = "status";

    // Complaint Status Constants
    public static final String STATUS_PENDING = "Pending";
    public static final String STATUS_IN_PROGRESS = "In Progress";
    public static final String STATUS_RESOLVED = "Resolved";
    public static final String STATUS_REJECTED = "Rejected";

    private static final String CREATE_TABLE_COMPLAINTS =
            "CREATE TABLE " + TABLE_COMPLAINTS + " ("
                    + COL_ROW_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COL_COMPLAINT_ID + " TEXT UNIQUE NOT NULL, "
                    + COL_STUDENT_NAME + " TEXT NOT NULL, "
                    + COL_ENROLLMENT_NUMBER + " TEXT NOT NULL, "
                    + COL_DEPARTMENT + " TEXT NOT NULL, "
                    + COL_SEMESTER + " TEXT NOT NULL, "
                    + COL_CATEGORY + " TEXT NOT NULL, "
                    + COL_SUBJECT + " TEXT NOT NULL, "
                    + COL_DESCRIPTION + " TEXT NOT NULL, "
                    + COL_COMPLAINT_DATE + " TEXT NOT NULL, "
                    + COL_STATUS + " TEXT NOT NULL"
                    + ")";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_COMPLAINTS);
        seedSampleComplaints(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_COMPLAINTS);
        onCreate(db);
    }

    /**
     * Inserts a few realistic sample complaints when the database is first created
     * so the dashboard and lists are immediately meaningful for demonstration.
     */
    private void seedSampleComplaints(SQLiteDatabase db) {
        int year = Calendar.getInstance().get(Calendar.YEAR);
        String today = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(new Date());

        insertSeedRow(db, "CMP-" + year + "-0001", "Aarav Sharma", "BCA2024015",
                "Computer Applications (BCA)", "Semester 4", "Classroom",
                "Projector not working in Room 204",
                "The ceiling projector in Room 204 is not turning on during morning lectures. Please inspect the HDMI cable and power adapter.",
                today, STATUS_PENDING);

        insertSeedRow(db, "CMP-" + year + "-0002", "Priya Verma", "BCA2024032",
                "Computer Applications (BCA)", "Semester 6", "Laboratory",
                "Lab 2 internet disconnection issue",
                "Ten computers in the right row of Computer Lab 2 lose Wi-Fi/LAN connectivity frequently during practical exams.",
                today, STATUS_IN_PROGRESS);

        insertSeedRow(db, "CMP-" + year + "-0003", "Rohan Patel", "MCA2025008",
                "Master of Computer Applications (MCA)", "Semester 2", "Water Supply",
                "Water cooler filter needs cleaning",
                "The drinking water cooler near the central library entrance has slow flow and requires filter replacement.",
                today, STATUS_RESOLVED);

        insertSeedRow(db, "CMP-" + year + "-0004", "Sneha Nair", "BBA2024041",
                "Business Administration (BBA)", "Semester 4", "Library",
                "Request for extra exam hours",
                "Requesting the reading hall to remain open until midnight on weekends without additional staff allocation.",
                today, STATUS_REJECTED);
    }

    private void insertSeedRow(SQLiteDatabase db,
                               String complaintId,
                               String studentName,
                               String enrollmentNumber,
                               String department,
                               String semester,
                               String category,
                               String subject,
                               String description,
                               String complaintDate,
                               String status) {
        ContentValues values = new ContentValues();
        values.put(COL_COMPLAINT_ID, complaintId);
        values.put(COL_STUDENT_NAME, studentName);
        values.put(COL_ENROLLMENT_NUMBER, enrollmentNumber);
        values.put(COL_DEPARTMENT, department);
        values.put(COL_SEMESTER, semester);
        values.put(COL_CATEGORY, category);
        values.put(COL_SUBJECT, subject);
        values.put(COL_DESCRIPTION, description);
        values.put(COL_COMPLAINT_DATE, complaintDate);
        values.put(COL_STATUS, status);
        db.insert(TABLE_COMPLAINTS, null, values);
    }

    /**
     * Generates a unique Complaint ID in format CMP-YYYY-XXXX (e.g., CMP-2026-0005).
     */
    public String generateUniqueComplaintId() {
        int year = Calendar.getInstance().get(Calendar.YEAR);
        String prefix = "CMP-" + year + "-";
        int nextNumber = 1;

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT " + COL_COMPLAINT_ID + " FROM " + TABLE_COMPLAINTS
                        + " WHERE " + COL_COMPLAINT_ID + " LIKE ? ORDER BY " + COL_ROW_ID + " DESC LIMIT 1",
                new String[]{prefix + "%"});

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                String lastId = cursor.getString(0);
                if (lastId != null && lastId.length() > prefix.length()) {
                    try {
                        int lastNum = Integer.parseInt(lastId.substring(prefix.length()));
                        nextNumber = lastNum + 1;
                    } catch (NumberFormatException ignored) {
                        nextNumber = getTotalCount() + 1;
                    }
                }
            }
            cursor.close();
        }

        // Ensure uniqueness even if rows were manually modified
        String candidate = String.format(Locale.US, "%s%04d", prefix, nextNumber);
        while (getComplaintById(candidate) != null) {
            nextNumber++;
            candidate = String.format(Locale.US, "%s%04d", prefix, nextNumber);
        }
        return candidate;
    }

    /**
     * Inserts a new complaint record into SQLite.
     *
     * @return true if insertion succeeded, false otherwise.
     */
    public boolean insertComplaint(Complaint complaint) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_COMPLAINT_ID, complaint.getComplaintId());
        values.put(COL_STUDENT_NAME, complaint.getStudentName());
        values.put(COL_ENROLLMENT_NUMBER, complaint.getEnrollmentNumber());
        values.put(COL_DEPARTMENT, complaint.getDepartment());
        values.put(COL_SEMESTER, complaint.getSemester());
        values.put(COL_CATEGORY, complaint.getCategory());
        values.put(COL_SUBJECT, complaint.getSubject());
        values.put(COL_DESCRIPTION, complaint.getDescription());
        values.put(COL_COMPLAINT_DATE, complaint.getComplaintDate());
        values.put(COL_STATUS, complaint.getStatus());

        long result = db.insert(TABLE_COMPLAINTS, null, values);
        return result != -1;
    }

    /**
     * Fetches all complaints ordered newest first.
     */
    public List<Complaint> getAllComplaints() {
        List<Complaint> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_COMPLAINTS,
                null,
                null,
                null,
                null,
                null,
                COL_ROW_ID + " DESC"
        );

        if (cursor != null) {
            while (cursor.moveToNext()) {
                list.add(cursorToComplaint(cursor));
            }
            cursor.close();
        }
        return list;
    }

    /**
     * Fetches a single complaint by its unique complaintId.
     */
    public Complaint getComplaintById(String complaintId) {
        if (complaintId == null || complaintId.trim().isEmpty()) {
            return null;
        }
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_COMPLAINTS,
                null,
                COL_COMPLAINT_ID + " = ?",
                new String[]{complaintId},
                null,
                null,
                null
        );

        Complaint complaint = null;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                complaint = cursorToComplaint(cursor);
            }
            cursor.close();
        }
        return complaint;
    }

    /**
     * Filters complaints for Admin Dashboard by search query (Complaint ID or Student Name),
     * category, and status.
     */
    public List<Complaint> filterComplaints(String searchQuery, String categoryFilter, String statusFilter) {
        List<Complaint> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        StringBuilder whereClause = new StringBuilder("1=1");
        List<String> args = new ArrayList<>();

        if (searchQuery != null && !searchQuery.trim().isEmpty()) {
            String like = "%" + searchQuery.trim() + "%";
            whereClause.append(" AND (")
                    .append(COL_COMPLAINT_ID).append(" LIKE ? OR ")
                    .append(COL_STUDENT_NAME).append(" LIKE ?)");
            args.add(like);
            args.add(like);
        }

        if (categoryFilter != null && !categoryFilter.isEmpty() && !categoryFilter.equals("All Categories")) {
            whereClause.append(" AND ").append(COL_CATEGORY).append(" = ?");
            args.add(categoryFilter);
        }

        if (statusFilter != null && !statusFilter.isEmpty() && !statusFilter.equals("All")) {
            whereClause.append(" AND ").append(COL_STATUS).append(" = ?");
            args.add(statusFilter);
        }

        Cursor cursor = db.query(
                TABLE_COMPLAINTS,
                null,
                whereClause.toString(),
                args.toArray(new String[0]),
                null,
                null,
                COL_ROW_ID + " DESC"
        );

        if (cursor != null) {
            while (cursor.moveToNext()) {
                list.add(cursorToComplaint(cursor));
            }
            cursor.close();
        }
        return list;
    }

    /**
     * Searches student complaints by Enrollment Number, Complaint ID, or Subject.
     */
    public List<Complaint> searchStudentComplaints(String query) {
        List<Complaint> list = new ArrayList<>();
        if (query == null || query.trim().isEmpty()) {
            return getAllComplaints();
        }

        SQLiteDatabase db = this.getReadableDatabase();
        String like = "%" + query.trim() + "%";
        Cursor cursor = db.query(
                TABLE_COMPLAINTS,
                null,
                COL_ENROLLMENT_NUMBER + " LIKE ? OR " + COL_COMPLAINT_ID + " LIKE ? OR " + COL_SUBJECT + " LIKE ?",
                new String[]{like, like, like},
                null,
                null,
                COL_ROW_ID + " DESC"
        );

        if (cursor != null) {
            while (cursor.moveToNext()) {
                list.add(cursorToComplaint(cursor));
            }
            cursor.close();
        }
        return list;
    }

    /**
     * Updates the status of a specific complaint.
     */
    public boolean updateComplaintStatus(String complaintId, String newStatus) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_STATUS, newStatus);

        int rows = db.update(TABLE_COMPLAINTS, values, COL_COMPLAINT_ID + " = ?", new String[]{complaintId});
        return rows > 0;
    }

    /**
     * Updates full complaint details (used by Admin Edit feature).
     */
    public boolean updateComplaint(Complaint complaint) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_STUDENT_NAME, complaint.getStudentName());
        values.put(COL_ENROLLMENT_NUMBER, complaint.getEnrollmentNumber());
        values.put(COL_DEPARTMENT, complaint.getDepartment());
        values.put(COL_SEMESTER, complaint.getSemester());
        values.put(COL_CATEGORY, complaint.getCategory());
        values.put(COL_SUBJECT, complaint.getSubject());
        values.put(COL_DESCRIPTION, complaint.getDescription());
        values.put(COL_STATUS, complaint.getStatus());

        int rows = db.update(TABLE_COMPLAINTS, values,
                COL_COMPLAINT_ID + " = ?", new String[]{complaint.getComplaintId()});
        return rows > 0;
    }

    /**
     * Deletes a complaint record permanently by complaintId.
     */
    public boolean deleteComplaint(String complaintId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_COMPLAINTS, COL_COMPLAINT_ID + " = ?", new String[]{complaintId});
        return rows > 0;
    }

    /**
     * Returns total number of complaints.
     */
    public int getTotalCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_COMPLAINTS, null);
        int count = 0;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
            cursor.close();
        }
        return count;
    }

    /**
     * Returns the count of complaints with the specified status.
     */
    public int getCountByStatus(String status) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_COMPLAINTS + " WHERE " + COL_STATUS + " = ?",
                new String[]{status});
        int count = 0;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
            cursor.close();
        }
        return count;
    }

    private Complaint cursorToComplaint(Cursor cursor) {
        return new Complaint(
                cursor.getString(cursor.getColumnIndexOrThrow(COL_COMPLAINT_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_STUDENT_NAME)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_ENROLLMENT_NUMBER)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_DEPARTMENT)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_SEMESTER)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_SUBJECT)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPTION)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_COMPLAINT_DATE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_STATUS))
        );
    }
}

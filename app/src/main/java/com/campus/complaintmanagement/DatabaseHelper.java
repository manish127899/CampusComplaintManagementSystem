package com.campus.complaintmanagement;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * SQLite database helper for permanent local storage of campus complaints.
 * Seeds 60 realistic complaints per department (10 departments = 600 total)
 * inside a single fast transaction, and provides CRUD, filtering, and
 * category-wise management helpers.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "campus_complaints.db";
    private static final int DATABASE_VERSION = 2;
    public static final int TARGET_PER_DEPARTMENT = 60;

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

    // All 10 Campus Departments
    public static final String[] DEPARTMENTS = {
            "Computer Applications (BCA)",
            "Master of Computer Applications (MCA)",
            "Computer Science",
            "Information Technology",
            "Business Administration (BBA)",
            "Commerce (B.Com)",
            "Science (B.Sc)",
            "Arts (B.A)",
            "Engineering (B.Tech)",
            "Other"
    };

    private static final String[] DEPARTMENT_PREFIXES = {
            "BCA", "MCA", "CSE", "IT", "BBA", "BCOM", "BSC", "BA", "BTECH", "OTH"
    };

    // All 8 Complaint Categories
    public static final String[] CATEGORIES = {
            "Classroom",
            "Laboratory",
            "Library",
            "Hostel",
            "Electricity",
            "Water Supply",
            "Cleanliness",
            "Other"
    };

    private static final String[] FIRST_NAMES = {
            "Aarav", "Priya", "Rohan", "Sneha", "Aditya", "Ananya", "Vivaan", "Kavya",
            "Arjun", "Diya", "Karan", "Meera", "Rahul", "Isha", "Siddharth", "Pooja",
            "Harsh", "Neha", "Dev", "Tanvi", "Yash", "Riya", "Manish", "Milan",
            "Nikhil", "Shreya", "Om", "Aditi", "Kunal", "Simran"
    };

    private static final String[] LAST_NAMES = {
            "Sharma", "Verma", "Patel", "Nair", "Kumar", "Gupta", "Mehta", "Joshi",
            "Singh", "Desai", "Shah", "Yadav", "Chauhan", "Rathore", "Pandey", "Trivedi",
            "Mishra", "Bhatt", "Thakur", "Kulkarni"
    };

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
        ensureDepartmentSeedCounts(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Preserve any user-submitted complaints and top up each department to 60 complaints
        ensureDepartmentSeedCounts(db);
    }

    /**
     * Ensures every department has at least TARGET_PER_DEPARTMENT (60) complaints
     * using a single SQLite transaction for fast startup performance.
     */
    private void ensureDepartmentSeedCounts(SQLiteDatabase db) {
        int year = Calendar.getInstance().get(Calendar.YEAR);
        String prefix = "CMP-" + year + "-";
        int nextSeq = getMaxComplaintSequence(db, prefix) + 1;
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());

        db.beginTransaction();
        try {
            for (int d = 0; d < DEPARTMENTS.length; d++) {
                String department = DEPARTMENTS[d];
                String deptPrefix = DEPARTMENT_PREFIXES[d];
                int existing = getDepartmentCountInternal(db, department);
                int toAdd = TARGET_PER_DEPARTMENT - existing;

                for (int i = 0; i < toAdd; i++) {
                    int idx = existing + i; // 0..59 within department
                    int globalIdx = d * TARGET_PER_DEPARTMENT + idx;

                    String complaintId = String.format(Locale.US, "%s%04d", prefix, nextSeq++);
                    String firstName = FIRST_NAMES[(globalIdx + d) % FIRST_NAMES.length];
                    String lastName = LAST_NAMES[(globalIdx * 3 + d) % LAST_NAMES.length];
                    String studentName = firstName + " " + lastName;
                    String enrollmentNumber = String.format(Locale.US, "%s%d%03d", deptPrefix, year - 1, idx + 1);
                    String semester = "Semester " + ((idx % 8) + 1);
                    String category = CATEGORIES[globalIdx % CATEGORIES.length];

                    int roomOrUnit = 101 + ((globalIdx * 7) % 40);
                    String subject = buildSubject(category, deptPrefix, roomOrUnit, idx);
                    String description = buildDescription(category, department, roomOrUnit, idx);

                    // Spread dates across the past 60 days for realism
                    Calendar cal = Calendar.getInstance();
                    cal.add(Calendar.DAY_OF_YEAR, -(idx % 60));
                    cal.set(Calendar.HOUR_OF_DAY, 9 + (idx % 9));
                    cal.set(Calendar.MINUTE, (idx * 7) % 60);
                    String complaintDate = dateFormat.format(cal.getTime());

                    // Realistic status mix: ~35% Pending, ~25% In Progress, ~30% Resolved, ~10% Rejected
                    int bucket = (globalIdx + idx) % 20;
                    String status;
                    if (bucket < 7) {
                        status = STATUS_PENDING;
                    } else if (bucket < 12) {
                        status = STATUS_IN_PROGRESS;
                    } else if (bucket < 18) {
                        status = STATUS_RESOLVED;
                    } else {
                        status = STATUS_REJECTED;
                    }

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
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    private int getMaxComplaintSequence(SQLiteDatabase db, String prefix) {
        int maxSeq = 0;
        Cursor cursor = db.rawQuery(
                "SELECT " + COL_COMPLAINT_ID + " FROM " + TABLE_COMPLAINTS
                        + " WHERE " + COL_COMPLAINT_ID + " LIKE ?",
                new String[]{prefix + "%"});
        if (cursor != null) {
            while (cursor.moveToNext()) {
                String id = cursor.getString(0);
                if (id != null && id.length() > prefix.length()) {
                    try {
                        int num = Integer.parseInt(id.substring(prefix.length()));
                        if (num > maxSeq) {
                            maxSeq = num;
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
            cursor.close();
        }
        return maxSeq;
    }

    private int getDepartmentCountInternal(SQLiteDatabase db, String department) {
        int count = 0;
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_COMPLAINTS + " WHERE " + COL_DEPARTMENT + " = ?",
                new String[]{department});
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
            cursor.close();
        }
        return count;
    }

    private String buildSubject(String category, String deptCode, int unit, int idx) {
        int variant = idx % 4;
        switch (category) {
            case "Classroom":
                String[] cls = {
                        "Projector not working in Room " + unit,
                        "Broken bench desk in " + deptCode + " Room " + unit,
                        "Whiteboard marker & duster missing (" + unit + ")",
                        "AC cooling issue in lecture hall " + unit
                };
                return cls[variant];
            case "Laboratory":
                String[] lab = {
                        "Lab " + (unit % 8 + 1) + " internet disconnection issue",
                        "PC #" + (idx % 30 + 1) + " not booting in " + deptCode + " Lab",
                        "Software license expired in Lab " + (unit % 6 + 1),
                        "Mouse/keyboard faulty at workstation " + (idx % 25 + 1)
                };
                return lab[variant];
            case "Library":
                String[] lib = {
                        "Shortage of reference books for " + deptCode,
                        "Reading hall Wi-Fi slow on Floor " + (unit % 3 + 1),
                        "Silent zone noise disturbance near Rack " + (unit % 10 + 1),
                        "Request for extra exam hours in library"
                };
                return lib[variant];
            case "Hostel":
                String[] hos = {
                        "Fan regulator broken in Hostel Room " + unit,
                        "Mess food quality feedback (" + deptCode + " Wing)",
                        "Window latch damaged in Room " + unit,
                        "Hot water geyser issue on Floor " + (unit % 4 + 1)
                };
                return hos[variant];
            case "Electricity":
                String[] ele = {
                        "Frequent power cut near Block " + (unit % 5 + 1),
                        "Flickering tube light in Room " + unit,
                        "Damaged charging socket in " + deptCode + " wing",
                        "Corridor lights off after evening hours"
                };
                return ele[variant];
            case "Water Supply":
                String[] wat = {
                        "Water cooler filter needs cleaning (Floor " + (unit % 4 + 1) + ")",
                        "Low water pressure in Block " + (unit % 5 + 1) + " washroom",
                        "Leaking tap near " + deptCode + " corridor",
                        "Drinking water dispenser empty in Wing " + (unit % 3 + 1)
                };
                return wat[variant];
            case "Cleanliness":
                String[] cln = {
                        "Washroom cleaning needed on Floor " + (unit % 4 + 1),
                        "Overflowing dustbin near Room " + unit,
                        "Corridor sweeping delayed in " + deptCode + " block",
                        "Stained desks require sanitization (" + unit + ")"
                };
                return cln[variant];
            case "Other":
            default:
                String[] oth = {
                        "Notice board glass cracked in Block " + (unit % 5 + 1),
                        "Parking space congestion near " + deptCode + " gate",
                        "ID card scanner delay at main entrance",
                        "Canteen seating shortage during lunch break"
                };
                return oth[variant];
        }
    }

    private String buildDescription(String category, String department, int unit, int idx) {
        return "Reported by a student of " + department + " regarding a " + category.toLowerCase(Locale.US)
                + " issue near unit/room " + unit + " (ref #" + (idx + 1)
                + "). Students are facing inconvenience during regular campus hours. "
                + "Please inspect the location and update the complaint status once action is scheduled.";
    }

    /**
     * Generates a unique Complaint ID in format CMP-YYYY-XXXX (e.g., CMP-2027-0601).
     */
    public String generateUniqueComplaintId() {
        int year = Calendar.getInstance().get(Calendar.YEAR);
        String prefix = "CMP-" + year + "-";
        SQLiteDatabase db = this.getReadableDatabase();
        int nextNumber = getMaxComplaintSequence(db, prefix) + 1;

        String candidate = String.format(Locale.US, "%s%04d", prefix, nextNumber);
        while (getComplaintById(candidate) != null) {
            nextNumber++;
            candidate = String.format(Locale.US, "%s%04d", prefix, nextNumber);
        }
        return candidate;
    }

    /**
     * Inserts a new complaint record into SQLite.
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
     * Backwards-compatible 3-parameter filter.
     */
    public List<Complaint> filterComplaints(String searchQuery, String categoryFilter, String statusFilter) {
        return filterComplaints(searchQuery, "All Departments", categoryFilter, statusFilter);
    }

    /**
     * Filters complaints for Admin Dashboard by search query (Complaint ID or Student Name),
     * department, category, and status.
     */
    public List<Complaint> filterComplaints(String searchQuery,
                                            String departmentFilter,
                                            String categoryFilter,
                                            String statusFilter) {
        List<Complaint> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        StringBuilder whereClause = new StringBuilder("1=1");
        List<String> args = new ArrayList<>();

        if (searchQuery != null && !searchQuery.trim().isEmpty()) {
            String like = "%" + searchQuery.trim() + "%";
            whereClause.append(" AND (")
                    .append(COL_COMPLAINT_ID).append(" LIKE ? OR ")
                    .append(COL_STUDENT_NAME).append(" LIKE ? OR ")
                    .append(COL_ENROLLMENT_NUMBER).append(" LIKE ?)");
            args.add(like);
            args.add(like);
            args.add(like);
        }

        if (departmentFilter != null && !departmentFilter.isEmpty() && !"All Departments".equals(departmentFilter)) {
            whereClause.append(" AND ").append(COL_DEPARTMENT).append(" = ?");
            args.add(departmentFilter);
        }

        if (categoryFilter != null && !categoryFilter.isEmpty() && !"All Categories".equals(categoryFilter)) {
            whereClause.append(" AND ").append(COL_CATEGORY).append(" = ?");
            args.add(categoryFilter);
        }

        if (statusFilter != null && !statusFilter.isEmpty() && !"All".equals(statusFilter)) {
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
     * Updates status in bulk for all complaints matching the selected department,
     * category, and current status filter. Returns number of rows updated.
     */
    public int bulkUpdateStatus(String departmentFilter,
                                String categoryFilter,
                                String currentStatusFilter,
                                String newStatus) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_STATUS, newStatus);

        StringBuilder whereClause = new StringBuilder("1=1");
        List<String> args = new ArrayList<>();

        if (departmentFilter != null && !departmentFilter.isEmpty() && !"All Departments".equals(departmentFilter)) {
            whereClause.append(" AND ").append(COL_DEPARTMENT).append(" = ?");
            args.add(departmentFilter);
        }

        if (categoryFilter != null && !categoryFilter.isEmpty() && !"All Categories".equals(categoryFilter)) {
            whereClause.append(" AND ").append(COL_CATEGORY).append(" = ?");
            args.add(categoryFilter);
        }

        if (currentStatusFilter != null && !currentStatusFilter.isEmpty() && !"All".equals(currentStatusFilter)) {
            whereClause.append(" AND ").append(COL_STATUS).append(" = ?");
            args.add(currentStatusFilter);
        }

        return db.update(TABLE_COMPLAINTS, values, whereClause.toString(), args.toArray(new String[0]));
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
        return getSingleCount("SELECT COUNT(*) FROM " + TABLE_COMPLAINTS, null);
    }

    /**
     * Returns the count of complaints with the specified status.
     */
    public int getCountByStatus(String status) {
        return getSingleCount(
                "SELECT COUNT(*) FROM " + TABLE_COMPLAINTS + " WHERE " + COL_STATUS + " = ?",
                new String[]{status});
    }

    /**
     * Returns total complaints for a department (optionally filtered).
     */
    public int getCountByDepartment(String department) {
        return getSingleCount(
                "SELECT COUNT(*) FROM " + TABLE_COMPLAINTS + " WHERE " + COL_DEPARTMENT + " = ?",
                new String[]{department});
    }

    /**
     * Returns count of complaints in a category (optionally scoped to a department).
     */
    public int getCountByCategory(String category, String departmentFilter) {
        if (departmentFilter != null && !departmentFilter.isEmpty() && !"All Departments".equals(departmentFilter)) {
            return getSingleCount(
                    "SELECT COUNT(*) FROM " + TABLE_COMPLAINTS
                            + " WHERE " + COL_CATEGORY + " = ? AND " + COL_DEPARTMENT + " = ?",
                    new String[]{category, departmentFilter});
        }
        return getSingleCount(
                "SELECT COUNT(*) FROM " + TABLE_COMPLAINTS + " WHERE " + COL_CATEGORY + " = ?",
                new String[]{category});
    }

    /**
     * Returns count of complaints in a category with a specific status (optionally scoped to a department).
     */
    public int getCountByCategoryAndStatus(String category, String status, String departmentFilter) {
        if (departmentFilter != null && !departmentFilter.isEmpty() && !"All Departments".equals(departmentFilter)) {
            return getSingleCount(
                    "SELECT COUNT(*) FROM " + TABLE_COMPLAINTS
                            + " WHERE " + COL_CATEGORY + " = ? AND " + COL_STATUS + " = ? AND " + COL_DEPARTMENT + " = ?",
                    new String[]{category, status, departmentFilter});
        }
        return getSingleCount(
                "SELECT COUNT(*) FROM " + TABLE_COMPLAINTS
                        + " WHERE " + COL_CATEGORY + " = ? AND " + COL_STATUS + " = ?",
                new String[]{category, status});
    }

    private int getSingleCount(String sql, String[] args) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(sql, args);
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

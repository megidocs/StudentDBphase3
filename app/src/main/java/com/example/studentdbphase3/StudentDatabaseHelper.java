package com.example.studentdbphase3;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;

/**
 * מחלקה לניהול מסד נתונים של סטודנטים - עם CRUD מלא
 * Database helper class for managing student database - with full CRUD
 */
public class StudentDatabaseHelper extends SQLiteOpenHelper {

    // קבועים למסד הנתונים
    private static final String DATABASE_NAME = "students.db";
    private static final int DATABASE_VERSION = 1;

    // קבועים לטבלה
    private static final String TABLE_NAME = "students";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_NAME = "name";
    private static final String COLUMN_AGE = "age";
    private static final String COLUMN_EMAIL = "email";

    // Constructor
    public StudentDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // יצירת טבלת סטודנטים
        String createTableQuery = "CREATE TABLE " + TABLE_NAME + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_NAME + " TEXT NOT NULL, " +
                COLUMN_AGE + " INTEGER NOT NULL, " +
                COLUMN_EMAIL + " TEXT NOT NULL)";

        db.execSQL(createTableQuery);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    // ==================== CREATE ====================

    /**
     * הוספת סטודנט חדש למסד הנתונים
     * Add a new student to the database
     *
     * @param student אובייקט Student להוספה
     * @return מזהה הסטודנט שנוסף, או -1 במקרה של כשלון
     */
    public long addStudent(Student student) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_NAME, student.getName());
        values.put(COLUMN_AGE, student.getAge());
        values.put(COLUMN_EMAIL, student.getEmail());

        long result = db.insert(TABLE_NAME, null, values);
        db.close();

        return result;
    }

    // ==================== READ ====================

    /**
     * שליפת כל הסטודנטים מהמסד נתונים
     * Retrieve all students from the database
     *
     * @return ArrayList של אובייקטי Student
     */
    public ArrayList<Student> getAllStudents() {
        ArrayList<Student> studentList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_NAME,
                null,
                null,
                null,
                null,
                null,
                COLUMN_NAME + " ASC"
        );

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME));
                int age = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_AGE));
                String email = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL));

                Student student = new Student(id, name, age, email);
                studentList.add(student);

            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return studentList;
    }

    /**
     * שליפת סטודנט בודד לפי ID
     * Get a single student by ID
     *
     * @param studentId מזהה הסטודנט
     * @return אובייקט Student או null אם לא נמצא
     */
    public Student getStudentById(int studentId) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_NAME,
                null,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(studentId)},
                null,
                null,
                null
        );

        Student student = null;
        if (cursor.moveToFirst()) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
            String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME));
            int age = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_AGE));
            String email = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL));

            student = new Student(id, name, age, email);
        }

        cursor.close();
        db.close();

        return student;
    }

    /**
     * בדיקת מספר הסטודנטים במסד הנתונים
     * Get count of students in database
     *
     * @return מספר הסטודנטים
     */
    public int getStudentCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_NAME, null);

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();
        db.close();

        return count;
    }

    // ==================== UPDATE ====================

    /**
     * עדכון פרטי סטודנט קיים
     * Update an existing student's details
     *
     * @param student אובייקט Student עם הנתונים המעודכנים (חייב לכלול ID)
     * @return מספר השורות שעודכנו (0 = לא נמצא, 1 = עודכן בהצלחה)
     */
    public int updateStudent(Student student) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_NAME, student.getName());
        values.put(COLUMN_AGE, student.getAge());
        values.put(COLUMN_EMAIL, student.getEmail());

        // עדכון לפי ID
        int rowsAffected = db.update(
                TABLE_NAME,
                values,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(student.getId())}
        );

        db.close();
        return rowsAffected;
    }

    // ==================== DELETE ====================

    /**
     * מחיקת סטודנט לפי ID
     * Delete a student by ID
     *
     * @param studentId מזהה הסטודנט למחיקה
     * @return מספר השורות שנמחקו (0 = לא נמצא, 1 = נמחק בהצלחה)
     */
    public int deleteStudent(int studentId) {
        SQLiteDatabase db = this.getWritableDatabase();

        int rowsDeleted = db.delete(
                TABLE_NAME,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(studentId)}
        );

        db.close();
        return rowsDeleted;
    }

    /**
     * מחיקת כל הסטודנטים (שימוש זהיר!)
     * Delete all students (use carefully!)
     *
     * @return מספר השורות שנמחקו
     */
    public int deleteAllStudents() {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsDeleted = db.delete(TABLE_NAME, null, null);
        db.close();
        return rowsDeleted;
    }

    // ==================== ADVANCED QUERIES ====================

    /**
     * שליפת סטודנטים עם מיון מותאם אישית
     * Get students with custom sorting
     *
     * @param orderBy עמודה למיון (COLUMN_NAME, COLUMN_AGE, וכו')
     * @param ascending true למיון עולה, false למיון יורד
     * @return ArrayList של סטודנטים ממוינים
     */
    public ArrayList<Student> getStudentsSorted(String orderBy, boolean ascending) {
        ArrayList<Student> studentList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String sortOrder = orderBy + (ascending ? " ASC" : " DESC");

        Cursor cursor = db.query(
                TABLE_NAME,
                null,
                null,
                null,
                null,
                null,
                sortOrder
        );

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME));
                int age = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_AGE));
                String email = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL));

                Student student = new Student(id, name, age, email);
                studentList.add(student);

            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return studentList;
    }

    /**
     * חיפוש סטודנטים לפי שם (חלקי)
     * Search students by name (partial match)
     *
     * @param searchTerm מונח חיפוש
     * @return ArrayList של סטודנטים תואמים
     */
    public ArrayList<Student> searchStudentsByName(String searchTerm) {
        ArrayList<Student> studentList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String selection = COLUMN_NAME + " LIKE ?";
        String[] selectionArgs = new String[]{"%" + searchTerm + "%"};

        Cursor cursor = db.query(
                TABLE_NAME,
                null,
                selection,
                selectionArgs,
                null,
                null,
                COLUMN_NAME + " ASC"
        );

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME));
                int age = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_AGE));
                String email = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL));

                Student student = new Student(id, name, age, email);
                studentList.add(student);

            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return studentList;
    }

    /**
     * קבלת סטודנטים בטווח גילאים
     * Get students within age range
     *
     * @param minAge גיל מינימלי
     * @param maxAge גיל מקסימלי
     * @return ArrayList של סטודנטים בטווח
     */
    public ArrayList<Student> getStudentsByAgeRange(int minAge, int maxAge) {
        ArrayList<Student> studentList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String selection = COLUMN_AGE + " BETWEEN ? AND ?";
        String[] selectionArgs = new String[]{
                String.valueOf(minAge),
                String.valueOf(maxAge)
        };

        Cursor cursor = db.query(
                TABLE_NAME,
                null,
                selection,
                selectionArgs,
                null,
                null,
                COLUMN_AGE + " ASC"
        );

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME));
                int age = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_AGE));
                String email = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL));

                Student student = new Student(id, name, age, email);
                studentList.add(student);

            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return studentList;
    }

    /**
     * קבלת N הסטודנטים הראשונים
     * Get first N students
     *
     * @param limit מספר מקסימלי של תוצאות
     * @return ArrayList עם עד limit סטודנטים
     */
    public ArrayList<Student> getTopStudents(int limit) {
        ArrayList<Student> studentList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_NAME,
                null,
                null,
                null,
                null,
                null,
                COLUMN_NAME + " ASC",
                String.valueOf(limit)
        );

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME));
                int age = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_AGE));
                String email = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL));

                Student student = new Student(id, name, age, email);
                studentList.add(student);

            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return studentList;
    }

    /**
     * בדיקה האם סטודנט עם אימייל מסוים קיים
     * Check if student with specific email exists
     *
     * @param email כתובת אימייל לבדיקה
     * @return true אם קיים, false אחרת
     */
    public boolean isEmailExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_NAME,
                new String[]{COLUMN_ID},
                COLUMN_EMAIL + " = ?",
                new String[]{email},
                null,
                null,
                null
        );

        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();

        return exists;
    }
}

package com.example.studentdbphase3;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import java.util.ArrayList;

/**
 * Activity ראשי עם יכולות CRUD מלאות
 * Main activity with full CRUD capabilities
 */
public class MainActivity extends AppCompatActivity {

    // UI Components
    private EditText etName, etAge, etEmail;
    private Button btnAdd, btnShowAll;
    private ListView listView;

    // Database Helper
    private StudentDatabaseHelper dbHelper;

    // Adapter for ListView
    private ArrayAdapter<Student> adapter;
    private ArrayList<Student> studentList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // אתחול Database Helper
        dbHelper = new StudentDatabaseHelper(this);

        // חיבור Views
        initViews();

        // אתחול הרשימה והמתאם
        studentList = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, studentList);
        listView.setAdapter(adapter);

        // הגדרת Listeners
        setupListeners();
    }

    /**
     * אתחול כל ה-Views מה-Layout
     */
    private void initViews() {
        etName = findViewById(R.id.etName);
        etAge = findViewById(R.id.etAge);
        etEmail = findViewById(R.id.etEmail);
        btnAdd = findViewById(R.id.btnAdd);
        btnShowAll = findViewById(R.id.btnShowAll);
        listView = findViewById(R.id.listView);
    }

    /**
     * הגדרת מאזינים לכפתורים ו-ListView
     */
    private void setupListeners() {
        // כפתור הוספה
        btnAdd.setOnClickListener(v -> addStudent());

        // כפתור הצגת כולם
        btnShowAll.setOnClickListener(v -> loadAllStudents());

        // לחיצה רגילה על פריט - הצגת פרטים
        listView.setOnItemClickListener((parent, view, position, id) -> {
            Student student = studentList.get(position);
            showStudentDetails(student);
        });

        // לחיצה ארוכה על פריט - תפריט אפשרויות
        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            Student student = studentList.get(position);
            showOptionsDialog(student);
            return true; // consumed the long click
        });
    }

    /**
     * הוספת סטודנט חדש
     */
    private void addStudent() {
        String name = etName.getText().toString().trim();
        String ageStr = etAge.getText().toString().trim();
        String email = etEmail.getText().toString().trim();

        // ולידציה
        if (name.isEmpty() || ageStr.isEmpty() || email.isEmpty()) {
            Toast.makeText(this, "נא למלא את כל השדות", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!email.contains("@")) {
            Toast.makeText(this, "כתובת אימייל לא תקינה", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int age = Integer.parseInt(ageStr);

            if (age <= 0 || age > 120) {
                Toast.makeText(this, "גיל לא תקין", Toast.LENGTH_SHORT).show();
                return;
            }

            // בדיקה אם האימייל כבר קיים
            if (dbHelper.isEmailExists(email)) {
                Toast.makeText(this, "כתובת אימייל זו כבר קיימת במערכת", Toast.LENGTH_SHORT).show();
                return;
            }

            // יצירת אובייקט Student והוספה
            Student student = new Student(name, age, email);
            long result = dbHelper.addStudent(student);

            if (result != -1) {
                Toast.makeText(this, "הסטודנט נוסף בהצלחה!", Toast.LENGTH_SHORT).show();
                clearFields();
                loadAllStudents();
            } else {
                Toast.makeText(this, "שגיאה בהוספת סטודנט", Toast.LENGTH_SHORT).show();
            }

        } catch (NumberFormatException e) {
            Toast.makeText(this, "גיל חייב להיות מספר", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * טעינת כל הסטודנטים
     */
    private void loadAllStudents() {
        studentList.clear();
        studentList.addAll(dbHelper.getAllStudents());
        adapter.notifyDataSetChanged();

        int count = studentList.size();
        String message = count == 0 ? "אין סטודנטים במערכת" :
                "מוצגים " + count + " סטודנטים";
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    /**
     * הצגת פרטי סטודנט ב-Dialog
     */
    private void showStudentDetails(Student student) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("פרטי סטודנט")
                .setMessage("שם: " + student.getName() + "\n" +
                        "גיל: " + student.getAge() + "\n" +
                        "אימייל: " + student.getEmail() + "\n" +
                        "ID: " + student.getId())
                .setPositiveButton("אישור", null)
                .show();
    }

    /**
     * הצגת תפריט אפשרויות (ערוך/מחק)
     */
    private void showOptionsDialog(Student student) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("בחר פעולה")
                .setItems(new String[]{"ערוך", "מחק"}, (dialog, which) -> {
                    if (which == 0) {
                        // ערוך
                        showEditDialog(student);
                    } else {
                        // מחק
                        showDeleteConfirmation(student);
                    }
                })
                .show();
    }

    /**
     * הצגת Dialog לעריכת סטודנט
     */
    private void showEditDialog(Student student) {
        // יצירת layout מותאם אישית לעריכה
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_edit_student, null);

        // חיבור השדות
        TextInputEditText etEditName = dialogView.findViewById(R.id.etEditName);
        TextInputEditText etEditAge = dialogView.findViewById(R.id.etEditAge);
        TextInputEditText etEditEmail = dialogView.findViewById(R.id.etEditEmail);

        // מילוי הערכים הנוכחיים
        etEditName.setText(student.getName());
        etEditAge.setText(String.valueOf(student.getAge()));
        etEditEmail.setText(student.getEmail());

        // יצירת ה-Dialog
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("ערוך סטודנט")
                .setView(dialogView)
                .setPositiveButton("שמור", (dialog, which) -> {
                    // קבלת הערכים החדשים
                    String newName = etEditName.getText().toString().trim();
                    String newAgeStr = etEditAge.getText().toString().trim();
                    String newEmail = etEditEmail.getText().toString().trim();

                    // ולידציה
                    if (newName.isEmpty() || newAgeStr.isEmpty() || newEmail.isEmpty()) {
                        Toast.makeText(this, "כל השדות חובה", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (!newEmail.contains("@")) {
                        Toast.makeText(this, "אימייל לא תקין", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    try {
                        int newAge = Integer.parseInt(newAgeStr);

                        if (newAge <= 0 || newAge > 120) {
                            Toast.makeText(this, "גיל לא תקין", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        // עדכון האובייקט
                        student.setName(newName);
                        student.setAge(newAge);
                        student.setEmail(newEmail);

                        // עדכון במסד הנתונים
                        int rowsAffected = dbHelper.updateStudent(student);

                        if (rowsAffected > 0) {
                            Toast.makeText(this, "הסטודנט עודכן בהצלחה!", Toast.LENGTH_SHORT).show();
                            loadAllStudents();
                        } else {
                            Toast.makeText(this, "שגיאה בעדכון", Toast.LENGTH_SHORT).show();
                        }

                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "גיל חייב להיות מספר", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("ביטול", null)
                .show();
    }

    /**
     * הצגת אישור למחיקת סטודנט
     */
    private void showDeleteConfirmation(Student student) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("אישור מחיקה")
                .setMessage("האם אתה בטוח שברצונך למחוק את " + student.getName() + "?\n" +
                        "פעולה זו אינה ניתנת לביטול!")
                .setPositiveButton("מחק", (dialog, which) -> {
                    // מחיקה מהמסד נתונים
                    int rowsDeleted = dbHelper.deleteStudent(student.getId());

                    if (rowsDeleted > 0) {
                        Toast.makeText(this, "הסטודנט נמחק בהצלחה", Toast.LENGTH_SHORT).show();
                        loadAllStudents();
                    } else {
                        Toast.makeText(this, "שגיאה במחיקה", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("ביטול", null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

    /**
     * ניקוי שדות הקלט
     */
    private void clearFields() {
        etName.setText("");
        etAge.setText("");
        etEmail.setText("");
        etName.requestFocus();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}

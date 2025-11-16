package com.example.studentdbphase3;

/**
 * מחלקת מודל לייצוג סטודנט
 * Model class representing a Student
 */
public class Student {
    private int id;
    private String name;
    private int age;
    private String email;

    // Constructor עם כל השדות (לאחר קריאה מ-DB)
    public Student(int id, String name, int age, String email) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.email = email;
    }

    // Constructor ללא ID (לפני הוספה ל-DB)
    public Student(String name, int age, String email) {
        this.name = name;
        this.age = age;
        this.email = email;
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getEmail() {
        return email;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * מתודה זו מוצגת ב-ListView בעת שימוש ב-ArrayAdapter פשוט
     * This method is displayed in ListView when using simple ArrayAdapter
     */
    @Override
    public String toString() {
        return name + " | גיל: " + age + " | " + email;
    }
}


package com.example.taskmanager.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.taskmanager.models.Task;
import com.example.taskmanager.models.User;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Database Info
    private static final String DATABASE_NAME = "taskmaster.db";
    private static final int DATABASE_VERSION = 1;

    // Table Users
    private static final String TABLE_USERS = "users";
    private static final String COL_USER_ID = "id";
    private static final String COL_USER_USERNAME = "username";
    private static final String COL_USER_EMAIL = "email";
    private static final String COL_USER_PASSWORD = "password";
    private static final String COL_USER_CREATED_AT = "created_at";

    // Table Tasks
    private static final String TABLE_TASKS = "tasks";
    private static final String COL_TASK_ID = "id";
    private static final String COL_TASK_USER_ID = "user_id";
    private static final String COL_TASK_TITLE = "title";
    private static final String COL_TASK_DESCRIPTION = "description";
    private static final String COL_TASK_PRIORITY = "priority";
    private static final String COL_TASK_STATUS = "status";
    private static final String COL_TASK_DUE_DATE = "due_date";
    private static final String COL_TASK_CREATED_AT = "created_at";
    private static final String COL_TASK_UPDATED_AT = "updated_at";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create Users Table
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "("
                + COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COL_USER_USERNAME + " TEXT NOT NULL,"
                + COL_USER_EMAIL + " TEXT UNIQUE NOT NULL,"
                + COL_USER_PASSWORD + " TEXT NOT NULL,"
                + COL_USER_CREATED_AT + " TEXT DEFAULT CURRENT_TIMESTAMP"
                + ")";
        db.execSQL(CREATE_USERS_TABLE);

        // Create Tasks Table
        String CREATE_TASKS_TABLE = "CREATE TABLE " + TABLE_TASKS + "("
                + COL_TASK_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COL_TASK_USER_ID + " INTEGER NOT NULL,"
                + COL_TASK_TITLE + " TEXT NOT NULL,"
                + COL_TASK_DESCRIPTION + " TEXT,"
                + COL_TASK_PRIORITY + " TEXT NOT NULL,"
                + COL_TASK_STATUS + " TEXT NOT NULL,"
                + COL_TASK_DUE_DATE + " TEXT,"
                + COL_TASK_CREATED_AT + " TEXT DEFAULT CURRENT_TIMESTAMP,"
                + COL_TASK_UPDATED_AT + " TEXT DEFAULT CURRENT_TIMESTAMP,"
                + "FOREIGN KEY(" + COL_TASK_USER_ID + ") REFERENCES "
                + TABLE_USERS + "(" + COL_USER_ID + ")"
                + ")";
        db.execSQL(CREATE_TASKS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TASKS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }


    // Add User
    public long addUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USER_USERNAME, user.getUsername());
        values.put(COL_USER_EMAIL, user.getEmail());
        values.put(COL_USER_PASSWORD, user.getPassword());

        long id = db.insert(TABLE_USERS, null, values);
        db.close();
        return id;
    }

    // Check if email exists
    public boolean isEmailExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS,
                new String[] { COL_USER_ID },
                COL_USER_EMAIL + "=?",
                new String[] { email },
                null, null, null);

        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }

    // Login - Authenticate User
    public User authenticateUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS,
                null,
                COL_USER_EMAIL + "=? AND " + COL_USER_PASSWORD + "=?",
                new String[] { email, password },
                null,
                null,
                null);

        User user = null;
        if (cursor.moveToFirst()) {
            user = new User(
                    cursor.getInt(0), // id
                    cursor.getString(1), // username
                    cursor.getString(2), // email
                    cursor.getString(3), // password
                    cursor.getString(4) // created_at
            );
        }

        cursor.close();
        db.close();
        return user;
    }

    // Get User by ID
    public User getUserById(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS,
                null,
                COL_USER_ID + "=?",
                new String[] { String.valueOf(userId) },
                null, null, null);

        User user = null;
        if (cursor.moveToFirst()) {
            user = new User(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getString(3),
                    cursor.getString(4));
        }

        cursor.close();
        db.close();
        return user;
    }

    // ==================== TASK OPERATIONS ====================

    // Add Task
    public long addTask(Task task) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TASK_USER_ID, task.getUserId());
        values.put(COL_TASK_TITLE, task.getTitle());
        values.put(COL_TASK_DESCRIPTION, task.getDescription());
        values.put(COL_TASK_PRIORITY, task.getPriority());
        values.put(COL_TASK_STATUS, task.getStatus());
        values.put(COL_TASK_DUE_DATE, task.getDueDate());

        long id = db.insert(TABLE_TASKS, null, values);
        db.close();
        return id;
    }

    // Update Task
    public int updateTask(Task task) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TASK_TITLE, task.getTitle());
        values.put(COL_TASK_DESCRIPTION, task.getDescription());
        values.put(COL_TASK_PRIORITY, task.getPriority());
        values.put(COL_TASK_STATUS, task.getStatus());
        values.put(COL_TASK_DUE_DATE, task.getDueDate());
        values.put(COL_TASK_UPDATED_AT, getCurrentDateTime());

        int rowsAffected = db.update(TABLE_TASKS, values,
                COL_TASK_ID + "=?",
                new String[] { String.valueOf(task.getId()) });
        db.close();
        return rowsAffected;
    }

    // Delete Task
    public void deleteTask(int taskId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_TASKS,
                COL_TASK_ID + "=?",
                new String[] { String.valueOf(taskId) });
        db.close();
    }

    // Get All Tasks for User
    public List<Task> getAllTasks(int userId) {
        List<Task> tasks = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_TASKS,
                null,
                COL_TASK_USER_ID + "=?",
                new String[] { String.valueOf(userId) },
                null, null,
                COL_TASK_CREATED_AT + " DESC");

        if (cursor.moveToFirst()) {
            do {
                Task task = new Task(
                        cursor.getInt(0), // id
                        cursor.getInt(1), // user_id
                        cursor.getString(2), // title
                        cursor.getString(3), // description
                        cursor.getString(4), // priority
                        cursor.getString(5), // status
                        cursor.getString(6), // due_date
                        cursor.getString(7), // created_at
                        cursor.getString(8) // updated_at
                );
                tasks.add(task);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return tasks;
    }

    // Get Tasks by Status
    public List<Task> getTasksByStatus(int userId, String status) {
        List<Task> tasks = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_TASKS,
                null,
                COL_TASK_USER_ID + "=? AND " + COL_TASK_STATUS + "=?",
                new String[] { String.valueOf(userId), status },
                null, null,
                COL_TASK_CREATED_AT + " DESC");

        if (cursor.moveToFirst()) {
            do {
                Task task = new Task(
                        cursor.getInt(0),
                        cursor.getInt(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getString(4),
                        cursor.getString(5),
                        cursor.getString(6),
                        cursor.getString(7),
                        cursor.getString(8));
                tasks.add(task);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return tasks;
    }

    // Get Tasks by Priority
    public List<Task> getTasksByPriority(int userId, String priority) {
        List<Task> tasks = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_TASKS,
                null,
                COL_TASK_USER_ID + "=? AND " + COL_TASK_PRIORITY + "=?",
                new String[] { String.valueOf(userId), priority },
                null, null,
                COL_TASK_CREATED_AT + " DESC");

        if (cursor.moveToFirst()) {
            do {
                Task task = new Task(
                        cursor.getInt(0),
                        cursor.getInt(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getString(4),
                        cursor.getString(5),
                        cursor.getString(6),
                        cursor.getString(7),
                        cursor.getString(8));
                tasks.add(task);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return tasks;
    }

    // Get Task by ID
    public Task getTaskById(int taskId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_TASKS,
                null,
                COL_TASK_ID + "=?",
                new String[] { String.valueOf(taskId) },
                null, null, null);

        Task task = null;
        if (cursor.moveToFirst()) {
            task = new Task(
                    cursor.getInt(0),
                    cursor.getInt(1),
                    cursor.getString(2),
                    cursor.getString(3),
                    cursor.getString(4),
                    cursor.getString(5),
                    cursor.getString(6),
                    cursor.getString(7),
                    cursor.getString(8));
        }

        cursor.close();
        db.close();
        return task;
    }

    // Get Task Count by Status
    public int getTaskCountByStatus(int userId, String status) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_TASKS +
                        " WHERE " + COL_TASK_USER_ID + "=? AND " + COL_TASK_STATUS + "=?",
                new String[] { String.valueOf(userId), status });

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();
        db.close();
        return count;
    }

    // Get Total Task Count
    public int getTotalTaskCount(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_TASKS +
                        " WHERE " + COL_TASK_USER_ID + "=?",
                new String[] { String.valueOf(userId) });

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();
        db.close();
        return count;
    }

    // Helper method to get current date time
    private String getCurrentDateTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        return sdf.format(new Date());
    }
}
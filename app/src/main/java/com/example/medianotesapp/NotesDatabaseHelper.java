package com.example.medianotesapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class NotesDatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "NotesDB_2";
    public static final String TABLE_NAME = "notes_2";

    public static final String COL_ID = "id";
    public static final String COL_TITLE = "title";
    public static final String COL_DESCRIPTION = "description";
    public static final String COL_IMAGE_PATH = "image_path";
    public static final String COL_DATE = "date";
    public static final String COL_REMINDER_FLAG = "reminder_flag";

    private static final int DATABASE_VERSION = 1;

    public NotesDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTableQuery = "CREATE TABLE " + TABLE_NAME + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_TITLE + " TEXT, "
                + COL_DESCRIPTION + " TEXT, "
                + COL_IMAGE_PATH + " TEXT, "
                + COL_DATE + " TEXT, "
                + COL_REMINDER_FLAG + " INTEGER"
                + ")";
        db.execSQL(createTableQuery);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    public long insertNote(String title, String description, String imagePath, String date, int reminderFlag) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TITLE, title);
        values.put(COL_DESCRIPTION, description);
        values.put(COL_IMAGE_PATH, imagePath);
        values.put(COL_DATE, date);
        values.put(COL_REMINDER_FLAG, reminderFlag);
        return db.insert(TABLE_NAME, null, values);
    }

    public Cursor getAllNotes() {
        SQLiteDatabase db = getReadableDatabase();
        return db.query(
                TABLE_NAME,
                null,
                null,
                null,
                null,
                null,
                COL_ID + " DESC");
    }

    public int deleteNote(int id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_NAME, COL_ID + "=?", new String[] { String.valueOf(id) });
    }

    public Cursor getReminderNotes() {
        SQLiteDatabase db = getReadableDatabase();
        return db.query(
                TABLE_NAME,
                null,
                COL_REMINDER_FLAG + "=?",
                new String[] { "1" },
                null,
                null,
                COL_ID + " DESC");
    }

    public int updateReminderFlag(int id, int flag) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_REMINDER_FLAG, flag);
        return db.update(TABLE_NAME, values, COL_ID + "=?", new String[] { String.valueOf(id) });
    }
}

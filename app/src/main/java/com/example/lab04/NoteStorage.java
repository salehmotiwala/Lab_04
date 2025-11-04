package com.example.lab04;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class NoteStorage {

    private static final String FILE_NAME = "notes.json";
    private Context context;
    private SQLiteDatabase database;
    private NoteDBHelper dbHelper;

    public NoteStorage(Context context) {
        this.context = context;
        dbHelper = new NoteDBHelper(context);
        database = dbHelper.getWritableDatabase();
    }

    // Note model
    public static class Note {
        public String id;
        public String title;
        public String content;
        public long createdAt;
        public String storageType;

        public Note(String title, String content, String storageType) {
            this.id = UUID.randomUUID().toString();
            this.title = title;
            this.content = content;
            this.createdAt = System.currentTimeMillis();
            this.storageType = storageType;
        }

        public Note(String id, String title, String content, long createdAt, String storageType) {
            this.id = id;
            this.title = title;
            this.content = content;
            this.createdAt = createdAt;
            this.storageType = storageType;
        }
    }

    // Add note
    public void addNote(Note note) throws IOException, JSONException {
        if (note.storageType.equalsIgnoreCase("sqlite")) {
            ContentValues values = new ContentValues();
            values.put("id", note.id);
            values.put("title", note.title);
            values.put("content", note.content);
            values.put("created_at", note.createdAt);
            values.put("storage_type", note.storageType);
            database.insert("notes", null, values);
        } else if (note.storageType.equalsIgnoreCase("internal")) {
            List<Note> notes = getAllInternalNotes();
            notes.add(note);
            saveNotesToInternalStorage(notes);
        }
    }

    public void deleteNote(String id, String storageType) throws IOException, JSONException {
        if (storageType.equalsIgnoreCase("sqlite")) {
            database.delete("notes", "id=?", new String[]{id});
        } else if (storageType.equalsIgnoreCase("internal")) {
            List<Note> notes = getAllInternalNotes();
            List<Note> updated = new ArrayList<>();
            for (Note n : notes) {
                if (!n.id.equals(id)) {
                    updated.add(n);
                }
            }
            saveNotesToInternalStorage(updated);
        }
    }


    // Retrieve all notes
    public List<Note> getAllNotes() throws IOException, JSONException {
        List<Note> allNotes = new ArrayList<>();
        allNotes.addAll(getAllSQLiteNotes());
        allNotes.addAll(getAllInternalNotes());
        return allNotes;
    }

    // Get notes from SQLite
    private List<Note> getAllSQLiteNotes() {
        List<Note> notes = new ArrayList<>();
        Cursor cursor = database.query("notes", null, null, null, null, null, "created_at DESC");
        if (cursor != null) {
            while (cursor.moveToNext()) {
                String id = cursor.getString(cursor.getColumnIndexOrThrow("id"));
                String title = cursor.getString(cursor.getColumnIndexOrThrow("title"));
                String content = cursor.getString(cursor.getColumnIndexOrThrow("content"));
                long createdAt = cursor.getLong(cursor.getColumnIndexOrThrow("created_at"));
                String storageType = cursor.getString(cursor.getColumnIndexOrThrow("storage_type"));
                notes.add(new Note(id, title, content, createdAt, storageType));
            }
            cursor.close();
        }
        return notes;
    }

    // Get notes from internal storage
    private List<Note> getAllInternalNotes() throws IOException, JSONException {
        List<Note> notes = new ArrayList<>();
        FileInputStream fis = null;
        try {
            fis = context.openFileInput(FILE_NAME);
            byte[] data = new byte[fis.available()];
            fis.read(data);
            String jsonString = new String(data);
            JSONArray jsonArray = new JSONArray(jsonString);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);
                notes.add(new Note(
                        obj.getString("id"),
                        obj.getString("title"),
                        obj.getString("content"),
                        obj.getLong("created_at"),
                        obj.getString("storage_type")
                ));
            }
        } catch (IOException e) {
            // File may not exist yet; return empty list
        } finally {
            if (fis != null) fis.close();
        }
        return notes;
    }

    // Save notes to internal storage as JSON
    private void saveNotesToInternalStorage(List<Note> notes) throws IOException, JSONException {
        JSONArray jsonArray = new JSONArray();
        for (Note note : notes) {
            JSONObject obj = new JSONObject();
            obj.put("id", note.id);
            obj.put("title", note.title);
            obj.put("content", note.content);
            obj.put("created_at", note.createdAt);
            obj.put("storage_type", note.storageType);
            jsonArray.put(obj);
        }

        FileOutputStream fos = context.openFileOutput(FILE_NAME, Context.MODE_PRIVATE);
        fos.write(jsonArray.toString().getBytes());
        fos.close();
    }

    // SQLite helper
    private static class NoteDBHelper extends SQLiteOpenHelper {

        private static final String DATABASE_NAME = "notes.db";
        private static final int DATABASE_VERSION = 1;

        public NoteDBHelper(Context context) {
            super(context, DATABASE_NAME, null, DATABASE_VERSION);
        }

        @Override
        public void onCreate(SQLiteDatabase db) {
            String CREATE_TABLE = "CREATE TABLE notes (" +
                    "id TEXT PRIMARY KEY," +
                    "title TEXT," +
                    "content TEXT," +
                    "created_at INTEGER," +
                    "storage_type TEXT" +
                    ")";
            db.execSQL(CREATE_TABLE);
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            db.execSQL("DROP TABLE IF EXISTS notes");
            onCreate(db);
        }
    }

    public void close() {
        dbHelper.close();
    }

}



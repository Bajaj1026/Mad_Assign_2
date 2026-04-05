package com.example.medianotesapp;

import android.database.Cursor;
import android.widget.Toast;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class ViewNotesActivity extends AppCompatActivity {

    private NotesDatabaseHelper dbHelper;
    private Cursor notesCursor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_notes);

        RecyclerView recyclerView = findViewById(R.id.recyclerViewNotes);
        if (recyclerView == null) {
            Toast.makeText(this, "Unable to open notes screen", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        try {
            dbHelper = new NotesDatabaseHelper(this);
            notesCursor = dbHelper.getAllNotes();
            NotesAdapter adapter = new NotesAdapter(this, notesCursor, dbHelper);
            recyclerView.setAdapter(adapter);
        } catch (Exception e) {
            Toast.makeText(this, "Failed to load notes", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (notesCursor != null && !notesCursor.isClosed()) {
            notesCursor.close();
        }
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}

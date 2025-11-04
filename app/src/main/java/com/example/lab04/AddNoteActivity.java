package com.example.lab04;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONException;

import java.io.IOException;

public class AddNoteActivity extends AppCompatActivity {

    private TextInputEditText titleView;
    private EditText contentView;
    private RadioGroup radioGroup;
    private NoteStorage noteStorage;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_note);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        this.titleView = findViewById(R.id.tv_title);
        this.contentView = findViewById(R.id.tv_content);
        this.radioGroup = findViewById(R.id.storage_options);

        noteStorage = new NoteStorage(this);

        // Code block to hide status bar
        Window window = getWindow();

        View decorView = window.getDecorView();
        int uiOptions = View.SYSTEM_UI_FLAG_FULLSCREEN;

        decorView.setSystemUiVisibility(uiOptions);

        ActionBar actionBar = getSupportActionBar();

        if (actionBar != null){
            actionBar.hide();
        }

        // Code block to enable navigation
        Toolbar toolbar = findViewById(R.id.add_note_toolbar);
        setSupportActionBar(toolbar);

        // Enable the back arrow
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        if (toolbar.getNavigationIcon() != null){
            toolbar.getNavigationIcon().setTint(getResources().getColor(android.R.color.white));
        }

    }

    public void createNote(View view) {
        String title = titleView.getText().toString().trim();
        String content = contentView.getText().toString().trim();

        if (title.isEmpty()) {
            Toast.makeText(this, "Title cannot be empty!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (content.isEmpty()) {
            Toast.makeText(this, "Content cannot be empty!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Determine storage type
        int selectedId = radioGroup.getCheckedRadioButtonId();
        RadioButton selectedButton = findViewById(selectedId);

        String storageType = selectedButton.getText().toString().equalsIgnoreCase("SQLite") ?
                "sqlite" : "internal";

        // Create and store note
        NoteStorage.Note note = new NoteStorage.Note(title, content, storageType);

        try {
            noteStorage.addNote(note);
            Toast.makeText(this, "Note saved in " + storageType.toUpperCase() + "!", Toast.LENGTH_SHORT).show();

            finish();

        } catch (IOException | JSONException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error saving note: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }

        
    }
}
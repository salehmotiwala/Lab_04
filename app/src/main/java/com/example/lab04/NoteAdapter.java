package com.example.lab04;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.io.IOException;
import java.util.List;

import org.json.JSONException;

public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.NoteViewHolder> {

    private Context context;
    private List<NoteStorage.Note> noteList;
    private NoteStorage noteStorage;

    public NoteAdapter(Context context, List<NoteStorage.Note> noteList, NoteStorage noteStorage) {
        this.context = context;
        this.noteList = noteList;
        this.noteStorage = noteStorage;
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.note_item, parent, false);
        return new NoteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        NoteStorage.Note note = noteList.get(position);
        holder.tvTitle.setText(note.title);
        holder.tvContent.setText(note.content);
        holder.tvStorage.setText("Storage: " + note.storageType);

        holder.btnDelete.setOnClickListener(v -> {
            int currentPosition = holder.getAdapterPosition(); // get the real position
            if (currentPosition == RecyclerView.NO_POSITION) return; // safety check

            NoteStorage.Note currentNote = noteList.get(currentPosition);

            try {
                noteStorage.deleteNote(currentNote.id, currentNote.storageType);
                noteList.remove(currentPosition);
                notifyItemRemoved(currentPosition);
            } catch (IOException | JSONException e) {
                e.printStackTrace();
            }
        });
    }

    @Override
    public int getItemCount() {
        return noteList.size();
    }

    public static class NoteViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvContent, tvStorage;
        Button btnDelete;

        public NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvNoteTitle);
            tvContent = itemView.findViewById(R.id.tvNoteContent);
            tvStorage = itemView.findViewById(R.id.tvNoteStorage);
            btnDelete = itemView.findViewById(R.id.btnDeleteNote);
        }
    }
}


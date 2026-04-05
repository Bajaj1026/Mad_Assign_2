package com.example.medianotesapp;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteException;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class NotesAdapter extends RecyclerView.Adapter<NotesAdapter.NoteViewHolder> {

    private final Context context;
    private Cursor cursor;
    private final NotesDatabaseHelper dbHelper;

    public NotesAdapter(Context context, Cursor cursor, NotesDatabaseHelper dbHelper) {
        this.context = context;
        this.cursor = cursor;
        this.dbHelper = dbHelper;
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.note_item, parent, false);
        return new NoteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        if (cursor == null || !cursor.moveToPosition(position)) {
            return;
        }

        int id = getIntSafely(cursor, NotesDatabaseHelper.COL_ID, -1);
        String title = getStringSafely(cursor, NotesDatabaseHelper.COL_TITLE);
        String description = getStringSafely(cursor, NotesDatabaseHelper.COL_DESCRIPTION);
        String imagePath = getStringSafely(cursor, NotesDatabaseHelper.COL_IMAGE_PATH);
        String date = getStringSafely(cursor, NotesDatabaseHelper.COL_DATE);
        int reminderFlag = getIntSafely(cursor, NotesDatabaseHelper.COL_REMINDER_FLAG, 0);

        holder.tvTitle.setText(title != null ? title : "");
        holder.tvDescription.setText(description != null ? description : "");
        holder.tvDate.setText(date != null ? date : "");
        holder.tvReminderFlag.setText(reminderFlag == 1 ? R.string.reminder_status_on : R.string.reminder_status_off);

        if (TextUtils.isEmpty(imagePath)) {
            holder.ivPreview.setVisibility(View.VISIBLE);
            holder.ivPreview.setImageResource(android.R.drawable.ic_menu_gallery);
        } else {
            holder.ivPreview.setVisibility(View.VISIBLE);
            try {
                if (imagePath.startsWith("content://")) {
                    holder.ivPreview.setImageURI(Uri.parse(imagePath));
                    if (holder.ivPreview.getDrawable() == null) {
                        holder.ivPreview.setImageResource(android.R.drawable.ic_menu_report_image);
                    }
                } else {
                    Bitmap bitmap = BitmapFactory.decodeFile(imagePath);
                    if (bitmap != null) {
                        holder.ivPreview.setImageBitmap(bitmap);
                    } else {
                        holder.ivPreview.setImageResource(android.R.drawable.ic_menu_report_image);
                    }
                }
            } catch (Exception ignored) {
                holder.ivPreview.setImageResource(android.R.drawable.ic_menu_report_image);
            }
        }

        holder.itemView.setOnLongClickListener(v -> {
            if (id < 0) {
                Toast.makeText(context, "Unable to delete this note", Toast.LENGTH_SHORT).show();
                return true;
            }
            int deleted = dbHelper.deleteNote(id);
            if (deleted > 0) {
                Toast.makeText(context, "Note deleted", Toast.LENGTH_SHORT).show();
                refreshCursor();
            } else {
                Toast.makeText(context, "Delete failed", Toast.LENGTH_SHORT).show();
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return cursor == null ? 0 : cursor.getCount();
    }

    public void refreshCursor() {
        if (cursor != null && !cursor.isClosed()) {
            cursor.close();
        }
        try {
            cursor = dbHelper.getAllNotes();
        } catch (SQLiteException e) {
            cursor = null;
        }
        notifyDataSetChanged();
    }

    private String getStringSafely(Cursor cursor, String columnName) {
        int index = cursor.getColumnIndex(columnName);
        if (index < 0 || cursor.isNull(index)) {
            return "";
        }
        return cursor.getString(index);
    }

    private int getIntSafely(Cursor cursor, String columnName, int fallback) {
        int index = cursor.getColumnIndex(columnName);
        if (index < 0 || cursor.isNull(index)) {
            return fallback;
        }
        return cursor.getInt(index);
    }

    @Override
    public void onViewRecycled(@NonNull NoteViewHolder holder) {
        super.onViewRecycled(holder);
        holder.ivPreview.setImageDrawable(null);
    }

    static class NoteViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle;
        TextView tvDescription;
        TextView tvDate;
        TextView tvReminderFlag;
        ImageView ivPreview;

        NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvItemTitle);
            tvDescription = itemView.findViewById(R.id.tvItemDescription);
            tvDate = itemView.findViewById(R.id.tvItemDate);
            tvReminderFlag = itemView.findViewById(R.id.tvItemReminderFlag);
            ivPreview = itemView.findViewById(R.id.ivItemImage);
        }
    }
}

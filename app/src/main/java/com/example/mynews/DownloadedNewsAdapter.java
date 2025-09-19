package com.example.mynews;

import android.content.Context;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.io.File;
import java.util.List;

public class DownloadedNewsAdapter extends RecyclerView.Adapter<DownloadedNewsAdapter.ViewHolder> {

    private List<DownloadedNews> newsList;
    private OnItemClickListener clickListener;

    public interface OnItemClickListener {
        void onItemClick(DownloadedNews news);
    }

    public DownloadedNewsAdapter(List<DownloadedNews> newsList, OnItemClickListener listener) {
        this.newsList = newsList;
        this.clickListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_downloaded_news, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DownloadedNews news = newsList.get(position);
        holder.title.setText(news.title);

        // Load image from local file if exists
        File imgFile = new File(holder.itemView.getContext().getFilesDir(), news.imageFile);
        Glide.with(holder.itemView.getContext())
                .load(imgFile.exists() ? imgFile : news.imageFile)
                .placeholder(R.drawable.loading)
                .error(R.drawable.loading)
                .into(holder.image);

        // Click: open news
        holder.itemView.setOnClickListener(v -> clickListener.onItemClick(news));

        // Long press: show Open/Delete options
        holder.itemView.setOnLongClickListener(v -> {
            showOptions(holder.itemView.getContext(), news, position);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return newsList.size();
    }

    private void showOptions(Context context, DownloadedNews news, int position) {
        String[] options = {"Open", "Delete"};
        new AlertDialog.Builder(context)
                .setTitle(news.title)
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        // Open
                        clickListener.onItemClick(news);
                    } else if (which == 1) {
                        // Delete
                        deleteNews(context, news, position);
                    }
                }).show();
    }

    private void deleteNews(Context context, DownloadedNews news, int position) {
        // Delete files
        File htmlFile = new File(context.getFilesDir(), news.htmlFile);
        File imgFile = new File(context.getFilesDir(), news.imageFile);
        if (htmlFile.exists()) htmlFile.delete();
        if (imgFile.exists()) imgFile.delete();

        // Delete from database
        database dbHelper = new database(context);
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete("downloads", "htmlPath=?", new String[]{news.htmlFile});
        db.close();

        // Remove from list
        newsList.remove(position);
        notifyItemRemoved(position);

        Toast.makeText(context, "Deleted", Toast.LENGTH_SHORT).show();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title;
        ImageView image;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.newsTitle);
            image = itemView.findViewById(R.id.newsImage);
        }
    }
}

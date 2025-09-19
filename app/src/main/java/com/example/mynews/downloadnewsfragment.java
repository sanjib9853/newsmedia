package com.example.mynews;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class downloadnewsfragment extends Fragment {

    private RecyclerView recyclerView;
    private DownloadedNewsAdapter adapter;
    private List<DownloadedNews> fileList = new ArrayList<>();
    private TextView emptyView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_downloadnewsfragment, container, false);

        recyclerView = view.findViewById(R.id.recyclerViewDownloaded);
        emptyView = view.findViewById(R.id.emptyView);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new DownloadedNewsAdapter(fileList, news -> {
            Intent intent = new Intent(getContext(), fullnewsactivity.class);
            intent.putExtra("offlineFile", news.htmlFile);
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);

        loadDownloadedFiles();
        return view;
    }

    private void loadDownloadedFiles() {
        database dbHelper = new database(getContext());
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("downloads", null, null, null, null, null, null);

        fileList.clear();
        if (cursor.moveToFirst()) {
            do {
                String title = cursor.getString(cursor.getColumnIndexOrThrow("title"));
                String imageFile = cursor.getString(cursor.getColumnIndexOrThrow("imagePath"));
                String htmlFile = cursor.getString(cursor.getColumnIndexOrThrow("htmlPath"));

                fileList.add(new DownloadedNews(title, imageFile, htmlFile));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();

        emptyView.setVisibility(fileList.isEmpty() ? View.VISIBLE : View.GONE);
        adapter.notifyDataSetChanged();
    }
}

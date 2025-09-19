package com.example.mynews.headlines;

import android.content.Context;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.mynews.MainActivity;
import com.example.mynews.R;
import com.example.mynews.database;
import com.example.mynews.fullnewsactivity;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.List;

public class topheadlinesadapter extends RecyclerView.Adapter<topheadlinesadapter.ViewHolder> {

    private List<topheadlines> topheadlinesList;
    private Context context;

    public topheadlinesadapter(List<topheadlines> topheadlinesList, Context context) {
        this.topheadlinesList = topheadlinesList;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.top_headlines_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        topheadlines item = topheadlinesList.get(position);
        holder.setdata(item, position);
    }

    @Override
    public int getItemCount() {
        return topheadlinesList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        private TextView title1, src1;
        private ImageView img;
        private ImageButton btnDownload;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            title1 = itemView.findViewById(R.id.headtitle);
            src1 = itemView.findViewById(R.id.headsource);
            img = itemView.findViewById(R.id.headlineimage);
            btnDownload = itemView.findViewById(R.id.btnDownload);
        }

        public void setdata(topheadlines item, int position) {

            final String htmlFileName = "news_" + position + ".html";
            final String imageFileName = "image_" + position + ".jpg";

            final File htmlFile = new File(context.getFilesDir(), htmlFileName);
            final File imgFile = new File(context.getFilesDir(), imageFileName);

            Glide.with(context)
                    .load(item.getImageUrl())
                    .placeholder(R.drawable.loading)
                    .error(R.drawable.loading)
                    .into(img);

            title1.setText(item.getTitle());
            src1.setText(item.getSource());

            btnDownload.setSelected(item.isDownloaded());

            // Download/Remove Button
            btnDownload.setOnClickListener(v -> {
                boolean newState = !item.isDownloaded();
                item.setDownloaded(newState);
                v.setSelected(newState);

                if (newState) {
                    new Thread(() -> {
                        try {
                            // Download HTML
                            URL newsUrl = new URL(item.getUrl());
                            BufferedReader reader = new BufferedReader(new InputStreamReader(newsUrl.openStream()));
                            StringBuilder html = new StringBuilder();
                            String line;
                            while ((line = reader.readLine()) != null) {
                                html.append(line);
                            }
                            reader.close();

                            // Save HTML
                            FileOutputStream fos = context.openFileOutput(htmlFileName, Context.MODE_PRIVATE);
                            fos.write(html.toString().getBytes());
                            fos.close();

                            // Save Image
                            Bitmap bitmap = BitmapFactory.decodeStream(new URL(item.getImageUrl()).openStream());
                            FileOutputStream imgOut = context.openFileOutput(imageFileName, Context.MODE_PRIVATE);
                            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, imgOut);
                            imgOut.close();

                            // Save in SQLite
                            database dbHelper = new database(context);
                            SQLiteDatabase db = dbHelper.getWritableDatabase();
                            db.execSQL(
                                    "INSERT INTO downloads (title, imagePath, htmlPath, source, publishDate) VALUES (?, ?, ?, ?, ?)",
                                    new Object[]{
                                            item.getTitle(),
                                            imageFileName,
                                            htmlFileName,
                                            item.getSource(),
                                            item.getPublishat()
                                    }
                            );
                            db.close();

                            new Handler(Looper.getMainLooper()).post(() ->
                                    Toast.makeText(context, "Downloaded for offline", Toast.LENGTH_SHORT).show()
                            );


                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }).start();
                } else {
                    // Remove files
                    if (htmlFile.exists()) htmlFile.delete();
                    if (imgFile.exists()) imgFile.delete();
                    Toast.makeText(context, "Removed from downloads", Toast.LENGTH_SHORT).show();
                }
            });

            // Open News (Offline if available)
            itemView.setOnClickListener(v -> {
                Intent i = new Intent(context, fullnewsactivity.class);
                if (htmlFile.exists()) {
                    i.putExtra("offlineFile", htmlFileName);
                } else {
                    i.putExtra("url", item.getUrl());
                }
                context.startActivity(i);
            });
        }
    }
}

package com.example.mynews.navigations;

import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SearchView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.mynews.R;
import com.example.mynews.headlines.topheadlines;
import com.example.mynews.headlines.topheadlinesadapter;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class searchfragment extends Fragment {

    private SearchView searchView;
    private RecyclerView recyclerView;
    private topheadlinesadapter adapter;
    private List<topheadlines> topheadlinesList;
    private final String apiKey = "29CiKVQhg979hzRJAybEDBdv";

    private Handler handler = new Handler();
    private Runnable searchRunnable;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_searchfragment, container, false);

        searchView = view.findViewById(R.id.searchView);
        recyclerView = view.findViewById(R.id.newsRecyclerView);

        topheadlinesList = new ArrayList<>();
        adapter = new topheadlinesadapter(topheadlinesList, getContext());

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                performSearch(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                // Cancel previous search
                if (searchRunnable != null) handler.removeCallbacks(searchRunnable);

                searchRunnable = () -> {
                    if (!TextUtils.isEmpty(newText)) {
                        performSearch(newText);
                    } else {
                        topheadlinesList.clear();
                        adapter.notifyDataSetChanged();
                    }
                };

                handler.postDelayed(searchRunnable, 500); // wait 500ms after typing
                return true;
            }
        });

        return view;
    }

    private void performSearch(String query) {
        String url = "https://www.searchapi.io/api/v1/search?engine=bing_news&api_key="
                + apiKey + "&q=" + query.replace(" ", "%20");

        RequestQueue queue = Volley.newRequestQueue(getContext());

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        topheadlinesList.clear();
                        try {
                            // Correct JSON parsing for SearchAPI
                            if (response.has("organic_results")) {
                                JSONArray newsArray = response.getJSONArray("organic_results");
                                for (int i = 0; i < newsArray.length(); i++) {
                                    JSONObject item = newsArray.getJSONObject(i);

                                    String title = item.optString("title", "No Title");
                                    String source = item.optString("source", "Unknown");
                                    String imageUrl = item.optString("thumbnail", "");
                                    String newsUrl = item.optString("url", "");
                                    String publishAt = item.optString("publishedAt", "");
                                    String content = item.optString("description", "");

                                    topheadlines newsItem = new topheadlines(
                                            title, "", source, imageUrl, content, publishAt, newsUrl
                                    );
                                    topheadlinesList.add(newsItem);
                                }
                                adapter.notifyDataSetChanged();
                            } else {
                                Toast.makeText(getContext(), "No news found", Toast.LENGTH_SHORT).show();
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(getContext(), "Parsing error", Toast.LENGTH_SHORT).show();
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(getContext(), "Failed to fetch news", Toast.LENGTH_SHORT).show();
            }
        });

        queue.add(request);
    }
}

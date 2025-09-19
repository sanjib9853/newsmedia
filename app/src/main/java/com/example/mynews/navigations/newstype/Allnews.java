package com.example.mynews.navigations.newstype;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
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
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.mynews.R;
import com.example.mynews.cachenews;
import com.example.mynews.headlines.topheadlines;
import com.example.mynews.headlines.topheadlinesadapter;
import com.facebook.shimmer.ShimmerFrameLayout;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Allnews extends Fragment {

    private RecyclerView topRecyclerView;
    private topheadlinesadapter adapter;
    private List<topheadlines> headlinesList = new ArrayList<>();
    private ShimmerFrameLayout shimmerLayout;

    LocalDate today = LocalDate.now();
    LocalDate yesterday = today.minusDays(1);
    private static final String CACHE_KEY = "allnews";

    private final String topheadlinesurl =
            "https://api.worldnewsapi.com/top-news?api-key=bb78b1c7471441e09257dd97a7c567f3&source-country=in&language=en";
    private final String newsDataUrl =
            "https://newsdata.io/api/1/latest?apikey=pub_a48f46699c6d4f88a4b1daabe637e140&language=en&country=in";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_allnews, container, false);

        shimmerLayout = view.findViewById(R.id.shimmerLayout);
        topRecyclerView = view.findViewById(R.id.topheadline);

        adapter = new topheadlinesadapter(headlinesList, requireContext());
        LinearLayoutManager layoutManager = new LinearLayoutManager(requireContext());
        layoutManager.setOrientation(LinearLayoutManager.VERTICAL);
        topRecyclerView.setLayoutManager(layoutManager);
        topRecyclerView.setAdapter(adapter);

        // ✅ Load from cache if available
        if (!cachenews.isEmpty(CACHE_KEY)) {
            headlinesList.clear();
            headlinesList.addAll(cachenews.getHeadlines(CACHE_KEY));
            adapter.notifyDataSetChanged();

            shimmerLayout.stopShimmer();
            shimmerLayout.setVisibility(View.GONE);
            topRecyclerView.setVisibility(View.VISIBLE);
        }else {
            // No cache → Fetch from API
            shimmerLayout.startShimmer();
            headlinesList.clear();
            NewsData();
        }

        return view;
    }

    private void news() {
        StringRequest request = new StringRequest(Request.Method.GET, topheadlinesurl,
                new Response.Listener<String>() {
                    @SuppressLint("NotifyDataSetChanged")
                    @Override
                    public void onResponse(String response) {
                        try {
                            JSONObject jsonObject = new JSONObject(response);
                            JSONArray topNewsArray = jsonObject.optJSONArray("top_news");

                            if (topNewsArray != null) {
                                for (int i = 0; i < topNewsArray.length(); i++) {
                                    JSONObject topNewsItem = topNewsArray.optJSONObject(i);
                                    if (topNewsItem != null) {
                                        JSONArray newsArray = topNewsItem.optJSONArray("news");
                                        if (newsArray != null) {
                                            for (int j = 0; j < newsArray.length(); j++) {
                                                JSONObject article = newsArray.optJSONObject(j);
                                                if (article != null) {
                                                    String title = article.optString("title", "");
                                                    String desp = article.optString("text", "");
                                                    String img = article.optString("image", "");
                                                    String content = article.optString("text", "");
                                                    String publishedat = article.optString("publish_date", "");
                                                    String url = article.optString("url", "");
                                                    String sourceName = article.optString("author", "");
                                                    if (sourceName.contains("null") || sourceName.trim().isEmpty()) {
                                                        sourceName = "my news";
                                                    }
                                                    if (title.contains("Horoscope") || title.contains("zodiac") || title.contains("astrology")) {
                                                        continue;
                                                    }
                                                    headlinesList.add(new topheadlines(
                                                            title, desp, sourceName, img, content, publishedat, url
                                                    ));
                                                }
                                            }
                                        }
                                    }
                                }

                                // ✅ Save into cache
                                cachenews.setHeadlines(CACHE_KEY, new ArrayList<>(headlinesList));

                                adapter.notifyDataSetChanged();
                                shimmerLayout.stopShimmer();
                                shimmerLayout.setVisibility(View.GONE);
                                topRecyclerView.setVisibility(View.VISIBLE);
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                            showIconToast("Parsing error in news data", R.drawable.app);
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        error.printStackTrace();
                        showIconToast("Data Not Found !!!", R.drawable.app);
                        shimmerLayout.stopShimmer();
                        shimmerLayout.setVisibility(View.GONE);
                    }
                });

        RequestQueue requestQueue = Volley.newRequestQueue(requireContext());
        requestQueue.add(request);
    }

    private void NewsData() {
        StringRequest request = new StringRequest(Request.Method.GET, newsDataUrl,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        JSONArray resultsArray = jsonObject.optJSONArray("results");

                        if (resultsArray != null) {
                            for (int i = 0; i < resultsArray.length(); i++) {
                                JSONObject article = resultsArray.optJSONObject(i);
                                if (article != null) {
                                    String sourceName = article.optString("source_id", "my news");

                                    headlinesList.add(new topheadlines(
                                            article.optString("title", ""),
                                            article.optString("description", ""),
                                            sourceName,
                                            article.optString("image_url", ""),
                                            article.optString("content", ""),
                                            article.optString("pubDate", ""),
                                            article.optString("link", "")
                                    ));
                                }
                            }
                        }

                        // ✅ Save into cache
                        cachenews.setHeadlines(CACHE_KEY, new ArrayList<>(headlinesList));

                        adapter.notifyDataSetChanged();
                        shimmerLayout.stopShimmer();
                        shimmerLayout.setVisibility(View.GONE);
                        topRecyclerView.setVisibility(View.VISIBLE);

                        // Fetch extra top news
                        news();

                    } catch (JSONException e) {
                        e.printStackTrace();
                        showIconToast("Error parsing news", R.drawable.app);
                    }
                },
                error -> {
                    error.printStackTrace();
                    showIconToast("Failed to load data", R.drawable.app);
                });

        Volley.newRequestQueue(requireContext()).add(request);
    }

    private void showIconToast(String message, int iconResId) {
        Toast toast = Toast.makeText(requireContext(), message, Toast.LENGTH_LONG);
        View toastView = toast.getView();
        if (toastView instanceof LinearLayout) {
            ImageView icon = new ImageView(requireContext());
            icon.setImageResource(iconResId);
            ((LinearLayout) toastView).addView(icon, 0);
        }
        toast.show();
    }
}

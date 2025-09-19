package com.example.mynews.navigations.newstype;

import android.annotation.SuppressLint;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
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
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class politics extends Fragment {

    private RecyclerView topRecyclerView;
    private topheadlinesadapter adapter;
    private List<topheadlines> headlinesList = new ArrayList<>();
    private ShimmerFrameLayout shimmerLayout;

    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    LocalDate today = LocalDate.now();

    String earliestDate = today.minusDays(1).format(formatter);
    String latestDate = today.plusDays(1).format(formatter);

    private final String topheadlinesurl =
            "https://api.worldnewsapi.com/search-news" +
                    "?source-country=in" +
                    "&language=en" +
                    "&categories=politics" +
                    "&earliest-publish-date=" + earliestDate +
                    "&latest-publish-date=" + latestDate +
                    "&sort=publish-time" +
                    "&sort-direction=desc" +
                    "&number=100" +
                    "&offset=0" +
                    "&api-key=bef68bd938874847a9332f41c5657e6d";

    private static final String CACHE_KEY = "politics";

    public politics() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_entertainment, container, false);

        shimmerLayout = view.findViewById(R.id.shimmerLayout);
        topRecyclerView = view.findViewById(R.id.entertainmentheadlines);

        adapter = new topheadlinesadapter(headlinesList, requireContext());
        LinearLayoutManager layoutManager = new LinearLayoutManager(requireContext());
        layoutManager.setOrientation(LinearLayoutManager.VERTICAL);
        topRecyclerView.setLayoutManager(layoutManager);
        topRecyclerView.setAdapter(adapter);

        // ✅ Load from cache first
        if (!cachenews.isEmpty(CACHE_KEY)) {
            headlinesList.clear();
            headlinesList.addAll(cachenews.getHeadlines(CACHE_KEY));
            adapter.notifyDataSetChanged();

            shimmerLayout.stopShimmer();
            shimmerLayout.setVisibility(View.GONE);
            topRecyclerView.setVisibility(View.VISIBLE);
        } else {
            shimmerLayout.startShimmer();
            news();
        }

        return view;
    }

    private void news() {
        StringRequest request = new StringRequest(Request.Method.GET, topheadlinesurl,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        JSONArray newsArray = jsonObject.optJSONArray("news");

                        if (newsArray != null) {
                            for (int i = 0; i < newsArray.length(); i++) {
                                JSONObject article = newsArray.optJSONObject(i);
                                if (article != null) {
                                    String title = article.optString("title", "");
                                    String desp = article.optString("text", "");
                                    String img = article.optString("image", "");
                                    String content = article.optString("text", "");
                                    String publishedat = article.optString("publish_date", "");
                                    String url = article.optString("url", "");
                                    String sourceName = article.optString("author", "my news");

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

                            // ✅ Save to cache
                            cachenews.setHeadlines(CACHE_KEY, new ArrayList<>(headlinesList));

                            adapter.notifyDataSetChanged();
                        }

                        shimmerLayout.stopShimmer();
                        shimmerLayout.setVisibility(View.GONE);
                        topRecyclerView.setVisibility(View.VISIBLE);

                    } catch (JSONException e) {
                        e.printStackTrace();
                        showIconToast("Parsing error in news data", R.drawable.app);
                        shimmerLayout.stopShimmer();
                        shimmerLayout.setVisibility(View.GONE);
                    }
                },
                error -> {
                    error.printStackTrace();
                    showIconToast("Data Not Found !!!", R.drawable.app);
                    shimmerLayout.stopShimmer();
                    shimmerLayout.setVisibility(View.GONE);
                });

        RequestQueue requestQueue = Volley.newRequestQueue(requireContext());
        requestQueue.add(request);
    }

    private void showIconToast(String message, int iconResId) {
        if (getContext() == null) return;

        Toast toast = Toast.makeText(getContext(), message, Toast.LENGTH_LONG);
        View toastView = toast.getView();
        if (toastView instanceof LinearLayout) {
            ImageView icon = new ImageView(getContext());
            icon.setImageResource(iconResId);
            ((LinearLayout) toastView).addView(icon, 0);
        }
        toast.show();
    }
}

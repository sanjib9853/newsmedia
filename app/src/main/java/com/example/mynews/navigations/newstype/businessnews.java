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

import java.util.ArrayList;
import java.util.List;


public class businessnews extends Fragment {

    private RecyclerView topRecyclerView;
    private topheadlinesadapter adapter;
    private List<topheadlines> headlinesList = new ArrayList<>();
    private ShimmerFrameLayout shimmerLayout;

    private final String topheadlinesurl =
            "https://gnews.io/api/v4/top-headlines?category=business&lang=en&country=in&max=20&apikey=75e65adbd6c37d381891f5d0f2601ac8";


    public businessnews() {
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

        // ✅ Load from cache if available
        if (!cachenews.isEmpty("business")) {
            headlinesList.clear();
            headlinesList.addAll(cachenews.getHeadlines("business"));
            adapter.notifyDataSetChanged();

            shimmerLayout.stopShimmer();
            shimmerLayout.setVisibility(View.GONE);
            topRecyclerView.setVisibility(View.VISIBLE);
        } else {
            // No cache → Fetch from API
            shimmerLayout.startShimmer();
            headlinesList.clear();
            gnews();
        }

        return view;
    }

    private void gnews() {
        StringRequest request = new StringRequest(Request.Method.GET, topheadlinesurl,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        JSONArray jsonArray = jsonObject.optJSONArray("articles");
                        if (jsonArray != null) {
                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject article = jsonArray.optJSONObject(i);
                                if (article != null) {
                                    String title = article.optString("title", "");
                                    String desp = article.optString("description", "");
                                    String img = article.optString("image", "");
                                    String content = article.optString("content", "");
                                    String publishedat = article.optString("publishedAt", "");
                                    String url = article.optString("url", "");

                                    JSONObject sourceObj = article.optJSONObject("source");
                                    String sourceName = (sourceObj != null) ? sourceObj.optString("name", "My News") : "My News";

                                    headlinesList.add(new topheadlines(
                                            title, desp, sourceName, img, content, publishedat, url
                                    ));
                                }
                            }

                            // ✅ Save into cache
                            cachenews.setHeadlines("business", new ArrayList<>(headlinesList));

                            adapter.notifyDataSetChanged();
                            shimmerLayout.stopShimmer();
                            shimmerLayout.setVisibility(View.GONE);
                            topRecyclerView.setVisibility(View.VISIBLE);
                        }

                    } catch (JSONException e) {
                        e.printStackTrace();
                        showIconToast("Parsing error in news data", R.drawable.app);
                    }
                },
                error -> {
                    error.printStackTrace();
                    showIconToast("Data Not Found !!!", R.drawable.app);
                });

        RequestQueue requestQueue = Volley.newRequestQueue(requireContext());
        requestQueue.add(request);
    }

    private void showIconToast(String message, int iconResId) {
        if (getContext() == null) return; // Prevent crash if fragment not attached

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

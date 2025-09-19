package com.example.mynews.navigations;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.mynews.R;
import com.example.mynews.navigations.newstype.Allnews;
import com.example.mynews.navigations.newstype.businessnews;
import com.example.mynews.navigations.newstype.entertainmentnews;
import com.example.mynews.navigations.newstype.politics;
import com.example.mynews.navigations.newstype.sportsnews;
import com.example.mynews.navigations.newstype.trendingnews;

import java.util.ArrayList;
import java.util.List;

public class homefragment extends Fragment {

    Button allNewsButton, trending, sports, entertainment, politics, business;
    List<Button> categoryButtons;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // Initialize buttons
        allNewsButton = view.findViewById(R.id.all);
        trending = view.findViewById(R.id.trend);
        sports = view.findViewById(R.id.sports);
        entertainment = view.findViewById(R.id.entertainment);
        politics = view.findViewById(R.id.Politics);
        business = view.findViewById(R.id.business);

        allNewsButton.setBackgroundTintList(null);
        trending.setBackgroundTintList(null);
        sports.setBackgroundTintList(null);
        entertainment.setBackgroundTintList(null);
        politics.setBackgroundTintList(null);
        business.setBackgroundTintList(null);

        // Add buttons to a list for easier highlighting management
        categoryButtons = new ArrayList<>();
        categoryButtons.add(allNewsButton);
        categoryButtons.add(trending);
        categoryButtons.add(sports);
        categoryButtons.add(entertainment);
        categoryButtons.add(politics);
        categoryButtons.add(business);

        // Set click listeners
        allNewsButton.setOnClickListener(v -> selectCategory(allNewsButton, new Allnews()));
        trending.setOnClickListener(v -> selectCategory(trending, new trendingnews()));
        sports.setOnClickListener(v -> selectCategory(sports, new sportsnews()));
        entertainment.setOnClickListener(v -> selectCategory(entertainment, new entertainmentnews()));
        politics.setOnClickListener(v -> selectCategory(politics, new politics()));
        business.setOnClickListener(v -> selectCategory(business, new businessnews()));

        // Set default selected category
        selectCategory(allNewsButton, new Allnews());

        return view;
    }

    private void selectCategory(Button selectedButton, Fragment fragment) {
        for (Button btn : categoryButtons) {
            if (btn == selectedButton) {
                btn.setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.selectbutton));
                btn.setTextColor(ContextCompat.getColor(requireContext(), R.color.white));
            } else {
                btn.setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.defaultbutton));
                btn.setTextColor(ContextCompat.getColor(requireContext(), R.color.black));
            }
        }

        openFragment(fragment);
    }


    private void openFragment(Fragment fragment) {
        requireActivity().getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.home_fragment_container, fragment)
                .commit();
    }
}

package com.example.mynews.navigations;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.example.mynews.R;
import com.example.mynews.navigations.newstype.Allnews;
import com.example.mynews.navigations.newstype.businessnews;
import com.example.mynews.navigations.newstype.entertainmentnews;
import com.example.mynews.navigations.newstype.politics;
import com.example.mynews.navigations.newstype.sportsnews;
import com.example.mynews.navigations.newstype.trendingnews;

public class categoryfragment extends Fragment {

    CardView btnAllNews, btnTrending, btnSports, btnEntertainment, btnPolitics, btnBusiness;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_categoryfragment, container, false);

        // Find buttons
        btnAllNews = view.findViewById(R.id.btnAllNews);
        btnTrending = view.findViewById(R.id.btnTrending);
        btnSports = view.findViewById(R.id.btnSports);
        btnEntertainment = view.findViewById(R.id.btnEntertainment);
        btnPolitics = view.findViewById(R.id.btnPolitics);
        btnBusiness = view.findViewById(R.id.btnBusiness);

        // Click Listeners
        btnAllNews.setOnClickListener(v -> openFragment(new Allnews()));
        btnTrending.setOnClickListener(v -> openFragment(new trendingnews()));
        btnSports.setOnClickListener(v -> openFragment(new sportsnews()));
        btnEntertainment.setOnClickListener(v -> openFragment(new entertainmentnews()));
        btnPolitics.setOnClickListener(v -> openFragment(new politics()));
        btnBusiness.setOnClickListener(v -> openFragment(new businessnews()));

        return view;
    }

    private void openFragment(Fragment fragment) {
        FragmentTransaction transaction = requireActivity().getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_container, fragment); // fragment_container = your container in activity_main.xml
        transaction.addToBackStack(null); // so user can go back
        transaction.commit();
    }
}

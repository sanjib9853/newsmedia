package com.example.mynews;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.Toast;


import com.example.mynews.navigations.categoryfragment;
import com.example.mynews.navigations.homefragment;
import com.example.mynews.navigations.searchfragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.appcompat.widget.Toolbar;



public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;
    private ImageButton imageButton;

    @SuppressLint({"MissingInflatedId", "NonConstantResourceId"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        Toolbar toolbar = findViewById(R.id.my_toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        bottomNavigationView = findViewById(R.id.btnavigation);
        imageButton = findViewById(R.id.downloadednews);

        loadFragment(new homefragment());
        bottomNavigationView.setSelectedItemId(R.id.navhome);

        imageButton.setOnClickListener(v -> {
            loadFragment(new downloadnewsfragment());
        });

        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;

            int itemId = item.getItemId();
            if (itemId == R.id.navhome) {
                selectedFragment = new homefragment();
            } else if (itemId == R.id.navfav) {
                selectedFragment = new searchfragment();
            } else if (itemId == R.id.navcat) {
                selectedFragment = new categoryfragment();
            } else if (itemId == R.id.navmore) {
                View menuItemView = bottomNavigationView.findViewById(R.id.navmore);
                PopupMenu popup = new PopupMenu(this, menuItemView);
                popup.getMenuInflater().inflate(R.menu.popupmenu, popup.getMenu());

                popup.setOnMenuItemClickListener(menuItem -> {
                    int id = menuItem.getItemId();

                    if (id == R.id.logout) {
                        FirebaseAuth auth = FirebaseAuth.getInstance();
                        auth.signOut();
                        deltable();
                        Intent intent = new Intent(this, activity_sign_up.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK); // Clear back stack
                        startActivity(intent);
                        finish();

                        Toast.makeText(this, "Successfully logout", Toast.LENGTH_SHORT).show();
                    } else if (id == R.id.exit) {
                        finish();
                    }

                    return true;
                });

                popup.show();
                return true;
            }

            return loadFragment(selectedFragment);
        });
    }
    public void deltable(){
        database db = new database(this);
        SQLiteDatabase sd = db.getWritableDatabase();
        sd.delete("downloads", null, null);
        db.close();
    }
    private boolean loadFragment(Fragment fragment) {
        if (fragment != null) {
            FragmentManager fm = getSupportFragmentManager();
            FragmentTransaction ft = fm.beginTransaction();
            ft.replace(R.id.fragment_container, fragment);
            if (fragment instanceof downloadnewsfragment) {
                ft.addToBackStack(null);
            }
            ft.commit();
            return true;
        }
        return false;
    }

}

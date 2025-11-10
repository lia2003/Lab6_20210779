package com.example.lab6_20210779;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.lab6_20210779.ui.RecordsFragment;
import com.example.lab6_20210779.ui.SummaryFragment;
import com.example.lab6_20210779.ui.VehiclesFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;


public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottom;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        com.example.lab6_20210779.util.DemoData.ensureSeed();

        bottom = findViewById(R.id.bottom_nav);
        bottom.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_vehicles) {
                switchTo(new VehiclesFragment());
                return true;
            } else if (id == R.id.nav_records) {
                switchTo(new RecordsFragment());
                return true;
            } else if (id == R.id.nav_summary) {
                switchTo(new SummaryFragment());
                return true;
            } else if (id == R.id.nav_logout) {
                FirebaseAuth.getInstance().signOut();
                finish(); // vuelve a AuthActivity
                return true;
            }
            return false;
        });

        if (savedInstanceState == null) {
            bottom.setSelectedItemId(R.id.nav_vehicles);
        }
    }

    private void switchTo(@NonNull Fragment f) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.nav_host_container, f)
                .commit();
    }
}

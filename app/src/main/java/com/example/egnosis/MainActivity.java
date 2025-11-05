package com.example.egnosis;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import android.content.Intent;
import android.os.Bundle;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        BottomNavigationView bottomNavigationView= findViewById(R.id.bottom_nav);
        loadFragment(new CatalogFragment());
        String fromScanner = getIntent().getStringExtra("bookshelfFragment");
        if (fromScanner != null && fromScanner.equals("BookshelfFragment")) {
            loadFragment(new BookshelfFragment());
        }
        bottomNavigationView.setOnItemSelectedListener(item->{
            Fragment selected= null;
            if(item.getItemId()==R.id.library_catalog){
                selected= new CatalogFragment();
            }
            if(item.getItemId()==R.id.my_bookshelf){
                selected= new BookshelfFragment();
            }
            if(item.getItemId()==R.id.profile){
                selected= new ProfileFragment();
            }
            return loadFragment(selected);
        });


    }
    private boolean loadFragment(Fragment fragment){
        if(fragment!=null){
            getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,fragment).commit();
            return true;
        }
        return false;
    }
}

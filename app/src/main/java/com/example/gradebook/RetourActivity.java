package com.example.gradebook;

import android.os.Bundle;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

/** Activité dont la barre de titre porte une flèche de retour. */
public class RetourActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActionBar barre = getSupportActionBar();
        if (barre != null) {
            barre.setDisplayHomeAsUpEnabled(true);
        }
    }

    /** La flèche se comporte comme le bouton retour. */
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}

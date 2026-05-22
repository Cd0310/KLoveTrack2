package com.tp.k_lovetrack;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {
    private EditText edtUsername, edtTheme;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        edtUsername = findViewById(R.id.edtUsername);
        edtTheme = findViewById(R.id.edtTheme);
        Button btnSave = findViewById(R.id.btnSaveSettings);

        // Instance SharedPreferences obligatoire pour les métadonnées globales
        sharedPreferences = getSharedPreferences("KLoveTrackPrefs", Context.MODE_PRIVATE);

        // Chargement des données au démarrage de l'activité
        edtUsername.setText(sharedPreferences.getString("username", ""));
        edtTheme.setText(sharedPreferences.getString("theme", "K-Dramas / Romances"));

        btnSave.setOnClickListener(v -> {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString("username", edtUsername.getText().toString());
            editor.putString("theme", edtTheme.getText().toString());
            editor.apply(); // Synchrone en tâche de fond pour de meilleures performances

            Toast.makeText(SettingsActivity.this, "Paramètres SharedPreferences sauvegardés !", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
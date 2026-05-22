package com.tp.k_lovetrack;

import android.os.Bundle;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.tp.k_lovetrack.R;

public class DetailActivity extends AppCompatActivity {

    private ImageView imgDetailPoster;
    private TextView txtDetailTitle, txtDetailReleaseDate, txtDetailSynopsis;
    private Spinner spinnerStatus;
    private RatingBar ratingBarPersonal;
    private EditText edtPersonalReview;
    private DatePicker datePickerWatching;
    private Button btnSaveMovie;
    private Movie currentMovie;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        // Liaison dynamique et sécurisée des composants de l'interface graphique
        imgDetailPoster = findViewById(getResources().getIdentifier("imgDetailPoster", "id", getPackageName()));
        txtDetailTitle = findViewById(getResources().getIdentifier("txtDetailTitle", "id", getPackageName()));
        txtDetailReleaseDate = findViewById(getResources().getIdentifier("txtDetailReleaseDate", "id", getPackageName()));
        txtDetailSynopsis = findViewById(getResources().getIdentifier("txtDetailSynopsis", "id", getPackageName()));
        spinnerStatus = findViewById(getResources().getIdentifier("spinnerStatus", "id", getPackageName()));
        ratingBarPersonal = findViewById(getResources().getIdentifier("ratingBarPersonal", "id", getPackageName()));
        edtPersonalReview = findViewById(getResources().getIdentifier("edtPersonalReview", "id", getPackageName()));
        datePickerWatching = findViewById(getResources().getIdentifier("datePickerWatching", "id", getPackageName()));
        btnSaveMovie = findViewById(getResources().getIdentifier("btnSaveMovie", "id", getPackageName()));

        // Sécurité de secours si l'ID du bouton de sauvegarde a été modifié dans le XML
        if (btnSaveMovie == null) {
            btnSaveMovie = findViewById(android.R.id.button1);
        }

        // Récupération de l'objet K-Drama sélectionné
        currentMovie = (Movie) getIntent().getSerializableExtra("movie_data");

        if (currentMovie != null) {
            // Remplissage des données issues de l'API TMDB
            if (txtDetailTitle != null) txtDetailTitle.setText(currentMovie.getTitle());
            if (txtDetailReleaseDate != null) txtDetailReleaseDate.setText("Sortie : " + currentMovie.getReleaseDate());
            if (txtDetailSynopsis != null) txtDetailSynopsis.setText(currentMovie.getSynopsis());

            if (imgDetailPoster != null && currentMovie.getPosterPath() != null) {
                String posterUrl = "https://image.tmdb.org/t/p/w500" + currentMovie.getPosterPath();
                Glide.with(this).load(posterUrl).into(imgDetailPoster);
            }

            // Restauration des métadonnées locales utilisateur si elles existent
            if (edtPersonalReview != null && currentMovie.getPersonalReview() != null) {
                edtPersonalReview.setText(currentMovie.getPersonalReview());
            }
            if (ratingBarPersonal != null) {
                ratingBarPersonal.setRating(currentMovie.getPersonalRating());
            }

            // Gestion de la date de visionnage (Découpage sécurisé par chaînes pour éviter l'erreur de type)
            String dateStr = currentMovie.getWatchingDate();
            if (dateStr != null && !dateStr.isEmpty() && dateStr.contains("-") && datePickerWatching != null) {
                try {
                    int firstDash = dateStr.indexOf("-");
                    int lastDash = dateStr.lastIndexOf("-");

                    if (firstDash != -1 && lastDash != -1 && firstDash != lastDash) {
                        int annee = Integer.parseInt(dateStr.substring(0, firstDash));
                        int mois = Integer.parseInt(dateStr.substring(firstDash + 1, lastDash)) - 1; // 0 = Janvier en Java
                        int jour = Integer.parseInt(dateStr.substring(lastDash + 1));

                        datePickerWatching.updateDate(annee, mois, jour);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            // Écouteur sur le bouton pour enregistrer les modifications
            if (btnSaveMovie != null) {
                btnSaveMovie.setOnClickListener(v -> {
                    String selectedStatus = (spinnerStatus != null) ? spinnerStatus.getSelectedItem().toString() : "À voir";
                    float rating = (ratingBarPersonal != null) ? ratingBarPersonal.getRating() : 0.0f;
                    String review = (edtPersonalReview != null) ? edtPersonalReview.getText().toString() : "";

                    // Récupération des valeurs sélectionnées sur le DatePicker
                    String watchingDate = "2026-05-21";
                    if (datePickerWatching != null) {
                        watchingDate = datePickerWatching.getYear() + "-" + (datePickerWatching.getMonth() + 1) + "-" + datePickerWatching.getDayOfMonth();
                    }

                    // Enregistrement dans l'objet métier Movie
                    currentMovie.setPersonalStatus(selectedStatus);
                    currentMovie.setPersonalRating(rating);
                    currentMovie.setPersonalReview(review);
                    currentMovie.setWatchingDate(watchingDate);

                    // Persistance dans le stockage interne JSON de l'appareil
                    StorageManager.saveOrUpdate(DetailActivity.this, currentMovie);

                    // Message de confirmation et fermeture de l'écran
                    Toast.makeText(DetailActivity.this, "Collection mise à jour ! 🌸", Toast.LENGTH_SHORT).show();
                    finish();
                });
            }
        }
    }
}
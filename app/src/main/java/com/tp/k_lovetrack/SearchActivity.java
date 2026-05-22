package com.tp.k_lovetrack;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class SearchActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private MovieAdapter adapter;
    private List<Movie> searchResults = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        Toolbar toolbar = findViewById(R.id.toolbarSearch);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.title_activity_search);
        }

        SearchView searchView = findViewById(R.id.searchView);
        recyclerView = findViewById(R.id.recyclerViewSearch);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new MovieAdapter(searchResults, movie -> {
            // Clic sur un résultat pour envoyer la fiche vers l'écran détail
            Intent intent = new Intent(SearchActivity.this, DetailActivity.class);
            intent.putExtra("movie_data", movie);
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                searchInTmdb(query);
                return true;
            }
            @Override
            public boolean onQueryTextChange(String newText) { return false; }
        });
    }

    private void searchInTmdb(String query) {
        // Envoi de la requête HTTP asynchrone sécurisée via BuildConfig
        String url = "https://api.themoviedb.org/3/search/movie?api_key="
                + BuildConfig.TMDB_API_KEY + "&query=" + query + "&language=fr-FR";

        NetworkManager.sendGetRequest(url, new NetworkManager.OnRequestCompleteCallback() {
            @Override
            public void onSuccess(String jsonResponse) {
                try {
                    List<Movie> temp = new ArrayList<>();
                    JSONObject root = new JSONObject(jsonResponse);
                    JSONArray results = root.getJSONArray("results");

                    for (int i = 0; i < results.length(); i++) {
                        JSONObject obj = results.getJSONObject(i);

                        // CORRECTION ICI : Utilisation de la méthode de décodage présente dans Movie.java
                        temp.add(Movie.fromJsonObject(obj));
                    }

                    // Reste du traitement sur le thread principal UI
                    runOnUiThread(() -> {
                        searchResults = temp;
                        adapter.updateList(searchResults);
                        if (searchResults.isEmpty()) {
                            Toast.makeText(SearchActivity.this, "Aucun K-Drama trouvé.", Toast.LENGTH_SHORT).show();
                        }
                    });

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onError(Exception e) {
                // Gestion du cas sans connexion sur le thread UI
                runOnUiThread(() -> {
                    Toast.makeText(SearchActivity.this, "Erreur réseau. Vérifiez votre connexion internet.", Toast.LENGTH_LONG).show();
                });
            }
        });
    }
}
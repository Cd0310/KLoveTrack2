package com.tp.k_lovetrack;

import org.json.JSONException;
import org.json.JSONObject;
import java.io.Serializable;

public class Movie implements Serializable {
    private String id;
    private String title;
    private String synopsis;
    private String posterPath;
    private String releaseDate;
    private double voteAverage;

    // Données personnelles de l'utilisateur (Exigence du cahier des charges)
    private String personalStatus;
    private float personalRating;
    private String personalReview;
    private String watchingDate;

    // Constructeur vide obligatoire
    public Movie() {}

    // Parsing de l'objet JSON provenant de l'API TMDB
    public static Movie fromJsonObject(JSONObject json) throws JSONException {
        Movie movie = new Movie();
        movie.id = json.optString("id", "");
        movie.title = json.optString("title", "Sans titre");
        movie.synopsis = json.optString("overview", "Aucun synopsis disponible.");
        movie.posterPath = json.optString("poster_path", "");
        movie.releaseDate = json.optString("release_date", "Inconnue");

        // Correction de la note TMDB (prend la note réelle ou 0.0 par défaut)
        movie.voteAverage = json.optDouble("vote_average", 0.0);

        // Récupération sécurisée des métadonnées locales si elles existent déjà
        movie.personalStatus = json.optString("personalStatus", "À voir");
        movie.personalRating = (float) json.optDouble("personalRating", 0.0);
        movie.personalReview = json.optString("personalReview", "");
        movie.watchingDate = json.optString("watchingDate", "");

        return movie;
    }

    // Conversion en JSONObject pour la persistance locale (Fichiers JSON internes)
    public JSONObject toJsonObject() throws JSONException {
        JSONObject json = new JSONObject();
        json.put("id", id);
        json.put("title", title);
        json.put("overview", synopsis);
        json.put("poster_path", posterPath);
        json.put("release_date", releaseDate);
        json.put("vote_average", voteAverage);

        // Sauvegarde des états utilisateur
        json.put("personalStatus", personalStatus);
        json.put("personalRating", personalRating);
        json.put("personalReview", personalReview);
        json.put("watchingDate", watchingDate);
        return json;
    }

    // --- GETTERS & SETTERS (Utiles pour les adaptateurs et les écrans de détail) ---
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getSynopsis() { return synopsis; }
    public void setSynopsis(String synopsis) { this.synopsis = synopsis; }

    public String getPosterPath() { return posterPath; }
    public void setPosterPath(String posterPath) { this.posterPath = posterPath; }

    public String getReleaseDate() { return releaseDate; }
    public void setReleaseDate(String releaseDate) { this.releaseDate = releaseDate; }

    public double getVoteAverage() { return voteAverage; }
    public void setVoteAverage(double voteAverage) { this.voteAverage = voteAverage; }

    public String getPersonalStatus() { return personalStatus; }
    public void setPersonalStatus(String personalStatus) { this.personalStatus = personalStatus; }

    public float getPersonalRating() { return personalRating; }
    public void setPersonalRating(float personalRating) { this.personalRating = personalRating; }

    public String getPersonalReview() { return personalReview; }
    public void setPersonalReview(String personalReview) { this.personalReview = personalReview; }

    public String getWatchingDate() { return watchingDate; }
    public void setWatchingDate(String watchingDate) { this.watchingDate = watchingDate; }
}
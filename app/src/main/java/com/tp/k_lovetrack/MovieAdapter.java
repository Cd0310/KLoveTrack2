package com.tp.k_lovetrack;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.List;

public class MovieAdapter extends RecyclerView.Adapter<MovieAdapter.MovieViewHolder> {

    private List<Movie> movieList;
    private OnItemClickListener listener;

    // Interface pour gérer le clic sur un K-Drama et ouvrir son détail
    public interface OnItemClickListener {
        void onItemClick(Movie movie);
    }

    public MovieAdapter(List<Movie> movieList, OnItemClickListener listener) {
        this.movieList = movieList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MovieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_movie, parent, false);
        return new MovieViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MovieViewHolder holder, int position) {
        Movie movie = movieList.get(position);
        holder.bind(movie, listener);
    }

    @Override
    public int getItemCount() {
        return movieList != null ? movieList.size() : 0;
    }

    // Méthode pour rafraîchir dynamiquement la liste lors du onResume()
    public void updateList(List<Movie> newList) {
        this.movieList = newList;
        notifyDataSetChanged();
    }

    static class MovieViewHolder extends RecyclerView.ViewHolder {
        private ImageView imgPoster;
        private TextView txtTitle;
        private TextView txtStatus;
        private TextView txtRating;

        public MovieViewHolder(@NonNull View itemView) {
            super(itemView);
            imgPoster = itemView.findViewById(R.id.imgPoster);
            txtTitle = itemView.findViewById(R.id.txtTitle);
            txtStatus = itemView.findViewById(R.id.txtStatus);
            txtRating = itemView.findViewById(R.id.txtRating);
        }

        public void bind(final Movie movie, final OnItemClickListener listener) {
            txtTitle.setText(movie.getTitle());

            // Affichage du statut personnalisé (ex: "À voir", "En cours", "Vu")
            if (movie.getPersonalStatus() != null && !movie.getPersonalStatus().isEmpty()) {
                txtStatus.setText("Statut : " + movie.getPersonalStatus());
                txtStatus.setVisibility(View.VISIBLE);
            } else {
                txtStatus.setVisibility(View.GONE);
            }

            // Affichage de la note personnelle sur 5 étoiles
            if (movie.getPersonalRating() > 0) {
                txtRating.setText("Ma note : " + movie.getPersonalRating() + "/5 ⭐");
                txtRating.setVisibility(View.VISIBLE);
            } else {
                // Si pas encore de note personnelle, on affiche la note globale TMDB
                txtRating.setText("Note TMDB : " + movie.getVoteAverage() + "/10");
                txtRating.setVisibility(View.VISIBLE);
            }

            // Chargement de l'image de l'affiche depuis l'URL de l'API TMDB avec Glide
            String posterUrl = "https://image.tmdb.org/t/p/w500" + movie.getPosterPath();
            Glide.with(itemView.getContext())
                    .load(posterUrl)
                    .placeholder(android.R.drawable.ic_menu_gallery) // Image temporaire pendant le chargement
                    .error(android.R.drawable.ic_menu_report_image)     // Image en cas d'erreur réseau
                    .into(imgPoster);

            // Gestion du clic sur l'élément de la liste
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(movie);
                }
            });
        }
    }
}
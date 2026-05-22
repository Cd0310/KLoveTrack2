package com.tp.k_lovetrack;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class StorageManager {
    private static final String FILE_NAME = "k_drama_collection.json";

    public static void saveCollection(Context context, List<Movie> movieList) {
        try {
            JSONArray array = new JSONArray();
            for (Movie m : movieList) { array.put(m.toJsonObject()); }
            FileOutputStream fos = context.openFileOutput(FILE_NAME, Context.MODE_PRIVATE);
            fos.write(array.toString().getBytes());
            fos.close();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static List<Movie> loadCollection(Context context) {
        List<Movie> list = new ArrayList<>();
        try {
            FileInputStream fis = context.openFileInput(FILE_NAME);
            int size = fis.available();
            byte[] buffer = new byte[size];
            fis.read(buffer);
            fis.close();
            JSONArray array = new JSONArray(new String(buffer, "UTF-8"));
            for (int i = 0; i < array.length(); i++) {
                list.add(Movie.fromJsonObject(array.getJSONObject(i)));
            }
        } catch (IOException ignored) {
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public static void saveOrUpdate(Context context, Movie movie) {
        List<Movie> list = loadCollection(context);
        boolean exist = false;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId().equals(movie.getId())) {
                list.set(i, movie);
                exist = true;
                break;
            }
        }
        if (!exist) list.add(movie);
        saveCollection(context, list);
    }

    public static void delete(Context context, String id) {
        List<Movie> list = loadCollection(context);
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId().equals(id)) {
                list.remove(i);
                break;
            }
        }
        saveCollection(context, list);
    }
}
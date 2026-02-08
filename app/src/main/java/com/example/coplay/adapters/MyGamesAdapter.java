package com.example.coplay.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.coplay.R;
import com.example.coplay.models.Game;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for displaying the user's game library (My Games tab)
 */
public class MyGamesAdapter extends RecyclerView.Adapter<MyGamesAdapter.GameViewHolder> {

    private List<Game> games = new ArrayList<>();
    private final OnGameActionListener listener;

    public interface OnGameActionListener {
        void onRemoveGame(Game game);
        void onGameClick(Game game);
    }

    public MyGamesAdapter(OnGameActionListener listener) {
        this.listener = listener;
    }

    public void setGames(List<Game> games) {
        this.games = games != null ? games : new ArrayList<>();
        notifyDataSetChanged();
    }

    public List<Game> getGames() {
        return games;
    }

    @NonNull
    @Override
    public GameViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_my_game, parent, false);
        return new GameViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GameViewHolder holder, int position) {
        Game game = games.get(position);
        holder.bind(game, listener);
    }

    @Override
    public int getItemCount() {
        return games.size();
    }

    static class GameViewHolder extends RecyclerView.ViewHolder {
        private final TextView gameInitial;
        private final TextView gameName;
        private final TextView gameCategory;
        private final MaterialButton removeButton;

        public GameViewHolder(@NonNull View itemView) {
            super(itemView);
            gameInitial = itemView.findViewById(R.id.game_initial);
            gameName = itemView.findViewById(R.id.game_name);
            gameCategory = itemView.findViewById(R.id.game_category);
            removeButton = itemView.findViewById(R.id.remove_button);
        }

        public void bind(Game game, OnGameActionListener listener) {
            String name = game.getName();
            gameName.setText(name);
            gameCategory.setText(game.getCategory());

            // Set game initial
            if (name != null && !name.isEmpty()) {
                gameInitial.setText(String.valueOf(name.charAt(0)).toUpperCase());
            }

            // Click listeners
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onGameClick(game);
                }
            });

            removeButton.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onRemoveGame(game);
                }
            });
        }
    }
}

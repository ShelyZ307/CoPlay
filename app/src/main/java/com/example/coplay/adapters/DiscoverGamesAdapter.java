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
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Adapter for displaying games to discover/add (Discover tab)
 */
public class DiscoverGamesAdapter extends RecyclerView.Adapter<DiscoverGamesAdapter.GameViewHolder> {

    private List<Game> games = new ArrayList<>();
    private Set<String> addedGameIds = new HashSet<>();
    private final OnGameActionListener listener;

    public interface OnGameActionListener {
        void onAddGame(Game game);
        void onGameClick(Game game);
    }

    public DiscoverGamesAdapter(OnGameActionListener listener) {
        this.listener = listener;
    }

    public void setGames(List<Game> games) {
        this.games = games != null ? games : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void setAddedGameIds(Set<String> addedGameIds) {
        this.addedGameIds = addedGameIds != null ? addedGameIds : new HashSet<>();
        notifyDataSetChanged();
    }

    public void updateAddedGameIds(Set<String> addedGameIds) {
        this.addedGameIds = addedGameIds != null ? addedGameIds : new HashSet<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public GameViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_discover_game, parent, false);
        return new GameViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GameViewHolder holder, int position) {
        Game game = games.get(position);
        boolean isAdded = addedGameIds.contains(game.getGameId());
        holder.bind(game, isAdded, listener);
    }

    @Override
    public int getItemCount() {
        return games.size();
    }

    static class GameViewHolder extends RecyclerView.ViewHolder {
        private final TextView gameInitial;
        private final TextView gameName;
        private final TextView gameCategory;
        private final TextView addedIndicator;
        private final MaterialButton addButton;

        public GameViewHolder(@NonNull View itemView) {
            super(itemView);
            gameInitial = itemView.findViewById(R.id.game_initial);
            gameName = itemView.findViewById(R.id.game_name);
            gameCategory = itemView.findViewById(R.id.game_category);
            addedIndicator = itemView.findViewById(R.id.added_indicator);
            addButton = itemView.findViewById(R.id.add_button);
        }

        public void bind(Game game, boolean isAdded, OnGameActionListener listener) {
            String name = game.getName();
            gameName.setText(name);
            gameCategory.setText(game.getCategory());

            // Set game initial
            if (name != null && !name.isEmpty()) {
                gameInitial.setText(String.valueOf(name.charAt(0)).toUpperCase());
            }

            // Show/hide added state
            if (isAdded) {
                addedIndicator.setVisibility(View.VISIBLE);
                addButton.setVisibility(View.GONE);
            } else {
                addedIndicator.setVisibility(View.GONE);
                addButton.setVisibility(View.VISIBLE);
            }

            // Click listeners
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onGameClick(game);
                }
            });

            addButton.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onAddGame(game);
                }
            });
        }
    }
}

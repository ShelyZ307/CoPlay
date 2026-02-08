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

public class FavoriteGamesAdapter extends RecyclerView.Adapter<FavoriteGamesAdapter.GameViewHolder> {

    private List<Game> games;
    private final OnGameActionListener listener;

    public interface OnGameActionListener {
        void onRemove(Game game);
    }

    public FavoriteGamesAdapter(OnGameActionListener listener) {
        this.games = new ArrayList<>();
        this.listener = listener;
    }

    public void setGames(List<Game> games) {
        this.games = games;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public GameViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_favorite_game, parent, false);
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
        private final TextView nameText;
        private final TextView categoryText;
        private final MaterialButton removeButton;

        public GameViewHolder(@NonNull View itemView) {
            super(itemView);
            nameText = itemView.findViewById(R.id.game_name);
            categoryText = itemView.findViewById(R.id.game_category);
            removeButton = itemView.findViewById(R.id.remove_button);
        }

        public void bind(Game game, OnGameActionListener listener) {
            nameText.setText(game.getName());
            categoryText.setText(game.getCategory());

            removeButton.setOnClickListener(v -> listener.onRemove(game));
        }
    }
}

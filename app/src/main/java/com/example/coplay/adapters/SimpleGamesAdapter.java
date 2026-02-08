package com.example.coplay.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.coplay.R;
import com.example.coplay.models.Game;

import java.util.ArrayList;
import java.util.List;

public class SimpleGamesAdapter extends RecyclerView.Adapter<SimpleGamesAdapter.GameViewHolder> {

    private List<Game> games;

    public SimpleGamesAdapter() {
        this.games = new ArrayList<>();
    }

    public void setGames(List<Game> games) {
        this.games = games;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public GameViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_game_simple, parent, false);
        return new GameViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GameViewHolder holder, int position) {
        Game game = games.get(position);
        holder.bind(game);
    }

    @Override
    public int getItemCount() {
        return games.size();
    }

    static class GameViewHolder extends RecyclerView.ViewHolder {
        private final TextView nameText;
        private final TextView categoryText;

        public GameViewHolder(@NonNull View itemView) {
            super(itemView);
            nameText = itemView.findViewById(R.id.game_name);
            categoryText = itemView.findViewById(R.id.game_category);
        }

        public void bind(Game game) {
            nameText.setText(game.getName());
            categoryText.setText(game.getCategory());
        }
    }
}

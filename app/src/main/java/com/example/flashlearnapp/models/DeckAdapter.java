package com.example.flashlearnapp.models;

import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import com.example.flashlearnapp.R;
import java.util.List;

public class DeckAdapter extends RecyclerView.Adapter<DeckAdapter.ViewHolder> {
    private List<Deck> deckList;
    private OnDeckClickListener listener;

    public interface OnDeckClickListener { void onDeckClick(Deck deck); }

    public DeckAdapter(List<Deck> deckList, OnDeckClickListener listener) {
        this.deckList = deckList;
        this.listener = listener;
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_deck, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Deck deck = deckList.get(position);
        holder.tv.setText(deck.name + " (" + deck.cards.size() + ")");

        // Apply the Color to the whole card
        try {
            holder.cv.setCardBackgroundColor(Color.parseColor(deck.colorHex));
        } catch (Exception e) {
            holder.cv.setCardBackgroundColor(Color.parseColor("#3498DB")); // Fallback to Blue
        }

        // Handle the Image (if you took a photo)
        if (deck.thumbnailPath != null) {
            holder.iv.setImageBitmap(BitmapFactory.decodeFile(deck.thumbnailPath));
            holder.iv.setVisibility(View.VISIBLE);
        } else {
            holder.iv.setImageDrawable(null);
            holder.iv.setVisibility(View.GONE); // Hides image so the color shows purely
        }

        holder.cv.setOnClickListener(v -> listener.onDeckClick(deck));
    }

    @Override public int getItemCount() { return deckList.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tv; ImageView iv; CardView cv;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cv = (CardView) itemView; // The CardView is now the root layout
            tv = itemView.findViewById(R.id.tvDeckName);
            iv = itemView.findViewById(R.id.ivDeckThumbnail);
        }
    }
}
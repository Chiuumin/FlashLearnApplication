package com.example.flashlearnapp.models;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.flashlearnapp.R;
import java.util.List;

public class FlashcardAdapter extends RecyclerView.Adapter<FlashcardAdapter.VH> {
    private List<Flashcard> cards;
    private OnCardInteractionListener listener;

    // We expanded the listener to handle both Edit and Delete
    public interface OnCardInteractionListener {
        void onDeleteClick(int position);
        void onEditClick(int position, Flashcard card);
    }

    public FlashcardAdapter(List<Flashcard> cards, OnCardInteractionListener listener) {
        this.cards = cards;
        this.listener = listener;
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_flashcard, p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int i) {
        Flashcard currentCard = cards.get(i);
        h.q.setText(currentCard.question);
        h.a.setText(currentCard.answer);

        h.btnDelete.setOnClickListener(v -> listener.onDeleteClick(i));
        h.btnEdit.setOnClickListener(v -> listener.onEditClick(i, currentCard));
    }

    @Override public int getItemCount() { return cards.size(); }

    public static class VH extends RecyclerView.ViewHolder {
        TextView q, a;
        ImageButton btnDelete, btnEdit;

        public VH(View v) {
            super(v);
            q = v.findViewById(R.id.tvQuestion);
            a = v.findViewById(R.id.tvAnswer);
            btnDelete = v.findViewById(R.id.btnDeleteCard);
            btnEdit = v.findViewById(R.id.btnEditCard); // Added the new button
        }
    }
}
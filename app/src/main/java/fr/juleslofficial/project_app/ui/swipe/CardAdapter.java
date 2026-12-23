package fr.juleslofficial.project_app.ui.swipe;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import fr.juleslofficial.project_app.data.auth.model.Discovery;
import fr.juleslofficial.project_app.databinding.ItemCardBinding;

/** Relie la liste des cartes du deck aux vues. Un RecyclerView.Adapter classique. */
public class CardAdapter extends RecyclerView.Adapter<CardAdapter.Holder> {

    private final List<Discovery> items = new ArrayList<>();

    /** Ajoute à la fin, sans toucher aux cartes déjà affichées (la pile ne saute pas). */
    public void addItems(List<Discovery> newItems) {
        int start = items.size();
        items.addAll(newItems);
        notifyItemRangeInserted(start, newItems.size());
    }

    public Discovery getItem(int position) {
        return items.get(position);
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCardBinding binding = ItemCardBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new Holder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Discovery card = items.get(position);
        holder.binding.title.setText(card.getTitle());
        // Le pitch de l'IA s'il y en a un, sinon le résumé TMDB.
        holder.binding.overview.setText(card.getPitch() != null ? card.getPitch() : card.getOverview());
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ItemCardBinding binding;

        Holder(ItemCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}

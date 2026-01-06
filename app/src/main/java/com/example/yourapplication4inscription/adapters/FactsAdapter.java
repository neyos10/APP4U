package com.example.yourapplication4inscription.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.yourapplication4inscription.R;
import java.util.List;

public class FactsAdapter extends RecyclerView.Adapter<FactsAdapter.FactViewHolder> {

    private final List<String> facts;

    public FactsAdapter(List<String> facts) {
        this.facts = facts;
    }

    @NonNull
    @Override
    public FactViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_university_fact, parent, false);
        return new FactViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FactViewHolder holder, int position) {
        holder.tvFactText.setText(facts.get(position));
    }

    @Override
    public int getItemCount() {
        return facts.size();
    }

    static class FactViewHolder extends RecyclerView.ViewHolder {
        TextView tvFactText;

        public FactViewHolder(@NonNull View itemView) {
            super(itemView);
            tvFactText = itemView.findViewById(R.id.tvFactText);
        }
    }
}

package com.tya.lostandfound;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class ReportAdapter extends RecyclerView.Adapter<ReportAdapter.ViewHolder> {

    public interface OnItemClick {
        void onClick(Report report);
    }

    private final List<Report> reports;
    private final OnItemClick listener;

    public ReportAdapter(List<Report> reports, OnItemClick listener) {
        this.reports = reports;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_report, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Report r = reports.get(position);
        Context ctx = holder.itemView.getContext();

        holder.tvName.setText(r.itemName);
        holder.tvDate.setText(r.date);

        if (r.resolved) {
            holder.tvStatus.setText("Returned");
            holder.card.setCardBackgroundColor(ContextCompat.getColor(ctx, R.color.lf_sky));
            holder.tvStatus.getBackground().mutate()
                    .setTint(ContextCompat.getColor(ctx, R.color.lf_gray));
        } else {
            boolean isLost = "Lost".equals(r.type);
            holder.tvStatus.setText(r.type);
            holder.card.setCardBackgroundColor(ContextCompat.getColor(ctx,
                    isLost ? R.color.lf_pink : R.color.lf_steel));
            holder.tvStatus.getBackground().mutate().setTint(ContextCompat.getColor(ctx,
                    isLost ? R.color.lf_red : R.color.lf_navy));
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onClick(r);
        });
    }

    @Override
    public int getItemCount() {
        return reports.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView card;
        TextView tvName, tvDate, tvStatus;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            card = itemView.findViewById(R.id.cardItem);
            tvName = itemView.findViewById(R.id.tvItemName);
            tvDate = itemView.findViewById(R.id.tvItemDate);
            tvStatus = itemView.findViewById(R.id.tvItemStatus);
        }
    }
}
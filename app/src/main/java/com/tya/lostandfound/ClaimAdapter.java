package com.tya.lostandfound;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ClaimAdapter extends RecyclerView.Adapter<ClaimAdapter.ViewHolder> {

    public interface OnDecision {
        void onDecision(Claim claim, String newStatus);
    }

    private final List<Claim> claims;
    private final OnDecision listener; // null = hanya lihat (My Claims)

    public ClaimAdapter(List<Claim> claims) {
        this(claims, null);
    }

    public ClaimAdapter(List<Claim> claims, OnDecision listener) {
        this.claims = claims;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_claim, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Claim c = claims.get(position);
        Context ctx = holder.itemView.getContext();

        holder.tvName.setText(c.itemName);
        holder.tvDate.setText("Claimed on " + c.claimDate);
        holder.tvProof.setText("Proof: " + c.proof);
        holder.tvStatus.setText(c.status);

        int color = "Approved".equals(c.status) ? R.color.lf_navy
                : "Rejected".equals(c.status) ? R.color.lf_red
                : R.color.lf_steel;
        holder.tvStatus.getBackground().mutate().setTint(ContextCompat.getColor(ctx, color));

        boolean manage = listener != null;
        holder.tvBy.setVisibility(manage ? View.VISIBLE : View.GONE);
        if (manage) {
            String phone = c.claimantPhone == null ? "-" : c.claimantPhone;
            holder.tvBy.setText("By " + c.claimantName + " (" + phone + ")");
        }

        boolean showActions = manage && "Pending".equals(c.status);
        holder.layoutActions.setVisibility(showActions ? View.VISIBLE : View.GONE);
        if (showActions) {
            holder.btnApprove.setOnClickListener(v -> listener.onDecision(c, "Approved"));
            holder.btnReject.setOnClickListener(v -> listener.onDecision(c, "Rejected"));
        }
    }

    @Override
    public int getItemCount() {
        return claims.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvDate, tvProof, tvStatus, tvBy;
        LinearLayout layoutActions;
        Button btnApprove, btnReject;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvClaimName);
            tvDate = itemView.findViewById(R.id.tvClaimDate);
            tvProof = itemView.findViewById(R.id.tvClaimProof);
            tvStatus = itemView.findViewById(R.id.tvClaimStatus);
            tvBy = itemView.findViewById(R.id.tvClaimBy);
            layoutActions = itemView.findViewById(R.id.layoutActions);
            btnApprove = itemView.findViewById(R.id.btnApprove);
            btnReject = itemView.findViewById(R.id.btnReject);
        }
    }
}
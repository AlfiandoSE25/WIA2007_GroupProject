package com.um.earthguardianum.modules.m3_gamification;

import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.um.earthguardianum.R;
import com.um.earthguardianum.core.models.Badge;

import java.util.ArrayList;
import java.util.List;

public class BadgesAdapter extends RecyclerView.Adapter<BadgesAdapter.ViewHolder> {

    private List<Badge> badgeList = new ArrayList<>();

    public void setBadgeList(List<Badge> list) {
        this.badgeList = list != null ? list : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_badge, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Badge badge = badgeList.get(position);

        holder.tvBadgeName.setText(badge.getName());
        holder.tvBadgeDesc.setText(badge.getDescription());
        holder.ivBadgeIcon.setImageResource(badge.getIconResId());

        if (badge.isUnlocked()) {
            holder.tvBadgeStatus.setText("✅ Unlocked");
            holder.tvBadgeStatus.setTextColor(androidx.core.content.ContextCompat.getColor(holder.itemView.getContext(), com.um.earthguardianum.R.color.eco_primary));
            holder.ivBadgeLock.setVisibility(View.GONE);
            holder.ivBadgeIcon.setColorFilter(null);
            holder.cardBadge.setStrokeColor(androidx.core.content.ContextCompat.getColor(holder.itemView.getContext(), com.um.earthguardianum.R.color.eco_accent));
        } else {
            holder.tvBadgeStatus.setText("🔒 Locked");
            holder.tvBadgeStatus.setTextColor(androidx.core.content.ContextCompat.getColor(holder.itemView.getContext(), com.um.earthguardianum.R.color.eco_text_muted));
            holder.ivBadgeLock.setVisibility(View.VISIBLE);

            ColorMatrix matrix = new ColorMatrix();
            matrix.setSaturation(0f);
            holder.ivBadgeIcon.setColorFilter(new ColorMatrixColorFilter(matrix));
            holder.cardBadge.setStrokeColor(androidx.core.content.ContextCompat.getColor(holder.itemView.getContext(), com.um.earthguardianum.R.color.eco_outline));
        }
    }

    @Override
    public int getItemCount() {
        return badgeList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardBadge;
        ImageView ivBadgeIcon, ivBadgeLock;
        TextView tvBadgeName, tvBadgeStatus, tvBadgeDesc;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardBadge = itemView.findViewById(R.id.card_badge);
            ivBadgeIcon = itemView.findViewById(R.id.iv_badge_icon);
            ivBadgeLock = itemView.findViewById(R.id.iv_badge_lock);
            tvBadgeName = itemView.findViewById(R.id.tv_badge_name);
            tvBadgeStatus = itemView.findViewById(R.id.tv_badge_status);
            tvBadgeDesc = itemView.findViewById(R.id.tv_badge_desc);
        }
    }
}
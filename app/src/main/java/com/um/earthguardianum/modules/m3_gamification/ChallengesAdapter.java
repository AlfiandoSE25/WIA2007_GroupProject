package com.um.earthguardianum.modules.m3_gamification;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.um.earthguardianum.R;
import com.um.earthguardianum.core.models.Challenge;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ChallengesAdapter extends RecyclerView.Adapter<ChallengesAdapter.ViewHolder> {

    public interface OnChallengeActionListener {
        void onIncrementProgress(Challenge challenge);
    }

    private List<Challenge> challengeList = new ArrayList<>();
    private OnChallengeActionListener actionListener;

    public void setChallengeList(List<Challenge> list) {
        this.challengeList = list != null ? list : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void setActionListener(OnChallengeActionListener listener) {
        this.actionListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_challenge, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Challenge challenge = challengeList.get(position);

        holder.tvIcon.setText(challenge.getIconEmoji());
        holder.tvTitle.setText(challenge.getTitle());
        holder.tvDesc.setText(challenge.getDescription());
        holder.tvType.setText(challenge.getType() != null ? challenge.getType().toUpperCase() : "CAMPUS");
        holder.tvReward.setText(String.format(Locale.US, "+%d Pts", challenge.getRewardPoints()));

        int current = challenge.getCurrentProgress();
        int target = challenge.getTargetCount();
        int pct = target > 0 ? (int) Math.min(100, Math.round(((double) current / target) * 100)) : 0;

        holder.tvProgressText.setText(String.format(Locale.US, "%d / %d", current, target));
        holder.progressIndicator.setProgressCompat(pct, true);

        // Format countdown timer
        long millisLeft = challenge.getExpiryTimestamp() - System.currentTimeMillis();
        if (millisLeft > 0) {
            long hours = (millisLeft / (1000 * 60 * 60)) % 24;
            long days = millisLeft / (1000 * 60 * 60 * 24);
            if (days > 0) {
                holder.tvTimer.setText(String.format(Locale.US, "⏱️ %dd %dh remaining", days, hours));
            } else {
                holder.tvTimer.setText(String.format(Locale.US, "⏱️ %dh remaining", hours));
            }
        } else {
            holder.tvTimer.setText("⏱️ Challenge Expired");
        }

        if (challenge.isCompleted()) {
            holder.tvProgressText.setText("✅ Completed");
            holder.tvProgressText.setTextColor(androidx.core.content.ContextCompat.getColor(holder.itemView.getContext(), com.um.earthguardianum.R.color.eco_primary));
            holder.btnAction.setText("✅ Completed");
            holder.btnAction.setEnabled(false);
            holder.btnAction.setStrokeColor(ColorStateList.valueOf(androidx.core.content.ContextCompat.getColor(holder.itemView.getContext(), com.um.earthguardianum.R.color.eco_primary)));
            holder.btnAction.setTextColor(androidx.core.content.ContextCompat.getColor(holder.itemView.getContext(), com.um.earthguardianum.R.color.eco_primary));
        } else {
            holder.tvProgressText.setTextColor(androidx.core.content.ContextCompat.getColor(holder.itemView.getContext(), com.um.earthguardianum.R.color.eco_text_dark));
            holder.btnAction.setText("+1 Log Progress");
            holder.btnAction.setEnabled(true);
            holder.btnAction.setStrokeColor(ColorStateList.valueOf(androidx.core.content.ContextCompat.getColor(holder.itemView.getContext(), com.um.earthguardianum.R.color.eco_primary)));
            holder.btnAction.setTextColor(androidx.core.content.ContextCompat.getColor(holder.itemView.getContext(), com.um.earthguardianum.R.color.eco_primary));

            holder.btnAction.setOnClickListener(v -> {
                if (actionListener != null) {
                    actionListener.onIncrementProgress(challenge);
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return challengeList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardChallenge;
        TextView tvIcon, tvTitle, tvType, tvDesc, tvReward, tvTimer, tvProgressText;
        LinearProgressIndicator progressIndicator;
        MaterialButton btnAction;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardChallenge = itemView.findViewById(R.id.card_challenge);
            tvIcon = itemView.findViewById(R.id.tv_challenge_icon);
            tvTitle = itemView.findViewById(R.id.tv_challenge_title);
            tvType = itemView.findViewById(R.id.tv_challenge_type);
            tvDesc = itemView.findViewById(R.id.tv_challenge_desc);
            tvReward = itemView.findViewById(R.id.tv_challenge_reward);
            tvTimer = itemView.findViewById(R.id.tv_challenge_timer);
            tvProgressText = itemView.findViewById(R.id.tv_challenge_progress_text);
            progressIndicator = itemView.findViewById(R.id.progress_challenge);
            btnAction = itemView.findViewById(R.id.btn_action_challenge);
        }
    }
}
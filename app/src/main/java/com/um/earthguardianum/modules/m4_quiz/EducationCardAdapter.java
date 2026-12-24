package com.um.earthguardianum.modules.m4_quiz;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.um.earthguardianum.R;
import com.um.earthguardianum.core.models.ClimateCard;

import java.util.ArrayList;
import java.util.List;

public class EducationCardAdapter extends RecyclerView.Adapter<EducationCardAdapter.ViewHolder> {

    private List<ClimateCard> cardList = new ArrayList<>();

    public void setCardList(List<ClimateCard> list) {
        this.cardList = list != null ? list : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_education_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ClimateCard item = cardList.get(position);

        holder.tvCategory.setText(item.getCategory());
        holder.tvIcon.setText(item.getIconEmoji());
        holder.tvTitle.setText(item.getTitle());
        holder.tvSubtitle.setText(item.getSubtitle());
        holder.tvDescription.setText(item.getDescription());
        holder.tvTip.setText(item.getTip());
    }

    @Override
    public int getItemCount() {
        return cardList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategory, tvIcon, tvTitle, tvSubtitle, tvDescription, tvTip;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategory = itemView.findViewById(R.id.tv_card_category);
            tvIcon = itemView.findViewById(R.id.tv_card_icon);
            tvTitle = itemView.findViewById(R.id.tv_card_title);
            tvSubtitle = itemView.findViewById(R.id.tv_card_subtitle);
            tvDescription = itemView.findViewById(R.id.tv_card_description);
            tvTip = itemView.findViewById(R.id.tv_card_tip);
        }
    }
}
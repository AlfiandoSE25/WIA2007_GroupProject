package com.um.earthguardianum.modules.m5_aicoach;

import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.um.earthguardianum.R;

import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.Holder> {

    public static class Message {
        final String text;      // shown on screen
        final String apiText;   // sent to the AI
        final boolean fromUser;

        Message(String text, boolean fromUser) {
            this(text, text, fromUser);
        }

        Message(String text, String apiText, boolean fromUser) {
            this.text = text;
            this.apiText = apiText;
            this.fromUser = fromUser;
        }
    }

    private final List<Message> messages;

    ChatAdapter(List<Message> messages) {
        this.messages = messages;
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView text;

        Holder(View view) {
            super(view);
            text = view.findViewById(R.id.tv_message);
        }
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_chat_message, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Message m = messages.get(position);
        holder.text.setText(m.text);

        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) holder.text.getLayoutParams();
        params.gravity = m.fromUser ? Gravity.END : Gravity.START;
        holder.text.setLayoutParams(params);

        holder.text.setBackgroundResource(m.fromUser ? R.drawable.m5_bubble_user : R.drawable.m5_bubble_ai);
        holder.text.setTextColor(ContextCompat.getColor(holder.text.getContext(),
                m.fromUser ? android.R.color.white : R.color.eco_text_dark));
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }
}

package com.example.sit305_task81_llmchatbot;

import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.MessageViewHolder> {

    private List<Message> messageList;

    public MessageAdapter(List<Message> messageList) {
        this.messageList = messageList;
    }

    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_message, parent, false);
        return new MessageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position) {
        Message message = messageList.get(position);

        holder.textViewMessage.setText(message.getText());
        holder.textViewTimestamp.setText(message.getTimestamp());

        LinearLayout.LayoutParams params =
                (LinearLayout.LayoutParams) holder.messageBubbleLayout.getLayoutParams();

        if ("user".equals(message.getSender())) {
            holder.messageItemRoot.setGravity(Gravity.END);
            holder.messageBubbleLayout.setBackgroundColor(0xFFE0E0E0);
            params.setMargins(80, 0, 0, 0);
        } else {
            holder.messageItemRoot.setGravity(Gravity.START);
            holder.messageBubbleLayout.setBackgroundColor(0xFFE0E0E0);
            params.setMargins(0, 0, 80, 0);
        }

        holder.messageBubbleLayout.setLayoutParams(params);
    }

    @Override
    public int getItemCount() {
        return messageList.size();
    }

    public static class MessageViewHolder extends RecyclerView.ViewHolder {

        LinearLayout messageItemRoot;
        LinearLayout messageBubbleLayout;
        TextView textViewMessage;
        TextView textViewTimestamp;

        public MessageViewHolder(@NonNull View itemView) {
            super(itemView);

            messageItemRoot = itemView.findViewById(R.id.messageItemRoot);
            messageBubbleLayout = itemView.findViewById(R.id.messageBubbleLayout);
            textViewMessage = itemView.findViewById(R.id.textViewMessage);
            textViewTimestamp = itemView.findViewById(R.id.textViewTimestamp);
        }
    }
}
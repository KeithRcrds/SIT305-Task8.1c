package com.example.sit305_task81_llmchatbot;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ChatFragment extends Fragment {

    private String username;

    private RecyclerView recyclerViewMessages;
    private EditText editTextMessage;
    private Button buttonSend;

    private MessageAdapter messageAdapter;
    private ArrayList<Message> messageList;

    private AppDatabase database;
    private ExecutorService executorService;
    private OpenAIHelper openAIHelper;

    public ChatFragment() {
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        return inflater.inflate(R.layout.fragment_chat, container, false);
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState
    ) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            username = getArguments().getString("username");
        }

        recyclerViewMessages = view.findViewById(R.id.recyclerViewMessages);
        editTextMessage = view.findViewById(R.id.editTextMessage);
        buttonSend = view.findViewById(R.id.buttonSend);

        database = AppDatabase.getInstance(requireContext());
        executorService = Executors.newSingleThreadExecutor();
        openAIHelper = new OpenAIHelper();

        messageList = new ArrayList<>();
        messageAdapter = new MessageAdapter(messageList);

        recyclerViewMessages.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerViewMessages.setAdapter(messageAdapter);

        loadMessagesFromDatabase();

        buttonSend.setOnClickListener(v -> sendUserMessage());
    }

    private void loadMessagesFromDatabase() {
        executorService.execute(() -> {
            List<Message> savedMessages = database.messageDao().getMessagesByUsername(username);

            requireActivity().runOnUiThread(() -> {
                messageList.clear();
                messageList.addAll(savedMessages);
                messageAdapter.notifyDataSetChanged();

                if (messageList.isEmpty()) {
                    addMessage("Welcome " + username + "!", "bot");
                } else {
                    recyclerViewMessages.scrollToPosition(messageList.size() - 1);
                }
            });
        });
    }

    private void sendUserMessage() {
        String userText = editTextMessage.getText().toString().trim();

        if (TextUtils.isEmpty(userText)) {
            editTextMessage.setError("Please enter a message");
            return;
        }

        addMessage(userText, "user");
        editTextMessage.setText("");

        openAIHelper.sendMessageToAI(userText, new OpenAIHelper.AIResponseCallback() {
            @Override
            public void onSuccess(String reply) {
                requireActivity().runOnUiThread(() -> {
                    addMessage(reply, "bot");
                });
            }

            @Override
            public void onError(String errorMessage) {
                requireActivity().runOnUiThread(() -> {
                    addMessage("Error: " + errorMessage, "bot");
                });
            }
        });
    }

    private void addMessage(String text, String sender) {
        String currentTime = new SimpleDateFormat("HH:mm", Locale.getDefault())
                .format(new Date());

        Message message = new Message(username, text, sender, currentTime);

        messageList.add(message);
        messageAdapter.notifyItemInserted(messageList.size() - 1);
        recyclerViewMessages.scrollToPosition(messageList.size() - 1);

        saveMessageToDatabase(message);
    }

    private void saveMessageToDatabase(Message message) {
        executorService.execute(() -> database.messageDao().insertMessage(message));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();

        if (executorService != null) {
            executorService.shutdown();
        }
    }
}
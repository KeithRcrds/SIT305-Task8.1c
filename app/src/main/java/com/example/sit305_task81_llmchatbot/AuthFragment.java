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
import androidx.navigation.Navigation;

public class AuthFragment extends Fragment {

    private EditText editTextUsername;
    private Button buttonGo;

    public AuthFragment() {
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        return inflater.inflate(R.layout.fragment_auth, container, false);
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState
    ) {
        super.onViewCreated(view, savedInstanceState);

        editTextUsername = view.findViewById(R.id.editTextUsername);
        buttonGo = view.findViewById(R.id.buttonGo);

        buttonGo.setOnClickListener(v -> {
            String username = editTextUsername.getText().toString().trim();

            if (TextUtils.isEmpty(username)) {
                editTextUsername.setError("Please enter username");
                return;
            }

            Bundle bundle = new Bundle();
            bundle.putString("username", username);

            Navigation.findNavController(view)
                    .navigate(R.id.action_authFragment_to_chatFragment, bundle);
        });
    }
}
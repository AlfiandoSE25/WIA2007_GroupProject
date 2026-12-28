package com.um.earthguardianum.modules.m5_aicoach;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.um.earthguardianum.R;

import java.util.ArrayList;
import java.util.List;

/** FR 5.1 to 5.3: personalised tips, AI assistant and faculty summary. */
public class AiCoachFragment extends Fragment {

    private final List<ChatAdapter.Message> history = new ArrayList<>();
    private GeminiApiService gemini;
    private ChatAdapter adapter;
    private RecyclerView list;
    private EditText input;
    private View sendButton;
    private View typing;
    private View emptyState;
    private boolean waiting;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_ai_coach, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        gemini = new GeminiApiService();
        waiting = false;
        list = view.findViewById(R.id.rv_chat);
        input = view.findViewById(R.id.et_message);
        sendButton = view.findViewById(R.id.btn_send);
        typing = view.findViewById(R.id.tv_typing);
        emptyState = view.findViewById(R.id.tv_empty);
        updateEmptyState();

        adapter = new ChatAdapter(history);
        LinearLayoutManager manager = new LinearLayoutManager(requireContext());
        manager.setStackFromEnd(true);
        list.setLayoutManager(manager);
        list.setAdapter(adapter);

        sendButton.setOnClickListener(v -> send(input.getText().toString()));
        bindPrompt(view, R.id.chip_transport, "How can I commute around UM with less carbon?");
        bindPrompt(view, R.id.chip_energy, "How can I save energy in my room?");
        bindPrompt(view, R.id.chip_waste, "How can I reduce waste on campus?");

        view.findViewById(R.id.chip_tips).setOnClickListener(v -> requestTips());

        view.findViewById(R.id.chip_summary).setOnClickListener(v -> showFacultySummary());

        keepClearOfSystemBarsAndKeyboard(view);
    }

    private void bindPrompt(View root, int id, String question) {
        root.findViewById(id).setOnClickListener(v -> send(question));
    }

    private void send(String raw) {
        String text = raw.trim();
        if (text.isEmpty() || waiting) return;

        input.setText("");
        ask(new ChatAdapter.Message(text, true), text);
    }

    private void requestTips() {
        if (waiting) return;
        setWaiting(true);
        new RecommendationService().buildPrompt(new RecommendationService.Callback() {
            @Override
            public void onReady(String prompt) {
                if (!isAdded()) return;
                ask(new ChatAdapter.Message("Give me my personalised tips", prompt, true), "");
            }

            @Override
            public void onError(String message) {
                if (!isAdded()) return;
                setWaiting(false);
                Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
            }
        });
    }

    /** Numbers are calculated in the app, not by the AI, so they stay exact. */
    private void showFacultySummary() {
        if (waiting) return;
        setWaiting(true);
        new FacultyAnalyticsService().loadReport(new FacultyAnalyticsService.Callback() {
            @Override
            public void onReady(String report) {
                if (!isAdded()) return;
                setWaiting(false);
                addMessage(new ChatAdapter.Message("Show the faculty summary", true));
                addMessage(new ChatAdapter.Message(report, false));
            }

            @Override
            public void onError(String message) {
                if (!isAdded()) return;
                setWaiting(false);
                Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
            }
        });
    }

    /** restoreText is put back in the input box if the request fails. */
    private void ask(ChatAdapter.Message question, String restoreText) {
        addMessage(question);
        setWaiting(true);

        gemini.send(history, new GeminiApiService.Callback() {
            @Override
            public void onSuccess(String reply) {
                if (!isAdded()) return;
                setWaiting(false);
                addMessage(new ChatAdapter.Message(reply, false));
            }

            @Override
            public void onError(String message) {
                if (!isAdded()) return;
                setWaiting(false);
                // Remove the unanswered question so the history stays user/model, user/model.
                int last = history.size() - 1;
                history.remove(last);
                adapter.notifyItemRemoved(last);
                updateEmptyState();
                input.setText(restoreText);
                Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void addMessage(ChatAdapter.Message message) {
        history.add(message);
        adapter.notifyItemInserted(history.size() - 1);
        updateEmptyState();
        list.scrollToPosition(history.size() - 1);
    }

    private void updateEmptyState() {
        emptyState.setVisibility(history.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void setWaiting(boolean value) {
        waiting = value;
        sendButton.setEnabled(!value);
        typing.setVisibility(value ? View.VISIBLE : View.GONE);
    }

    private void keepClearOfSystemBarsAndKeyboard(View root) {
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            View nav = requireActivity().findViewById(R.id.bottom_navigation);
            int navHeight = nav == null ? 0 : nav.getHeight();
            v.setPadding(0, bars.top, 0, Math.max(0, ime.bottom - navHeight));
            return insets;
        });
        ViewCompat.requestApplyInsets(root);
    }

    @Override
    public void onDestroyView() {
        gemini.shutdown();
        super.onDestroyView();
    }
}

package com.example.todolist.ui;

import android.app.Dialog;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import com.example.todolist.R;
import com.example.todolist.databinding.DialogAddTodoBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class AddTodoDialog extends DialogFragment {

    public interface Listener {
        void onTodoSubmitted(@NonNull String title);
    }

    private DialogAddTodoBinding binding;

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        binding = DialogAddTodoBinding.inflate(getLayoutInflater());

        return new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.dialog_add_title)
                .setView(binding.getRoot())
                .setPositiveButton(R.string.save, null)
                .setNegativeButton(R.string.cancel, null)
                .create();
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (!(dialog instanceof AlertDialog)) {
            return;
        }
        AlertDialog alertDialog = (AlertDialog) dialog;

        // Listener dipasang di sini (setelah listener internal Material terpasang)
        // supaya dialog tidak otomatis ditutup saat validasi gagal.
        alertDialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> submit());
        alertDialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                .setOnClickListener(v -> dismiss());
    }

    private void submit() {
        if (binding == null) {
            return;
        }
        CharSequence raw = binding.editTextTitle.getText();
        String title = raw == null ? "" : raw.toString().trim();

        if (title.isEmpty()) {
            binding.inputLayoutTitle.setError(getString(R.string.title_required));
            return;
        }

        binding.inputLayoutTitle.setError(null);

        if (getActivity() instanceof Listener) {
            ((Listener) getActivity()).onTodoSubmitted(title);
        }
        dismiss();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

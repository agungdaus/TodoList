package com.example.todolist.ui;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.todolist.data.Todo;
import com.example.todolist.databinding.ItemTodoBinding;

public class TodoAdapter extends ListAdapter<Todo, TodoAdapter.TodoViewHolder> {

    public interface Listener {
        void onToggle(@NonNull Todo todo);

        void onDelete(@NonNull Todo todo);
    }

    private static final DiffUtil.ItemCallback<Todo> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Todo>() {
                @Override
                public boolean areItemsTheSame(@NonNull Todo oldItem, @NonNull Todo newItem) {
                    return oldItem.getId() == newItem.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull Todo oldItem, @NonNull Todo newItem) {
                    return oldItem.equals(newItem);
                }
            };

    private final Listener listener;

    public TodoAdapter(@NonNull Listener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    @NonNull
    @Override
    public TodoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTodoBinding binding = ItemTodoBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new TodoViewHolder(binding, listener);
    }

    @Override
    public void onBindViewHolder(@NonNull TodoViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    public static class TodoViewHolder extends RecyclerView.ViewHolder {

        private final ItemTodoBinding binding;
        private final Listener listener;

        TodoViewHolder(@NonNull ItemTodoBinding binding, @NonNull Listener listener) {
            super(binding.getRoot());
            this.binding = binding;
            this.listener = listener;
        }

        void bind(@NonNull Todo todo) {
            binding.checkBoxDone.setOnCheckedChangeListener(null);
            binding.checkBoxDone.setText(todo.getTitle());
            binding.checkBoxDone.setChecked(todo.isDone());

            int flags = binding.checkBoxDone.getPaintFlags();
            if (todo.isDone()) {
                binding.checkBoxDone.setPaintFlags(flags | Paint.STRIKE_THRU_TEXT_FLAG);
                binding.checkBoxDone.setAlpha(0.6f);
            } else {
                binding.checkBoxDone.setPaintFlags(flags & ~Paint.STRIKE_THRU_TEXT_FLAG);
                binding.checkBoxDone.setAlpha(1f);
            }

            binding.checkBoxDone.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked != todo.isDone()) {
                    listener.onToggle(todo);
                }
            });

            binding.buttonDelete.setOnClickListener(v -> listener.onDelete(todo));
        }
    }
}

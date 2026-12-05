package com.example.todolist;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.todolist.data.Todo;
import com.example.todolist.databinding.ActivityMainBinding;
import com.example.todolist.ui.AddTodoDialog;
import com.example.todolist.ui.TodoAdapter;
import com.example.todolist.ui.TodoViewModel;
import com.google.android.material.chip.Chip;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

public class MainActivity extends AppCompatActivity
        implements TodoAdapter.Listener, AddTodoDialog.Listener {

    private ActivityMainBinding binding;
    private TodoViewModel viewModel;
    private TodoAdapter adapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);

        viewModel = new ViewModelProvider(this).get(TodoViewModel.class);

        setupList();
        setupFilters();
        setupFab();
        observeTodos();
    }

    private void setupList() {
        adapter = new TodoAdapter(this);
        binding.recyclerViewTodos.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerViewTodos.setAdapter(adapter);
    }

    private void setupFilters() {
        binding.chipAll.setOnClickListener(v -> viewModel.setFilter(TodoViewModel.Filter.ALL));
        binding.chipActive.setOnClickListener(v -> viewModel.setFilter(TodoViewModel.Filter.ACTIVE));
        binding.chipCompleted.setOnClickListener(v ->
                viewModel.setFilter(TodoViewModel.Filter.COMPLETED));
    }

    private void setupFab() {
        binding.fabAdd.setOnClickListener(v ->
                new AddTodoDialog().show(getSupportFragmentManager(), "AddTodoDialog"));
    }

    private void observeTodos() {
        viewModel.getVisibleTodos().observe(this, this::render);
    }

    private void render(@Nullable List<Todo> todos) {
        adapter.submitList(todos);

        boolean isEmpty = todos == null || todos.isEmpty();
        binding.textEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        binding.recyclerViewTodos.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        binding.textEmpty.setText(emptyMessageForCurrentFilter());
        updateSelectedChip();
    }

    private int emptyMessageForCurrentFilter() {
        switch (viewModel.currentFilter()) {
            case ACTIVE:
                return R.string.empty_active;
            case COMPLETED:
                return R.string.empty_completed;
            case ALL:
            default:
                return R.string.empty_all;
        }
    }

    private void updateSelectedChip() {
        Chip target;
        switch (viewModel.currentFilter()) {
            case ACTIVE:
                target = binding.chipActive;
                break;
            case COMPLETED:
                target = binding.chipCompleted;
                break;
            case ALL:
            default:
                target = binding.chipAll;
                break;
        }
        if (!target.isChecked()) {
            target.setChecked(true);
        }
    }

    // TodoAdapter.Listener

    @Override
    public void onToggle(@NonNull Todo todo) {
        viewModel.toggleTodo(todo);
    }

    @Override
    public void onDelete(@NonNull Todo todo) {
        viewModel.deleteTodo(todo);
        Snackbar.make(binding.root, R.string.todo_deleted, Snackbar.LENGTH_SHORT)
                .setAnchorView(binding.fabAdd)
                .show();
    }

    // AddTodoDialog.Listener

    @Override
    public void onTodoSubmitted(@NonNull String title) {
        if (!viewModel.addTodo(title)) {
            Snackbar.make(binding.root, R.string.title_required, Snackbar.LENGTH_SHORT)
                    .setAnchorView(binding.fabAdd)
                    .show();
        }
    }
}

package com.example.todolist.ui;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.example.todolist.data.AppDatabase;
import com.example.todolist.data.Todo;
import com.example.todolist.data.TodoRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TodoViewModel extends AndroidViewModel {

    public enum Filter {
        ALL,
        ACTIVE,
        COMPLETED
    }

    private final TodoRepository repository;

    private final MutableLiveData<Filter> filter = new MutableLiveData<>(Filter.ALL);

    private final LiveData<List<Todo>> allTodos;

    private final LiveData<List<Todo>> visibleTodos;

    public TodoViewModel(@NonNull Application application, @NonNull TodoRepository repository) {
        super(application);
        this.repository = repository;
        this.allTodos = repository.observeAll();
        this.visibleTodos = Transformations.switchMap(
                filter,
                currentFilter -> Transformations.map(allTodos, todos -> applyFilter(todos, currentFilter))
        );
    }

    public TodoViewModel(@NonNull Application application) {
        this(application, new TodoRepository(
                AppDatabase.getInstance(application).todoDao(),
                AppDatabase.diskIo()
        ));
    }

    @NonNull
    public LiveData<List<Todo>> getVisibleTodos() {
        return visibleTodos;
    }

    @NonNull
    public LiveData<Filter> getFilter() {
        return filter;
    }

    public boolean addTodo(@Nullable String rawTitle) {
        if (rawTitle == null) {
            return false;
        }
        String title = rawTitle.trim();
        if (title.isEmpty()) {
            return false;
        }
        repository.add(title);
        return true;
    }

    public void toggleTodo(@NonNull Todo todo) {
        repository.toggle(todo);
    }

    public void deleteTodo(@NonNull Todo todo) {
        repository.delete(todo);
    }

    public void restoreTodo(@NonNull Todo todo) {
        repository.restore(todo);
    }

    public void clearCompleted() {
        repository.clearCompleted();
    }

    public void setFilter(@NonNull Filter newFilter) {
        if (!newFilter.equals(filter.getValue())) {
            filter.setValue(newFilter);
        }
    }

    @NonNull
    public Filter currentFilter() {
        Filter value = filter.getValue();
        return value == null ? Filter.ALL : value;
    }

    @NonNull
    static List<Todo> applyFilter(@Nullable List<Todo> source, @NonNull Filter filter) {
        if (source == null) {
            return Collections.emptyList();
        }
        if (filter == Filter.ALL) {
            return source;
        }
        List<Todo> result = new ArrayList<>();
        for (Todo todo : source) {
            boolean matches = filter == Filter.COMPLETED ? todo.isDone() : !todo.isDone();
            if (matches) {
                result.add(todo);
            }
        }
        return result;
    }
}

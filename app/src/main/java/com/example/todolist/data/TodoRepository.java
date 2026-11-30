package com.example.todolist.data;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;

import java.util.List;
import java.util.concurrent.ExecutorService;

/**
 * Titik akses tunggal ke sumber data todo.
 * Semua operasi tulis dijalankan di disk IO executor, bukan di main thread.
 */
public class TodoRepository {

    private final TodoDao dao;
    private final ExecutorService executor;

    public TodoRepository(@NonNull TodoDao dao, @NonNull ExecutorService executor) {
        this.dao = dao;
        this.executor = executor;
    }

    @NonNull
    public LiveData<List<Todo>> observeAll() {
        return dao.observeAll();
    }

    public void add(@NonNull String title) {
        executor.execute(() -> dao.insert(new Todo(title)));
    }

    public void toggle(@NonNull Todo todo) {
        Todo updated = new Todo(
                todo.getId(),
                todo.getTitle(),
                !todo.isDone(),
                todo.getCreatedAt()
        );
        executor.execute(() -> dao.update(updated));
    }

    public void delete(@NonNull Todo todo) {
        executor.execute(() -> dao.delete(todo));
    }

    /**
     * Dipakai oleh aksi "Urungkan".
     * id ikut dikirim agar data yang dipulihkan identik dengan yang dihapus.
     */
    public void restore(@NonNull Todo todo) {
        executor.execute(() -> dao.insertWithId(todo));
    }

    public void clearCompleted() {
        executor.execute(dao::deleteCompleted);
    }
}

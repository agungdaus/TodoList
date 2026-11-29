package com.example.todolist.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface TodoDao {

    @Query("SELECT * FROM todos ORDER BY done ASC, createdAt DESC")
    LiveData<List<Todo>> observeAll();

    @Query("SELECT * FROM todos ORDER BY done ASC, createdAt DESC")
    List<Todo> getAllSync();

    @Query("SELECT COUNT(*) FROM todos WHERE done = 0")
    int countNotDoneSync();

    @Insert
    long insert(Todo todo);

    /**
     * Dipakai saat memulihkan todo yang baru dihapus (Undo).
     * REPLACE memastikan id dari object lama dipertahankan.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertWithId(Todo todo);

    @Update
    void update(Todo todo);

    @Delete
    void delete(Todo todo);

    @Query("DELETE FROM todos WHERE done = 1")
    void deleteCompleted();

    @Query("DELETE FROM todos")
    void deleteAll();
}

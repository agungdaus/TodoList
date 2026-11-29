package com.example.todolist.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import java.util.Objects;

@Entity(tableName = "todos")
public class Todo {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @NonNull
    private String title;

    private boolean done;

    private long createdAt;

    @Ignore
    public Todo(@NonNull String title) {
        this(0L, title, false, System.currentTimeMillis());
    }

    public Todo(long id, @NonNull String title, boolean done, long createdAt) {
        this.id = id;
        this.title = title;
        this.done = done;
        this.createdAt = createdAt;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    @NonNull
    public String getTitle() {
        return title;
    }

    public void setTitle(@NonNull String title) {
        this.title = title;
    }

    public boolean isDone() {
        return done;
    }

    public void setDone(boolean done) {
        this.done = done;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Todo)) return false;
        Todo other = (Todo) o;
        return id == other.id
                && done == other.done
                && createdAt == other.createdAt
                && title.equals(other.title);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title, done, createdAt);
    }
}

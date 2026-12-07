package com.example.todolist.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

@RunWith(AndroidJUnit4.class)
public class TodoDaoTest {

    private AppDatabase db;
    private TodoDao dao;

    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase.class)
                .allowMainThreadQueries()
                .build();
        dao = db.todoDao();
    }

    @After
    public void tearDown() {
        db.close();
    }

    @Test
    public void insertAndRead() {
        dao.insert(new Todo("Belanja"));
        List<Todo> all = dao.getAllSync();
        assertEquals(1, all.size());
        assertEquals("Belanja", all.get(0).getTitle());
        assertFalse(all.get(0).isDone());
    }

    @Test
    public void updateTogglesDone() {
        long id = dao.insert(new Todo("Belanja"));
        Todo todo = dao.getAllSync().get(0);
        Todo updated = new Todo(id, todo.getTitle(), true, todo.getCreatedAt());
        dao.update(updated);

        List<Todo> all = dao.getAllSync();
        assertEquals(1, all.size());
        assertTrue(all.get(0).isDone());
    }

    /**
     * Inti dari fitur Undo: setelah dihapus, insertWithId harus
     * memulihkan baris dengan id yang sama (bukan id baru).
     */
    @Test
    public void deleteThenInsertWithIdRestoresSameRow() {
        long id = dao.insert(new Todo("Belanja"));
        Todo original = dao.getAllSync().get(0);

        dao.delete(original);
        assertTrue(dao.getAllSync().isEmpty());

        long restoredId = dao.insertWithId(original);

        List<Todo> all = dao.getAllSync();
        assertEquals(1, all.size());
        assertEquals(id, restoredId);
        assertEquals(id, all.get(0).getId());
        assertEquals("Belanja", all.get(0).getTitle());
        assertEquals(original.isDone(), all.get(0).isDone());
        assertEquals(original.getCreatedAt(), all.get(0).getCreatedAt());
    }

    @Test
    public void deleteCompletedOnlyRemovesDoneItems() {
        dao.insert(new Todo("Aktif"));
        Todo done = new Todo("Selesai");
        done.setDone(true);
        dao.insert(done);

        dao.deleteCompleted();

        List<Todo> all = dao.getAllSync();
        assertEquals(1, all.size());
        assertEquals("Aktif", all.get(0).getTitle());
    }
}

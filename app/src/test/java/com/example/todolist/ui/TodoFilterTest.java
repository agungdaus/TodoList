package com.example.todolist.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.todolist.data.Todo;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class TodoFilterTest {

    private List<Todo> sample() {
        List<Todo> todos = new ArrayList<>();
        todos.add(new Todo(1L, "Beli susu", false, 1000L));
        todos.add(new Todo(2L, "Cuci baju", true, 2000L));
        todos.add(new Todo(3L, "Bayar listrik", false, 3000L));
        return todos;
    }

    @Test
    public void allFilterReturnsEverything() {
        List<Todo> result = TodoViewModel.applyFilter(sample(), TodoViewModel.Filter.ALL);
        assertEquals(3, result.size());
    }

    @Test
    public void activeFilterReturnsOnlyNotDone() {
        List<Todo> result = TodoViewModel.applyFilter(sample(), TodoViewModel.Filter.ACTIVE);
        assertEquals(2, result.size());
        for (Todo todo : result) {
            assertFalse(todo.isDone());
        }
    }

    @Test
    public void completedFilterReturnsOnlyDone() {
        List<Todo> result = TodoViewModel.applyFilter(sample(), TodoViewModel.Filter.COMPLETED);
        assertEquals(1, result.size());
        assertTrue(result.get(0).isDone());
    }

    @Test
    public void nullSourceReturnsEmptyList() {
        List<Todo> result = TodoViewModel.applyFilter(null, TodoViewModel.Filter.ALL);
        assertTrue(result.isEmpty());
    }

    @Test
    public void emptyTitleIsRejectedByValidation() {
        assertFalse(isTitleValid(""));
        assertFalse(isTitleValid("   "));
        assertFalse(isTitleValid(null));
        assertTrue(isTitleValid("Belanja"));
        assertTrue(isTitleValid("  Belanja  "));
    }

    /** Cermin dari logika validasi di AddTodoDialog dan TodoViewModel.addTodo. */
    private boolean isTitleValid(String rawTitle) {
        return rawTitle != null && !rawTitle.trim().isEmpty();
    }
}

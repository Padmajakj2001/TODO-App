package com.example.ToDo.service;

import com.example.ToDo.repository.TodoRepository;
import com.example.ToDo.models.Todo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

@Service
public class TodoService {
    @Autowired
    private TodoRepository todoRepository;

    public Todo createTodo(Todo todo){
        return todoRepository.save(todo);
    }

    public  Todo getTodoById(Long id){
        return todoRepository.findById(id).orElseThrow(() -> new RuntimeException("No Todo foundedd"));
    }
    public List<Todo> getTodos(){
        return todoRepository.findAll();
    }
    public Todo updateTodo(Todo todo){
          return todoRepository.save(todo);
    }

    public void deleteTodo(Long id){
         todoRepository.deleteById(id);
    }

    public Page<Todo> getAllTodosPages(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return todoRepository.findAll(pageable);
    }

    public void deleteTodoById(Long id) {
        todoRepository.delete(getTodoById(id));
    }


}

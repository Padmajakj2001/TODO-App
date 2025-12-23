package com.example.ToDo.controller;

import com.example.ToDo.service.TodoService;
import com.example.ToDo.models.Todo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/todo")
public class ToDoController {
    @Autowired
    TodoService todoService;

    @PostMapping("/create")
    ResponseEntity<Todo> createUser(@RequestBody Todo todo){
        return new ResponseEntity<>(todoService.createTodo(todo),HttpStatus.CREATED) ;
    }

    @GetMapping("/{id}")
    ResponseEntity<Todo> getTodoById(@PathVariable long id){
        try {
            Todo getTodo = todoService.getTodoById(id);
            return new ResponseEntity<>(getTodo, HttpStatus.OK);
        }
        catch(RuntimeException exception){
            return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
        }
    }
    @GetMapping("/findAll")
    ResponseEntity<List<Todo>> getAllTodos(){
        return new ResponseEntity<>(todoService.getTodos(), HttpStatus.OK);
    }

    @PutMapping("/update")
    ResponseEntity<Todo> updateTodoById(@RequestBody Todo todo){
        return new ResponseEntity<>(todoService.updateTodo(todo),HttpStatus.OK) ;
    }

    @DeleteMapping("/{id}")
    void deleteTodo(@PathVariable long id){
        todoService.deleteTodo(id);
    }

}

package com.example.demo.service;

import java.util.List;

import com.example.demo.entity.Todo;

public interface TodoService {
	
	List<Todo> findAll();
	
	Todo findById(Long id);
	
	void create(Todo todo);
	
	void update(Todo todo);
	
	void toggleDone(Long id);
	
	void delete(Long id);

}

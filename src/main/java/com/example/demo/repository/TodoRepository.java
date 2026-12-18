package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import com.example.demo.entity.Todo;

public interface TodoRepository {

	List<Todo> findAll();
	Optional<Todo> findById(Long id);
	
	void insert(Todo todo);
	
	void update(Todo todo);
	
	void deleteById(Long id);
	
}

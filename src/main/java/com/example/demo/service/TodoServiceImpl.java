package com.example.demo.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.Todo;
import com.example.demo.repository.TodoRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TodoServiceImpl implements TodoService {

	private final TodoRepository todoRepository;
	
	@Override
	public List<Todo> findAll() {
		return todoRepository.findAll();
	}

	@Override
	public Todo findById(Long id) {
		return todoRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("TODOが見つかりません: id=" + id));
	}

	@Override
	@Transactional
	public void create(Todo todo) {
		todoRepository.insert(todo);
	}

	@Override
	@Transactional
	public void update(Todo todo) {
		todoRepository.update(todo);
	}

	@Override
	@Transactional
	public void toggleDone(Long id) {
		Todo todo = findById(id);
		todo.setDone(!todo.isDone()); //完了 /未完了を反転
		todoRepository.update(todo);
	}

	@Override
	public void delete(Long id) {
		todoRepository.deleteById(id);
	}

}

package com.example.demo.repository;

import java.util.List;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.Category;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class CategoryRepositoryImpl implements CategoryRepository {
	
	private final JdbcTemplate jdbcTemplate;

	@Override
	public List<Category> findAll() {
		String sql = " SELECT id, name FROM categories ORDER BY id ";
		return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Category.class));
	}

}

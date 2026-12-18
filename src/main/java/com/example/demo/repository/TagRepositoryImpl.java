package com.example.demo.repository;

import java.util.List;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.Tag;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class TagRepositoryImpl implements TagRepository {
	
	private final JdbcTemplate jdbcTemplate;
	
	@Override
	public List<Tag> findAll() {
		String sql = " SELECT Id, name FROM tags ORDER BY id ";
		return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Tag.class));
	}
	
	

}

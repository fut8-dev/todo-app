package com.example.demo.repository;

import java.util.List;

import com.example.demo.entity.Tag;

public interface TagRepository {
	
	List<Tag> findAll();

}

package com.example.demo.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Todo {

	private Long id;
	private String title;
	private String description;
	private boolean done;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
	private Long categoryId;		// カテゴリID（カテゴリなしの場合はnull）
	private String categoryName;	// カテゴリ名（表示用）
	private List<Tag> tags = new ArrayList<>();	 // 付いてるタグ（なければ空のリスト）
}

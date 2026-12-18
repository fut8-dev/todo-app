package com.example.demo.form;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class TodoForm {

	@NotBlank(message = "タイトルを入力してください。")
	@Size(max = 100, message = "タイトルは100文字以内で入力してください")
	private String title;
	
	@Size(max = 500, message = "詳細は500文字以内で入力してください")
	private String description;
	private Long categoryId;		// 未選択の場合はnull
	private List<Long> tagIds = new ArrayList<>();	// チェックされたタグのID
	
}

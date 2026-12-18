package com.example.demo.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.demo.entity.Tag;
import com.example.demo.entity.Todo;
import com.example.demo.form.TodoForm;
import com.example.demo.service.CategoryService;
import com.example.demo.service.TagService;
import com.example.demo.service.TodoService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/todos")
@RequiredArgsConstructor
public class TodoController {
	
	private final TodoService todoService;
	// CategoryServiceの受け取り
	private final CategoryService categoryService;
	private final TagService tagService;

	
	// 一覧表示（追加フォームも同じ画面に置く）
	@GetMapping
	public String list(@ModelAttribute("todoForm") TodoForm todoForm, Model model) {
		setListModel(model);
		return "todo/list";
	}
	
	// 追加
	@PostMapping
	public String create(@ModelAttribute("todoForm") @Validated TodoForm todoForm,
			BindingResult bindingResult, Model model) {
		
		if (bindingResult.hasErrors()) {
			// エラーがあれば一覧画面を再表示
			setListModel(model);
			return "todo/list";
		}
		
		Todo todo = new Todo();
		todo.setTitle(todoForm.getTitle());
		todo.setDescription(todoForm.getDescription());
		todo.setCategoryId(todoForm.getCategoryId());
		todo.setTags(toTags(todoForm.getTagIds()));
		todoService.create(todo);
		
		return "redirect:/todos";
	}
	
	// 編集画面の表示
	@GetMapping("/{id}/edit")
	public String edit(@PathVariable Long id, Model model) {
		Todo todo = todoService.findById(id);
		
		TodoForm todoForm = new TodoForm();
		todoForm.setTitle(todo.getTitle());
		todoForm.setDescription(todo.getDescription());
		todoForm.setCategoryId(todo.getCategoryId());
		todoForm.setTagIds(todo.getTags().stream().map(Tag::getId).toList());
		
		model.addAttribute("todoForm", todoForm);
		setEditModel(model, id);
		return "todo/edit";
	}
	
	//更新
	@PostMapping("/{id}/update")
	public String update(@PathVariable Long id,
			@ModelAttribute("todoForm") @Validated TodoForm todoForm,
			BindingResult bindingResult, Model model) {
		
		if (bindingResult.hasErrors()) {
			setEditModel(model, id);
			return "todo/edit";
		}
		
		Todo todo = todoService.findById(id);
		todo.setTitle(todoForm.getTitle());
		todo.setDescription(todoForm.getDescription());
		todo.setCategoryId(todoForm.getCategoryId());
		todo.setTags(toTags(todoForm.getTagIds()));
		todoService.update(todo);
		
		return "redirect:/todos";
	}
	
	// 完了/ 未完了の切り替え
	@PostMapping("/{id}/toggle")
	public String toggle(@PathVariable Long id) {
		todoService.toggleDone(id);
		return "redirect:/todos";
	}
	
	// 削除
	@PostMapping("/{id}/delete")
	public String delete(@PathVariable Long id) {
		todoService.delete(id);
		return "redirect:/todos";
	}
	
	// 一覧に必要なデータをModelに返す
	private void setListModel(Model model) {
		model.addAttribute("todos", todoService.findAll());
		model.addAttribute("categories", categoryService.findAll());
		model.addAttribute("allTags", tagService.findAll());
	}
	
	// 編集画面に必要なデータをModelに渡す
	private void setEditModel(Model model, Long todoId) {
		model.addAttribute("todoId", todoId);
		model.addAttribute("categories", categoryService.findAll());
		model.addAttribute("allTags", tagService.findAll());
	}
	
	// タグIDのリスト→Tagのリスト　に変換する
	private List<Tag> toTags(List<Long> tagIds) {
		if (tagIds == null) {
			return List.of();
		}
		return tagIds.stream()
				.map(id -> new Tag(id, null))
				.toList();
	}
	
	
}

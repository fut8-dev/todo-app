package com.example.demo.repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.Tag;
import com.example.demo.entity.Todo;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class TodoRepositoryImpl implements TodoRepository {

	private final JdbcTemplate jdbcTemplate;
	
	//is_done は Todo の done フィールドに合わせるため別名を付ける
	private static final String SELECT_COLUMNS = """
			SELECT
				t.id,
				t.title,
				t.description,
				t.is_done AS done,
				t.created_at,
				t.updated_at,
				t.category_id,
				c.name AS category_name
			FROM
				todos t
				LEFT OUTER JOIN categories c
							ON t.category_id =c.id
			""";

	@Override
	public List<Todo> findAll() {
		String sql = SELECT_COLUMNS + " ORDER BY t.id ";
		List<Todo> todos = jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Todo.class));
		attachTags(todos);
		return todos;
	}

	@Override
	public Optional<Todo> findById(Long id) {
		String sql = SELECT_COLUMNS + " WHERE t.id = ? ";
		Optional<Todo> result = jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Todo.class), id)
				.stream()
				.findFirst();
		result.ifPresent(todo -> attachTags(List.of(todo)));
		return result;
	}

	@Override
	public void insert(Todo todo) {
		String sql = " INSERT INTO todos (title, description, category_id) VALUES (?, ?, ?)";
		
		// 自動採番されたIDを受け取るためのKeyHolder
		KeyHolder keyHolder = new GeneratedKeyHolder();
		jdbcTemplate.update(con -> {
			PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
			ps.setString(1, todo.getTitle());
			ps.setString(2, todo.getDescription());
			ps.setObject(3, todo.getCategoryId());
			return ps;
		}, keyHolder);
		
		Long newId = keyHolder.getKey().longValue();
		todo.setId(newId);
		
		saveTags(newId, todo.getTags());
	}

	@Override
	public void update(Todo todo) {
		String sql = "UPDATE todos SET title =  ?, description = ?, is_done = ?, category_id = ? WHERE id = ? ";
		jdbcTemplate.update(sql, todo.getTitle(), todo.getDescription(), todo.isDone(), 
				todo.getCategoryId(), todo.getId());
		
		saveTags(todo.getId(), todo.getTags());
	}

	@Override
	public void deleteById(Long id) {
		String sql = " DELETE FROM todos WHERE id = ? ";
		jdbcTemplate.update(sql, id);		// todo_tags は ON DELETE CASCADE で自動削除
	}
	
	//渡されたTODOたちに、タグを詰める
	private void attachTags(List<Todo> todos) {
		if (todos.isEmpty()) {
			return;
		}
		
		// TODOの数だけ｢?｣を作る
		String placeholders = String.join(",", Collections.nCopies(todos.size(), "?"));
		
		String sql = """
				SELECT
					tt.todo_id,
					tg.id,
					tg.name
				FROM
					todo_tags tt
					INNER JOIN tags tg
		
										ON tt.tag_id = tg.id
				WHERE
					tt.todo_id IN (""" + placeholders + """
				)
				ORDER BY
					tt.todo_id, tg.id
				""";
				
		Object[] ids = todos.stream().map(Todo::getId).toArray();
		List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, ids);
		
		// id → Todo の対応表を作っておく
		Map<Long, Todo> todoMap = new HashMap<>();
		for (Todo todo : todos) {
			todoMap.put(todo.getId(), todo);
		}
		
		for (Map<String, Object> row : rows) {
			Long todoId = ((Number) row.get("todo_id")).longValue();
			Long tagId = ((Number) row.get("id")).longValue();
			String tagName = (String) row.get("name");
			todoMap.get(todoId).getTags().add(new Tag(tagId, tagName));
		}
	}
	
	// TODO	のタグを、いったん全削除してから入れなおす
	private void saveTags(Long todoId, List<Tag> tags) {
		jdbcTemplate.update(" DELETE FROM todo_tags WHERE todo_id = ? ", todoId);
		
		for (Tag tag : tags) {
			jdbcTemplate.update(" INSERT INTO todo_tags (todo_id, tag_id) VALUES (?, ?)", todoId, tag.getId());
		}
	}
	
}

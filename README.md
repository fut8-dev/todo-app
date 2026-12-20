# TODOリストアプリ

Spring Bootで作成した、TODO管理のWebアプリケーションです。
Java学習の成果として、設計からDB・画面の実装まで一通り自分で作成しました。

## 機能

- TODOの追加・一覧表示・編集・削除
- 完了／未完了の切り替え
- カテゴリの設定（1つのTODOに1つ）
- タグの設定（1つのTODOに複数）
- 入力チェック（タイトル必須、文字数制限）

## 使用技術

| 分類 | 技術 |
|---|---|
| 言語 | Java 17 |
| フレームワーク | Spring Boot 4.0.8（バージョンはpom.xmlで確認して書き直してください） |
| テンプレートエンジン | Thymeleaf |
| データベース | MySQL |
| DBアクセス | Spring JDBC（JdbcTemplate） |
| ビルドツール | Maven |
| その他 | Lombok、Bean Validation |

## 設計

### 構成

Controller → Service → Repository の3層構造で実装しています。
ServiceとRepositoryはインターフェースと実装クラスに分けています。

### テーブル構成

| テーブル | 役割 |
|---|---|
| todos | TODO本体（タイトル、詳細、完了フラグ、カテゴリID） |
| categories | カテゴリ（todosと多対1） |
| tags | タグ |
| todo_tags | todosとtagsを結ぶ中間テーブル（多対多） |

## 起動方法

### 1. データベースの作成

MySQLで、次のSQLを実行します。

```sql
CREATE DATABASE todo_app;
USE todo_app;

CREATE TABLE categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL
);

CREATE TABLE todos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    is_done BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    category_id BIGINT NULL,
    CONSTRAINT fk_todos_category
        FOREIGN KEY (category_id) REFERENCES categories (id)
);

CREATE TABLE tags (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(30) NOT NULL UNIQUE
);

CREATE TABLE todo_tags (
    todo_id BIGINT NOT NULL,
    tag_id BIGINT NOT NULL,
    PRIMARY KEY (todo_id, tag_id),
    CONSTRAINT fk_todo_tags_todo
        FOREIGN KEY (todo_id) REFERENCES todos (id) ON DELETE CASCADE,
    CONSTRAINT fk_todo_tags_tag
        FOREIGN KEY (tag_id) REFERENCES tags (id) ON DELETE CASCADE
);

INSERT INTO categories (name) VALUES ('仕事'), ('プライベート'), ('勉強');
INSERT INTO tags (name) VALUES ('緊急'), ('後で'), ('アイデア');
```

### 2. DBのパスワードを設定

`src/main/resources/application-local.properties` を作成して、MySQLのパスワードを書きます。
このファイルは `.gitignore` で除外しているため、リポジトリには含まれていません。

```properties
spring.datasource.password=あなたのMySQLのパスワード
```

`application.properties` のDB接続先とユーザー名も、環境に合わせて確認してください。

### 3. アプリの起動

EclipseなどのIDEで `ToDoListApplication` を実行するか、次のコマンドで起動します。

```
./mvnw spring-boot:run
```

起動後、ブラウザで http://localhost:8080/todos を開きます。

## 開発について
- 学習目的で、AI(Claude)を教師役として、手順やコードの指示を受けながら作成しました
- 作成手順・ファイル構成・コードの書き方・GitHubへの公開方法までを学習しました


## 学んだこと

- カテゴリ（多対1）とタグ（多対多）の違いと、中間テーブルを使った設計・実装方法
- タグの取得で、TODOごとにSQLを発行せず、IN句でまとめて取得する方法
- 複数テーブルを更新する処理に @Transactional を付ける理由
- DBのパスワードを別ファイルに分け、.gitignore で公開リポジトリに載せない方法

## 今後の課題

- カテゴリ・タグでの絞り込み機能
- 期限日・優先度の管理
- 単体テストの追加
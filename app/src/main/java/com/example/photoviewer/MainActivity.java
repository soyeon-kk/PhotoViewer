package com.example.photoviewer;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private TextView textView;
    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefresh;
    private EditText searchEdit;
    private PostAdapter adapter;

    private final String SERVER_URL = FileUtils.BASE + "/api_root/Post/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        textView = findViewById(R.id.textView);
        recyclerView = findViewById(R.id.recyclerView);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        searchEdit = findViewById(R.id.searchEdit);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new PostAdapter(this, new ArrayList<>());
        recyclerView.setAdapter(adapter);

        Button btnNewPost = findViewById(R.id.btnNewPost);
        btnNewPost.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, PostUploadActivity.class))
        );

        loadPosts();

        swipeRefresh.setOnRefreshListener(() -> {
            new LoadPostsTask(){
                @Override
                protected void onPostExecute(List<PostItem> posts) {
                    super.onPostExecute(posts);
                    swipeRefresh.setRefreshing(false);
                }
            }.execute(SERVER_URL);
        });

        searchEdit.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (adapter != null) adapter.getFilter().filter(s);
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void loadPosts() {
        new LoadPostsTask().execute(SERVER_URL);
    }

    private class LoadPostsTask extends AsyncTask<String, Void, List<PostItem>> {
        @Override
        protected List<PostItem> doInBackground(String... urls) {
            List<PostItem> posts = new ArrayList<>();
            try {
                URL url = new URL(urls[0]);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder jsonBuilder = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) jsonBuilder.append(line);

                    JSONArray array = new JSONArray(jsonBuilder.toString());
                    for (int i = 0; i < array.length(); i++) {
                        JSONObject obj = array.getJSONObject(i);
                        int id = obj.optInt("id", 0);
                        String title = obj.optString("title", "");
                        String text = obj.optString("text", "");
                        String date = obj.optString("published_date", "");
                        String image = obj.optString("image", "");
                        String author = obj.optString("author", "Anonymous");
                        posts.add(new PostItem(id, title, text, date, image, author));
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return posts;
        }

        @Override
        protected void onPostExecute(List<PostItem> posts) {
            if (posts.isEmpty()) {
                textView.setText("게시글이 없습니다.");
                adapter = new PostAdapter(MainActivity.this, new ArrayList<>());
                recyclerView.setAdapter(adapter);
            } else {
                textView.setText("게시글 " + posts.size() + "개 불러옴");
                adapter = new PostAdapter(MainActivity.this, posts);
                recyclerView.setAdapter(adapter);
                CharSequence q = searchEdit.getText();
                if (q != null && q.length() > 0) adapter.getFilter().filter(q);
            }
        }
    }
}

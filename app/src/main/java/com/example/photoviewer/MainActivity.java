package com.example.photoviewer;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;   // ⬅ 추가

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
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

    private final String SERVER_URL = FileUtils.BASE + "/api_root/Post/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        textView = findViewById(R.id.textView);
        recyclerView = findViewById(R.id.recyclerView);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        Button btnNewPost = findViewById(R.id.btnNewPost);
        btnNewPost.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, PostUploadActivity.class))
        );

        // 최초 로드
        loadPosts();

        // 끌어당겨 새로고침 리스너
        swipeRefresh.setOnRefreshListener(() -> {
            // 다시 로드
            new LoadPostsTask(){
                @Override
                protected void onPostExecute(List<PostItem> posts) {
                    super.onPostExecute(posts);
                    swipeRefresh.setRefreshing(false);  // 스피너 끄기
                }
            }.execute(SERVER_URL);
        });
        //
    }

    private void loadPosts() {
        new LoadPostsTask().execute(SERVER_URL);
    }

    public void onClickDownload(View v) {
        loadPosts();
    }

    public void onClickUpload(View v) {
        startActivity(new Intent(MainActivity.this, PostUploadActivity.class));
        android.widget.Toast.makeText(getApplicationContext(), "Upload", android.widget.Toast.LENGTH_LONG).show();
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
            } else {
                textView.setText("게시글 " + posts.size() + "개 불러옴");
                recyclerView.setAdapter(new PostAdapter(MainActivity.this, posts));
            }
        }
    }
}

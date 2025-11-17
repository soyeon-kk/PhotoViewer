package com.example.photoviewer;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.squareup.picasso.Picasso;

public class PostDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_post_detail);

        ImageView imageView = findViewById(R.id.detail_image);
        TextView titleText = findViewById(R.id.detail_title);
        TextView dateText  = findViewById(R.id.detail_date);
        TextView bodyText  = findViewById(R.id.detail_body);
        Button btnEdit     = findViewById(R.id.btnEdit);
        Button btnDelete   = findViewById(R.id.btnDelete);

        Intent i = getIntent();
        int id = i.getIntExtra("id", -1);
        String title = i.getStringExtra("title");
        String date = i.getStringExtra("date");
        String body = i.getStringExtra("body");
        String image = i.getStringExtra("image");

        titleText.setText(title);
        dateText.setText(date);
        bodyText.setText(body);

        String url = FileUtils.normalizeImageUrl(image);
        if (url != null && !url.isEmpty())
            Picasso.get().load(url).into(imageView);
        else
            imageView.setImageResource(R.drawable.placeholder);

        // 수정
        btnEdit.setOnClickListener(v -> {
            Intent e = new Intent(this, PostEditActivity.class);
            e.putExtra("post_id", id);
            e.putExtra("post_title", title);
            e.putExtra("post_text", body);
            e.putExtra("post_image", image);
            startActivity(e);
        });

        // 삭제
        btnDelete.setOnClickListener(v -> {
            new Thread(() -> {
                boolean ok = PostUploader.deletePost(id);
                runOnUiThread(() -> {
                    android.widget.Toast.makeText(this, ok ? "삭제됨" : "삭제 실패", android.widget.Toast.LENGTH_SHORT).show();
                    if (ok) finish();
                });
            }).start();
        });
    }
}

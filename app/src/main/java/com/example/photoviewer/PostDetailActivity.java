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
        TextView dateText = findViewById(R.id.detail_date);
        TextView bodyText = findViewById(R.id.detail_body);
        Button btnEdit = findViewById(R.id.btnEdit);
        Button btnDelete = findViewById(R.id.btnDelete);

        Intent intent = getIntent();
        String title = intent.getStringExtra("title");
        String date = intent.getStringExtra("date");
        String image = intent.getStringExtra("image");
        String body = intent.getStringExtra("body");

        titleText.setText(title);
        dateText.setText(date);
        bodyText.setText(body);
        Picasso.get().load(image).error(R.drawable.default_error).into(imageView);

        btnEdit.setOnClickListener(v -> {
            Intent editIntent = new Intent(this, PostEditActivity.class);
            editIntent.putExtra("title", title);
            editIntent.putExtra("body", body);
            editIntent.putExtra("image", image);
            startActivity(editIntent);
        });

        btnDelete.setOnClickListener(v -> finish());
    }
}

package com.example.photoviewer;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.recyclerview.widget.RecyclerView;
import com.squareup.picasso.Picasso;
import java.util.List;

public class PostAdapter extends RecyclerView.Adapter<PostAdapter.ViewHolder> {

    private Context context;
    private List<PostItem> postList;

    // ✅ 여기 생성자 수정!
    public PostAdapter(Context context, List<PostItem> postList) {
        this.context = context;
        this.postList = postList;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView title, date;
        Button btnEdit, btnDelete;
        public ViewHolder(View v) {
            super(v);
            imageView = v.findViewById(R.id.imageView);
            title = v.findViewById(R.id.title);
            date = v.findViewById(R.id.date);
            btnEdit = v.findViewById(R.id.btnEdit);
            btnDelete = v.findViewById(R.id.btnDelete);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_post, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int pos) {
        PostItem post = postList.get(pos);
        holder.title.setText(post.getTitle());
        holder.date.setText(post.getDate());

        String url = FileUtils.normalizeImageUrl(post.getImageUrl());
        if (url != null && !url.isEmpty()) {
            Picasso.get().load(url)
                    .placeholder(R.drawable.placeholder)
                    .into(holder.imageView);
        } else {
            holder.imageView.setImageResource(R.drawable.placeholder);
        }

        holder.btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(context, PostEditActivity.class);
            intent.putExtra("id", post.getId());
            intent.putExtra("title", post.getTitle());
            intent.putExtra("text", post.getText());
            intent.putExtra("imageUrl", post.getImageUrl());
            context.startActivity(intent);
        });

        holder.btnDelete.setOnClickListener(v -> {
            new Thread(() -> {
                boolean success = PostUploader.deletePost(post.getId());
                ((Activity) context).runOnUiThread(() ->
                        Toast.makeText(context, success ? "삭제됨" : "삭제 실패", Toast.LENGTH_SHORT).show()
                );
            }).start();
        });
    }

    @Override
    public int getItemCount() {
        return postList.size();
    }
}

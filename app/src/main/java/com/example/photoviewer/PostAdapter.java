package com.example.photoviewer;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.squareup.picasso.Picasso;

import java.util.List;

public class PostAdapter extends RecyclerView.Adapter<PostAdapter.ViewHolder> {

    private final Context context;
    private final List<PostItem> postList;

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
            new AlertDialog.Builder(context)
                    .setTitle("삭제 확인")
                    .setMessage("이 게시글을 정말 삭제할까요?")
                    .setPositiveButton("삭제", (dialog, which) -> {
                        holder.btnDelete.setEnabled(false);
                        new Thread(() -> {
                            boolean success = PostUploader.deletePost(post.getId());
                            ((Activity) context).runOnUiThread(() -> {
                                if (success) {
                                    int adapterPos = holder.getAdapterPosition();
                                    if (adapterPos != RecyclerView.NO_POSITION) {
                                        postList.remove(adapterPos);
                                        notifyItemRemoved(adapterPos);
                                    } else {
                                        // 포지션이 무효면 전체 갱신
                                        notifyDataSetChanged();
                                    }
                                    Toast.makeText(context, "삭제됨", Toast.LENGTH_SHORT).show();
                                } else {
                                    holder.btnDelete.setEnabled(true);
                                    Toast.makeText(context, "삭제 실패", Toast.LENGTH_SHORT).show();
                                }
                            });
                        }).start();
                    })
                    .setNegativeButton("취소", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return postList.size();
    }
}

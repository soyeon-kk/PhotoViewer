package com.example.photoviewer;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;
import com.squareup.picasso.Picasso;
import java.util.ArrayList;
import java.util.List;

public class PostAdapter extends RecyclerView.Adapter<PostAdapter.ViewHolder> implements Filterable {

    private final Context context;
    private final List<PostItem> original = new ArrayList<>(); // 전체
    private final List<PostItem> items = new ArrayList<>();    // 화면에 보여줄 목록

    public PostAdapter(Context context, List<PostItem> initial) {
        this.context = context;
        if (initial != null) {
            original.addAll(initial);
            items.addAll(initial);
        }
    }

    /** 서버에서 새 데이터가 오면 교체 */
    public void replaceAll(List<PostItem> data) {
        original.clear();
        items.clear();
        if (data != null) {
            original.addAll(data);
            items.addAll(data);
        }
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView title, date;
        Button btnEdit, btnDelete;
        ViewHolder(View v) {
            super(v);
            imageView = v.findViewById(R.id.imageView);
            title = v.findViewById(R.id.title);
            date = v.findViewById(R.id.date);
            btnEdit = v.findViewById(R.id.btnEdit);
            btnDelete = v.findViewById(R.id.btnDelete);
        }
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_post, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int pos) {
        PostItem post = items.get(pos);
        holder.title.setText(post.getTitle());
        holder.date.setText(post.getDate());

        String url = FileUtils.normalizeImageUrl(post.getImageUrl());
        if (url != null && !url.isEmpty()) {
            Picasso.get().load(url).placeholder(R.drawable.placeholder).into(holder.imageView);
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
                    .setMessage("이 게시글을 삭제할까요?")
                    .setPositiveButton("삭제", (d, w) -> new Thread(() -> {
                        boolean success = PostUploader.deletePost(post.getId());
                        ((Activity) context).runOnUiThread(() ->
                                Toast.makeText(context, success ? "삭제됨" : "삭제 실패", Toast.LENGTH_SHORT).show()
                        );
                    }).start())
                    .setNegativeButton("취소", null)
                    .show();
        });
    }

    @Override public int getItemCount() { return items.size(); }

    // --- Filterable 구현: 제목/본문에 query 포함되면 통과 (대소문자 무시) ---
    @Override
    public Filter getFilter() {
        return new Filter() {
            @Override protected FilterResults performFiltering(CharSequence cs) {
                String q = cs == null ? "" : cs.toString().trim().toLowerCase();
                List<PostItem> out = new ArrayList<>();
                if (q.isEmpty()) {
                    out.addAll(original);
                } else {
                    for (PostItem p : original) {
                        String t = p.getTitle() == null ? "" : p.getTitle();
                        String body = p.getText() == null ? "" : p.getText();
                        if (t.toLowerCase().contains(q) || body.toLowerCase().contains(q)) {
                            out.add(p);
                        }
                    }
                }
                FilterResults fr = new FilterResults();
                fr.values = out;
                fr.count = out.size();
                return fr;
            }

            @SuppressWarnings("unchecked")
            @Override protected void publishResults(CharSequence cs, FilterResults results) {
                items.clear();
                if (results.values != null) items.addAll((List<PostItem>) results.values);
                notifyDataSetChanged();
            }
        };
    }
}

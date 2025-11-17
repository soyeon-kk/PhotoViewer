package com.example.photoviewer;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.widget.*;
import android.view.*;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.app.AlertDialog;
import com.squareup.picasso.Picasso;
import java.util.*;
import android.widget.Filter;
import android.widget.Filterable;

public class PostAdapter extends RecyclerView.Adapter<PostAdapter.ViewHolder> implements Filterable {

    private final Context context;
    private final List<PostItem> all;      // 원본
    private final List<PostItem> shown;    // 필터링된

    public PostAdapter(Context context, List<PostItem> postList) {
        this.context = context;
        this.all = new ArrayList<>(postList);
        this.shown = new ArrayList<>(postList);
        setHasStableIds(true);
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        View root;
        ImageView imageView;
        TextView title, date;
        Button btnEdit, btnDelete;

        public ViewHolder(View v) {
            super(v);
            root = v;
            imageView = v.findViewById(R.id.imageView);
            title = v.findViewById(R.id.title);
            date = v.findViewById(R.id.date);
            btnEdit = v.findViewById(R.id.btnEdit);
            btnDelete = v.findViewById(R.id.btnDelete);
        }
    }

    @Override public long getItemId(int position) {
        return shown.get(position).getId();
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_post, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(ViewHolder h, int pos) {
        PostItem post = shown.get(pos);

        h.title.setText(post.getTitle());
        h.date.setText(post.getDate());

        String url = FileUtils.normalizeImageUrl(post.getImageUrl());
        if (url != null && !url.isEmpty())
            Picasso.get().load(url).placeholder(R.drawable.placeholder).into(h.imageView);
        else
            h.imageView.setImageResource(R.drawable.placeholder);

        // 상세보기
        h.root.setOnClickListener(v -> {
            Intent intent = new Intent(context, PostDetailActivity.class);
            intent.putExtra("id", post.getId());
            intent.putExtra("title", post.getTitle());
            intent.putExtra("date", post.getDate());
            intent.putExtra("body", post.getText());
            intent.putExtra("image", post.getImageUrl());
            context.startActivity(intent);
        });

        // 수정
        h.btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(context, PostEditActivity.class);
            intent.putExtra("post_id", post.getId());
            intent.putExtra("post_title", post.getTitle());
            intent.putExtra("post_text", post.getText());
            intent.putExtra("post_image", post.getImageUrl());
            context.startActivity(intent);
        });

        // 삭제
        h.btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("삭제 확인")
                    .setMessage("이 게시글을 삭제할까요?")
                    .setPositiveButton("삭제", (d, w) -> {
                        new Thread(() -> {
                            boolean ok = PostUploader.deletePost(post.getId());
                            ((Activity) context).runOnUiThread(() -> {
                                Toast.makeText(context, ok ? "삭제됨" : "삭제 실패", Toast.LENGTH_SHORT).show();
                                if (ok) removeById(post.getId());
                            });
                        }).start();
                    })
                    .setNegativeButton("취소", null)
                    .show();
        });
    }

    private void removeById(int id) {
        all.removeIf(p -> p.getId() == id);
        shown.removeIf(p -> p.getId() == id);
        notifyDataSetChanged();
    }

    @Override public int getItemCount() { return shown.size(); }

    // 검색 필터
    @Override
    public Filter getFilter() {
        return new Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence q) {
                String s = q == null ? "" : q.toString().trim().toLowerCase(Locale.ROOT);
                List<PostItem> res = new ArrayList<>();

                if (s.isEmpty()) {
                    res.addAll(all);
                } else {
                    for (PostItem p : all) {
                        if (p.getTitle().toLowerCase().contains(s) ||
                                p.getText().toLowerCase().contains(s)) {
                            res.add(p);
                        }
                    }
                }

                FilterResults fr = new FilterResults();
                fr.values = res;
                fr.count = res.size();
                return fr;
            }

            @SuppressWarnings("unchecked")
            @Override
            protected void publishResults(CharSequence constraint, FilterResults results) {
                shown.clear();
                shown.addAll((List<PostItem>) results.values);
                notifyDataSetChanged();
            }
        };
    }

    public void updateData(List<PostItem> newData) {
        all.clear();
        all.addAll(newData);
        shown.clear();
        shown.addAll(newData);
        notifyDataSetChanged();
    }
}

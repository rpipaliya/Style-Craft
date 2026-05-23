package com.example.salon_app_6.Customer;

import android.app.Activity;
import android.os.AsyncTask;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.salon_app_6.Models.Category;
import com.example.salon_app_6.R;

import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {

    private Activity activity;
    private List<Category> categoryList;

    public CategoryAdapter(Activity activity, List<Category> categoryList) {
        this.activity = activity;
        this.categoryList = categoryList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.show_category_layout, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        if (activity != null) {
            Category category = categoryList.get(position);
            if (category != null) {
                loadImage(category.getImage(), holder.catImage);
                holder.catName.setText(category.getName());
            }
        }
    }

    @Override
    public int getItemCount() {
        return categoryList != null ? categoryList.size() : 0;
    }

    private void loadImage(String imageUrl, ImageView imageView) {
        if (activity != null) {
            new LoadImageTask(imageView).execute(imageUrl);
        }
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        public ImageView catImage;
        public TextView catName;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            catImage = itemView.findViewById(R.id.catImage);
            catName = itemView.findViewById(R.id.catName);
        }
    }

    private static class LoadImageTask extends AsyncTask<String, Void, Void> {
        private ImageView imageView;
        private String imageUrl;

        LoadImageTask(ImageView imageView) {
            this.imageView = imageView;
        }

        @Override
        protected Void doInBackground(String... strings) {
            imageUrl = strings[0];
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            super.onPostExecute(aVoid);
            if (imageUrl != null) {
                Glide.with(imageView.getContext())
                        .load(imageUrl)
                        .into(imageView);
            }
        }
    }
}

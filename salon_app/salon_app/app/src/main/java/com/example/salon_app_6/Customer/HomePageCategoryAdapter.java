package com.example.salon_app_6.Customer;

import android.app.Activity;
import android.content.Intent;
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

public class HomePageCategoryAdapter extends RecyclerView.Adapter<HomePageCategoryAdapter.ViewHolder> {

    private Activity activity;
    private List<Category> homecategoryList;

    public HomePageCategoryAdapter(Activity activity, List<Category> homecategoryList) {
        this.activity = activity;
        this.homecategoryList = homecategoryList;
    }

    @Override
    public HomePageCategoryAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(activity).inflate(R.layout.home_category_layout, parent, false);
        return new HomePageCategoryAdapter.ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HomePageCategoryAdapter.ViewHolder holder, int position) {
        if (activity != null) {
            Category category = homecategoryList.get(position);
            if (category != null) {
                if (category.getImage() != null) {
                    Glide.with(activity)
                            .load(category.getImage())
                            .into(holder.catImage);
                }
                if (category.getName() != null) {
                    holder.catName.setText(category.getName());
                }
            }

            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent i = new Intent(activity, ShowCategory.class);
                    activity.startActivity(i);
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return homecategoryList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        public ImageView catImage;
        public TextView catName;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            catImage = itemView.findViewById(R.id.homepagecatImg);
            catName = itemView.findViewById(R.id.homepageName);
        }
    }
}

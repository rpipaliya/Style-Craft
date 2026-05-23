package com.example.salon_app_6.Customer;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.salon_app_6.Models.UserDetails;
import com.example.salon_app_6.R;

import java.util.ArrayList;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class SearchingAdapter extends RecyclerView.Adapter<SearchingAdapter.myviewholder> {

    private List<UserDetails> filteredList;
    private List<UserDetails> sheetDatumList;
    private Context context;


    public SearchingAdapter(Context context,List<UserDetails> options) {
        this.context = context;
        filteredList = new ArrayList<>(options);
        sheetDatumList = new ArrayList<>(options);
    }

    public void setFilteredList(List<UserDetails> list) {
        filteredList = list;
    }

    @NonNull
    @Override
    public myviewholder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.search_salon, parent, false);
        return new myviewholder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull myviewholder holder, int position) {
        UserDetails userDetails = filteredList.get(position);

//        holder.itemView.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                Intent intent = new Intent(context, salonDetails.class);
//                intent.putExtra("shopId", userDetails.getShopId());
//                context.startActivity(intent);
//            }
//        });


        holder.itemView.setOnClickListener(view -> {
            Intent i = new Intent(context, salonDetails.class);
            i.putExtra("Modal", userDetails);
            context.startActivity(i);
        });
        holder.name.setText(userDetails.getShopname());
        holder.address.setText(userDetails.getShopaddress());
//        holder.contact.setText(userDetails.getUsercontact());
        Glide.with(holder.img.getContext()).load(userDetails.getOneImg()).into(holder.img);
    }
    public Filter getFilter() {
        return exampleFilter;
    }

    private Filter exampleFilter = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            List<UserDetails> filterlist = new ArrayList<>();
            if (constraint == null || constraint.length() == 0) {

                filterlist.addAll(sheetDatumList);
            } else {
                String filterpattern = constraint.toString().toLowerCase();
                for (UserDetails item : sheetDatumList) {

                    if (item.getShopname().toLowerCase().contains(filterpattern) || item.getShopaddress().toLowerCase().contains(filterpattern)) {
                        filterlist.add(item);
                    }
                }
            }
            FilterResults results = new FilterResults();
            results.values = filterlist;
            return results;
        }

        @Override
        protected void publishResults(CharSequence constraint, FilterResults results) {
            filteredList.clear();
            filteredList.addAll((List) results.values);
            notifyDataSetChanged();
        }
    };

    @Override
    public int getItemCount() {
        return filteredList.size();
    }

    static class myviewholder extends RecyclerView.ViewHolder {
        TextView name, contact, address;
        CircleImageView img;

        public myviewholder(View itemView) {
            super(itemView);
            img = itemView.findViewById(R.id.img1);
            name = itemView.findViewById(R.id.shopnametext);
            address = itemView.findViewById(R.id.addresstext);
        }
    }
}
package com.example.salon_app_6.Customer;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.salon_app_6.Models.UserDetails;
import com.example.salon_app_6.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.List;

public class photosFragment extends Fragment {

    UserDetails userDetails;
    private RecyclerView recyclerView;
    private List<String> imageUrls;
    private PhotoAdapter adapter;

    @SuppressLint("MissingInflatedId")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_photos, container, false);

        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new GridLayoutManager(getActivity(), 2));
        imageUrls = new ArrayList<>();
        adapter = new PhotoAdapter(imageUrls);
        recyclerView.setAdapter(adapter);

        Bundle args = getArguments();
        if (args != null) {
            userDetails = (UserDetails) args.getSerializable("Modal");
            if (userDetails != null) {
                fetchUserData(userDetails.getOid());
            } else {
                Toast.makeText(getActivity(), "Data not fetched", Toast.LENGTH_SHORT).show();
            }
        }
        return view;
    }

    private void fetchUserData(String oid) {
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("users").child(oid).child("shopimage");

        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        String imageUrl = snapshot.getValue(String.class);
                        if (imageUrl != null) {
                            imageUrls.add(imageUrl);
                        }
                    }
                    adapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(getActivity(), "No images found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(getActivity(), "Error fetching images: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Adapter for RecyclerView
    private static class PhotoAdapter extends RecyclerView.Adapter<PhotoAdapter.PhotoViewHolder> {
        private List<String> imageUrls;

        public PhotoAdapter(List<String> imageUrls) {
            this.imageUrls = imageUrls;
        }

        @Override
        public PhotoViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.salon_photo, parent, false);
            return new PhotoViewHolder(view);
        }

        @Override
        public void onBindViewHolder(PhotoViewHolder holder, int position) {
            String imageUrl = imageUrls.get(position);
            Picasso.get().load(imageUrl).into(holder.imageView);
        }

        @Override
        public int getItemCount() {
            return imageUrls.size();
        }

        public static class PhotoViewHolder extends RecyclerView.ViewHolder {
            ImageView imageView;

            public PhotoViewHolder(View itemView) {
                super(itemView);
                imageView = itemView.findViewById(R.id.imageView_cust);
            }
        }
    }
}

package com.example.salon_app_6.Owner;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.salon_app_6.Models.UserDetails;
import com.example.salon_app_6.R;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.List;

public class BusinessDetails extends Fragment {

    EditText shopname, shopaddress;
    String tshopname, tshopaddress;
    private ImageView edtShopName, edtShopAddress;
    private FirebaseUser user;
    private FirebaseAuth mAuth;
    private static List<Uri> selectedImages;
    private DatabaseReference userRef;

    private String userId;

    private RecyclerView recyclerView;
    private static List<String> imageUrls;
    private ShopPhotoAdapter adapter;
    ImageButton shopimgadd;

    public static BusinessDetails newInstance() {
        return new BusinessDetails();
    }

    @SuppressLint("MissingInflatedId")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_business_details, container, false);
        mAuth = FirebaseAuth.getInstance();
        shopname = view.findViewById(R.id.udtShopName);
        shopaddress = view.findViewById(R.id.udtShopAddress);
        edtShopName = view.findViewById(R.id.udtShopNameIcon);
        edtShopAddress = view.findViewById(R.id.udtShopAddressIcon);
        shopimgadd = view.findViewById(R.id.shopimageadd);

        user = mAuth.getCurrentUser();
        userId = user.getUid();
        userRef = FirebaseDatabase.getInstance().getReference("users").child(userId);

        recyclerView = view.findViewById(R.id.recyclerView_bu);
        recyclerView.setLayoutManager(new GridLayoutManager(getActivity(), 2));
        imageUrls = new ArrayList<>();
        selectedImages = new ArrayList<>();
        adapter = new ShopPhotoAdapter(imageUrls);
        recyclerView.setAdapter(adapter);

        fetchUserData();

        shopimgadd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openGallery();
            }
        });

        FirebaseUser firebaseUser = mAuth.getCurrentUser();
        if (firebaseUser != null) {
            showUserProfile(firebaseUser);
        } else {
            Toast.makeText(getActivity(), "User details not available", Toast.LENGTH_SHORT).show();
        }

        edtShopName.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showEditDialog("shopname", shopname.getText().toString());
            }
        });

        edtShopAddress.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showEditDialog("shopaddress", shopaddress.getText().toString());
            }
        });

        return view;
    }

    private void fetchUserData() {
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("users").child(userId).child("shopimage");

        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                imageUrls.clear();
                if (dataSnapshot.exists()) {
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        String imageUrl = snapshot.getValue(String.class);
                        imageUrls.add(imageUrl);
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

    private void showEditDialog(final String fieldName, String currentValue) {
        final Dialog editDialog = new Dialog(getActivity());
        editDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        editDialog.setContentView(R.layout.user_edit_detils);

        final TextView title = editDialog.findViewById(R.id.dialogTitle);
        final EditText editText = editDialog.findViewById(R.id.editText);
        editText.setText(currentValue);
        title.setText(fieldName);

        Button saveButton = editDialog.findViewById(R.id.saveButton);
        Button cancelButton = editDialog.findViewById(R.id.cancelButton);

        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String newValue = editText.getText().toString();
                updateFieldValue(fieldName, newValue);
                editDialog.dismiss();
            }
        });

        cancelButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                editDialog.dismiss();
            }
        });

        editDialog.show();
    }

    private void updateFieldValue(final String fieldName, final String newValue) {
        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("users").child(userId);
        userRef.child(fieldName.toLowerCase()).setValue(newValue);

        switch (fieldName) {
            case "shopname":
                shopname.setText(newValue);
                break;
            case "shopaddress":
                shopaddress.setText(newValue);
                break;
        }
    }

    private void showUserProfile(@NonNull FirebaseUser firebaseUser) {
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("users").child(firebaseUser.getUid());

        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    UserDetails userDetails = snapshot.getValue(UserDetails.class);
                    if (userDetails != null) {
                        tshopname = userDetails.getShopname();
                        tshopaddress = userDetails.getShopaddress();

                        shopname.setText(tshopname);
                        shopaddress.setText(tshopaddress);
                    } else {
                        Toast.makeText(getActivity(), "User details not found", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(getActivity(), "User details not found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getActivity(), "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                Log.e("UserProfile", "Database Error: " + error.getMessage());
            }
        });
    }

    private void openGallery() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Select Picture"), 123);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 123 && resultCode == getActivity().RESULT_OK && data != null) {
            if (data.getData() != null) {
                Uri uri = data.getData();
                selectedImages.add(uri);
                uploadImageToFirebaseStorage(uri);
            } else if (data.getClipData() != null) {
                int count = data.getClipData().getItemCount();
                for (int i = 0; i < count; i++) {
                    Uri uri = data.getClipData().getItemAt(i).getUri();
                    selectedImages.add(uri);
                    uploadImageToFirebaseStorage(uri);
                }
            }
        }
    }

    private void uploadImageToFirebaseStorage(Uri imageUri) {
        StorageReference storageRef = FirebaseStorage.getInstance().getReference()
                .child("shop_image")
                .child(userId)
                .child(imageUri.getLastPathSegment());

        storageRef.putFile(imageUri)
                .addOnSuccessListener(taskSnapshot -> {
                    storageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                        saveImageToFirebaseDatabase(uri.toString());
                    });
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getActivity(), "Failed to upload image", Toast.LENGTH_SHORT).show();
                    Log.e("UploadImage", "Error: " + e.getMessage());
                });
    }

    private void saveImageToFirebaseDatabase(String imageUrl) {
        DatabaseReference userImagesReference = FirebaseDatabase.getInstance().getReference("users")
                .child(userId)
                .child("shopimage");

        String imageKey = String.valueOf(imageUrls.size()); // Use the size as the key

        userImagesReference.child(imageKey).setValue(imageUrl);
        imageUrls.add(imageUrl);
        adapter.notifyDataSetChanged();
    }

    private class ShopPhotoAdapter extends RecyclerView.Adapter<ShopPhotoAdapter.PhotoViewHolder> {
        private List<String> imageUrls;

        public ShopPhotoAdapter(List<String> imageUrls) {
            this.imageUrls = imageUrls;
        }

        @NonNull
        @Override
        public PhotoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.salonimag_owner_profile, parent, false);
            return new PhotoViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull PhotoViewHolder holder, @SuppressLint("RecyclerView") int position) {
            String imageUrl = imageUrls.get(position);
            Picasso.get().load(imageUrl).into(holder.imageView);

            holder.removeIcon.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    removeImage(position);
                }
            });
        }

        @Override
        public int getItemCount() {
            return imageUrls.size();
        }

        private void removeImage(int position) {
            if (position >= 0 && position < imageUrls.size()) {
                String removedImageUrl = imageUrls.remove(position);
                notifyDataSetChanged();
                removeImageFromStorage(removedImageUrl);
                removeImageFromDatabase(position);
            } else {
                Toast.makeText(getActivity(), "Invalid index or empty list", Toast.LENGTH_SHORT).show();
            }
        }

        private void removeImageFromStorage(String imageUrl) {
            StorageReference storageRef = FirebaseStorage.getInstance().getReferenceFromUrl(imageUrl);
            storageRef.delete().addOnSuccessListener(aVoid -> {}).addOnFailureListener(exception -> {
                Log.e("RemoveImage", "Error deleting image from storage: " + exception.getMessage());
            });
        }

        private void removeImageFromDatabase(int position) {
            String imageKey = getImageKey(position);
            DatabaseReference userImagesReference = FirebaseDatabase.getInstance().getReference("users")
                    .child(userId)
                    .child("shopimage")
                    .child(imageKey);

            userImagesReference.removeValue().addOnSuccessListener(aVoid -> {}).addOnFailureListener(exception -> {
                Log.e("RemoveImage", "Error removing image URL from database: " + exception.getMessage());
            });
        }

        private String getImageKey(int position) {
            return String.valueOf(position);
        }

        public class PhotoViewHolder extends RecyclerView.ViewHolder {
            ImageView imageView;
            ImageView removeIcon;

            public PhotoViewHolder(View itemView) {
                super(itemView);
                imageView = itemView.findViewById(R.id.imageView_profile);
                removeIcon = itemView.findViewById(R.id.removeIcon_profole);
            }
        }
    }
}

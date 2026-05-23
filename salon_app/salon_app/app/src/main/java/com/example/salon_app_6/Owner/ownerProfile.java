package com.example.salon_app_6.Owner;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
import com.example.salon_app_6.Models.UserDetails;
import com.example.salon_app_6.R;
import com.example.salon_app_6.View.tabAdepter;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.Map;

public class ownerProfile extends AppCompatActivity {

    private static final int REQUEST_IMAGE_CAPTURE = 1;
    private static final int REQUEST_PICK_IMAGE = 2;

    private ViewPager2 viewPager;
    private TabLayout tabLayout;

    private ImageView imageView;
    private ImageView addimg;

    private FirebaseAuth mAuth;
    private DatabaseReference userRef;
    private FirebaseStorage storage;
    private StorageReference storageReference;
    private FirebaseUser user;
    private String userId;
    private Uri selectedImageUri;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile_page);

        mAuth = FirebaseAuth.getInstance();
        user = mAuth.getCurrentUser();
        userId = user.getUid();
        userRef = FirebaseDatabase.getInstance().getReference("users").child(userId);
        storage = FirebaseStorage.getInstance();
        storageReference = storage.getReference();

        viewPager = findViewById(R.id.viewPager);
        tabLayout = findViewById(R.id.tablayout);

        tabAdepter adapter = new tabAdepter(this);
        viewPager.setAdapter(adapter);

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            // Set the custom view for each tab
            tab.setCustomView(adapter.createTabView(tabLayout, position));
        }).attach();

        imageView = findViewById(R.id.addownerimg);
        addimg = findViewById(R.id.addimgowner);

        // Set the current user profile image here in the ImageView
        setCurrentUserProfileImage();

        addimg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showCustomDialog();
            }
        });
    }

    private void setCurrentUserProfileImage() {
        if (user != null) {
            userRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    UserDetails userDetails = dataSnapshot.getValue(UserDetails.class);

                    if (userDetails != null) {
                        String profileImageUrl = userDetails.getProfileImageUrl();

                        RequestOptions requestOptions = new RequestOptions();// Replace with your error drawable

                        if (profileImageUrl != null && !profileImageUrl.isEmpty()) {
                            Glide.with(ownerProfile.this)
                                    .load(profileImageUrl)
                                    .apply(requestOptions)
                                    .diskCacheStrategy(DiskCacheStrategy.NONE)
                                    .skipMemoryCache(true)
                                    .into(imageView);
                        } else {
                            // If the user's profile image URL is not available, you can set a default image
                            Glide.with(ownerProfile.this)
                                    .load(R.drawable.defult)  // Replace with your default drawable
                                    .apply(requestOptions)
                                    .diskCacheStrategy(DiskCacheStrategy.NONE)
                                    .skipMemoryCache(true)
                                    .into(imageView);
                        }
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {
                    // Handle errors
                }
            });
        }
    }


    private void showCustomDialog() {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.camera_dialog);

        LinearLayout Gel = dialog.findViewById(R.id.gel);
        LinearLayout Camara = dialog.findViewById(R.id.cemara);
        ImageView cancelButton = dialog.findViewById(R.id.cancelButton);

        Camara.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                capturePhoto();
            }
        });

        Gel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                pickImageFromGallery();
            }
        });

        cancelButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
            }
        });

        dialog.show();
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.getWindow().setGravity(Gravity.BOTTOM);
    }

    private void showConfirmationDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage("Do you want to upload this photo?")
                .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        // User confirmed, proceed with uploading
                        uploadImageToFirebase();
                    }
                })
                .setNegativeButton("No", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        selectedImageUri = null;
                    }
                });

        builder.create().show();
    }

    private void pickImageFromGallery() {
        Intent pickPhotoIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        if (pickPhotoIntent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(pickPhotoIntent, REQUEST_PICK_IMAGE);
        }
    }

    private void capturePhoto() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == Activity.RESULT_OK) {

            showConfirmationDialog();
            if (requestCode == REQUEST_IMAGE_CAPTURE) {
                Bundle extras = data.getExtras();
                if (extras != null) {
                    Bitmap imageBitmap = (Bitmap) extras.get("data");
//                    imageView.setImageBitmap(imageBitmap);
                    selectedImageUri = getImageUri(this, imageBitmap);
                }
            } else if (requestCode == REQUEST_PICK_IMAGE) {
                if (data != null && data.getData() != null) {
                    Uri selectedImage = data.getData();
//                    imageView.setImageURI(selectedImage);

                    // Store the selected image URI
                    selectedImageUri = selectedImage;
                }
            }

            // Show confirmation dialog after selecting the photo

        }
    }

    private void uploadImageToFirebase() {

        if (user != null && selectedImageUri != null) {

            StorageReference profileImageRef = storageReference.child("profile_images").child(userId + ".jpg");

            // Upload the image to Firebase Storage
            profileImageRef.putFile(selectedImageUri)
                    .addOnCompleteListener(this, task -> {
                        if (task.isSuccessful()) {
                            // Image upload successful, get the download URL
                            profileImageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                                String profileImageUrl = uri.toString();
                                // Update the user's profile image URL in the database
                                updateProfileImageInDatabase(userId, profileImageUrl);

                                // Update the ImageView after successful upload
                                imageView.setImageURI(selectedImageUri);
                            });
                        } else {
                            // If image upload fails, handle the error
                            // You can add a Toast or log statement here
                        }
                    });
        }
    }

    private void updateProfileImageInDatabase(String userId, String profileImageUrl) {


        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull com.google.firebase.database.DataSnapshot dataSnapshot) {
                UserDetails userDetails = dataSnapshot.getValue(UserDetails.class);

                if (userDetails != null) {
                    // Update the user details with the new profile image URL
                    userDetails.setProfileImageUrl(profileImageUrl);

                    // Update the user details in the database
                    Map<String, Object> updateValues = new HashMap<>();
                    updateValues.put("profileImageUrl", profileImageUrl);
                    userRef.updateChildren(updateValues);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle errors
            }
        });
    }

    private Uri getImageUri(Activity activity, Bitmap bitmap) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, bytes);
        String path = MediaStore.Images.Media.insertImage(activity.getContentResolver(), bitmap, "Title", null);
        return Uri.parse(path);
    }
}

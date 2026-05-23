package com.example.salon_app_6;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatImageButton;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.salon_app_6.Models.UserDetails;
import com.example.salon_app_6.View.ImageAdapter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.security.acl.Owner;
import java.util.ArrayList;

public class shopimage extends AppCompatActivity implements View.OnClickListener, ImageAdapter.OnImageClickListener {
    RecyclerView recyclerView;
    ArrayList<Uri> list;
    ImageAdapter adapter;
    AppCompatImageButton button;
    AppCompatButton next;

    private FirebaseAuth mAuth;
    private DatabaseReference databaseReference;
    String colum[] = {
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.READ_EXTERNAL_STORAGE
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shopimage);

        mAuth = FirebaseAuth.getInstance();
        databaseReference = FirebaseDatabase.getInstance().getReference("shopimage");

        list = new ArrayList<>();
        recyclerView = findViewById(R.id.recycler);
        button = findViewById(R.id.addimg);
        next = findViewById(R.id.btnimgnext);
        adapter = new ImageAdapter(list, this);
        recyclerView.setLayoutManager(new GridLayoutManager(shopimage.this, 2));
        recyclerView.setAdapter(adapter);
        button.setOnClickListener(this);

        next.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                storeImagesInFirebase();
            }
        });

        if ((ActivityCompat.checkSelfPermission(
                this, colum[0]) != PackageManager.PERMISSION_GRANTED) &&
                (ActivityCompat.checkSelfPermission(
                        this, colum[1]) != PackageManager.PERMISSION_GRANTED)) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                requestPermissions(colum, 123);
            }
        }
    }


    private void storeImagesInFirebase() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            String userId = user.getUid();

            // Get a reference to the Firebase Storage
            FirebaseStorage storage = FirebaseStorage.getInstance();
            StorageReference storageRef = storage.getReference().child("shop_image").child(userId);

            // Create a list to store the download URLs
            ArrayList<String> downloadUrls = new ArrayList<>();

            // Use a counter to keep track of the number of images uploaded
            final int[] uploadCounter = {0};

            // Upload each image to Firebase Storage
            for (int i = 0; i < list.size(); i++) {
                Uri imageUri = list.get(i);
                StorageReference imageRef = storageRef.child("image" + i);

                // Upload the image
                UploadTask uploadTask = imageRef.putFile(imageUri);

                // Get the download URL after the image is uploaded
                uploadTask.continueWithTask(task -> {
                    if (!task.isSuccessful()) {
                        throw task.getException();
                    }

                    // Continue with the task to get the download URL
                    return imageRef.getDownloadUrl();
                }).addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Uri downloadUri = task.getResult();
                        if (downloadUri != null) {
                            // Add the download URL to the list
                            downloadUrls.add(downloadUri.toString());
                        }
                    } else {
                        Log.e("FirebaseStorage", "Error uploading image: " + task.getException());
                    }

                    // Increase the upload counter
                    uploadCounter[0]++;

                    // If all images are uploaded, save the download URLs to the database
                    if (uploadCounter[0] == list.size()) {
                        saveDownloadUrlsToDatabase(userId, downloadUrls);
                    }
                });
            }
        } else {
            Toast.makeText(this, "User not authenticated", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveDownloadUrlsToDatabase(String userId, ArrayList<String> downloadUrls) {
        // Store the list of download URLs under the user's ID
        DatabaseReference userImagesReference = FirebaseDatabase.getInstance().getReference("users")
                .child(userId)
                .child("shopimage"); // Use a specific node for image URLs
        userImagesReference.setValue(downloadUrls);

        Toast.makeText(this, "Images stored successfully", Toast.LENGTH_SHORT).show();
        Intent i = new Intent(shopimage.this, com.example.salon_app_6.Owner.TimeSchedule.class);
        startActivity(i);

    }


    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.addimg) {
            openGallery();
        }
    }

    private void openGallery() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Select Picture"), 123);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 123 && resultCode == RESULT_OK) {
            if (data != null && data.getClipData() != null) {
                int itemCount = data.getClipData().getItemCount();
                for (int i = 0; i < itemCount; i++) {
                    list.add(data.getClipData().getItemAt(i).getUri());
                }
                updateUI();
            }
        }
    }

    private void updateUI() {
        adapter.notifyDataSetChanged();
    }

    @Override
    public void onImageClick(int position) {
        list.remove(position);
        updateUI();
    }
}
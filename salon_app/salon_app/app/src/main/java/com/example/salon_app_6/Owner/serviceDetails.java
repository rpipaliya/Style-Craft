package com.example.salon_app_6.Owner;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.salon_app_6.Models.Service;
import com.example.salon_app_6.R;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.UUID;

public class serviceDetails extends AppCompatActivity {
    EditText txtDescription,txtTime,txtPrice,txtService,txtCategory;
    Service service;
    String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

    FirebaseStorage storage = FirebaseStorage.getInstance();

    // Create a StorageReference pointing to the root of your storage bucket
    StorageReference storageRef = storage.getReference();
    ImageView backButton;
    ShapeableImageView image;
    private static final int REQUEST_IMAGE_CAPTURE = 1;

    ImageView mainImage;
    ImageView editCategory,editPrice,editServiceName,editTime,editDescription;
    FirebaseDatabase database = FirebaseDatabase.getInstance();
    DatabaseReference ref = database.getReference();
    String key;
    Uri imageuri;




    private final ActivityResultLauncher<Intent> activityResultLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        if (result.getData() != null) {
                            imageuri = result.getData().getData();
                            Glide.with(serviceDetails.this).load(imageuri).into(image);
                            Glide.with(serviceDetails.this).load(imageuri).into(mainImage);
                            uploadImage();

                        }
                    }
                    else
                    {
//                        Toast.makeText(addService.this, "Please select an image", Toast.LENGTH_SHORT).show();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service_details);
        editCategory=findViewById(R.id.editCategory);
        editPrice=findViewById(R.id.editPrice);
        editServiceName=findViewById(R.id.editName);
        editTime=findViewById(R.id.editTime);
        editDescription=findViewById(R.id.editDescription);

        backButton=findViewById(R.id.backButton);
        txtService=findViewById(R.id.txtService);
        txtDescription=findViewById(R.id.txtDescription);
        txtTime=findViewById(R.id.txtTime);
        txtPrice=findViewById(R.id.txtPrice);
        txtCategory=findViewById(R.id.txtCategory);
        mainImage=findViewById(R.id.mainImage);
        image = findViewById(R.id.image);
        service= (Service) getIntent().getSerializableExtra("Modal");


        if (service!=null){
            txtCategory.setText(service.getCategory());
            txtService.setText(service.getName());
            txtDescription.setText(service.getDescription());
            txtTime.setText(service.getTime());
            txtPrice.setText(service.getPrice());

            key = service.getServiceKey();
            Glide.with(serviceDetails.this).load(service.getImage()) .into(image);
            Glide.with(serviceDetails.this).load(service.getImage()) .into(mainImage);

        }
        backButton.setOnClickListener(view -> {
            finish();
        });


        editCategory.setOnClickListener(view -> {
            showEditDialog("category", txtCategory.getText().toString(),txtCategory);
        });

        editServiceName.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showEditDialog("name", txtService.getText().toString(),txtService);

            }
        });

        editTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showEditDialog("time", txtTime.getText().toString(),txtTime);
            }
        });

        editPrice.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showEditDialog("price", txtPrice.getText().toString(),txtPrice);
            }
        });

        editDescription.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showEditDialog("description", txtDescription.getText().toString(),txtDescription);
            }
        });


        findViewById(R.id.plusIcon).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showCustomDialog();
            }
        });


    }


    private void showEditDialog(String fieldName, String currentValue,TextView txt) {

        final Dialog editDialog = new Dialog(this);
        editDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        editDialog.setContentView(R.layout.user_edit_detils);

        final TextInputEditText editText = editDialog.findViewById(R.id.editText);
        final TextView title= editDialog.findViewById(R.id.dialogTitle);

        editText.setText(currentValue);
        title.setText(fieldName);

        Button saveButton = editDialog.findViewById(R.id.saveButton);
        Button cancelButton = editDialog.findViewById(R.id.cancelButton);

        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String newValue = editText.getText().toString();
                txt.setText(newValue);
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
    public void updateFieldValue(String fieldName, String newValue) {
        ref.child("users/" + userId +"/Service/"+key+"/"+fieldName).setValue(newValue);
    }


    //image


    private void showCustomDialog() {
        final Dialog dialog = new Dialog(serviceDetails.this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.camera_dialog);
        LinearLayout cameraLayout = dialog.findViewById(R.id.cemara);
        LinearLayout galleryLayout = dialog.findViewById(R.id.gel);
        ImageView cancelButton = dialog.findViewById(R.id.cancelButton);

        cameraLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                capturePhoto();
            }
        });

        galleryLayout.setOnClickListener(new View.OnClickListener() {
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
    private void capturePhoto() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(serviceDetails.this.getPackageManager()) != null) {
            startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
        }
    }
    private void pickImageFromGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        activityResultLauncher.launch(intent);
    }

    private void openFileChooser() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        startActivityForResult(intent, 1);
    }

    private void uploadImage() {
        if (imageuri != null) {
            String imageName = UUID.randomUUID().toString();

            StorageReference imageRef = storageRef.child("images/" + imageName);

            imageRef.putFile(imageuri)
                    .addOnSuccessListener(taskSnapshot -> {
                        if (taskSnapshot != null) {
                            imageRef.getDownloadUrl().addOnSuccessListener(downloadUri -> {
                                if (downloadUri != null) {
                                    // Handle successful image upload and download URL retrieval
                                    Toast.makeText(serviceDetails.this, "Image uploaded successfully!", Toast.LENGTH_SHORT).show();

                                    // Save the download URL to Firebase Realtime Database or Firestore
                                    saveDownloadUrlToDatabase(downloadUri.toString());
                                } else {
                                    Toast.makeText(serviceDetails.this, "Error getting download URL", Toast.LENGTH_SHORT).show();
                                }
                            });
                        } else {
                            Toast.makeText(serviceDetails.this, "Error uploading image", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .addOnFailureListener(e -> {
                        // Handle failure during image upload
                        Toast.makeText(serviceDetails.this, "Error uploading image", Toast.LENGTH_SHORT).show();
                    });
        } else {
            Toast.makeText(this, "No image selected", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveDownloadUrlToDatabase(String downloadUrl) {
        // Assuming 'ref' is your DatabaseReference pointing to the specific service node
//        ref.child("Service/" + key + "/image").setValue(downloadUrl);
         ref.child("users/" + userId + "/Service/" + key + "/image").setValue(downloadUrl);

    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 1 && resultCode == RESULT_OK && data != null && data.getData() != null) {
            imageuri = data.getData();
            image.setImageURI(imageuri);
        }
    }


}
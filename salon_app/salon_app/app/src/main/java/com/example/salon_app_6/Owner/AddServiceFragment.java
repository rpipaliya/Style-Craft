package com.example.salon_app_6.Owner;
import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatButton;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.bumptech.glide.Glide;
import com.example.salon_app_6.Models.Service;
import com.example.salon_app_6.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.jaredrummler.materialspinner.MaterialSpinner;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class AddServiceFragment extends Fragment
{
    private String name, price, time, description;
    private EditText edtName, edtPrice, edtTime, edtDescription;
    private AppCompatButton btnAddService;
    private ImageView imageView;
    private StorageReference storageReference;
    private Uri image;
    private MaterialSpinner spinnerCategory;
    private ArrayAdapter<String> adapter;
    private String selectedItem;
    private AppCompatButton  viewS;
    private FirebaseAuth auth;
    DatabaseReference databaseReference;
    private final ActivityResultLauncher<Intent> activityResultLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        if (result.getData() != null) {
                            btnAddService.setEnabled(true);
                            image = result.getData().getData();
                            Glide.with(requireActivity()).load(image).into(imageView);
                        }
                    } else {
                        Toast.makeText(requireContext(), "Please select an image", Toast.LENGTH_SHORT).show();
                    }
                }
            });

    public AddServiceFragment() {
    }

    public static Fragment newInstance() {
        return new AddServiceFragment();

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_add_service, container, false);
        spinnerCategory = view.findViewById(R.id.spinnerCategory);

//        add = view.findViewById(R.id.btnAdd);
//        viewS = view.findViewById(R.id.btnView);
        storageReference = FirebaseStorage.getInstance().getReference();
        edtName = view.findViewById(R.id.edtName);
        edtTime = view.findViewById(R.id.edtTime);
        edtPrice = view.findViewById(R.id.edtPrice);
        edtDescription = view.findViewById(R.id.edtDescription);
        btnAddService = view.findViewById(R.id.btnAddService);
        imageView = view.findViewById(R.id.imageView);
        FirebaseApp.initializeApp(requireActivity());
        storageReference = FirebaseStorage.getInstance().getReference();
        databaseReference = FirebaseDatabase.getInstance().getReference().child("Category");

        List<String> categoriesItems = new ArrayList<>();


        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference().child("Category");
        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot)
            {
                List<String> categoriesItems = new ArrayList<>();
                for (DataSnapshot categorySnapshot : dataSnapshot.getChildren())
                {
                    String categoryName = categorySnapshot.child("name").getValue(String.class);
                    categoriesItems.add(categoryName);
                }
                if (getActivity() != null)
                {
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(getActivity(), android.R.layout.simple_spinner_item, categoriesItems);
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spinnerCategory.setAdapter(adapter);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });

        if (isAdded() && getActivity() != null)
        {
            adapter = new ArrayAdapter<>(getActivity(), android.R.layout.simple_spinner_item, categoriesItems);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerCategory.setAdapter(adapter);
        }


//        viewS.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view13)
//            {
//                replace(new viewService());
//            }
//        });

        spinnerCategory.setOnItemSelectedListener(new MaterialSpinner.OnItemSelectedListener<String>() {
            @Override
            public void onItemSelected(MaterialSpinner view, int position, long id, String item) {
                selectedItem = item;

            }
        });
        btnAddService.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                name = edtName.getText().toString();
                time = edtTime.getText().toString();
                price = edtPrice.getText().toString();
                description = edtDescription.getText().toString();
                String imagePath = "images/" + UUID.randomUUID().toString();
                if(selectedItem == null)
                {
                    selectedItem = "hair";
                }
                else
                {
                    addservices(selectedItem, name, time, price, description, imagePath);
                    uploadImage(image, imagePath);
                }
            }
        });

        view.findViewById(R.id.plusIcon).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showCustomDialog();
            }
        });
        return view;
    }

    private void addservices(String selectedItem, String name, String time, String price, String description, String imagePath)
    {
        auth = FirebaseAuth.getInstance();
        FirebaseUser firebaseUser = auth.getCurrentUser();

        if (firebaseUser != null)
        {
            String userId = firebaseUser.getUid();
            Service service = new Service(userId, selectedItem, name, price, time, description, imagePath);
            DatabaseReference userRef =
                    FirebaseDatabase.getInstance().getReference("users")
                    .child(FirebaseAuth.getInstance().getCurrentUser().getUid())
                    .child("Service");
            String serviceId = userRef.push().getKey();
            userRef.child(serviceId).setValue(service).addOnCompleteListener(new OnCompleteListener<Void>()
            {
                @Override
                public void onComplete(@NonNull Task<Void> task)
                {
                    if (task.isSuccessful())
                    {
                        Toast.makeText(requireContext(), "Service added successfully", Toast.LENGTH_SHORT).show();
                    }
                    else
                    {
                        Toast.makeText(requireContext(), "Failed to add service", Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }
        else
        {
            Toast.makeText(requireContext(), "User not authenticated", Toast.LENGTH_SHORT).show();
        }
    }
    private void showCustomDialog() {
        final Dialog dialog = new Dialog(requireContext());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.camera_dialog);
        LinearLayout cameraLayout = dialog.findViewById(R.id.cemara);
        LinearLayout galleryLayout = dialog.findViewById(R.id.gel);
        ImageView cancelButton = dialog.findViewById(R.id.cancelButton);

        cameraLayout.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                dialog.dismiss();
                capturePhoto();
            }
        });

        galleryLayout.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                dialog.dismiss();
                pickImageFromGallery();
            }
        });

        cancelButton.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View view)
            {
                dialog.dismiss();
            }
        });

        dialog.show();
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.getWindow().setGravity(Gravity.BOTTOM);
    }

    private void capturePhoto()
    {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(requireActivity().getPackageManager()) != null)
        {
            activityResultLauncher.launch(takePictureIntent);
        }
    }

    private void pickImageFromGallery()
    {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        activityResultLauncher.launch(intent);
    }

    private void showToastOnUiThread(String message)
    {
        if (requireActivity() != null)
        {
            requireActivity().runOnUiThread(new Runnable()
            {
                @Override
                public void run()
                {
                    Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void uploadImage(Uri file, String imagePath)
    {
        if (file != null)
        {
            String filePath = getRealPathFromURI(file);
            if (filePath != null)
            {
                StorageReference ref = storageReference.child(imagePath);
                ref.putFile(Uri.fromFile(new File(filePath)))
                        .addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>()
                        {
                            @Override
                            public void onSuccess(UploadTask.TaskSnapshot taskSnapshot)
                            {
                                ref.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>()
                                {
                                    @Override
                                    public void onSuccess(Uri downloadUri)
                                    {
                                        updateImagePathInDatabase(downloadUri.toString(), imagePath);
                                    }
                                });
                                showToastOnUiThread("Image Uploaded!!");
                            }
                        })
                        .addOnFailureListener(new OnFailureListener()
                        {
                            @Override
                            public void onFailure(@NonNull Exception e)
                            {
                                showToastOnUiThread("Failed!" + e.getMessage());
                            }
                        });
            }
            else
            {
                showToastOnUiThread("Failed to get file path from URI");
            }
        }
        else
        {
            showToastOnUiThread("Image URI is null");
        }
    }

    private void updateImagePathInDatabase(String imageUrl, String imagePath)
    {
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("users")
                .child(FirebaseAuth.getInstance().getCurrentUser().getUid())
                .child("Service");
        databaseReference.orderByChild("image").equalTo(imagePath).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot)
            {
                for (DataSnapshot snapshot : dataSnapshot.getChildren())
                {
                    snapshot.getRef().child("image").setValue(imageUrl);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                showToastOnUiThread("Failed to update image path in the database: " + databaseError.getMessage());
            }
        });
    }
    private String getRealPathFromURI(Uri uri)
    {
        String[] projection = {MediaStore.Images.Media.DATA};
        Cursor cursor = requireActivity().getContentResolver().query(uri, projection, null, null, null);
        if (cursor == null) return null;
        int columnIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
        cursor.moveToFirst();
        String filePath = cursor.getString(columnIndex);
        cursor.close();
        return filePath;
    }
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
    }

    private void replace(Fragment fragment) {
        FragmentTransaction fragmentTransaction = getActivity().getSupportFragmentManager().beginTransaction();
        fragmentTransaction.replace(R.id.frame_layout, fragment);
        fragmentTransaction.commit();
    }
}
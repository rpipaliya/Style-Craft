package com.example.salon_app_6.Customer;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.salon_app_6.Models.UserDetails;
import com.example.salon_app_6.R;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class CustomerDetails extends Fragment {
    FirebaseAuth auth;
    TextView name, email, contact;
    String tname, temail, tcontact;
    private ImageView editNameIcon, editEmailIcon, editContactIcon;

    public static CustomerDetails newInstance() {
        return new CustomerDetails();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_customer_details, container, false);

        name = view.findViewById(R.id.edtProfileCustName);
        email = view.findViewById(R.id.edtProfileCustEmail);
        contact = view.findViewById(R.id.edtProfileCustContact);
        editNameIcon = view.findViewById(R.id.editNameIcon);
        editEmailIcon = view.findViewById(R.id.editEmailIcon);
        editContactIcon = view.findViewById(R.id.editContactIcon);
        auth = FirebaseAuth.getInstance();

        FirebaseUser firebaseUser = auth.getCurrentUser();
        if (firebaseUser == null) {
            Toast.makeText(getActivity(), "User not logged in", Toast.LENGTH_SHORT).show();
        } else {
            showUserProfile(firebaseUser);
        }

        editNameIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showEditDialog("name", name.getText().toString());
            }
        });
        editEmailIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showEditDialog("email", email.getText().toString());
            }
        });

        editContactIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showEditDialog("contact", contact.getText().toString());
            }
        });
        return view;
    }

    private void showEditDialog(final String fieldName, String currentValue) {
        final Dialog editDialog = new Dialog(getActivity());
        editDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        editDialog.setContentView(R.layout.user_edit_detils);

        final TextInputEditText editText = editDialog.findViewById(R.id.editText);
        final TextView title = editDialog.findViewById(R.id.dialogTitle);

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
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(getActivity(), "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = currentUser.getUid();
        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("users").child(userId);

        userRef.child(fieldName.toLowerCase()).setValue(newValue)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        switch (fieldName) {
                            case "name":
                                name.setText(newValue);
                                break;
                            case "email":
                                email.setText(newValue);
                                break;
                            case "contact":
                                contact.setText(newValue);
                                break;
                        }
                        Toast.makeText(getActivity(), "Field updated successfully", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(getActivity(), "Failed to update field: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void showUserProfile(FirebaseUser firebaseUser) {
        String userid = firebaseUser.getUid();
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("users").child(userid);

        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    UserDetails userDetails = snapshot.getValue(UserDetails.class);
                    if (userDetails != null) {
                        temail = firebaseUser.getEmail();
                        tname = userDetails.getName();
                        tcontact = snapshot.child("contact").getValue(String.class);
                        if (tcontact == null) {
                            // Handle null contact number
                            tcontact = "N/A";
                        }
                        email.setText(temail);
                        name.setText(tname);
                        contact.setText(tcontact);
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
            }
        });
    }
}

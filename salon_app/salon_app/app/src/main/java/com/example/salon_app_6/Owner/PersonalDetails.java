package com.example.salon_app_6.Owner;

import android.app.Dialog;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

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

public class PersonalDetails extends Fragment {
    FirebaseAuth auth;
    EditText name, email, contact;
    String tname, temail, tcontact;
    private ImageView editNameIcon, editEmailIcon, editContactIcon;

    public static PersonalDetails newInstance() {
        return new PersonalDetails();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_personal_details, container, false);

        name = view.findViewById(R.id.udtOwnerName);
        email = view.findViewById(R.id.udtOwnerEmail);
        contact = view.findViewById(R.id.udtOwnerContact);
        editNameIcon = view.findViewById(R.id.udtNameIcon);
        editEmailIcon = view.findViewById(R.id.udtEmailIcon);
        editContactIcon = view.findViewById(R.id.udtContactIcon);
        auth = FirebaseAuth.getInstance();

        FirebaseUser firebaseUser = auth.getCurrentUser();
        if (firebaseUser == null) {
            Toast.makeText(getActivity(), "Something went wrong: User details not available", Toast.LENGTH_SHORT).show();
        } else {
            showUserProfile(firebaseUser);
        }

        editNameIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showEditDialog("UserName", name.getText().toString());
            }
        });
        editEmailIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showEditDialog("UserEmail", email.getText().toString());
            }
        });

        editContactIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showEditDialog("UserContact", contact.getText().toString());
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

    private boolean isValidEmail(String email) {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    private boolean isValidContact(String contact) {
        String contactRegex = "[6-9][0-9]{9}";
        return contact.matches(contactRegex);
    }

    private boolean isValidName(String name) {
        return !TextUtils.isEmpty(name);
    }

    private void updateFieldValue(final String fieldName, final String newValue) {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(getActivity(), "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(newValue)) {
            Toast.makeText(getActivity(), "Please enter a valid value", Toast.LENGTH_SHORT).show();
            return;
        }

        if (fieldName.equals("UserEmail") && !isValidEmail(newValue)) {
            Toast.makeText(getActivity(), "Please enter a valid email address", Toast.LENGTH_SHORT).show();
            return;
        }

        if (fieldName.equals("UserContact") && !isValidContact(newValue)) {
            Toast.makeText(getActivity(), "Please enter a valid contact number", Toast.LENGTH_SHORT).show();
            return;
        }

        if (fieldName.equals("UserName") && !isValidName(newValue)) {
            Toast.makeText(getActivity(), "Please enter a valid name", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = currentUser.getUid();
        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("users").child(userId);

        userRef.child(fieldName.toLowerCase()).setValue(newValue)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        switch (fieldName) {
                            case "UserName":
                                name.setText(newValue);
                                break;
                            case "UserEmail":
                                email.setText(newValue);
                                break;
                            case "UserContact":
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
                        tname = userDetails.getUsername();
                        tcontact = snapshot.child("shopcontact").getValue(String.class);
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

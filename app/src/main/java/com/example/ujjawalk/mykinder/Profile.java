package com.example.ujjawalk.mykinder;
import android.app.ProgressDialog;
import android.content.Intent;
import android.app.Activity;
import android.net.Uri;
import android.support.annotation.NonNull;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.squareup.picasso.Picasso;

public class Profile extends Activity {
    private Button logut;
    private TextView wel;
    private FirebaseAuth firebaseAuth;
    private DatabaseReference dbref;
    private TextView regshow;
    private Button imageb;
    private StorageReference storef;
    private StorageReference imgref;
    private ProgressDialog pd;
    private Button searchb;
    private ImageView propic;
    private TextView email_id;
    private String reg;
    private String name;
    private String emailid;
    private Button msg;
    private Button ok;
    private static final int GALLERY_INTENT = 2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        firebaseAuth = FirebaseAuth.getInstance();
        if (firebaseAuth.getCurrentUser() == null) {
            finish();
            startActivity(new Intent(getApplicationContext(), loginactivity.class));
        }
        pd = new ProgressDialog(this);
        pd.show();
        pd.setMessage("Loading Profile");
        String user_id = firebaseAuth.getCurrentUser().getUid().toString();
        dbref = FirebaseDatabase.getInstance().getReference().child("USERS").child(user_id);
        storef = FirebaseStorage.getInstance().getReference().child("USERS").child(user_id);
        logut = (Button) findViewById(R.id.logout);
        wel = (TextView) findViewById(R.id.welcome);
        regshow = (TextView) findViewById(R.id.reg_show);
        imageb = (Button) findViewById(R.id.image);
        propic = (ImageView) findViewById(R.id.imagebud);
        ok=(Button)findViewById(R.id.butok);
        msg=(Button) findViewById(R.id.msg_id);
        searchb=(Button)findViewById(R.id.searchb);
        email_id=(TextView)findViewById(R.id.email_id);
        dbref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                name = dataSnapshot.child("name").getValue(String.class);
                reg = dataSnapshot.child("regno").getValue(String.class);
                emailid=dataSnapshot.child("email").getValue(String.class);
                pd.dismiss();
                imgref=FirebaseStorage.getInstance().getReference().child("REG").child(reg);
                wel.setText(name);
                regshow.setText(reg);
                email_id.setText(emailid);
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });
        logut.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                firebaseAuth.signOut();
                finish();
                startActivity(new Intent(getApplicationContext(), loginactivity.class));
            }
        });
        imageb.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent in = new Intent(Intent.ACTION_PICK);
                in.setType("image/*");
                startActivityForResult(in, GALLERY_INTENT);
            }
        });
       storef.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
            @Override
            public void onSuccess(Uri uri) {
                Picasso.with(Profile.this).load(uri).fit().centerCrop().into(propic);
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Toast.makeText(getApplicationContext(),e.getMessage(),Toast.LENGTH_SHORT).show();
            }
        });
        msg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
                startActivity(new Intent(getApplicationContext(),ChatActivity.class));
            }
        });
        searchb.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(getApplicationContext(),SearchActivity.class));
            }
        });
        ok.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(getApplicationContext(),ChatOne.class));
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == GALLERY_INTENT && resultCode == RESULT_OK) {
            pd.setMessage("Uploading...");
            pd.show();
            Uri uri = data.getData();
            StorageReference filepath = storef;

            filepath.putFile(uri).addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
                @Override
                public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                    pd.dismiss();
                    Uri dwnuri=taskSnapshot.getDownloadUrl();
                    Picasso.with(Profile.this).load(dwnuri).fit().centerCrop().into(propic);
                    Toast.makeText(getApplicationContext(), "Upload Done", Toast.LENGTH_SHORT).show();
                }
            }).addOnFailureListener(new OnFailureListener() {
                @Override
                public void onFailure(@NonNull Exception e) {
                    pd.dismiss();
                    Toast.makeText(getApplicationContext(), "Upload Failed..Try Again", Toast.LENGTH_SHORT).show();

                }
            });
            StorageReference filepath2 = imgref;
            filepath2.putFile(uri).addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
                @Override
                public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                }
            }).addOnFailureListener(new OnFailureListener() {
                @Override
                public void onFailure(@NonNull Exception e) {

                }
            });
        }
    }
}

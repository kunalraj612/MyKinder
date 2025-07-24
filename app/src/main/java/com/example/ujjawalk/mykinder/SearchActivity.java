package com.example.ujjawalk.mykinder;

import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.support.annotation.NonNull;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.app.Activity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.squareup.picasso.Picasso;


public class SearchActivity extends Activity {
    private TextView search;
    private Button button;
    private DatabaseReference dbref;
    private StorageReference budsto;
    private ProgressDialog pd;
    private TextView bud_name;
    private ImageView bud_pic;
    private TextView bud_reg;
    private Button ok;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);
        search=(TextView)findViewById(R.id.searchView);
        button=(Button)findViewById(R.id.searchb);
        pd=new ProgressDialog(this);
        ok=(Button)findViewById(R.id.buttonok);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final String regno=search.getText().toString();
                dbref= FirebaseDatabase.getInstance().getReference().child("REG").child(regno);
                pd.setMessage("Searching..");
                pd.show();
               dbref.addValueEventListener(new ValueEventListener() {
                   @Override
                   public void onDataChange(DataSnapshot dataSnapshot) {
                       String name=dataSnapshot.child("name").getValue(String.class);

                               pd.dismiss();
                       if(name==null){
                           Toast.makeText(getApplicationContext(),"BUDDY NOT FOUND\nEnter another Reg No",Toast.LENGTH_SHORT).show();
                       }
                       else
                       {
                           //Toast.makeText(getApplicationContext(),"Buddy Found! "+name,Toast.LENGTH_SHORT).show();
                           bud_name=(TextView)findViewById(R.id.budname);
                           bud_reg=(TextView)findViewById(R.id.budreg);
                           bud_pic=(ImageView)findViewById(R.id.imagebud);
                           budsto= FirebaseStorage.getInstance().getReference().child("REG").child(regno);
                           dbref.addValueEventListener(new ValueEventListener() {
                               @Override
                               public void onDataChange(DataSnapshot dataSnapshot) {
                                String budname=dataSnapshot.child("name").getValue(String.class);
                                final String budreg=dataSnapshot.child("regno").getValue(String.class);
                                bud_name.setText(budname);
                                bud_reg.setText(budreg);
                                   Toast.makeText(getApplicationContext(),"BUD:"+budreg,Toast.LENGTH_SHORT).show();
                                   ok.setOnClickListener(new View.OnClickListener() {
                                       @Override
                                       public void onClick(View v) {
                                           Intent chat_intent=new Intent(getApplicationContext(),Chat_Room.class);
                                           chat_intent.putExtra("budreg",budreg);
                                           startActivity(chat_intent);

                                       }
                                   });

                               }

                               @Override
                               public void onCancelled(DatabaseError databaseError) {

                               }
                           });
                          budsto.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                               @Override
                               public void onSuccess(Uri uri) {
                                   bud_pic.setVisibility(View.VISIBLE);
                                   Picasso.with(SearchActivity.this).load(uri).fit().centerCrop().into(bud_pic);
                               }
                           }).addOnFailureListener(new OnFailureListener() {
                               @Override
                               public void onFailure(@NonNull Exception e) {
                                   Toast.makeText(getApplicationContext(),e.getMessage(),Toast.LENGTH_SHORT).show();
                                   bud_pic.setVisibility(View.INVISIBLE);
                               }
                           });
                       }
                   }

                   @Override
                   public void onCancelled(DatabaseError databaseError) {
                       pd.dismiss();
                   }
               });
            }
        });

    }
}

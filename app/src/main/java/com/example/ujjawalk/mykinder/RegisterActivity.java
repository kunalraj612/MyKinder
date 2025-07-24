package com.example.ujjawalk.mykinder;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;

import android.app.Activity;
import android.support.annotation.NonNull;
import android.support.v7.app.AppCompatActivity;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import org.w3c.dom.Text;


public class RegisterActivity extends Activity {
    private EditText email;
    private EditText password;
    private Button  btnRegister;
    private EditText name;
    private EditText regno;
    private TextView linklog;
    private ProgressDialog pd;
    private DatabaseReference testmail;
    private FirebaseAuth firebaseAuth;
    private DatabaseReference dbref;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.register);
        firebaseAuth=FirebaseAuth.getInstance();
        dbref= FirebaseDatabase.getInstance().getReference().child("USERS");
        testmail=FirebaseDatabase.getInstance().getReference().child("REG");
        if(firebaseAuth.getCurrentUser()!=null)
        {
            //go to profile
            finish();
            startActivity(new Intent(getApplicationContext(),Profile.class));
        }
        pd=new ProgressDialog(this);
        email=(EditText)findViewById(R.id.email);
        password=(EditText)findViewById(R.id.password);
        btnRegister=(Button) findViewById(R.id.btnRegister);
        linklog=(TextView) findViewById(R.id.link_to_login);
        name=(EditText)findViewById(R.id.name);
        regno=(EditText)findViewById(R.id.regno);

        linklog.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(getApplicationContext(),loginactivity.class));
            }
        });
        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                registerUser();
            }
        });


    }
    public void registerUser(){
        final String emai=email.getText().toString().trim();
        String pass=password.getText().toString().trim();
        final String nameuser=name.getText().toString().trim();
        final String reg_no=regno.getText().toString().trim();
        if(TextUtils.isEmpty(emai) || !(emai.endsWith("@karunya.edu.in")))
        {
            Toast.makeText(this,"Please Enter a valid Email",Toast.LENGTH_SHORT).show();
            return;
        }
        if(TextUtils.isEmpty(pass))
        {
            Toast.makeText(this,"Please Enter Password",Toast.LENGTH_SHORT).show();
            return;
        }
        if(TextUtils.isEmpty(nameuser)){
            Toast.makeText(this,"Please Enter Name",Toast.LENGTH_SHORT).show();
            return;
        }
        if(TextUtils.isEmpty(reg_no))
        {
            Toast.makeText(this,"Please Enter Register Number",Toast.LENGTH_SHORT).show();
            return;
        }
        pd.setMessage("Registering...");
        pd.show();
        firebaseAuth.createUserWithEmailAndPassword(emai,pass)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if(task.isSuccessful())
                        {
                            String user_id=firebaseAuth.getCurrentUser().getUid();
                            DatabaseReference cur_user=dbref.child(user_id);
                            DatabaseReference mailref=testmail.child(reg_no);
                            cur_user.child("name").setValue(nameuser);
                            cur_user.child("regno").setValue(reg_no);
                            cur_user.child("email").setValue(emai);
                            mailref.child("name").setValue(nameuser);
                            mailref.child("regno").setValue(reg_no);
                            mailref.child("email").setValue(emai);
                                pd.dismiss();
                                finish();
                                startActivity(new Intent(getApplicationContext(),Profile.class));

                        }
                        else{
                            Toast.makeText(getApplicationContext(),"Failed!! Try Again...",Toast.LENGTH_SHORT).show();
                            pd.dismiss();
                        }
                    }
                });
    }

}



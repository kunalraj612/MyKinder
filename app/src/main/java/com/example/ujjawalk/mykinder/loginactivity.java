package com.example.ujjawalk.mykinder;

import android.app.Activity;
import android.app.ProgressDialog;
import android.support.annotation.NonNull;
import android.support.v7.app.AppCompatActivity;

import android.content.Intent;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;

public class loginactivity extends Activity implements View.OnClickListener{
    private TextView email;
    private TextView password;
    private Button btnlogin;
    private TextView regBut;
    private FirebaseAuth firebaseAuth;
    private ProgressDialog pd;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login);
        firebaseAuth=FirebaseAuth.getInstance();
        if(firebaseAuth.getCurrentUser()!=null)
        {
            //go to profile
            finish();
            startActivity(new Intent(getApplicationContext(),Profile.class));
        }
        pd=new ProgressDialog(this);
        email = (EditText) findViewById(R.id.Lemail);
        password = (EditText) findViewById(R.id.Lpassword);
        btnlogin = (Button) findViewById(R.id.btnLogin);
        regBut=(TextView)findViewById(R.id.register_button);

        btnlogin.setOnClickListener(this);
        regBut.setOnClickListener(this);

    }

    public void userLogin(){
        String emai=email.getText().toString().trim();
        String pass=password.getText().toString().trim();
        if(TextUtils.isEmpty(emai) || !(emai.endsWith("@karunya.edu.in")))
        {
            Toast.makeText(this,"Please Enter a Valid Email",Toast.LENGTH_SHORT).show();
            return;
        }
        if(TextUtils.isEmpty(pass))
        {
            Toast.makeText(this,"Please Enter Password",Toast.LENGTH_SHORT).show();
            return;
        }
        pd.setMessage("Logging in...");
        pd.show();
        firebaseAuth.signInWithEmailAndPassword(emai,pass).addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {
                pd.dismiss();
                if(task.isSuccessful())
                {
                    finish();
                    startActivity(new Intent(getApplicationContext(),Profile.class));
                }
                else
                {
                    Toast.makeText(getApplicationContext(),"Invalid Email or Password",Toast.LENGTH_SHORT).show();
                }
            }
        });

    }
    @Override
    public void onClick(View v) {
        if(v == btnlogin){
            userLogin();
        }if(v == regBut){
            Intent in=new Intent(getApplicationContext(),RegisterActivity.class);
            startActivity(in);
        }

    }
}
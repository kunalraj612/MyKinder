package com.example.ujjawalk.mykinder;

import android.app.Activity;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class Chat_Room extends Activity {
    private Button btn_send;
    private EditText input_msg;
    private TextView chat_conv;
    private String user_name,room_name;
    private DatabaseReference root;
    private DatabaseReference dbref;
    private FirebaseAuth firebaseAuth;t
    private String temp_key;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat__room);
        Toast.makeText(getApplicationContext(),"************************",Toast.LENGTH_SHORT);
        btn_send=(Button) findViewById(R.id.btn_sent);
        firebaseAuth=FirebaseAuth.getInstance();
        input_msg=(EditText) findViewById(R.id.input_msg);
        chat_conv=(TextView) findViewById(R.id.chat_text);
        String user_id = firebaseAuth.getCurrentUser().getUid().toString();
        dbref = FirebaseDatabase.getInstance().getReference().child("USERS").child(user_id).child("name");
        dbref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
               user_name=dataSnapshot.getValue(String.class);
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });
        Toast.makeText(getApplicationContext(),"name :"+user_name,Toast.LENGTH_SHORT).show();
        room_name=getIntent().getExtras().get("budreg").toString();
        setTitle(" Room - "+room_name);
        root= FirebaseDatabase.getInstance().getReference().child("REG").child(room_name).child(user_name);
        btn_send.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Map<String,Object> map =new HashMap<String, Object>();
                temp_key=root.push().getKey();
                root.updateChildren(map);
                DatabaseReference message_root=root.child(temp_key);
                Map<String,Object> map2=new HashMap<String, Object>();
                map2.put("name",user_name);
                map2.put("msg",input_msg.getText().toString());
                message_root.updateChildren(map2);
                input_msg.setText("");
            }
        });
        root.addChildEventListener(new ChildEventListener() {
            @Override
            public void onChildAdded(DataSnapshot dataSnapshot, String s) {
             append_chat_conv(dataSnapshot);
            }

            @Override
            public void onChildChanged(DataSnapshot dataSnapshot, String s) {

            }

            @Override
            public void onChildRemoved(DataSnapshot dataSnapshot) {

            }

            @Override
            public void onChildMoved(DataSnapshot dataSnapshot, String s) {

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });
    }
    private  String chat_msg,chat_user_name;
    private void append_chat_conv(DataSnapshot dataSnapshot){
        Iterator i=dataSnapshot.getChildren().iterator();
        while(i.hasNext())
        {
            chat_msg=(String) ((DataSnapshot)i.next()).getValue();
            chat_user_name=(String) ((DataSnapshot)i.next()).getValue();
            chat_conv.append(chat_user_name+" : "+chat_msg+" \n");
        }
    }
}

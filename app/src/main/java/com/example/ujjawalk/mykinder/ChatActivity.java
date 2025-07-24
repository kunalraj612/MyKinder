package com.example.ujjawalk.mykinder;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
//import android.support.v7.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.support.v7.app.AppCompatActivity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

public class ChatActivity extends Activity {
    private Button add_room;
    private EditText room_name;
    private ListView listView;
    private DatabaseReference root= FirebaseDatabase.getInstance().getReference().child("CHATROOM");
    private ArrayAdapter<String> arrayAdapter;
    private String regno;
    private DatabaseReference dref;
    private ArrayList<String> list_of_room=new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);
        add_room=(Button) findViewById(R.id.btn_add_room);
        room_name=(EditText)findViewById(R.id.room_name_editText);
        listView=(ListView) findViewById(R.id.listView2);
        Intent chat_in=getIntent();
        Bundle b=chat_in.getExtras();
        regno=(String)b.get("budreg");
        dref=FirebaseDatabase.getInstance().getReference().child("REG").child(regno).child("CHAT");
        arrayAdapter=new ArrayAdapter<String>(this,android.R.layout.simple_list_item_1,list_of_room);
        listView.setAdapter(arrayAdapter);
        add_room.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Map<String,Object> map=new HashMap<String, Object>();
                map.put(room_name.getText().toString(),"");
                root.updateChildren(map);
                room_name.setText("");

            }
        });
        add_room.setVisibility(View.INVISIBLE);
        room_name.setVisibility(View.INVISIBLE);
        dref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                Set<String> set=new HashSet<String>();
                Iterator i=dataSnapshot.getChildren().iterator();
                while (i.hasNext())
                {
                    set.add(((DataSnapshot)i.next()).getKey());
                }
                list_of_room.clear();
                list_of_room.addAll(set);

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                //Intent intent=new Intent(getApplicationContext(),Chat_Room.class);
                //intent.putExtra("room_name",((TextView)view).getText().toString());
                //startActivity(intent);
            }
        });

    }

    }




package com.example.dogadoptions;



import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    FirebaseFirestore db;
    String uid;
    ArrayList<DogAdoptions> dogs = new ArrayList<>();
    DogAdapter adapter;
    EditText etDogName, etDogRace, etDogAge, etDogHeight;
    TextView tvStatus;
    ListView lvDogs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance();
        uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        etDogName = findViewById(R.id.etDogName);
        etDogRace = findViewById(R.id.etDogRace);
        etDogAge = findViewById(R.id.etDogAge);
        etDogHeight = findViewById(R.id.etDogHeight);
        tvStatus = findViewById(R.id.tvStatus);
        lvDogs = findViewById(R.id.lvDogs);

        adapter = new DogAdapter(this, dogs);
        lvDogs.setAdapter(adapter);

        Button btnAddDog = findViewById(R.id.btnAddDog);
        btnAddDog.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addDog();
            }
        });

        lvDogs.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                DogAdoptions dog = dogs.get(position);
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("מחיקת כלב")
                        .setMessage("למחוק את \"" + dog.getName() + "\"?")
                        .setPositiveButton("מחיקה", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                deleteDog(dog);
                            }
                        })
                        .setNegativeButton("ביטול", null)
                        .show();
                return true;
            }
        });

        Button btnLogout = findViewById(R.id.btnLogout);
        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FirebaseAuth.getInstance().signOut();
                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDogs();
    }

    void addDog() {
        String name = etDogName.getText().toString().trim();
        String race = etDogRace.getText().toString().trim();
        String ageText = etDogAge.getText().toString();
        String heightText = etDogHeight.getText().toString();
        if (name.isEmpty()) {
            etDogName.setError("חובה למלא שם כלב");
            return;
        }
        if (race.isEmpty()) {
            etDogRace.setError("חובה למלא גזע");
            return;
        }
        if (ageText.isEmpty()) {
            etDogAge.setError("חובה למלא גיל");
            return;
        }
        if (heightText.isEmpty()) {
            etDogHeight.setError("חובה למלא גובה");
            return;
        }
        int age = Integer.parseInt(ageText);
        int height = Integer.parseInt(heightText);

        Map<String, Object> data = new HashMap<>();
        data.put("name", name);
        data.put("race", race);
        data.put("age", age);
        data.put("height", height);

        tvStatus.setText("מוסיף...");
        db.collection("users").document(uid).collection("dogs").add(data)
                .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                    @Override
                    public void onSuccess(DocumentReference ref) {
                        etDogName.setText("");
                        etDogRace.setText("");
                        etDogAge.setText("");
                        etDogHeight.setText("");
                        loadDogs();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        tvStatus.setText("ההוספה נכשלה: " + e.getMessage());
                    }
                });
    }

    void loadDogs() {
        tvStatus.setText("טוען...");
        db.collection("users").document(uid).collection("dogs").get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot result) {
                        dogs.clear();
                        List<DocumentSnapshot> docs = result.getDocuments();
                        for (int i = 0; i < docs.size(); i++) {
                            DocumentSnapshot doc = docs.get(i);
                            String name = doc.getString("name");
                            String race = doc.getString("race");
                            Long ageLong = doc.getLong("age");
                            int age = 0;
                            if (ageLong != null) {
                                age = ageLong.intValue();
                            }
                            Long heightLong = doc.getLong("height");
                            int height = 0;
                            if (heightLong != null) {
                                height = heightLong.intValue();
                            }
                            DogAdoptions dog = new DogAdoptions(name, race, age, height);
                            dog.setId(doc.getId());
                            dogs.add(dog);
                        }
                        adapter.notifyDataSetChanged();
                        tvStatus.setText("כלבים ברשימה: " + dogs.size());
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        tvStatus.setText("הטעינה נכשלה: " + e.getMessage());
                    }
                });
    }

    void deleteDog(DogAdoptions dog) {
        db.collection("users").document(uid).collection("dogs").document(dog.getId()).delete()
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        Toast.makeText(MainActivity.this, "נמחק", Toast.LENGTH_SHORT).show();
                        loadDogs();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        tvStatus.setText("המחיקה נכשלה: " + e.getMessage());
                    }
                });
    }
}



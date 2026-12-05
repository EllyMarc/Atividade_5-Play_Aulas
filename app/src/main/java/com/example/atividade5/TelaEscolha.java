package com.example.atividade5;

import android.os.Bundle;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.content.Intent;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class TelaEscolha extends AppCompatActivity {
    private RadioGroup radioGroup;
    private RadioButton rb_Aula1, rb_Aula2;
    private FrameLayout cardAula1, cardAula2;
    private Button btn_reproduzir;
    private ImageButton btn_voltar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_tela_escolha);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        radioGroup = findViewById(R.id.radioGroup);
        rb_Aula1 = findViewById(R.id.rb_Aula1);
        rb_Aula2 = findViewById(R.id.rb_Aula2);
        btn_voltar = findViewById(R.id.btn_voltar);
        btn_reproduzir = findViewById(R.id.btn_reproduzir);
        cardAula1 = findViewById(R.id.card_aula1);
        cardAula2 = findViewById(R.id.card_aula2);

        cardAula1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                rb_Aula1.setChecked(true);
            }
        });

        cardAula2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                rb_Aula2.setChecked(true);
            }
        });

        btn_voltar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish(); // Apenas volta para a MainActivity
            }
        });

        btn_reproduzir.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View view){
                Intent intent = new Intent(TelaEscolha.this, TelaAula.class);

                //audios apenas pra ilustrar
                if(rb_Aula1.isChecked()){
                    intent.putExtra("nomeAula", "Aula Bad Lucky");
                    intent.putExtra("idAudio", R.raw.bad_luck);
                } else if (rb_Aula2.isChecked()){
                    intent.putExtra("nomeAula", "Aula Happy Birthday");
                    intent.putExtra("idAudio", R.raw.happy_birthday);
                } else {
                    Toast.makeText(TelaEscolha.this, "Escolha uma opção!", Toast.LENGTH_SHORT).show();
                    return;
                }

                startActivity(intent);
            }
        });

        // torna o card todo clicável
        cardAula1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                rb_Aula1.setChecked(true);
                rb_Aula2.setChecked(false);
            }
        });

        // torna o card todo clicável
        cardAula2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                rb_Aula2.setChecked(true);
                rb_Aula1.setChecked(false);
            }
        });

        //corrige o erro de poder selecionar mais de um rb
        rb_Aula1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                rb_Aula1.setChecked(true);
                rb_Aula2.setChecked(false);
            }
        });

        rb_Aula2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                rb_Aula2.setChecked(true);
                rb_Aula1.setChecked(false);
            }
        });
    }


}
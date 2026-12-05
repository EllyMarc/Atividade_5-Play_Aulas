package com.example.atividade5;

import android.content.Intent;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageButton;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;

public class TelaAula extends AppCompatActivity {
    private ImageButton btn_voltar;
    private MaterialButton btn_encerrar, btn_pausar;
    private TextView textView_aula, textView_tempo;
    private SeekBar seekbar;
    private MediaMetadataRetriever retriever;
    private Runnable atualizarDuracao;
    private Handler handler = new Handler(Looper.getMainLooper());
    private String tempoTotalFormatado = "00:00";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_tela_aula);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        btn_voltar = findViewById(R.id.btn_voltar);
        btn_encerrar = findViewById(R.id.btn_encerrar);
        btn_pausar = findViewById(R.id.btn_pausar);
        textView_aula = findViewById(R.id.TextView_aula);
        textView_tempo = findViewById(R.id.textView_tempo);
        seekbar = findViewById(R.id.seekbar);

        Intent intent = getIntent();
        textView_aula.setText(intent.getStringExtra("nomeAula"));
        int idAudio = intent.getIntExtra("idAudio", 0);

        String duracao;
        long milissegundos, minutos, segundos;

        retriever = new MediaMetadataRetriever();

        try {
            //endereço do audio
            Uri uriAudio = Uri.parse("android.resource://" + getPackageName() + "/" + idAudio);
            retriever.setDataSource(TelaAula.this, uriAudio);

            duracao = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);

            if (duracao != null) { //se obteve a duracao
                //faz a conversão e formação do tempo
                milissegundos = Long.parseLong(duracao);
                minutos = (milissegundos / (1000 * 60)) % 60;
                segundos = (milissegundos / 1000) % 60;

                tempoTotalFormatado = String.format("%02d:%02d", minutos, segundos);
                textView_tempo.setText("00:00 de " + tempoTotalFormatado);
            }

        } catch (Exception e) { //se não conseguir ler o arquivo de audio
            e.printStackTrace();
            textView_tempo.setText("00:00 de 00:00");
            Toast.makeText(TelaAula.this, "Erro na leitura do áudio", Toast.LENGTH_SHORT).show();
        } finally {
            try {//libera o retriever
                retriever.release();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        //serviço de áudio
        Intent serviceIntent = new Intent(TelaAula.this, AudioService.class);

        serviceIntent.putExtra("idAudio", idAudio);
        serviceIntent.putExtra("nomeAula", intent.getStringExtra("nomeAula"));


        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent);
        } else {
            startService(serviceIntent);
        }

        // controle da barra de reprodução
        atualizarDuracao = new Runnable() {//evento que atualiza o tempo e a seekbar
            @Override
            public void run() {

                int tempoAtual = AudioService.getPosicao();

                int seg = (tempoAtual / 1000) % 60;
                int min = (tempoAtual / (1000 * 60)) % 60;

                String tempoAtualFormatado = String.format("%02d:%02d", min, seg);

                textView_tempo.setText(tempoAtualFormatado + " de " + tempoTotalFormatado);

                seekbar.setProgress(tempoAtual); //seta a barrinha de progresso

                if (AudioService.getDuracao() > 0) {
                    seekbar.setMax(AudioService.getDuracao());
                }

                handler.postDelayed(this, 1000);
            }
        };

        handler.postDelayed(atualizarDuracao, 500);

        btn_voltar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish(); // apenas volta para a tela anterior
            }
        });

        btn_pausar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (AudioService.estaTocando()) { //verifica se o audio está sendo reproduzido

                    AudioService.pausarAudio();

                    //altera o texto do botão depois que for pausado
                    btn_pausar.setText("Reproduzir");
                    //altera o icone
                    btn_pausar.setIconResource(android.R.drawable.ic_media_play);

                } else {

                    AudioService.reproduzirAudio();//volta a reproduzir o audio

                    //altera o texto e o icone do botão quando for reproduzido
                    btn_pausar.setText("Pausar");
                    btn_pausar.setIconResource(android.R.drawable.ic_media_pause);
                }
            }
        });

        btn_encerrar.setOnClickListener(new View.OnClickListener() {
            //botão que encerra o áudio e retorna para a tela escolha
            @Override
            public void onClick(View view) {

                //encerra o áudio
                AudioService.encerrarAudio();

                //para o serviço
                Intent serviceIntent = new Intent(TelaAula.this, AudioService.class);
                stopService(serviceIntent);

                //interrompe as atualizações
                handler.removeCallbacks(atualizarDuracao);

                finish();

            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (handler != null && atualizarDuracao != null) {

            handler.removeCallbacks(atualizarDuracao);

        }
    }
}
package com.example.atividade5;

import android.app.Service;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.IBinder;

import androidx.core.app.NotificationCompat;

public class AudioService extends Service {
    private static MediaPlayer mediaPlayer;
    private static final String CHANNEL_ID = "canal_audio";
    private static final int NOTIFICATION_ID = 1;

    @Override
    public void onCreate() {
        super.onCreate();
        criarCanalNotificacao();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        if (intent == null) {// se a intent recebida está vazia
            stopSelf();
            return START_NOT_STICKY;
        }

        int idAudio = intent.getIntExtra("idAudio", 0);//recebe o audio
        String nomeAula = intent.getStringExtra("nomeAula");// o nome da aula

        //cria a notificação que vai aparecer quando tiver audio sendo reproduzido
        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("PlayAulas").setContentText("Reproduzindo: " + nomeAula)
                .setSmallIcon(android.R.drawable.ic_media_play)
                .setCategory(NotificationCompat.CATEGORY_TRANSPORT)
                .setOngoing(true).build();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {//serviço de primeiro plano com a notificação
            startForeground(NOTIFICATION_ID, notification, android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
        } else {
            startForeground(NOTIFICATION_ID, notification);
        }

        if (mediaPlayer == null) {//se tem algum audio usando o serviço
            //cria o media player utilizando o áudio recebido
            mediaPlayer = MediaPlayer.create(this, idAudio);

            if (mediaPlayer != null) { //se audio captudado
                //identifica quando o audio terminar
                mediaPlayer.setOnCompletionListener(mp -> stopSelf());
                mediaPlayer.start();//inicia a reprodução em audio

            } else {
                //Caso não carregue o audio
                stopSelf(); //encerra o serviço
            }
        }
        //indica que o serviço nao deve ser reiniciado automaticamente
        return START_NOT_STICKY;
    }

    //criação do canal de notificação
    private void criarCanalNotificacao() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            //define as informações do canal de notificação
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "Reprodução de áudio", NotificationManager.IMPORTANCE_LOW);
            //gerenciador responsável pelas notificações
            NotificationManager manager = getSystemService(NotificationManager.class);
            //registra o canal no sistema
            manager.createNotificationChannel(channel);
        }
    }

    public static void pausarAudio() {

        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
        }
    }
    public static void reproduzirAudio() {

        if (mediaPlayer != null && !mediaPlayer.isPlaying()) {
            mediaPlayer.start();
        }
    }

    public static void encerrarAudio() {

        if (mediaPlayer != null) {
            mediaPlayer.stop();
        }
    }

    // captura posição do audio
    public static int getPosicao() {

        if (mediaPlayer != null) {
            return mediaPlayer.getCurrentPosition();
        }

        return 0;
    }

    // captura duração
    public static int getDuracao() {

        if (mediaPlayer != null) {
            return mediaPlayer.getDuration();
        }

        return 0;
    }

    //flag de estádo do audio, reproduzindo ou não
    public static boolean estaTocando() {

        return mediaPlayer != null && mediaPlayer.isPlaying();
    }

    @Override
    public void onDestroy() {

        //libera os recursos utilizados pelo mediaplayer
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }

        //remove a notificação e encerra o serviço
        stopForeground(true);

        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        //retorna null porque o serviço não utiliza comunicação por vinculo
        return null;
    }
}
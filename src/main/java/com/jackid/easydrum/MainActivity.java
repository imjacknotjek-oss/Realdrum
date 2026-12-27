package com.jackid.easydrum;
import android.app.*;
import android.os.*;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.media.*;
import android.view.*;
import android.widget.*;
import java.util.Random;
public class MainActivity extends Activity {
 SoundPool pool; int[] sounds=new int[6]; int[] colors={0xffd85b46,0xffe0a13b,0xff558cb9,0xff8b71bb,0xff42a59a,0xffbb7654};
 String[] names={"KICK","SNARE","HI-HAT","TOM","CRASH","RIDE"};
 LinearLayout root; TextView status; Handler handler=new Handler(Looper.getMainLooper()); int step=0; boolean playing=false; int tempo=100; String[] songs={"Carol of the Bells","Dear Diary","Yellow - Coldplay","The Scientist","Fix You","Perfect","Photograph","Someone Like You","Let It Be","Imagine","A Thousand Years","Until I Found You","Counting Stars","Perfect Symphony"};
 int[][] patterns={{0,2,1,2,0,2,1,2},{0,2,2,1,0,2,1,2},{0,2,1,2,0,2,1,2},{0,2,2,1,0,2,1,2},{0,2,1,2,0,2,1,2},{0,2,1,2,0,2,1,2},{0,2,1,2,0,2,1,2},{0,2,1,2,0,2,1,2},{0,2,1,2,0,2,1,2},{0,2,1,2,0,2,1,2},{0,2,1,2,0,2,1,2},{0,2,1,2,0,2,1,2},{0,2,1,2,0,2,1,2},{0,2,1,2,0,2,1,2}};
 public void onCreate(Bundle b){super.onCreate(b); pool=new SoundPool.Builder().setMaxStreams(12).setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()).build();
 for(int i=0;i<6;i++) sounds[i]=make(i);
 root=new LinearLayout(this); root.setOrientation(1); root.setPadding(18,18,18,18); root.setBackgroundColor(0xff171b26); setContentView(root);
 TextView title=label("EASY DRUM",30); root.addView(title);
 status=label("Ketuk pad untuk bermain",16); root.addView(status);
 for(int r=0;r<3;r++){LinearLayout row=new LinearLayout(this); root.addView(row,new LinearLayout.LayoutParams(-1,0,1)); for(int c=0;c<2;c++){final int i=r*2+c; TextView pad=label(names[i],22); GradientDrawable bg=new GradientDrawable(); bg.setColor(colors[i]); bg.setCornerRadius(18); pad.setBackground(bg); pad.setOnTouchListener((v,e)->{if(e.getActionMasked()==MotionEvent.ACTION_DOWN){hit(i);v.setAlpha(.65f);return true;} if(e.getActionMasked()==MotionEvent.ACTION_UP||e.getActionMasked()==MotionEvent.ACTION_CANCEL){v.setAlpha(1f);return true;}return true;}); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-1,1);p.setMargins(6,6,6,6);row.addView(pad,p);}}
 Button choose=new Button(this);choose.setText("Pilih lagu latihan");root.addView(choose);choose.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Pilih pola latihan (bukan rekaman lagu)").setItems(songs,(dialog,i)->{start(i);status.setText("Latihan: "+songs[i]);}).setNegativeButton("Tutup",null).show());
 LinearLayout controls=new LinearLayout(this);root.addView(controls);Button stop=new Button(this);stop.setText("Stop");controls.addView(stop);stop.setOnClickListener(v->stop());TextView bpm=label("100 BPM",16);controls.addView(bpm);Button minus=new Button(this);minus.setText("−");controls.addView(minus);Button plus=new Button(this);plus.setText("+");controls.addView(plus);minus.setOnClickListener(v->{tempo=Math.max(50,tempo-10);bpm.setText(tempo+" BPM");});plus.setOnClickListener(v->{tempo=Math.min(200,tempo+10);bpm.setText(tempo+" BPM");});
 }
 TextView label(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(-1);t.setGravity(17);return t;}
 void hit(int i){pool.play(sounds[i],1,1,1,0,1);}
 int pattern=0;
 void start(int p){stop();pattern=p;playing=true;step=0;status.setText("Pola latihan dasar (bukan rekaman lagu)");handler.post(tick);}
 Runnable tick=new Runnable(){public void run(){if(!playing)return;hit(patterns[pattern][step%8]);status.setText("Ketukan "+(step%8+1)+"/8");step++;handler.postDelayed(this,30000/tempo);}};
 void stop(){playing=false;handler.removeCallbacks(tick);if(status!=null)status.setText("Ketuk pad untuk bermain");}
 protected void onPause(){super.onPause();stop();}
 protected void onDestroy(){pool.release();super.onDestroy();}
 String make(int type){int rate=22050,n=rate/2; java.io.File f=new java.io.File(getCacheDir(),"drum"+type+".wav");try{java.io.DataOutputStream o=new java.io.DataOutputStream(new java.io.FileOutputStream(f));int len=n*2; o.writeBytes("RIFF");le(o,36+len,4);o.writeBytes("WAVEfmt ");le(o,16,4);le(o,1,2);le(o,1,2);le(o,rate,4);le(o,rate*2,4);le(o,2,2);le(o,16,2);o.writeBytes("data");le(o,len,4);Random rng=new Random(type+9);double phase=0;for(int j=0;j<n;j++){double t=(double)j/rate;double noise=rng.nextDouble()*2-1;double s; if(type==0){phase+=2*Math.PI*(48+110*Math.exp(-t*35))/rate;s=Math.sin(phase)*Math.exp(-t*10);}else if(type==1){s=(.75*noise+.25*Math.sin(2*Math.PI*180*t))*Math.exp(-t*15);}else if(type==3){s=Math.sin(2*Math.PI*135*t+2*Math.sin(2*Math.PI*65*t))*Math.exp(-t*9);}else {double decay=type==2?30:type==4?6:12;s=(.65*noise+.2*Math.sin(2*Math.PI*3300*t)+.15*Math.sin(2*Math.PI*4870*t))*Math.exp(-t*decay);}s*=Math.min(1,j/35.0);le(o,(int)(Math.max(-1,Math.min(1,s))*26000),2);}o.close();return f.getAbsolutePath();}catch(Exception e){return "";}}
 void le(java.io.DataOutputStream o,int v,int bytes)throws java.io.IOException{for(int i=0;i<bytes;i++)o.writeByte(v>>(8*i));}
} String[] songs={"Carol of the Bells","Dear Diary","Yellow - Coldplay","Fix You - Coldplay","The Scientist - Coldplay","Perfect - Ed Sheeran","Someone Like You - Adele","Photograph - Ed Sheeran"};
 Spinner songs=new Spinner(this); ArrayAdapter<String> adapter=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,songs);songs.setAdapter(adapter);root.addView(songs);
 Button play=new Button(this);play.setText("Mulai pola latihan");root.addView(play);play.setOnClickListener(v->start(songs.getSelectedItemPosition()));
 LinearLayout controls=new LinearLayout(this);root.addView(controls);Button stop=new Button(this);stop.setText("Stop");controls.addView(stop);stop.setOnClickListener(v->stop());TextView bpm=label("100 BPM",16);controls.addView(bpm);Button minus=new Button(this);minus.setText("−");controls.addView(minus);Button plus=new Button(this);plus.setText("+");controls.addView(plus);minus.setOnClickListener(v->{tempo=Math.max(50,tempo-10);bpm.setText(tempo+" BPM");});plus.setOnClickListener(v->{tempo=Math.min(200,tempo+10);bpm.setText(tempo+" BPM");});
 }
 TextView label(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(-1);t.setGravity(17);return t;}
 void hit(int i){pool.play(sounds[i],1,1,1,0,1);}
 int pattern=0;
 void start(int p){stop();pattern=p;playing=true;step=0;status.setText("Pola latihan sederhana");handler.post(tick);}
 Runnable tick=new Runnable(){public void run(){if(!playing)return;hit(patterns[pattern][step%8]);status.setText("Ketukan "+(step%8+1)+"/8");step++;handler.postDelayed(this,30000/tempo);}};
 void stop(){playing=false;handler.removeCallbacks(tick);if(status!=null)status.setText("Ketuk pad untuk bermain");}
 protected void onPause(){super.onPause();stop();}
 protected void onDestroy(){pool.release();super.onDestroy();}
 String make(int type){int rate=22050,n=rate/2; java.io.File f=new java.io.File(getCacheDir(),"drum"+type+".wav");try{java.io.DataOutputStream o=new java.io.DataOutputStream(new java.io.FileOutputStream(f));int len=n*2; o.writeBytes("RIFF");le(o,36+len,4);o.writeBytes("WAVEfmt ");le(o,16,4);le(o,1,2);le(o,1,2);le(o,rate,4);le(o,rate*2,4);le(o,2,2);le(o,16,2);o.writeBytes("data");le(o,len,4);Random rng=new Random(type+9);double phase=0;for(int j=0;j<n;j++){double t=(double)j/rate;double noise=rng.nextDouble()*2-1;double s; if(type==0){phase+=2*Math.PI*(48+110*Math.exp(-t*35))/rate;s=Math.sin(phase)*Math.exp(-t*10);}else if(type==1){s=(.75*noise+.25*Math.sin(2*Math.PI*180*t))*Math.exp(-t*15);}else if(type==3){s=Math.sin(2*Math.PI*135*t+2*Math.sin(2*Math.PI*65*t))*Math.exp(-t*9);}else {double decay=type==2?30:type==4?6:12;s=(.65*noise+.2*Math.sin(2*Math.PI*3300*t)+.15*Math.sin(2*Math.PI*4870*t))*Math.exp(-t*decay);}s*=Math.min(1,j/35.0);le(o,(int)(Math.max(-1,Math.min(1,s))*26000),2);}o.close();return f.getAbsolutePath();}catch(Exception e){return "";}}
 void le(java.io.DataOutputStream o,int v,int bytes)throws java.io.IOException{for(int i=0;i<bytes;i++)o.writeByte(v>>(8*i));}
}

package com.ryan.blastai;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.*;
import android.os.*;
import android.view.accessibility.AccessibilityEvent;
import java.util.*;

public class BlastAccessibilityService extends AccessibilityService {
    public static volatile boolean RUNNING=false;
    private Handler h;
    private boolean busy=false;
    private static final int ROWS=8, COLS=5;
    private static final int[][] KNOWN={{104,176,162,8},{139,187,227,4},{211,131,78,16},{148,113,205,2}};

    @Override public void onServiceConnected(){ super.onServiceConnected(); h=new Handler(Looper.getMainLooper()); }
    @Override public void onAccessibilityEvent(AccessibilityEvent e){ if(RUNNING && !busy && e.getPackageName()!=null && e.getPackageName().toString().equals("com.unicostudio.blast2048")) schedule(); }
    @Override public void onInterrupt(){ }
    private void schedule(){ busy=true; h.postDelayed(()->take(),650); }
    private void take(){ if(Build.VERSION.SDK_INT<30){busy=false;return;} takeScreenshot(0,getMainExecutor(),new TakeScreenshotCallback(){
        @Override public void onSuccess(ScreenshotResult r){ Bitmap b=Bitmap.wrapHardwareBuffer(r.getHardwareBuffer(),r.getColorSpace()); if(b!=null){ Bitmap c=b.copy(Bitmap.Config.ARGB_8888,false); b.recycle(); r.getHardwareBuffer().close(); decide(c); c.recycle(); } else finish(); }
        @Override public void onFailure(int e){ finish(); }
    }); }
    private void finish(){ busy=false; }

    private void decide(Bitmap b){
        int w=b.getWidth(), hh=b.getHeight();
        // Board geometry is normalized from the supplied 686x1536 screenshot; this also works on 720x1600.
        float left=.036f, right=.964f, top=.123f, bottom=.798f;
        float cw=(right-left)*w/COLS, ch=(bottom-top)*hh/ROWS;
        int[][] a=new int[ROWS][COLS];
        for(int r=0;r<ROWS;r++) for(int c=0;c<COLS;c++){
            int x=Math.round((left+(c+.5f)*(right-left)/COLS)*w);
            int y=Math.round((top+(r+.5f)*(bottom-top)/ROWS)*hh);
            // sample away from the white number glyph
            int sx=Math.max(0,Math.round(x-cw*.28f)), sy=Math.max(0,Math.round(y-ch*.28f));
            int rgb=b.getPixel(Math.min(w-1,sx),Math.min(hh-1,sy));
            a[r][c]=nearest(rgb);
        }
        Move m=bestMove(a);
        if(m==null){ finish(); return; }
        // A short swipe from one equal tile toward the other. This is the native control described by the game.
        int x1=Math.round((left+(m.c1+.5f)*(right-left)/COLS)*w);
        int y1=Math.round((top+(m.r1+.5f)*(bottom-top)/ROWS)*hh);
        int x2=Math.round((left+(m.c2+.5f)*(right-left)/COLS)*w);
        int y2=Math.round((top+(m.r2+.5f)*(bottom-top)/ROWS)*hh);
        Path p=new Path(); p.moveTo(x1,y1); p.lineTo(x2,y2);
        GestureDescription.StrokeDescription s=new GestureDescription.StrokeDescription(p,0,180);
        dispatchGesture(new GestureDescription.Builder().addStroke(s).build(),new GestureResultCallback(){@Override public void onCompleted(GestureDescription g){h.postDelayed(()->{busy=false;if(RUNNING) schedule();},550);}@Override public void onCancelled(GestureDescription g){finish();}},h);
    }
    private int nearest(int rgb){
        int r=Color.red(rgb),g=Color.green(rgb),b=Color.blue(rgb); int best=0,bd=999999;
        for(int[] k:KNOWN){int d=(r-k[0])*(r-k[0])+(g-k[1])*(g-k[1])+(b-k[2])*(b-k[2]); if(d<bd){bd=d;best=k[3];}}
        return bd<4500?best:0;
    }
    static class Move{int r1,c1,r2,c2,v; Move(int a,int b,int c,int d,int e){r1=a;c1=b;r2=c;c2=d;v=e;}}
    private Move bestMove(int[][] a){
        Move best=null;
        for(int r=0;r<ROWS;r++) for(int c=0;c<COLS;c++) if(a[r][c]>0){
            if(c+1<COLS && a[r][c]==a[r][c+1]) best=better(best,new Move(r,c,r,c+1,a[r][c]));
            if(r+1<ROWS && a[r][c]==a[r+1][c]) best=better(best,new Move(r,c,r+1,c,a[r][c]));
        }
        return best;
    }
    private Move better(Move x,Move y){ if(x==null)return y; if(y.v>x.v)return y; return x; }
}

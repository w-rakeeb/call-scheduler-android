package com.wrakeeb.callscheduler;

import android.content.Context;
import android.graphics.*;
import android.media.ExifInterface;
import android.media.ThumbnailUtils;
import android.net.Uri;
import android.util.AtomicFile;
import android.util.LruCache;
import java.io.*;

/** Small private thumbnails for explicitly selected favorites. Original images stay with the picker. */
final class Portraits {
    private final LruCache<String,Bitmap> cache=new LruCache<>(24);
    private File file(Context c,String number){
        if(!number.matches("[+]?[0-9]{5,15}"))throw new IllegalArgumentException();
        return new File(c.getFilesDir(),"portrait-"+number);
    }
    Bitmap get(Context c,String number){
        Bitmap b=cache.get(number);
        if(b==null){
            File f=file(c,number);
            if(f.exists())b=BitmapFactory.decodeFile(f.getPath());
            if(b!=null)cache.put(number,b);
        }
        return b;
    }
    void remove(Context c,String number){
        cache.remove(number);
        new AtomicFile(file(c,number)).delete();
    }
    static Bitmap read(Context c,Uri uri) throws IOException{
        if(!"content".equals(uri.getScheme()))throw new IOException();
        BitmapFactory.Options opts=new BitmapFactory.Options();
        opts.inJustDecodeBounds=true;
        try(InputStream in=c.getContentResolver().openInputStream(uri)){BitmapFactory.decodeStream(in,null,opts);}
        int side=Math.max(opts.outWidth,opts.outHeight);
        if(side<=0||side>65536)throw new IOException();
        opts.inSampleSize=1;
        while(side/opts.inSampleSize>1024)opts.inSampleSize*=2;
        int orientation=0;
        try(InputStream in=c.getContentResolver().openInputStream(uri)){
            orientation=new ExifInterface(in).getAttributeInt(ExifInterface.TAG_ORIENTATION,0);
        }catch(IOException ignored){}
        opts.inJustDecodeBounds=false;
        Bitmap b;
        try(InputStream in=c.getContentResolver().openInputStream(uri)){b=BitmapFactory.decodeStream(in,null,opts);}
        if(b==null)throw new IOException();
        b=ThumbnailUtils.extractThumbnail(b,192,192);
        Matrix m=new Matrix();
        if(orientation==6||orientation==5)m.setRotate(90);
        if(orientation==8||orientation==7)m.setRotate(-90);
        if(orientation==3||orientation==4)m.setRotate(180);
        if(orientation==2||orientation==4||orientation==5||orientation==7)m.postScale(-1,1);
        return Bitmap.createBitmap(b,0,0,192,192,m,true);
    }
    void put(Context c,String number,Bitmap b)throws IOException{
        AtomicFile dest=new AtomicFile(file(c,number));
        FileOutputStream out=dest.startWrite();
        try{
            if(!b.compress(Bitmap.CompressFormat.JPEG,93,out))throw new IOException();
            dest.finishWrite(out);cache.put(number,b);
        }catch(IOException|RuntimeException error){dest.failWrite(out);throw error;}
    }
}

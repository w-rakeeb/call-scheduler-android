package com.wrakeeb.callscheduler;
import java.io.*;
import java.security.*;
import java.util.*;
import javax.crypto.*;
import javax.crypto.spec.*;

final class BackupCipher {
    static final byte[] MAGIC={'C','S','B',1};
    static boolean encrypted(byte[] b){return b.length>=4&&Arrays.equals(MAGIC,Arrays.copyOf(b,4));}
    static byte[] read(InputStream input)throws IOException{
        ByteArrayOutputStream out=new ByteArrayOutputStream();
        byte[] block=new byte[8192];int n;
        while((n=input.read(block))!=-1){
            if(out.size()+n>4194352)throw new IOException();
            out.write(block,0,n);
        }
        return out.toByteArray();
    }
    static byte[] crypt(byte[] data,char[] pass,boolean encrypt)throws GeneralSecurityException{
        byte[] salt=new byte[16],iv=new byte[12];
        if(encrypt){
            SecureRandom rng=new SecureRandom();rng.nextBytes(salt);rng.nextBytes(iv);
        }else{
            if(!encrypted(data)||data.length<48)throw new GeneralSecurityException();
            System.arraycopy(data,4,salt,0,16);System.arraycopy(data,20,iv,0,12);
        }
        PBEKeySpec spec=new PBEKeySpec(pass,salt,600000,256);
        try{
            byte[] key=SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding");
            try{cipher.init(encrypt?Cipher.ENCRYPT_MODE:Cipher.DECRYPT_MODE,new SecretKeySpec(key,"AES"),new GCMParameterSpec(128,iv));}
            finally{Arrays.fill(key,(byte)0);}
            cipher.updateAAD(MAGIC);
            if(!encrypt)return cipher.doFinal(data,32,data.length-32);
            byte[] body=cipher.doFinal(data);
            return java.nio.ByteBuffer.allocate(32+body.length).put(MAGIC).put(salt).put(iv).put(body).array();
        }finally{spec.clearPassword();Arrays.fill(pass,'\0');}
    }
}

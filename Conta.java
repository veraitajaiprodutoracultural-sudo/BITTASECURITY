package com.bittarello.bittasecurity;
import android.content.*;
import android.security.keystore.*;
import android.util.Base64;
import java.io.*;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;
import javax.net.ssl.HttpsURLConnection;
import org.json.*;
/** Ligação com o site: entrada, licença e perguntas. O formato está em CONTRATO_API_BITTASECURITY.md, no site. */
final class Conta {
 /** Endereço oficial. Se o site ganhar domínio próprio, troque só aqui. */
 static final String SITE="https://bittarello-tv.veraitajai-produtora.chatgpt.site";
 static final String VERSAO="0.3.0";
 private static final String CHAVE="bitta-acesso";
 static final class Erro extends Exception{final int status;final String codigo;Erro(int s,String c,String m){super(m);status=s;codigo=c;}}
 private final SharedPreferences p;
 private String memoria="";
 Conta(Context c){p=c.getSharedPreferences("bitta_conta",Context.MODE_PRIVATE);memoria=abre();}
 synchronized boolean ligada(){return !memoria.isEmpty();}
 synchronized String token(){return memoria;}
 String nome(){return p.getString("nome","");}
 String situacao(){return p.getString("situacao","");}
 String vence(){return p.getString("vence","");}
 boolean ia(){return p.getBoolean("ia",false);}
 long conferida(){return p.getLong("conferida",0);}
 /** Vale também sem internet: a licença guardada vence na data certa. */
 boolean ativa(){return situacao().equals("ativa")&&vence().compareTo(java.time.Instant.now().toString())>0;}
 long dias(){try{return Math.max(0,(long)Math.ceil((java.time.Instant.parse(vence()).toEpochMilli()-System.currentTimeMillis())/86400000.0));}catch(Exception e){return 0;}}
 void guarda(JSONObject d){p.edit().putString("nome",d.optString("nome")).putString("situacao",d.optString("situacao")).putString("vence",d.isNull("vence_em")?"":d.optString("vence_em")).putBoolean("ia",d.optBoolean("ia")).putLong("conferida",System.currentTimeMillis()).apply();}
 void entra(String usuario,String senha,String licenca,String aparelho)throws Exception{
  JSONObject r=chama("POST","entrar",new JSONObject().put("usuario",usuario).put("senha",senha).put("licenca",licenca).put("aparelho",aparelho).put("versao",VERSAO),"");
  String t=r.optString("token");if(!t.matches("[a-f0-9]{64}"))throw new IOException();
  tranca(t);guarda(r);
 }
 void confere()throws Exception{guarda(chama("GET","conta",null,token()));}
 synchronized void esquece(){memoria="";p.edit().clear().apply();}
 /** Envia a pergunta e espera a resposta por até 100 segundos. */
 String pergunta(String texto)throws Exception{
  String t=token(),id=chama("POST","perguntar",new JSONObject().put("texto",texto),t).getString("id");
  long fim=System.currentTimeMillis()+100_000;
  while(System.currentTimeMillis()<fim){Thread.sleep(1800);JSONObject r=chama("GET","resposta/"+id,null,t);String s=r.optString("situacao");if(s.equals("pronta")&&!r.optString("resposta").trim().isEmpty())return r.getString("resposta").trim();if(!s.equals("pensando"))throw new IOException();}
  throw new IOException();
 }
 JSONObject chama(String metodo,String rota,JSONObject corpo,String t)throws Exception{
  HttpsURLConnection c=(HttpsURLConnection)new URL(SITE+"/api/bittasecurity/v1/"+rota).openConnection();
  try{c.setInstanceFollowRedirects(false);c.setConnectTimeout(12000);c.setReadTimeout(20000);c.setRequestMethod(metodo);c.setUseCaches(false);
   if(!t.isEmpty())c.setRequestProperty("Authorization","Bearer "+t);
   if(corpo!=null){c.setDoOutput(true);c.setRequestProperty("Content-Type","application/json; charset=UTF-8");try(OutputStream o=c.getOutputStream()){o.write(corpo.toString().getBytes(StandardCharsets.UTF_8));}}
   int s=c.getResponseCode();InputStream in=s>=400?c.getErrorStream():c.getInputStream();JSONObject d;
   try{d=new JSONObject(in==null?"{}":MainActivity.read(in,256*1024));}catch(JSONException e){throw new Erro(s,"resposta","O site não respondeu como esperado. Tente mais tarde.");}
   if(s!=200){JSONObject e=d.optJSONObject("erro");throw new Erro(s,e==null?"erro":e.optString("codigo"),e==null?"O site não respondeu como esperado. Tente mais tarde.":e.optString("mensagem"));}
   return d;
  }finally{c.disconnect();}
 }
 /* O acesso fica cifrado com uma chave que não sai do cofre do Android. A senha nunca é guardada. */
 private static SecretKey chave()throws Exception{
  KeyStore k=KeyStore.getInstance("AndroidKeyStore");k.load(null);
  SecretKey s=(SecretKey)k.getKey(CHAVE,null);if(s!=null)return s;
  KeyGenerator g=KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore");
  g.init(new KeyGenParameterSpec.Builder(CHAVE,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT).setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build());
  return g.generateKey();
 }
 private synchronized void tranca(String t)throws Exception{Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.ENCRYPT_MODE,chave());byte[] x=c.doFinal(t.getBytes(StandardCharsets.UTF_8));p.edit().putString("iv",Base64.encodeToString(c.getIV(),Base64.NO_WRAP)).putString("acesso",Base64.encodeToString(x,Base64.NO_WRAP)).apply();memoria=t;}
 private String abre(){try{String x=p.getString("acesso","");if(x.isEmpty())return "";Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.DECRYPT_MODE,chave(),new GCMParameterSpec(128,Base64.decode(p.getString("iv",""),Base64.NO_WRAP)));return new String(c.doFinal(Base64.decode(x,Base64.NO_WRAP)),StandardCharsets.UTF_8);}catch(Exception e){return "";}}
}

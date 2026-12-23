package com.bittarello.bittasecurity;
import java.io.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.function.*;
/** Acha arquivos com conteúdo idêntico: primeiro pelo tamanho, depois pelo SHA-256 do arquivo inteiro. */
final class Repetidos {
 static String digital(File f,BooleanSupplier para)throws Exception{
  MessageDigest m=MessageDigest.getInstance("SHA-256");byte[] b=new byte[65536];int n;
  try(InputStream in=new FileInputStream(f)){while((n=in.read(b))!=-1){if(para.getAsBoolean())throw new InterruptedIOException();m.update(b,0,n);}}
  StringBuilder s=new StringBuilder();for(byte x:m.digest())s.append(String.format("%02x",x));return s.toString();
 }
 /** Grupos do que mais libera espaço para o que menos libera; em cada grupo, o mais antigo vem primeiro. */
 static List<List<File>> acha(List<File> todos,BooleanSupplier para,IntConsumer andamento){
  Map<Long,List<File>> tamanho=new HashMap<>();
  for(File f:todos){long t=f.length();if(t>0)tamanho.computeIfAbsent(t,k->new ArrayList<>()).add(f);}
  List<File> ler=new ArrayList<>();for(List<File> l:tamanho.values())if(l.size()>1)ler.addAll(l);
  Map<String,List<File>> iguais=new HashMap<>();int feito=0;
  for(File f:ler){if(para.getAsBoolean())break;try{iguais.computeIfAbsent(f.length()+":"+digital(f,para),k->new ArrayList<>()).add(f);}catch(Exception e){/* não deu para ler: fica fora */}andamento.accept((int)(++feito*100L/ler.size()));}
  List<List<File>> r=new ArrayList<>();
  for(List<File> l:iguais.values())if(l.size()>1){l.sort(Comparator.comparingLong(File::lastModified).thenComparing(File::getPath));r.add(l);}
  r.sort(Comparator.comparingLong((List<File> l)->l.get(0).length()*(l.size()-1)).reversed());return r;
 }
 /** Nunca deixa apagar todas as cópias de um grupo. */
 static boolean sobraUma(List<File> grupo,Set<File> marcados){for(File f:grupo)if(!marcados.contains(f)&&f.isFile())return true;return false;}
}

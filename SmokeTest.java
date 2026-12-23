package com.bittarello.bittasecurity;
import org.json.*;
import java.io.File;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
public class SmokeTest {
 static int n=0;
 static void expect(boolean result,String name){if(!result)throw new AssertionError(name);n++;}
 static void acha(JSONArray base,String q,String parte){JSONObject e=LocalBrain.match(base,q);if(e==null||!LocalBrain.normalize(e.optString("q")).contains(parte))throw new AssertionError(q+" => "+(e==null?"nada":e.optString("q")));n++;}
 static void nada(JSONArray base,String q){JSONObject e=LocalBrain.match(base,q);if(e!=null)throw new AssertionError("deveria nao saber: "+q+" => "+e.optString("q"));n++;}
 public static void main(String[] args)throws Exception{
  JSONArray base=new JSONArray(new String(Files.readAllBytes(Paths.get(args[0])),StandardCharsets.UTF_8));
  expect(base.length()==30,"30 temas do guia");
  String[][] t={{"Como liberar espaço?","espaco"},{"Meu celular está lento","lento"},{"meu cel ta travano muito","travando"},{"Como limpar o cache?","cache"},{"a batería ta acabando rapido","bateria"},{"clonaro meu whatzap","whatsapp"},{"roubaram meu celular","roubado"},{"cai num golpe do pix","pix"},{"tem foto repitida","repetidos"},{"aparece propagada toda hora","propaganda"},{"nao ta carregando","carrega"},{"tela preta","tela ficou preta"},{"recebi um linki suspeto","link"},{"como faço senha forte","senha"},{"celular quente demais","esquentando"},{"instalar apk é perigoso?","play store"},{"wifi do shopping é seguro","wifi publico"},{"minha licença venceu","licenca"},{"sem som","som"},{"atualisar o android","atualizar"}};
  for(String[] x:t)acha(base,x[0],x[1]);
  for(String q:new String[]{"Como fazer bolo de cenoura?","qual a capital da frança","quem ganhou o jogo ontem","asdf qwer","me indica um filme"})nada(base,q);
  base.put(new JSONObject().put("q","Teste local de conhecimento").put("k","abacaxi").put("a","Resposta personalizada"));
  expect(LocalBrain.match(base,"abacaxi").getString("a").equals("Resposta personalizada"),"dica ensinada");
  expect(ScanRules.category("/storage/DCIM/Camera/img.jpg").equals("Fotos"),"foto");
  expect(ScanRules.category("/storage/Android/media/com.whatsapp/WhatsApp/a.jpg").equals("WhatsApp"),"WhatsApp compartilhado");
  expect(ScanRules.flag("a.jpg.apk",new byte[0],0).contains("dupla"),"extensão dupla");
  expect(ScanRules.flag("a.jpg",new byte[]{127,69,76,70},4).contains("disfarçado"),"cabeçalho ELF disfarçado");
  expect(ScanRules.flag("a.png",new byte[]{1,2,3,4},4).isEmpty(),"sem falso positivo nesta amostra");
  expect(ScanRules.flag("a.apk",new byte[0],0).contains("origem"),"instalador só sinaliza revisão");
  Path d=Files.createTempDirectory("rep");String[] nome={"velha.jpg","copia.jpg","outra.jpg","diferente.jpg","vazio1","vazio2"};String[] txt={"igual!","igual!","igual!","difere","",""};List<File> l=new ArrayList<>();
  for(int i=0;i<nome.length;i++){File f=d.resolve(nome[i]).toFile();Files.write(f.toPath(),txt[i].getBytes());f.setLastModified(1_000_000_000_000L+i*10_000);l.add(f);}
  List<List<File>> g=Repetidos.acha(l,()->false,x->{});
  expect(g.size()==1&&g.get(0).size()==3,"só os iguais, sem arquivo vazio");expect(g.get(0).get(0).getName().equals("velha.jpg"),"mais antigo primeiro");
  Set<File> m=new HashSet<>(g.get(0).subList(1,3));expect(Repetidos.sobraUma(g.get(0),m),"sobra uma");m.addAll(g.get(0));expect(!Repetidos.sobraUma(g.get(0),m),"bloqueia apagar todas");
  expect(Repetidos.acha(l,()->true,x->{}).isEmpty(),"parar funciona");
  System.out.println(n+" verificações passaram.");
 }
}

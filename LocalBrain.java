package com.bittarello.bittasecurity;
import java.text.Normalizer;
import java.util.*;
import org.json.*;
/** Busca no guia do celular: aceita erro de digitação e diz que não sabe quando a pergunta é de outro assunto. */
final class LocalBrain {
 private static final Set<String> VAZIAS=new HashSet<>(Arrays.asList("como meu minha seu sua que para pra por com uma uns das dos nos nas tem esta estou quero gostaria qual isso esse essa este celular telefone aparelho android pode posso fazer faco mais muito nao voce vc ele ela tudo toda hora aqui sobre ser foi vou ajuda favor cel cai ontem quem dele dela minha dos rapido demais hoje perigoso caiu fui aparece recebi".split(" ")));
 static String normalize(String s){return Normalizer.normalize(s.toLowerCase(Locale.ROOT),Normalizer.Form.NFD).replaceAll("\\p{M}","").replace("wi-fi","wifi").replaceAll("[^a-z0-9 ]"," ").trim();}
 static Set<String> terms(String s){Set<String> r=new LinkedHashSet<>();for(String v:normalize(s).split("\\s+"))if(v.length()>2&&!VAZIAS.contains(v))r.add(raiz(v));return r;}
 private static String raiz(String v){if(v.length()<5)return v;String r=v.replaceAll("(oes|aes)$","ao").replaceAll("(ando|endo|indo|ano|ou|ei|ar|er|ir)$","").replaceAll("s$","").replaceAll("[aeo]$","");return r.length()>=3?r:v;}
 static int distancia(String a,String b){int[] p=new int[b.length()+1];for(int j=0;j<p.length;j++)p[j]=j;for(int i=1;i<=a.length();i++){int[] c=new int[p.length];c[0]=i;for(int j=1;j<c.length;j++)c[j]=Math.min(Math.min(p[j],c[j-1])+1,p[j-1]+(a.charAt(i-1)==b.charAt(j-1)?0:1));p=c;}return p[b.length()];}
 private static String corrige(String w,Set<String> vocab){
  if(vocab.contains(w)||w.length()<4)return w;String melhor=null;int limite=w.length()>=7?2:1;
  for(String v:vocab)if(v.length()>=3&&v.charAt(0)==w.charAt(0)&&Math.abs(v.length()-w.length())<=limite){int d=distancia(w,v);if(d<=limite){melhor=v;limite=d-1;if(limite<0)break;}}
  return melhor==null?w:melhor;
 }
 static JSONObject match(JSONArray all,String query){
  int n=all.length();List<Set<String>> chaves=new ArrayList<>(),titulos=new ArrayList<>();Map<String,Integer> df=new HashMap<>();
  for(int i=0;i<n;i++){JSONObject e=all.optJSONObject(i);Set<String> t=e==null?new HashSet<>():terms(e.optString("q")),k=new HashSet<>(t);if(e!=null)k.addAll(terms(e.optString("k")));titulos.add(t);chaves.add(k);for(String w:k)df.merge(w,1,Integer::sum);}
  Set<String> q=new LinkedHashSet<>();for(String w:terms(query))q.add(corrige(w,df.keySet()));if(q.isEmpty())return null;
  double total=0;for(String w:q)total+=peso(w,df,n);
  JSONObject winner=null;double best=0;
  for(int i=0;i<n;i++){double s=0;for(String w:q)if(chaves.get(i).contains(w))s+=peso(w,df,n)*(titulos.get(i).contains(w)?1.25:1);if(s>0&&s>=best){best=s;winner=all.optJSONObject(i);}}
  return best>=total*0.4?winner:null;
 }
 private static double peso(String w,Map<String,Integer> df,int n){Integer d=df.get(w);return d==null?Math.log(1+n)*0.8:Math.log(1+(double)n/d);}
}

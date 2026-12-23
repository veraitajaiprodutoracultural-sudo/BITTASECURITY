package com.bittarello.bittasecurity;
import java.util.Locale;
import java.io.*;
final class ScanRules {
 static String category(String path){
  String p=path.toLowerCase(Locale.ROOT);
  if(p.contains("/whatsapp/")||p.contains("com.whatsapp"))return "WhatsApp";
  if(p.contains("/telegram/")||p.contains("org.telegram"))return "Telegram";
  if(p.contains("/instagram/")||p.contains("com.instagram"))return "Instagram";
  if(p.matches(".*\\.(jpg|jpeg|png|heic|heif|gif|webp|bmp|dng|avif|tif|tiff)$"))return "Fotos";
  if(p.matches(".*\\.(mp4|mov|mkv|webm|avi|3gp|m4v)$"))return "Vídeos";
  if(p.matches(".*\\.(mp3|wav|m4a|ogg|flac|aac|opus)$"))return "Áudios";
  if(p.matches(".*\\.(pdf|docx?|xlsx?|pptx?|txt|odt|rtf|csv|epub)$"))return "Documentos";
  if(p.contains("/download/")||p.contains("/downloads/"))return "Downloads";
  return "Outros";
 }
 static String flag(String name,byte[] head,int n){
  String s=name.toLowerCase(Locale.ROOT);
  boolean media=s.matches(".*\\.(jpg|jpeg|png|gif|webp|heic|pdf|mp4|mov|mp3|txt)$");
  boolean elf=n>=4&&head[0]==0x7f&&head[1]==69&&head[2]==76&&head[3]==70;
  boolean dex=n>=4&&head[0]==100&&head[1]==101&&head[2]==120&&head[3]==10;
  boolean mz=n>=2&&head[0]==77&&head[1]==90;
  if(media&&(elf||dex||mz))return "Possível executável disfarçado";
  if(s.matches(".*\\.(jpg|jpeg|png|gif|pdf|docx?|txt|mp4)\\.(apk|exe|bat|cmd|scr|msi|js|sh|dex)$"))return "Extensão dupla: revise a origem";
  if(s.matches(".*\\.(apk|apks|xapk|exe|bat|cmd|scr|msi|dex|sh)$")||elf||dex||mz)return "Executável/instalador: revise a origem";
  return "";
 }
}

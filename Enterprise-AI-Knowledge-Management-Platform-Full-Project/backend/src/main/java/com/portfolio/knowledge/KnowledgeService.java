package com.portfolio.knowledge;

import java.io.*;
import java.util.*;
import org.apache.tika.Tika;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class KnowledgeService {
 private final JdbcTemplate jdbc; private final AiClient ai; private final Tika tika=new Tika();
 public KnowledgeService(JdbcTemplate jdbc,AiClient ai){this.jdbc=jdbc;this.ai=ai;}
 public Map<String,Object> ingest(MultipartFile file) throws Exception {
  String text=tika.parseToString(file.getInputStream()).trim();
  if(text.isBlank()) throw new IllegalArgumentException("No readable text found in this document.");
  Long id=jdbc.queryForObject("INSERT INTO knowledge_documents(filename,content) VALUES (?,?) RETURNING id",
    Long.class,file.getOriginalFilename(),text);
  int count=0;
  for(String chunk:chunks(text,1000,150)){
   List<Double> vector=ai.embed(chunk);
   jdbc.update("INSERT INTO knowledge_chunks(document_id,chunk_text,embedding) VALUES (?,?,?::vector)",
      id,chunk,vector.toString().replace(" ",""));
   count++;
  }
  return Map.of("documentId",id,"filename",file.getOriginalFilename(),"chunksCreated",count);
 }
 public List<Map<String,Object>> documents(){
  return jdbc.queryForList("SELECT id,filename,created_at FROM knowledge_documents ORDER BY created_at DESC");
 }
 public String ask(String question){
  List<Double> v=ai.embed(question);
  List<Map<String,Object>> hits=jdbc.queryForList(
   "SELECT d.filename,c.chunk_text,1-(c.embedding <=> ?::vector) AS score " +
   "FROM knowledge_chunks c JOIN knowledge_documents d ON d.id=c.document_id " +
   "ORDER BY c.embedding <=> ?::vector LIMIT 5",v.toString().replace(" ",""),v.toString().replace(" ",""));
  if(hits.isEmpty()) return "No indexed documents found. Upload documents before asking questions.";
  StringBuilder context=new StringBuilder();
  for(int i=0;i<hits.size();i++) context.append("[Source ").append(i+1).append(": ")
    .append(hits.get(i).get("filename")).append("]\n").append(hits.get(i).get("chunk_text")).append("\n\n");
  String prompt="Question: "+question+"\n\nRetrieved context:\n"+context+
   "\nAnswer only from the context. If the answer is not present, say so. Cite sources as [Source N].";
  return ai.answer("You are an enterprise knowledge assistant. Be precise and cite supplied sources.",prompt);
 }
 private List<String> chunks(String text,int size,int overlap){
  List<String> out=new ArrayList<>();
  for(int start=0;start<text.length();start+=size-overlap){
   out.add(text.substring(start,Math.min(text.length(),start+size)));
   if(start+size>=text.length()) break;
  }
  return out;
 }
}

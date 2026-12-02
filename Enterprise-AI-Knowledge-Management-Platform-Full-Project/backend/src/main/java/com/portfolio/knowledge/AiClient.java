package com.portfolio.knowledge;

import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class AiClient {
 private final RestClient client;
 private final String key, chatModel, embeddingModel;
 public AiClient(@Value("${app.llm.base-url}") String baseUrl,
   @Value("${app.llm.api-key}") String key,
   @Value("${app.llm.chat-model}") String chatModel,
   @Value("${app.llm.embedding-model}") String embeddingModel) {
  this.client=RestClient.builder().baseUrl(baseUrl).build();
  this.key=key; this.chatModel=chatModel; this.embeddingModel=embeddingModel;
 }
 private void requireKey(){ if(key==null || key.isBlank()) throw new IllegalStateException("Set OPENAI_API_KEY before using AI features."); }
 @SuppressWarnings("unchecked")
 public List<Double> embed(String text) {
  requireKey();
  Map<String,Object> body=Map.of("model",embeddingModel,"input",text);
  Map response=client.post().uri("/embeddings").header("Authorization","Bearer "+key)
   .contentType(MediaType.APPLICATION_JSON).body(body).retrieve().body(Map.class);
  List<Map<String,Object>> data=(List<Map<String,Object>>)response.get("data");
  return (List<Double>)data.get(0).get("embedding");
 }
 @SuppressWarnings("unchecked")
 public String answer(String system, String user) {
  requireKey();
  Map<String,Object> body=Map.of("model",chatModel,"temperature",0.2,
   "messages",List.of(Map.of("role","system","content",system),Map.of("role","user","content",user)));
  Map response=client.post().uri("/chat/completions").header("Authorization","Bearer "+key)
   .contentType(MediaType.APPLICATION_JSON).body(body).retrieve().body(Map.class);
  List<Map<String,Object>> choices=(List<Map<String,Object>>)response.get("choices");
  return String.valueOf(((Map<String,Object>)choices.get(0).get("message")).get("content"));
 }
}

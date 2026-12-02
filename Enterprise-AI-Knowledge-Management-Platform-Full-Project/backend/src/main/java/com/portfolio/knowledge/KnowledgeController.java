package com.portfolio.knowledge;

import java.util.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins="${FRONTEND_ORIGIN:http://localhost:5173}")
public class KnowledgeController {
 private final KnowledgeService service;
 public KnowledgeController(KnowledgeService service){this.service=service;}
 @GetMapping("/health") public Map<String,String> health(){return Map.of("status","ok","service","knowledge-platform");}
 @GetMapping("/documents") public List<Map<String,Object>> documents(){return service.documents();}
 @PostMapping(value="/documents",consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
 public Map<String,Object> upload(@RequestParam("file") MultipartFile file) throws Exception {
  if(file.isEmpty()) throw new IllegalArgumentException("Choose a non-empty file.");
  return service.ingest(file);
 }
 @PostMapping("/ask") public Map<String,String> ask(@RequestBody Map<String,String> body){
  String question=body.getOrDefault("question","").trim();
  if(question.isBlank()) throw new IllegalArgumentException("Question is required.");
  return Map.of("answer",service.ask(question));
 }
 @ExceptionHandler(Exception.class)
 public ResponseEntity<Map<String,String>> error(Exception ex){
  return ResponseEntity.badRequest().body(Map.of("error",ex.getMessage()==null?"Request failed":ex.getMessage()));
 }
}

import {useEffect,useState} from 'react';
const API=import.meta.env.VITE_API_URL||'http://localhost:8080/api';
export default function App(){
 const [docs,setDocs]=useState([]),[file,setFile]=useState(null),[question,setQuestion]=useState(''),[answer,setAnswer]=useState(''),[busy,setBusy]=useState(false),[message,setMessage]=useState('');
 async function refresh(){try{const r=await fetch(API+'/documents');setDocs(await r.json());}catch{setMessage('Cannot reach backend. Start Spring Boot first.');}}
 useEffect(()=>{refresh()},[]);
 async function upload(e){e.preventDefault();if(!file)return;setBusy(true);setMessage('');
  try{const fd=new FormData();fd.append('file',file);const r=await fetch(API+'/documents',{method:'POST',body:fd});const data=await r.json();if(!r.ok)throw Error(data.error||'Upload failed');setMessage(`Indexed ${data.filename}: ${data.chunksCreated} chunks created.`);setFile(null);e.target.reset();refresh();}
  catch(err){setMessage(err.message)}finally{setBusy(false)}}
 async function ask(e){e.preventDefault();if(!question.trim())return;setBusy(true);setAnswer('');
  try{const r=await fetch(API+'/ask',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({question})});const data=await r.json();if(!r.ok)throw Error(data.error||'Question failed');setAnswer(data.answer);}
  catch(err){setAnswer(err.message)}finally{setBusy(false)}}
 return <main><header><div className="brand">EK<span>AI</span></div><div><h1>Enterprise Knowledge Platform</h1><p>Ask questions across your organization's documents.</p></div></header>
 <section className="grid"><article className="panel"><h2>1. Add knowledge</h2><p className="muted">Upload PDF, Word, text or Markdown files. Documents are split, embedded and indexed.</p>
 <form onSubmit={upload}><input type="file" accept=".pdf,.doc,.docx,.txt,.md" onChange={e=>setFile(e.target.files[0])}/><button disabled={!file||busy}>{busy?'Working…':'Upload and index'}</button></form>
 {message&&<p className="notice">{message}</p>}<h3>Indexed documents ({docs.length})</h3><ul>{docs.map(d=><li key={d.id}>{d.filename}</li>)}</ul></article>
 <article className="panel"><h2>2. Ask the knowledge assistant</h2><p className="muted">Answers are grounded in retrieved document passages and include source labels.</p>
 <form onSubmit={ask}><textarea rows="4" placeholder="What is our annual leave policy?" value={question} onChange={e=>setQuestion(e.target.value)}/><button disabled={busy||!question.trim()}>Ask AI</button></form>
 {answer&&<div className="answer"><h3>Answer</h3><p>{answer}</p></div>}</article></section>
 <footer>Portfolio demonstration · Do not upload confidential company information to an unapproved AI provider.</footer></main>
}

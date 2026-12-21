import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class Main {
 public static void main(String[] args) throws Exception {
  int port=Integer.parseInt(System.getenv().getOrDefault("PORT","8080"));
  HttpServer server=HttpServer.create(new InetSocketAddress(port),0);
  server.createContext("/", exchange -> {
   if (!exchange.getRequestMethod().equals("GET") || !exchange.getRequestURI().getPath().equals("/")) {
    exchange.sendResponseHeaders(404,-1); exchange.close(); return;
   }
   byte[] page=HTML.getBytes(StandardCharsets.UTF_8);
   exchange.getResponseHeaders().set("Content-Type","text/html; charset=utf-8");
   exchange.sendResponseHeaders(200,page.length);
   try(var out=exchange.getResponseBody()){out.write(page);}
  });
  server.start();
 }
 static final String HTML="""
 <!doctype html><html lang="es"><meta charset="utf-8">
 <meta name="viewport" content="width=device-width,initial-scale=1">
 <title>JZ Robot Pro 3.0</title>
 <style>
 body{background:#0c1322;color:#e8f0ff;font:16px system-ui;margin:0;padding:20px}
 main{max-width:760px;margin:auto}h1{color:#70b7ff}
 #bot{width:130px;margin:20px auto;transition:transform .4s;text-align:center}
 .head,.body{background:#486288;border-radius:18px;padding:14px;margin:6px}
 .face{background:#0c1322;border-radius:12px;color:#3094ff;padding:12px;font-size:26px}
 .body{width:65px;margin:auto;background:#3094ff}
 #chat{background:#182337;border-radius:12px;padding:14px;height:260px;overflow:auto;white-space:pre-wrap}
 input,button{font:inherit;padding:10px;border:0;border-radius:8px}
 input{min-width:0;flex:1}button{background:#3094ff;color:white;cursor:pointer}
 form,.controls{display:flex;gap:8px;margin-top:12px;flex-wrap:wrap}
 </style><main><h1>JZ Robot Pro 3.0</h1>
 <div id="bot"><div class="head"><div class="face">●　●</div></div><div class="body">JZ</div></div>
 <div id="chat" aria-live="polite"></div>
 <form id="form"><input id="msg" placeholder="Escribe un mensaje" maxlength="1000" required><button>Enviar</button></form>
 <div class="controls"><button data-c="ayuda">Ayuda</button><button data-c="mover izquierda">Izquierda</button><button data-c="mover derecha">Derecha</button><button data-c="centrar">Centrar</button></div>
 <p>Prototipo web: comandos locales en tu navegador, sin IA generativa.</p>
 <script>
 const chat=document.getElementById('chat'),bot=document.getElementById('bot'),msg=document.getElementById('msg');
 let note='';
 function log(w,s){chat.textContent+=w+': '+s+'\\n\\n';chat.scrollTop=chat.scrollHeight;}
 function send(s){s=s.trim();if(!s)return;log('Tú',s);let t=s.toLowerCase(),r;
 if(t==='ayuda')r='Comandos: hola, hora, fecha, mover izquierda, mover derecha, centrar, recuerda [texto], ver memoria, borrar memoria, limpiar chat.';
 else if(t==='hola')r='¡Hola! Soy JZ Robot Pro.';
 else if(t==='hora')r=new Date().toLocaleTimeString();
 else if(t==='fecha')r=new Date().toLocaleDateString();
 else if(t==='mover izquierda'||t==='mover derecha'||t==='centrar'){bot.style.transform='translateX('+(t==='centrar'?0:t.includes('izquierda')?-45:45)+'px)';r='Movimiento virtual realizado.';}
 else if(t.startsWith('recuerda ')){note=s.slice(9).trim();r='Nota guardada durante esta sesión.';}
 else if(t==='ver memoria'||t==='memoria')r=note||'No hay nota guardada.';
 else if(t==='borrar memoria'){note='';r='Nota borrada.';}
 else if(t==='limpiar chat'){chat.textContent='';r='Chat limpiado.';}
 else r='Escribe ayuda para ver los comandos.';
 log('JZ',r);}
 document.getElementById('form').onsubmit=e=>{e.preventDefault();send(msg.value);msg.value='';};
 document.querySelectorAll('[data-c]').forEach(b=>b.onclick=()=>send(b.dataset.c));
 log('JZ','Bienvenido. Escribe ayuda para comenzar.');
 </script></main></html>
 """;
}

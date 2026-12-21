import javax.swing.*;
import java.awt.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.net.*;
import java.net.http.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;

public class Main {
 static final Color BG=new Color(12,19,34), PANEL=new Color(24,35,55), BLUE=new Color(48,148,255), WHITE=new Color(232,240,255), MUTED=new Color(155,176,205);
 final Path dir=Path.of(System.getProperty("user.home"),".jz-robot-pro3");
 final Properties prefs=new Properties(); final JFrame frame=new JFrame("JZ Robot Pro 3.0");
 final JTextArea chat=new JTextArea(); final JTextField input=new JTextField(); final JLabel status=new JLabel("Modo local");
 final JCheckBox ai=new JCheckBox("Usar IA local (Ollama)"), voice=new JCheckBox("Leer respuestas (macOS)");
 final JTextField model=new JTextField("llama3.2"); final Bot bot=new Bot(); final JButton send=new JButton("Enviar");
 final java.util.List<String> history=new ArrayList<>(); final ExecutorService worker=Executors.newSingleThreadExecutor();
 boolean busy=false; final java.util.List<String> aiContext=new ArrayList<>();
 Main(){
  try{Files.createDirectories(dir); Path p=dir.resolve("settings.properties"); if(Files.exists(p))try(var r=Files.newBufferedReader(p)){prefs.load(r);} }catch(Exception e){status.setText("Error de almacenamiento");}
  model.setText(prefs.getProperty("model","llama3.2")); ai.setSelected(Boolean.parseBoolean(prefs.getProperty("ai","false"))); voice.setSelected(Boolean.parseBoolean(prefs.getProperty("voice","false")));
  frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);frame.setSize(1050,700);frame.setMinimumSize(new Dimension(780,550));frame.setLocationRelativeTo(null);
  JPanel root=new JPanel(new BorderLayout(14,14));root.setBackground(BG);root.setBorder(BorderFactory.createEmptyBorder(18,18,18,18));
  JPanel header=new JPanel(new BorderLayout());header.setOpaque(false); JLabel title=new JLabel("JZ ROBOT PRO  /  3.0");title.setFont(new Font("SansSerif",Font.BOLD,28));title.setForeground(WHITE);header.add(title,BorderLayout.WEST);status.setForeground(BLUE);header.add(status,BorderLayout.EAST);root.add(header,BorderLayout.NORTH);
  JPanel side=new JPanel(new BorderLayout(8,8));side.setBackground(PANEL);side.setPreferredSize(new Dimension(260,0));side.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));side.add(bot,BorderLayout.CENTER);
  JPanel controls=new JPanel(new GridLayout(0,1,5,5));controls.setOpaque(false);
  for(String s:new String[]{"Ayuda","Mover izquierda","Mover derecha","Centrar","Ver memoria","Guardar nota","Limpiar chat","Configuración"}){JButton b=button(s);b.addActionListener(e->{if(s.equals("Configuración"))settings();else if(s.equals("Guardar nota")){input.setText("recuerda ");input.requestFocusInWindow();}else if(!busy)submit(s);});controls.add(b);}side.add(controls,BorderLayout.SOUTH);root.add(side,BorderLayout.WEST);
  chat.setEditable(false);chat.setLineWrap(true);chat.setWrapStyleWord(true);chat.setBackground(PANEL);chat.setForeground(WHITE);chat.setFont(new Font("SansSerif",Font.PLAIN,15));chat.setMargin(new Insets(14,14,14,14));
  JPanel center=new JPanel(new BorderLayout(8,8));center.setOpaque(false);center.add(new JScrollPane(chat),BorderLayout.CENTER);
  JPanel entry=new JPanel(new BorderLayout(8,0));entry.setOpaque(false);input.setBackground(PANEL);input.setForeground(WHITE);input.setCaretColor(WHITE);input.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));entry.add(input,BorderLayout.CENTER);style(send);send.addActionListener(e->submit(input.getText()));input.addActionListener(e->submit(input.getText()));entry.add(send,BorderLayout.EAST);center.add(entry,BorderLayout.SOUTH);root.add(center,BorderLayout.CENTER);frame.setContentPane(root);
  log("JZ","Bienvenido a JZ Robot Pro 3.0. Escribe ayuda para comenzar. La IA local es opcional y requiere Ollama.");frame.setVisible(true);
 }
 void style(JButton b){b.setBackground(BLUE);b.setForeground(Color.WHITE);b.setFocusPainted(false);b.setBorder(BorderFactory.createEmptyBorder(8,10,8,10));}
 JButton button(String s){JButton b=new JButton(s);style(b);return b;}
 void log(String who,String msg){String line=LocalTime.now().withNano(0)+"  "+who+": "+msg+"\n\n";chat.append(line);chat.setCaretPosition(chat.getDocument().getLength());history.add(line);}
 void settings(){JPanel p=new JPanel(new GridLayout(0,1,5,5));p.add(ai);p.add(new JLabel("Modelo instalado en Ollama:"));p.add(model);p.add(voice);if(JOptionPane.showConfirmDialog(frame,p,"Configuración",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION){prefs.setProperty("ai",""+ai.isSelected());prefs.setProperty("model",model.getText().trim());prefs.setProperty("voice",""+voice.isSelected());save();status.setText(ai.isSelected()?"IA local activada":"Modo local");}}
 boolean save(){try{Files.createDirectories(dir);try(var w=Files.newBufferedWriter(dir.resolve("settings.properties"))){prefs.store(w,"JZ Robot Pro");}return true;}catch(Exception e){JOptionPane.showMessageDialog(frame,"No se pudo guardar: "+e.getMessage());return false;}}
 void submit(String raw){if(busy)return;String s=raw.trim();if(s.isEmpty())return;input.setText("");log("Tú",s);String t=s.toLowerCase(Locale.ROOT);String r=null;
  if(t.equals("ayuda"))r="Comandos: hola, hora, fecha, mover izquierda, mover derecha, centrar, recuerda [texto], ver memoria, borrar memoria, limpiar chat. Configuración activa IA local y voz en macOS.";
  else if(t.equals("hola"))r="¡Hola! Soy JZ Robot Pro.";
  else if(t.equals("hora"))r="Hora: "+LocalTime.now().withNano(0);
  else if(t.equals("fecha"))r="Fecha: "+LocalDate.now();
  else if(t.equals("mover izquierda")||t.equals("mover derecha")||t.equals("centrar")){bot.move(t);r="Movimiento virtual realizado.";}
  else if(t.startsWith("recuerda ")){prefs.setProperty("nota",s.substring(9).trim());r=save()?"Nota guardada.":"No se pudo guardar.";}
  else if(t.equals("ver memoria")||t.equals("memoria"))r=prefs.getProperty("nota","No hay nota guardada.");
  else if(t.equals("borrar memoria")){prefs.remove("nota");r=save()?"Nota borrada.":"No se pudo guardar el cambio.";}
  else if(t.equals("limpiar chat")){chat.setText("");history.clear();aiContext.clear();r="Chat visual limpiado.";}
  if(r!=null){reply(r);return;}
  if(!ai.isSelected()){reply("Escribe ayuda para ver los comandos. Para conversar con IA, activa Ollama en Configuración.");return;}
  busy=true;send.setEnabled(false);status.setText("Consultando IA…");String m=model.getText().trim();String context=String.join("\n",aiContext);String prompt=(context.isEmpty()?"":context+"\n")+"Usuario: "+s+"\nAsistente:";
  worker.submit(()->{String result;try{result=ask(m,prompt);}catch(Exception e){result="No se pudo conectar con Ollama. Comprueba que esté instalado, activo y que el modelo exista.";}String answer=result;SwingUtilities.invokeLater(()->{busy=false;send.setEnabled(true);status.setText("IA local activada");if(!answer.startsWith("No se pudo conectar")){aiContext.add("Usuario: "+s+"\nAsistente: "+answer);while(aiContext.size()>8)aiContext.remove(0);}reply(answer);});});
 }
 void reply(String r){log("JZ",r);if(voice.isSelected()&&System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("mac")){worker.submit(()->{try{Path p=Files.createTempFile("jz-voice-",".txt");try{Files.writeString(p,r);new ProcessBuilder("/usr/bin/say","-f",p.toString()).start().waitFor();}finally{Files.deleteIfExists(p);}}catch(Exception ignored){}});}}
 static String quote(String s){StringBuilder b=new StringBuilder("\"");for(char c:s.toCharArray()){switch(c){case '"'->b.append("\\\"");case '\\'->b.append("\\\\");case '\n'->b.append("\\n");case '\r'->b.append("\\r");case '\t'->b.append("\\t");default->{if(c<32)b.append(String.format("\\u%04x",(int)c));else b.append(c);}}}return b.append('"').toString();}
 String ask(String m,String s)throws Exception{String body="{\"model\":"+quote(m)+",\"prompt\":"+quote(s)+",\"stream\":false}";var req=HttpRequest.newBuilder(URI.create("http://127.0.0.1:11434/api/generate")).timeout(Duration.ofMinutes(3)).header("Content-Type","application/json").POST(HttpRequest.BodyPublishers.ofString(body)).build();var res=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build().send(req,HttpResponse.BodyHandlers.ofString());if(res.statusCode()!=200)throw new Exception("HTTP "+res.statusCode());String json=res.body();int k=json.indexOf("\"response\"");if(k<0)throw new Exception();int i=json.indexOf(':',k)+1;while(i<json.length()&&Character.isWhitespace(json.charAt(i)))i++;if(json.charAt(i++)!='"')throw new Exception();StringBuilder out=new StringBuilder();while(i<json.length()){char c=json.charAt(i++);if(c=='"')return out.toString().trim();if(c=='\\'){char e=json.charAt(i++);switch(e){case 'n'->out.append('\n');case 'r'->out.append('\r');case 't'->out.append('\t');case 'u'->{out.append((char)Integer.parseInt(json.substring(i,i+4),16));i+=4;}default->out.append(e);}}else out.append(c);}throw new Exception();}
 class Bot extends JPanel{int x=0,target=0;javax.swing.Timer timer=new javax.swing.Timer(20,e->{if(x==target){((javax.swing.Timer)e.getSource()).stop();return;}x+=Integer.signum(target-x)*Math.min(3,Math.abs(target-x));repaint();});Bot(){setOpaque(false);}void move(String s){target=s.equals("centrar")?0:s.contains("izquierda")?-24:24;timer.start();}protected void paintComponent(Graphics g){super.paintComponent(g);Graphics2D a=(Graphics2D)g.create();a.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);double z=Math.min(getWidth()/230.0,getHeight()/280.0);a.translate(getWidth()/2.0,getHeight()/2.0);a.scale(z,z);a.translate(x,0);a.setColor(BLUE);a.setStroke(new BasicStroke(4));a.drawLine(0,-92,0,-113);a.fillOval(-6,-120,12,12);a.setColor(new Color(72,98,136));a.fillRoundRect(-65,-88,130,85,26,26);a.setColor(BG);a.fillRoundRect(-55,-76,110,56,16,16);a.setColor(BLUE);a.fillRoundRect(-37,-60,19,12,6,6);a.fillRoundRect(18,-60,19,12,6,6);a.drawArc(-17,-47,34,16,190,160);a.setColor(new Color(72,98,136));a.fillRoundRect(-48,4,96,76,20,20);a.fillRoundRect(-78,8,23,57,12,12);a.fillRoundRect(55,8,23,57,12,12);a.fillRoundRect(-39,77,29,33,10,10);a.fillRoundRect(10,77,29,33,10,10);a.setColor(BLUE);a.fillRoundRect(-22,21,44,39,10,10);a.setColor(WHITE);a.setFont(new Font("SansSerif",Font.BOLD,23));a.drawString("JZ",-15,49);a.dispose();}}
 public static void main(String[] args){SwingUtilities.invokeLater(Main::new);}
}

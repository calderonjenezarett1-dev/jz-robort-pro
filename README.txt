JZ ROBOT PRO 3.0 — Prototipo de escritorio
==========================================
Java 17 o superior. Interfaz Swing para macOS y Windows.

INICIAR
Abra Terminal en esta carpeta:
  javac --release 17 Main.java
  java Main
En VS Code también puede abrir Main.java y ejecutar main con un JDK instalado.

FUNCIONES
- Robot dibujado y animado; movimiento virtual con botones.
- Chat de comandos, reloj, fecha, nota local y memoria de configuración.
- Conversación con IA local opcional mediante Ollama.
- Lectura de respuestas opcional en macOS mediante la voz del sistema.
- Historial visible durante la sesión; limpiar chat también reinicia el contexto de IA.

IA LOCAL
Instale Ollama desde su sitio oficial (https://ollama.com/) y descargue un modelo compatible, por ejemplo con: ollama pull llama3.2
Inicie Ollama y en Configuración active IA local. El nombre del modelo debe coincidir con el instalado. El programa se conecta únicamente a 127.0.0.1:11434. La primera descarga requiere internet y espacio en disco. Las respuestas de IA pueden ser incorrectas.

DATOS
Configuración y nota: carpeta .jz-robot-pro3 en la carpeta personal. La conversación no se guarda permanentemente. No introduzca información sensible.

ALCANCE
No incluye reconocimiento de voz, cámara, reconocimiento de objetos, robot físico ni instaladores nativos. No es un producto comercial validado. Antes de vender: probar en los sistemas de destino, revisar licencias del modelo y dependencias, privacidad, accesibilidad y soporte. La compilación se comprobó con --release 17; no se probó la interfaz en macOS/Windows ni la integración de IA/voz en este entorno.

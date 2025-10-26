import java.awt.*;
import java.awt.event.*;
import java.util.*;
import javax.swing.*;

public class ArbolBinarioGUI_fixed extends JFrame implements ActionListener {
    // ---------------- CLASE NODO ----------------
    class Nodo {
        int dato;
        Nodo izquierdo, derecho;
        Nodo(int dato) { this.dato = dato; }
    }

    // ---------------- CLASE ARBOL ----------------
    class ArbolBinario {
        Nodo raiz;
        Nodo getRaiz() { return raiz; }

        boolean estaVacio() { return raiz == null; }

        void agregar(int dato) { raiz = agregarRec(raiz, dato); }

        private Nodo agregarRec(Nodo actual, int dato) {
            if (actual == null) return new Nodo(dato);
            if (dato < actual.dato)
                actual.izquierdo = agregarRec(actual.izquierdo, dato);
            else if (dato > actual.dato)
                actual.derecho = agregarRec(actual.derecho, dato);
            return actual;
        }

        boolean existe(int dato) { return existeRec(raiz, dato); }

        private boolean existeRec(Nodo actual, int dato) {
            if (actual == null) return false;
            if (actual.dato == dato) return true;
            return dato < actual.dato ? existeRec(actual.izquierdo, dato) : existeRec(actual.derecho, dato);
        }

        int obtenerPeso() { return contarNodos(raiz); }

        private int contarNodos(Nodo actual) {
            if (actual == null) return 0;
            return 1 + contarNodos(actual.izquierdo) + contarNodos(actual.derecho);
        }

        int obtenerAltura() { return alturaRec(raiz); }

        private int alturaRec(Nodo actual) {
            if (actual == null) return 0;
            return 1 + Math.max(alturaRec(actual.izquierdo), alturaRec(actual.derecho));
        }

        int obtenerNivel(int dato) { return nivelRec(raiz, dato, 1); }

        private int nivelRec(Nodo actual, int dato, int nivel) {
            if (actual == null) return -1;
            if (actual.dato == dato) return nivel;
            if (dato < actual.dato)
                return nivelRec(actual.izquierdo, dato, nivel + 1);
            else
                return nivelRec(actual.derecho, dato, nivel + 1);
        }

        int contarHojas() { return contarHojasRec(raiz); }

        private int contarHojasRec(Nodo actual) {
            if (actual == null) return 0;
            if (actual.izquierdo == null && actual.derecho == null) return 1;
            return contarHojasRec(actual.izquierdo) + contarHojasRec(actual.derecho);
        }

        String obtenerMenor() {
            if (raiz == null) return "Árbol vacío";
            Nodo actual = raiz;
            while (actual.izquierdo != null) actual = actual.izquierdo;
            return String.valueOf(actual.dato);
        }

        String obtenerMayor() {
            if (raiz == null) return "Árbol vacío";
            Nodo actual = raiz;
            while (actual.derecho != null) actual = actual.derecho;
            return String.valueOf(actual.dato);
        }

        void eliminar(int dato) { raiz = eliminarRec(raiz, dato); }

        private Nodo eliminarRec(Nodo actual, int dato) {
            if (actual == null) return null;
            if (dato < actual.dato)
                actual.izquierdo = eliminarRec(actual.izquierdo, dato);
            else if (dato > actual.dato)
                actual.derecho = eliminarRec(actual.derecho, dato);
            else {
                if (actual.izquierdo == null) return actual.derecho;
                else if (actual.derecho == null) return actual.izquierdo;
                actual.dato = obtenerMin(actual.derecho);
                actual.derecho = eliminarRec(actual.derecho, actual.dato);
            }
            return actual;
        }

        private int obtenerMin(Nodo actual) {
            int min = actual.dato;
            while (actual.izquierdo != null) {
                min = actual.izquierdo.dato;
                actual = actual.izquierdo;
            }
            return min;
        }

        void borrarArbol() { raiz = null; }

        String preOrden() {
            StringBuilder sb = new StringBuilder();
            preOrdenRec(raiz, sb);
            return sb.toString();
        }

        private void preOrdenRec(Nodo actual, StringBuilder sb) {
            if (actual != null) {
                sb.append(actual.dato).append(" ");
                preOrdenRec(actual.izquierdo, sb);
                preOrdenRec(actual.derecho, sb);
            }
        }

        String inOrden() {
            StringBuilder sb = new StringBuilder();
            inOrdenRec(raiz, sb);
            return sb.toString();
        }

        private void inOrdenRec(Nodo actual, StringBuilder sb) {
            if (actual != null) {
                inOrdenRec(actual.izquierdo, sb);
                sb.append(actual.dato).append(" ");
                inOrdenRec(actual.derecho, sb);
            }
        }

        String postOrden() {
            StringBuilder sb = new StringBuilder();
            postOrdenRec(raiz, sb);
            return sb.toString();
        }

        private void postOrdenRec(Nodo actual, StringBuilder sb) {
            if (actual != null) {
                postOrdenRec(actual.izquierdo, sb);
                postOrdenRec(actual.derecho, sb);
                sb.append(actual.dato).append(" ");
            }
        }

        String amplitud() {
            if (raiz == null) return "Árbol vacío";
            StringBuilder sb = new StringBuilder();
            Queue<Nodo> cola = new LinkedList<>();
            cola.add(raiz);
            while (!cola.isEmpty()) {
                Nodo temp = cola.poll();
                sb.append(temp.dato).append(" ");
                if (temp.izquierdo != null) cola.add(temp.izquierdo);
                if (temp.derecho != null) cola.add(temp.derecho);
            }
            return sb.toString();
        }
    }

    // ---------------- GUI ----------------
    private final ArbolBinario arbol = new ArbolBinario();
    private final JTextField txtDato;
    private final JTextArea txtSalida;
    private final DibujoPanel panelDibujo;

    public ArbolBinarioGUI_fixed() {
        setTitle("Árbol Binario con Interfaz Gráfica");
        setSize(900, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Panel superior con botones
        JPanel superior = new JPanel();
        superior.setLayout(new GridLayout(3, 5, 5, 5));

        txtDato = new JTextField(6);
        superior.add(new JLabel("Dato:"));
        superior.add(txtDato);

        String[] botones = {
            "Agregar", "Eliminar", "Buscar", "InOrden", "PreOrden", "PostOrden",
            "Amplitud", "Altura", "Peso", "Nivel", "Hojas", "Mayor", "Menor", "Borrar Árbol"
        };

        for (String texto : botones) {
            JButton btn = new JButton(texto);
            btn.addActionListener(this);
            superior.add(btn);
        }

        add(superior, BorderLayout.NORTH);

        panelDibujo = new DibujoPanel();
        add(panelDibujo, BorderLayout.CENTER);

        txtSalida = new JTextArea(6, 40);
        txtSalida.setEditable(false);
        txtSalida.setFont(new Font("Consolas", Font.PLAIN, 14));
        add(new JScrollPane(txtSalida), BorderLayout.SOUTH);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();
        try {
            if (cmd.equals("Agregar") || cmd.equals("Eliminar") || cmd.equals("Buscar") || cmd.equals("Nivel")) {
                String txt = txtDato.getText().trim();
                if (txt.isEmpty()) {
                    mostrar("Ingrese un número en el campo 'Dato' para esa operación.");
                    return;
                }
                int dato = Integer.parseInt(txt);
                switch (cmd) {
                    case "Agregar" -> { arbol.agregar(dato); mostrar("Agregado: " + dato); }
                    case "Eliminar" -> { arbol.eliminar(dato); mostrar("Eliminado: " + dato); }
                    case "Buscar" -> mostrar(arbol.existe(dato) ? "Existe: " + dato : "No existe: " + dato);
                    case "Nivel" -> mostrar("Nivel de " + dato + ": " + arbol.obtenerNivel(dato));
                }
            } else {
                switch (cmd) {
                    case "InOrden" -> mostrar("InOrden: " + arbol.inOrden());
                    case "PreOrden" -> mostrar("PreOrden: " + arbol.preOrden());
                    case "PostOrden" -> mostrar("PostOrden: " + arbol.postOrden());
                    case "Amplitud" -> mostrar("Amplitud: " + arbol.amplitud());
                    case "Altura" -> mostrar("Altura: " + arbol.obtenerAltura());
                    case "Peso" -> mostrar("Peso (nodos): " + arbol.obtenerPeso());
                    case "Hojas" -> mostrar("Cantidad de hojas: " + arbol.contarHojas());
                    case "Mayor" -> mostrar(arbol.obtenerMayor());
                    case "Menor" -> mostrar(arbol.obtenerMenor());
                    case "Borrar Árbol" -> { arbol.borrarArbol(); mostrar("Árbol borrado"); }
                }
            }
            panelDibujo.repaint();
        } catch (NumberFormatException ex) {
            mostrar("Debe ingresar un número válido");
        }
    }

    private void mostrar(String mensaje) { txtSalida.append(mensaje + "\n"); }

    // ---------------- PANEL PARA DIBUJAR ----------------
    class DibujoPanel extends JPanel {
        private static final int NODE_RADIUS = 22;
        private static final int V_GAP = 70;

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            setBackground(Color.WHITE);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Nodo raiz = arbol.getRaiz();
            if (raiz == null) {
                g2.setColor(Color.DARK_GRAY);
                g2.drawString("Árbol vacío", 10, 20);
                g2.dispose();
                return;
            }

            int panelWidth = getWidth();
            int startX = panelWidth / 2;
            drawNode(g2, raiz, startX, NODE_RADIUS + 10, panelWidth / 4);
            g2.dispose();
        }

        private void drawNode(Graphics2D g2, Nodo node, int x, int y, int xOffset) {
            if (node == null) return;

            if (node.izquierdo != null) {
                int childX = x - xOffset;
                int childY = y + V_GAP;
                g2.setColor(Color.BLACK);
                g2.drawLine(x, y, childX, childY);
                drawNode(g2, node.izquierdo, childX, childY, Math.max(20, xOffset / 2));
            }
            if (node.derecho != null) {
                int childX = x + xOffset;
                int childY = y + V_GAP;
                g2.setColor(Color.BLACK);
                g2.drawLine(x, y, childX, childY);
                drawNode(g2, node.derecho, childX, childY, Math.max(20, xOffset / 2));
            }

            int r = NODE_RADIUS;
            int cx = x - r;
            int cy = y - r;
            g2.setColor(new Color(135, 206, 250));
            g2.fillOval(cx, cy, 2 * r, 2 * r);
            g2.setColor(Color.BLACK);
            g2.drawOval(cx, cy, 2 * r, 2 * r);

            String s = String.valueOf(node.dato);
            FontMetrics fm = g2.getFontMetrics();
            int strW = fm.stringWidth(s);
            int strH = fm.getAscent();
            g2.drawString(s, x - strW / 2, y + strH / 4);
        }
    }

    // ---------------- MAIN ----------------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ArbolBinarioGUI_fixed().setVisible(true));
    }
}

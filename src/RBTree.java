package src;


public class RBTree<K extends Comparable<K>, V> {

    // 🔸 Colores posibles
    public enum Color { ROJO, NEGRO }

    // 🔸 Clase Nodo (Ejercicio 1)
    public class RBNode {
        K key;
        V value;
        Color color;
        RBNode left, right, parent;

        // Constructor normal
        RBNode(K key, V value, Color color) {
            this.key = key;
            this.value = value;
            this.color = color;
        }

        // Constructor para NIL
        RBNode() { this.color = Color.NEGRO; }
    }

    // 🔸 NIL y raíz
    public final RBNode NIL;
    public RBNode root;

    // 🔸 Constructor del árbol
    public RBTree() {
        NIL = new RBNode();
        NIL.left = NIL.right = NIL.parent = NIL;
        root = NIL;
    }

    // 🔸 Crear nodo nuevo apuntando a NIL
    public RBNode crearNodo(K key, V value, Color color) {
        RBNode nuevo = new RBNode(key, value, color);
        nuevo.left = NIL;
        nuevo.right = NIL;
        nuevo.parent = NIL;
        return nuevo;
    }

    // ------------------------------------------------------------
    // 🔹 Rotaciones (Ejercicios 2 y 3)
    // ------------------------------------------------------------

    public void rotateLeft(RBNode x) {
        RBNode y = x.right;
        x.right = y.left;
        if (y.left != NIL)
            y.left.parent = x;

        y.parent = x.parent;

        if (x.parent == NIL)
            root = y;
        else if (x == x.parent.left)
            x.parent.left = y;
        else
            x.parent.right = y;

        y.left = x;
        x.parent = y;
    }

    public void rotateRight(RBNode y) {
        RBNode x = y.left;
        y.left = x.right;
        if (x.right != NIL)
            x.right.parent = y;

        x.parent = y.parent;

        if (y.parent == NIL)
            root = x;
        else if (y == y.parent.right)
            y.parent.right = x;
        else
            y.parent.left = x;

        x.right = y;
        y.parent = x;
    }

    // ------------------------------------------------------------
    // 🔹 Inserción como ABB (Ejercicio 4)
    // ------------------------------------------------------------

    public RBNode insertBST(K key, V value) {
        RBNode nuevo = crearNodo(key, value, Color.ROJO);
        RBNode y = NIL;
        RBNode x = root;

        while (x != NIL) {
            y = x;
            if (key.compareTo(x.key) < 0)
                x = x.left;
            else
                x = x.right;
        }

        nuevo.parent = y;
        if (y == NIL)
            root = nuevo;
        else if (key.compareTo(y.key) < 0)
            y.left = nuevo;
        else
            y.right = nuevo;

        return nuevo;
    }

    // ------------------------------------------------------------
    // 🔹 fixInsert (Ejercicios 5 al 8)
    // ------------------------------------------------------------

    public void fixInsert(RBNode z) {
        while (z.parent.color == Color.ROJO) {
            RBNode p = z.parent;
            RBNode g = p.parent;

            // 🔸 Lado izquierdo
            if (p == g.left) {
                RBNode tio = g.right;

                if (tio.color == Color.ROJO) { // tío rojo
                    p.color = Color.NEGRO;
                    tio.color = Color.NEGRO;
                    g.color = Color.ROJO;
                    z = g;
                } else {
                    if (z == p.right) { // LR
                        z = p;
                        rotateLeft(z);
                        p = z.parent;
                        g = p.parent;
                    }
                    // LL
                    p.color = Color.NEGRO;
                    g.color = Color.ROJO;
                    rotateRight(g);
                }
            }

            // 🔸 Lado derecho (simétrico)
            else {
                RBNode tio = g.left;

                if (tio.color == Color.ROJO) { // tío rojo
                    p.color = Color.NEGRO;
                    tio.color = Color.NEGRO;
                    g.color = Color.ROJO;
                    z = g;
                } else {
                    if (z == p.left) { // RL
                        z = p;
                        rotateRight(z);
                        p = z.parent;
                        g = p.parent;
                    }
                    // RR
                    p.color = Color.NEGRO;
                    g.color = Color.ROJO;
                    rotateLeft(g);
                }
            }
        }
        root.color = Color.NEGRO;
    }

    // ------------------------------------------------------------
    // 🔹 Inserción completa (Ejercicio 9)
    // ------------------------------------------------------------

    public void insert(K key, V value) {
        RBNode nuevo = insertBST(key, value);
        fixInsert(nuevo);
    }

    // ------------------------------------------------------------
    // 🔹 Borrado y fixDelete (Ejercicio 10)
    // ------------------------------------------------------------

    private RBNode minimo(RBNode nodo) {
        while (nodo.left != NIL)
            nodo = nodo.left;
        return nodo;
    }

    private void transplant(RBNode u, RBNode v) {
        if (u.parent == NIL)
            root = v;
        else if (u == u.parent.left)
            u.parent.left = v;
        else
            u.parent.right = v;
        v.parent = u.parent;
    }

    public void delete(K key) {
        RBNode z = buscarNodo(root, key);
        if (z == NIL) return;

        RBNode y = z;
        RBNode x;
        Color colorOriginal = y.color;

        if (z.left == NIL) {
            x = z.right;
            transplant(z, z.right);
        } else if (z.right == NIL) {
            x = z.left;
            transplant(z, z.left);
        } else {
            y = minimo(z.right);
            colorOriginal = y.color;
            x = y.right;
            if (y.parent == z)
                x.parent = y;
            else {
                transplant(y, y.right);
                y.right = z.right;
                y.right.parent = y;
            }
            transplant(z, y);
            y.left = z.left;
            y.left.parent = y;
            y.color = z.color;
        }

        if (colorOriginal == Color.NEGRO)
            fixDelete(x);
    }

    private void fixDelete(RBNode x) {
        while (x != root && x.color == Color.NEGRO) {
            if (x == x.parent.left) {
                RBNode w = x.parent.right;

                if (w.color == Color.ROJO) { // Caso 1
                    w.color = Color.NEGRO;
                    x.parent.color = Color.ROJO;
                    rotateLeft(x.parent);
                    w = x.parent.right;
                }

                if (w.left.color == Color.NEGRO && w.right.color == Color.NEGRO) { // Caso 2
                    w.color = Color.ROJO;
                    x = x.parent;
                } else {
                    if (w.right.color == Color.NEGRO) { // Caso 3
                        w.left.color = Color.NEGRO;
                        w.color = Color.ROJO;
                        rotateRight(w);
                        w = x.parent.right;
                    }
                    // Caso 4
                    w.color = x.parent.color;
                    x.parent.color = Color.NEGRO;
                    w.right.color = Color.NEGRO;
                    rotateLeft(x.parent);
                    x = root;
                }
            } else { // Simétrico
                RBNode w = x.parent.left;

                if (w.color == Color.ROJO) {
                    w.color = Color.NEGRO;
                    x.parent.color = Color.ROJO;
                    rotateRight(x.parent);
                    w = x.parent.left;
                }

                if (w.right.color == Color.NEGRO && w.left.color == Color.NEGRO) {
                    w.color = Color.ROJO;
                    x = x.parent;
                } else {
                    if (w.left.color == Color.NEGRO) {
                        w.right.color = Color.NEGRO;
                        w.color = Color.ROJO;
                        rotateLeft(w);
                        w = x.parent.left;
                    }
                    w.color = x.parent.color;
                    x.parent.color = Color.NEGRO;
                    w.left.color = Color.NEGRO;
                    rotateRight(x.parent);
                    x = root;
                }
            }
        }
        x.color = Color.NEGRO;
    }

    // ------------------------------------------------------------
    // 🔹 Funciones de apoyo
    // ------------------------------------------------------------

    private RBNode buscarNodo(RBNode nodo, K key) {
        while (nodo != NIL && !nodo.key.equals(key)) {
            if (key.compareTo(nodo.key) < 0)
                nodo = nodo.left;
            else
                nodo = nodo.right;
        }
        return nodo;
    }

    // 🔹 Mostrar árbol (in-order)
    public void inorder(RBNode nodo) {
        if (nodo == NIL) return;
        inorder(nodo.left);
        System.out.print("(" + nodo.key + "," + nodo.color + ") ");
        inorder(nodo.right);
    }
}

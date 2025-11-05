package src;

public class MainRB {
    public static void main(String[] args) {
        RBTree<Integer, String> arbol = new RBTree<>();

        // Inserciones
        arbol.insert(10, "A");
        arbol.insert(5, "B");
        arbol.insert(15, "C");
        arbol.insert(2, "D");
        arbol.insert(7, "E");
        arbol.insert(12, "F");
        arbol.insert(20, "G");

        System.out.println("Árbol inicial:");
        arbol.inorder(arbol.root);
        System.out.println();

        // Borrado
        System.out.println("\nEliminando 5...");
        arbol.delete(5);
        arbol.inorder(arbol.root);
        System.out.println();

        System.out.println("\nEliminando 10...");
        arbol.delete(10);
        arbol.inorder(arbol.root);
        System.out.println();
    }
}


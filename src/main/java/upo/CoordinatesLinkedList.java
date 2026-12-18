package upo;

// Clase que me sirve para encadenar soluciones sin perder la referencia entre la recursividad y tener un tamaño dinamico
public class CoordinatesLinkedList {
    private int[] coordinates;
    private CoordinatesLinkedList next;
    private CoordinatesLinkedList prev;

    public CoordinatesLinkedList() {
        this.coordinates = new int[]{-1, -1};
        this.next = null;
        this.prev = null;
    }

    public CoordinatesLinkedList(int x, int y) {
        this.coordinates = new int[]{x, y};
        this.next = null;
        this.prev = null;
    }

    public boolean isEmpty() {
        return coordinates == null || coordinates.length == 0 || coordinates[0] == -1 || coordinates[1] == -1;
    }

    public int[] getCoordinates() {
        return coordinates;
    }

    public void setCoordinates(int x, int y) {
        coordinates = new int[]{x, y};
    }

    public CoordinatesLinkedList getNext() {
        return next;
    }

    // Obtener el siguiente, pero si esta vacio devolver esta
    public CoordinatesLinkedList getNextOrThis() {
        if (next == null) {
            return this;
        } else {
            return next;
        }
    }

    public CoordinatesLinkedList getPrev() {
        return prev;
    }

    public void setNextFromCoordinates(int x, int y) {
        CoordinatesLinkedList next = new CoordinatesLinkedList(x, y);
        setNext(next);
    }

    // Poner el siguiente, pero si esta vacio ponerlas en esta
    public void setNext(CoordinatesLinkedList next) {
        if (isEmpty()) {
            this.coordinates = next.getCoordinates();
        }else {
            this.next = next;
            next.prev = this;
        }
    }

    public void setPrev(CoordinatesLinkedList prev) {
        this.prev = prev;
    }

    public CoordinatesLinkedList createCopy() {
        CoordinatesLinkedList copy = new CoordinatesLinkedList();
        if (!this.isEmpty()) {
            copy.setCoordinates(this.coordinates[0], this.coordinates[1]);
        }
        if (this.prev != null) copy.setPrev(this.prev);
        if (this.next != null)  copy.setNext(this.next);
        return copy;
    }
}

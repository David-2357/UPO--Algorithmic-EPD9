package upo;

// Clase que me sirve para encadenar soluciones sin perder la referencia entre la recursividad y tener un tamaño dinamico
public class SolutionLinkedList {
    private CoordinatesLinkedList coords;
    private SolutionLinkedList next;
    private SolutionLinkedList prev;

    public SolutionLinkedList() {
        this.coords = null;
        this.next = null;
        this.prev = null;
    }

    public SolutionLinkedList(CoordinatesLinkedList coords) {
        this.coords = coords;
        this.next = null;
    }

    public CoordinatesLinkedList getCoords() {
        return coords;
    }

    public void setCoords(CoordinatesLinkedList coords) {
        this.coords = coords;
    }

    public void pushCoordinates(int x, int y) {
        if (this.coords == null) {
            coords = new CoordinatesLinkedList(x, y);
        } else {
            coords.setNextFromCoordinates(x, y);
            coords = coords.getNextOrThis();
        }
    }

    public void setNext(SolutionLinkedList next) {
        if (this.coords == null) {
            this.coords = next.getCoords();
        } else {
            this.next = next;
            next.prev = this;
        }
    }

    public void setPrev(SolutionLinkedList prev) {
        this.prev = prev;
    }

    /**
     * Crea una solucion temporal para poder enlizarla con la actual y modificar la referencia actual
     */
    public void setThisAsPrevSolution() {
        SolutionLinkedList temp = new SolutionLinkedList();
        temp.setCoords(this.coords);
        this.setCoords(null);

        // Enlazar la solucion temporal con la anterior
        temp.setPrev(this.prev);

        // Enlazar la solucion actual con la temporal
        this.prev = temp;
        temp.setNext(this);
    }

    public SolutionLinkedList getNext() {
        return next;
    }

    public SolutionLinkedList getPrev() {
        return prev;
    }

    public SolutionLinkedList createCopy() {
        SolutionLinkedList copy = new SolutionLinkedList();
        if (this.coords != null) copy.setCoords(this.coords.createCopy());
        if (this.prev != null)  copy.setPrev(this.prev);
        if (this.next != null)  copy.setNext(this.next);
        return copy;
    }
}

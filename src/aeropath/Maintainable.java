package aeropath;

public interface Maintainable {

    boolean needsService();

    void performService();
}
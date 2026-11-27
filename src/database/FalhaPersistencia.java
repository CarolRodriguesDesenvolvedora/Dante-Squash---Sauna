package database;

/** Falha de infraestrutura encapsulada, sem vazar JDBC para a camada de negocio. */
public final class FalhaPersistencia extends RuntimeException {
    public FalhaPersistencia(Throwable causa) { super(causa); }
}

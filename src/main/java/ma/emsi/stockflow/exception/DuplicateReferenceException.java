package ma.emsi.stockflow.exception;

public class DuplicateReferenceException extends RuntimeException {
    public DuplicateReferenceException(String reference) {
        super("La référence existe déjà : " + reference);
    }
}

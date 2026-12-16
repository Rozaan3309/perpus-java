package perpusromi.exception;

/** Dilempar service jika data tidak ditemukan atau tidak valid; dijawab sebagai 400 Bad Request. */
public class ServiceException extends RuntimeException {

    public ServiceException(String message) {
        super(message);
    }
}

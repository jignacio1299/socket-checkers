import java.io.Serializable;

public class Message implements Serializable {
    private static final long serialVersionUID = 42L;

    private String sender, receiver, message;

    Message(String sender, String receiver, String message) {
        this.sender = sender;
        this.receiver = receiver;
        this.message = message;
    }

    Message(String message) {
        this.sender = null;
        this.receiver = null;
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public String toString() {
        return message;
    }
}

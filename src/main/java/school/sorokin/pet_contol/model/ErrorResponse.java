package school.sorokin.pet_contol.model;

import java.util.Objects;

public class ErrorResponse {

    private String message;
    private String detailedMessage;

    public ErrorResponse() {
    }

    public ErrorResponse(String message, String detailedMessage) {
        this.message = message;
        this.detailedMessage = detailedMessage;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getDetailedMessage() {
        return detailedMessage;
    }

    public void setDetailedMessage(String detailedMessage) {
        this.detailedMessage = detailedMessage;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        ErrorResponse that = (ErrorResponse) o;
        return Objects.equals(message, that.message) && Objects.equals(detailedMessage, that.detailedMessage);
    }

    @Override
    public int hashCode() {
        return Objects.hash(message, detailedMessage);
    }
}

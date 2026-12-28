package common;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class Response {
    String response;
    String reason;
    JsonElement value;

    public Response(String response) {
        this.response = response;
    }

    public Response(String response, JsonElement value, boolean isSuccess) {
        this.response = response;
        if (isSuccess)
            this.value = value;
        else this.reason = value.getAsString();
    }

    public JsonElement getValue() {
        return value;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}

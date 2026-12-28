package common;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class Request {
    String type;
    JsonElement key;
    JsonElement value;

    public Request(String type) {
        this.type = type;
    }

    public Request(String type, String key) {
        this.type = type;
        this.key = new JsonPrimitive(key);
    }

    public Request(String type, String key, String value) {
        this.type = type;
        this.key = new JsonPrimitive(key);
        this.value = new JsonPrimitive(value);
    }

    public String getType() {
        return type;
    }

    public JsonElement getKey() {
        return key;
    }

    public JsonElement getValue() {
        return value;
    }
}

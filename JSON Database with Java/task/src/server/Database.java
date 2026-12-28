package server;

import com.google.gson.*;
import common.Response;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public class Database {
    JsonObject database;
    Gson gson;
    static String path = System.getProperty("user.dir") + "/src/server/data/db.json";

    public Database() {
        String dbJson;
        try {
            dbJson = Files.readString(Path.of(path));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        gson = new Gson();
        database = processJsonElement(JsonParser.parseString(dbJson)).getAsJsonObject();
    }

    public String set(JsonElement dbKey, JsonElement dbValue) {
        JsonElement dbValueJson = processJsonElement(dbValue);
        if (dbKey.isJsonArray()) {
            JsonArray dbKeyArr = (JsonArray) dbKey;
            JsonObject parent = getNestedElemParent(dbKeyArr, true);
            parent.add(dbKeyArr.get(dbKeyArr.size() - 1).getAsString(), dbValueJson);
        } else {
            database.add(dbKey.getAsString(), dbValueJson);
        }

        updateDBJson();

        return getSuccessResponse(null);
    }

    public String get(JsonElement dbKey) {
        JsonElement responseJson;

        if (dbKey.isJsonArray()) {
            JsonArray dbKeyArr = (JsonArray) dbKey;
            JsonObject parent = getNestedElemParent(dbKeyArr, false);

            if (null == parent)
                return getErrorResponse();
            else {
                responseJson = parent.get(dbKeyArr.get(dbKeyArr.size() - 1).getAsString());
            }
        } else {
            if (!database.has(dbKey.getAsString()))
                return getErrorResponse();

            responseJson = database.get(dbKey.getAsString());
        }

        return getSuccessResponse(responseJson);
    }

    public String delete(JsonElement dbKey) {
        if (dbKey.isJsonArray()) {
            JsonArray dbKeyArr = (JsonArray) dbKey;
            JsonObject parent = getNestedElemParent(dbKeyArr, false);

            if (null == parent)
                return getErrorResponse();
            else
                parent.remove(dbKeyArr.get(dbKeyArr.size() - 1).getAsString());
        } else {
            if (!database.has(dbKey.getAsString()))
                return getErrorResponse();

            database.remove(dbKey.getAsString());
        }

        updateDBJson();

        return getSuccessResponse(null);
    }

    public String getErrorResponse() {
        return gson.toJson(new Response("ERROR", new JsonPrimitive("No such key"), false), Response.class);
    }

    public String getSuccessResponse(JsonElement value) {
        if (null != value)
            return gson.toJson(new Response("OK", value, true), Response.class);
        else
            return gson.toJson(new Response("OK"), Response.class);
    }

    public void updateDBJson() {
        String dbJson = database.toString();

        try {
            Files.writeString(Path.of(path), dbJson);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public JsonElement processJsonElement(JsonElement jsonString) {
        if (jsonString.isJsonObject()) {
            JsonObject target = new JsonObject();
            JsonObject sourceObj = jsonString.getAsJsonObject();

            for (Map.Entry<String, JsonElement> entry : sourceObj.entrySet()) {
                String key = entry.getKey();
                JsonElement val = entry.getValue();

                if (val.isJsonPrimitive()) {
                    JsonPrimitive prim = val.getAsJsonPrimitive();
                    if (prim.isString()) {
                        target.addProperty(key, prim.getAsString());
                    } else if (prim.isNumber()) {
                        target.addProperty(key, prim.getAsNumber());
                    } else if (prim.isBoolean()) {
                        target.addProperty(key, prim.getAsBoolean());
                    }
                } else if (val.isJsonObject()) {
                    target.add(key, val.getAsJsonObject());
                } else if (val.isJsonArray()) {
                    target.add(key, val.getAsJsonArray());
                } else if (val.isJsonNull()) {
                    target.add(key, JsonNull.INSTANCE);
                }
            }
            return target;
        }

        return jsonString;
    }

    public JsonObject getNestedElemParent(JsonArray dbKeyArr, boolean createRoot) {
        JsonObject parent = database;
        int i = 0;
        while (i < dbKeyArr.size()) {
            String nextKey = dbKeyArr.get(i).getAsString();

            if (!parent.has(nextKey) && !createRoot)
                return null;
            else if (i < dbKeyArr.size() - 1) {
                if (!parent.has(nextKey) && createRoot)
                    parent.add(nextKey, new JsonObject());

                if (parent.get(nextKey).isJsonObject())
                    parent = parent.getAsJsonObject(nextKey);
            }

            i++;
        }

        return parent;
    }
}
package com.careflow.web;

import java.lang.reflect.RecordComponent;
import java.util.*;

public class Json {
    public static String stringify(Object v) {
        if (v == null) return "null";
        if (v instanceof String s) return q(s);
        if (v instanceof Number || v instanceof Boolean) return v.toString();
        if (v instanceof Map<?, ?> m) {
            StringBuilder b = new StringBuilder("{");
            boolean f = true;
            for (var e : m.entrySet()) {
                if (!f) b.append(',');
                f = false;
                b.append(q(String.valueOf(e.getKey()))).append(':').append(stringify(e.getValue()));
            }
            return b.append('}').toString();
        }
        if (v instanceof Iterable<?> it) {
            StringBuilder b = new StringBuilder("[");
            boolean f = true;
            for (Object o : it) {
                if (!f) b.append(',');
                f = false;
                b.append(stringify(o));
            }
            return b.append(']').toString();
        }
        if (v.getClass().isRecord()) {
            try {
                Map<String, Object> m = new LinkedHashMap<>();
                for (RecordComponent c : v.getClass().getRecordComponents())
                    m.put(c.getName(), c.getAccessor().invoke(v));
                return stringify(m);
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
        }
        return q(String.valueOf(v));
    }

    public static Map<String, String> parseFlat(String json) {
        Map<String, String> m = new HashMap<>();
        if (json == null) return m;
        String body = json.trim();
        if (body.startsWith("{") && body.endsWith("}")) body = body.substring(1, body.length() - 1);
        for (String part : body.split(",")) {
            int i = part.indexOf(':');
            if (i > 0) m.put(unq(part.substring(0, i)), unq(part.substring(i + 1)));
        }
        return m;
    }

    static String unq(String s) {
        s = s.trim();
        if (s.startsWith("\"") && s.endsWith("\"")) s = s.substring(1, s.length() - 1);
        return s.replace("\\\"", "\"");
    }

    static String q(String s) {
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n") + "\"";
    }
}

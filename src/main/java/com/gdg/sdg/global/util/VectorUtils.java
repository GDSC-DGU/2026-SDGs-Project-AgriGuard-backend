package com.gdg.sdg.global.util;

public final class VectorUtils {

    private VectorUtils() {}

    /**
     * float[] → pgvector 리터럴 문자열로 변환 (예: "[0.1,0.2,0.3]")
     */
    public static String toVectorString(float[] floats) {
        if (floats == null || floats.length == 0) {
            throw new IllegalArgumentException("Embedding vector must not be null or empty");
        }
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < floats.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(floats[i]);
        }
        sb.append(']');
        return sb.toString();
    }

    /**
     * pgvector 문자열 → float[] 역변환 (예: "[0.1,0.2,0.3]" → float[])
     */
    public static float[] fromVectorString(String vectorStr) {
        if (vectorStr == null || vectorStr.isBlank()) {
            return new float[0];
        }
        String trimmed = vectorStr.trim();
        // Remove surrounding brackets
        if (trimmed.startsWith("[")) trimmed = trimmed.substring(1);
        if (trimmed.endsWith("]"))   trimmed = trimmed.substring(0, trimmed.length() - 1);

        String[] parts = trimmed.split(",");
        float[] result = new float[parts.length];
        for (int i = 0; i < parts.length; i++) {
            result[i] = Float.parseFloat(parts[i].trim());
        }
        return result;
    }
}

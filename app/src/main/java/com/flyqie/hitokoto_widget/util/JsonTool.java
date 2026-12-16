package com.flyqie.hitokoto_widget.util;

public class JsonTool {

    public static String format(String json) {
        StringBuilder builder = new StringBuilder();
        int length = json.length();
        int index = 0;
        int depth = 0;
        char previousChar = 0;
        while (index < length) {
            char currentChar = json.charAt(index);
            if (currentChar == '{') {
                depth++;
                builder.append(currentChar);
                builder.append("\n");
                builder.append(indent(depth));
            } else if (currentChar == '}') {
                depth--;
                builder.append("\n");
                builder.append(indent(depth));
                builder.append(currentChar);
            } else if (currentChar == ',') {
                builder.append(currentChar);
                builder.append("\n");
                builder.append(indent(depth));
            } else if (currentChar == '[') {
                depth++;
                if (json.charAt(index + 1) == ']') {
                    builder.append(currentChar);
                } else {
                    builder.append(currentChar);
                    builder.append("\n");
                    builder.append(indent(depth));
                }
            } else if (currentChar == ']') {
                depth--;
                if (previousChar == '[') {
                    builder.append(currentChar);
                } else {
                    builder.append("\n");
                    builder.append(indent(depth));
                    builder.append(currentChar);
                }
            } else {
                builder.append(currentChar);
            }
            index++;
            previousChar = currentChar;
        }
        return builder.toString();
    }

    private static String indent(int depth) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < depth; i++) {
            builder.append('\t');
        }
        return builder.toString();
    }
}

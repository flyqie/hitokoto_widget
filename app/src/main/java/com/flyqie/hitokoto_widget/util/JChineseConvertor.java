package com.flyqie.hitokoto_widget.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class JChineseConvertor {

    private static JChineseConvertor instance;
    private Map<Character, Character> forwardMap;
    private Map<Character, Character> reverseMap;

    public static JChineseConvertor getInstance() throws IOException {
        if (instance == null) {
            instance = new JChineseConvertor();
        }
        return instance;
    }

    public String convert(String text) {
        char[] result = new char[text.length()];
        for (int i = 0; i < text.length(); i++) {
            result[i] = convertChar(text.charAt(i)).charValue();
        }
        return new String(result);
    }

    public Character convertChar(char ch) {
        return this.reverseMap.get(Character.valueOf(ch)) == null ? Character.valueOf(ch) : this.reverseMap.get(Character.valueOf(ch));
    }

    private List<Character> loadConversionTable() throws IOException {
        List<Character> chars = readChars("/cfg/ts.tab", "UTF-8");
        if (chars.size() % 2 != 0) {
            throw new RuntimeException("The conversion table may be damaged or not exists");
        }
        return chars;
    }

    private JChineseConvertor() throws IOException {
        List<Character> chars = loadConversionTable();
        this.forwardMap = new HashMap();
        this.reverseMap = new HashMap();
        for (int i = 0; i < chars.size(); i += 2) {
            int next = i + 1;
            this.forwardMap.put(chars.get(i), chars.get(next));
            this.reverseMap.put(chars.get(next), chars.get(i));
        }
    }

    private List<Character> readChars(String resourcePath, String charset) throws IOException {
        ArrayList<Character> chars = new ArrayList();
        BufferedReader reader = new BufferedReader(new InputStreamReader(getClass().getResourceAsStream(resourcePath), charset));
        while (true) {
            int ch = reader.read();
            if (ch != -1) {
                chars.add(Character.valueOf((char) ch));
            } else {
                reader.close();
                return chars;
            }
        }
    }
}

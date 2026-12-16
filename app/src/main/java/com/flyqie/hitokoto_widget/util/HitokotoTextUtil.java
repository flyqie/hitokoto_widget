package com.flyqie.hitokoto_widget.util;

import android.content.Context;
import android.text.TextUtils;
import com.flyqie.hitokoto_widget.manager.HitokotoConfigManager;
import java.io.IOException;
import java.util.Locale;

public class HitokotoTextUtil {

    public static String getDisplayTextForWidget(Context context, String text, boolean isSource, int widgetHeight) {
        if (TextUtils.isEmpty(text)) {
            return "";
        }
        if (HitokotoConfigManager.getInstance().isVerticalLayout()) {
            StringBuilder builder = new StringBuilder();
            builder.append(isSource ? "||" : "");
            builder.append(text);
            return formatVerticalText(isSource, context, builder.toString(), widgetHeight);
        }
        if (!isSource) {
            return text;
        }
        return "——" + text;
    }

    private static String formatVerticalText(boolean isSource, Context context, String text, int widgetHeight) {
        double fontCountPerColumn;
        if (TextUtils.isEmpty(text)) {
            return "";
        }
        String normalizedText = CommonUtils.toFullWidth(text.trim().replaceAll("”", "\"").replaceAll("“", "\"").replaceAll("’", "'").replaceAll("：", ",").replaceAll(":", ",").replaceAll(String.valueOf((char) 12288), String.valueOf(' ')).replaceAll("《", "︽").replaceAll("》", "︾").replaceAll("（", "︵").replaceAll("\\(", "︵").replaceAll("\\)", "︶").replaceAll("）", "︶"));
        int textCount = normalizedText.length();
        if (isSource) {
            fontCountPerColumn = textCount;
            Logx.debug(String.format(Locale.CHINA, "getVerticalText,text:\n%s\n,widgetHeight:%d,textCount:%d,fontCountPerColumn:%s", normalizedText, Integer.valueOf(widgetHeight), Integer.valueOf(textCount), Double.valueOf(fontCountPerColumn)));
        } else {
            int fontSize = CommonUtils.spToDp(context, HitokotoConfigManager.getInstance().getHitokotoTextSize());
            double columnHeight = Math.floor(widgetHeight / fontSize);
            Logx.debug(String.format(Locale.CHINA, "getVerticalText,text:%s,widgetHeight:%d,textCount:%d,fontSize:%d,fontCountPerColumn:%s", normalizedText, Integer.valueOf(widgetHeight), Integer.valueOf(textCount), Integer.valueOf(fontSize), Double.valueOf(columnHeight)));
            fontCountPerColumn = columnHeight;
        }
        StringBuilder builder = new StringBuilder();
        int index = 0;
        int columnCharCount = 0;
        while (index < normalizedText.length()) {
            int nextIndex = index + 1;
            columnCharCount++;
            builder.append(normalizedText.subSequence(index, nextIndex));
            if (columnCharCount == fontCountPerColumn) {
                builder.append("##");
                columnCharCount = 0;
            }
            index = nextIndex;
        }
        return toVerticalText(builder.toString());
    }

    public static String toVerticalText(String text) {
        Logx.debug("getTextHtoV,text:\n" + text);
        StringBuilder builder = new StringBuilder();
        String[] columnStrings = text.split("##");
        int columnCount = columnStrings.length;
        char[][] columns = new char[columnCount][];
        int maxColumnLength = 0;
        for (int column = 0; column < columnCount; column++) {
            int columnLength = columnStrings[column].length();
            if (columnLength > maxColumnLength) {
                maxColumnLength = columnLength;
            }
            columns[column] = columnStrings[column].toCharArray();
        }
        Logx.debug("getTextHtoV,nMaxLen:" + maxColumnLength);
        int row = 0;
        while (row < maxColumnLength) {
            for (int column = 0; column < columnCount; column++) {
                builder.append(String.valueOf(row < columns[column].length ? columns[column][row] : (char) 12288));
                if (column < columnCount - 1) {
                    builder.append(String.valueOf((char) 12288));
                }
            }
            builder.append("\n");
            row++;
        }
        Logx.debug("getTextHtoV,result:\n" + ((Object) builder));
        return builder.toString();
    }

    public static String toTraditionalChinese(String text) {
        try {
            return JChineseConvertor.getInstance().convert(text);
        } catch (IOException e) {
            e.printStackTrace();
            return text;
        }
    }
}

package com.legacy.itwinkle;
import java.util.Locale;
import java.nio.charset.StandardCharsets;
public final class Protocol {
 public static final int PORT=1281;
 public static final String ON="kleCMD28ff0f0000(&'+\0", OFF="kleCMD2800000000(&'+\0\0", WAVE="kleCMD2a00000000(&'+.";
 public static String rgb(int r,int g,int b,int level){return String.format(Locale.ROOT,"%02x%02x%02x",q(b,level),q(g,level),q(r,level));}
 private static int q(int x,int level){return Math.round(Math.max(0,Math.min(255,x))*Math.max(0,Math.min(100,level))*15f/25500f);}
 public static String color(int r,int g,int b,int level,int group){String c=rgb(r,g,b,level);if(group < -1 || group >12)throw new IllegalArgumentException("Invalid group");return (group==-1?"kleCMD28ff":"kleCMD050"+Integer.toHexString(group))+c+"(&'+\0";}
 public static byte[] bytes(String s){return s.getBytes(StandardCharsets.US_ASCII);}
}

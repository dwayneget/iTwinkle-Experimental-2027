package com.legacy.itwinkle;
import java.util.Locale;
public final class NativeProtocol {
 private static int clamp(int n,int max){return Math.max(0,Math.min(max,n));}
 public static String packet(int cmd,int intensity,int r,int g,int b){return String.format(Locale.ROOT,"kleCMD%02x%02x%02x%02x%02x(&'+",clamp(cmd,255),clamp(intensity,254),Math.round(clamp(b,255)*15f/255),Math.round(clamp(g,255)*15f/255),Math.round(clamp(r,255)*15f/255));}
 public static String raw(String body){if(!body.matches("(?i)(01|09|18|20|21|22|23|24|25|26|27|28|29|2a|e0|e8|ee)[0-9a-f]{8}"))throw new IllegalArgumentException("Unsupported command body");return "kleCMD"+body.toLowerCase(Locale.ROOT)+"(&'+";}
}

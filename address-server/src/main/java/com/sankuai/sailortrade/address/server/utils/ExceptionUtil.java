package com.sankuai.sailortrade.address.server.utils;

import java.io.PrintWriter;
import java.io.StringWriter;

/**
 * @author : panzm
 * Created on 2023/1/1
 */
public class ExceptionUtil {
    public ExceptionUtil() {
    }

    public static String getStackTrace(Throwable throwable) {
        try {
            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw, true);
            throwable.printStackTrace(pw);
            return sw.getBuffer().toString();
        } catch (Exception var3) {
            return "get exception stack trace error";
        }
    }
}

package com.stack.api.utils;



import java.util.Date;

public class TimeUtils {

    public static Long secondTimestamp(){
        return new Date().getTime() / 1000;
    }


}

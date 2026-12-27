package com.stsvita.backend;

import com.megacrit.cardcrawl.screens.stats.RunData;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

/** TeaVM cannot reliably parse the game's adjacent yyyyMMddHHmmss fields. */
public final class HistoryDate {
    private static int number(String value,int from,int to) {
        return Integer.parseInt(value.substring(from,to));
    }

    public static String label(SimpleDateFormat format,RunData run) {
        String time=run.local_time;
        if (time!=null && time.length()==14) {
            try {
                var c=Calendar.getInstance();
                c.clear();
                c.setLenient(false);
                c.set(number(time,0,4),number(time,4,6)-1,number(time,6,8),
                    number(time,8,10),number(time,10,12),number(time,12,14));
                return format.format(c.getTime());
            } catch (RuntimeException invalid) {
                // Older or imported records can still have a valid Unix timestamp.
            }
        }
        try {
            long seconds=Long.parseLong(run.timestamp);
            if (seconds>=0 && seconds<=253402300799L) return format.format(new Date(seconds*1000L));
        } catch (RuntimeException invalid) {
            // Never drop the row: the game indexes the dropdown and run list in parallel.
        }
        return "?";
    }
}

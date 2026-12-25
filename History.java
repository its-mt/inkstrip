package local.inkstrip;

import java.util.ArrayList;
import java.util.Base64;
import java.nio.charset.StandardCharsets;

// Newest first. Keep option ordering stable for v1 entries.
final class History {
    static final int LIMIT = 50;
    final String text;
    final int icon, side, align, font, border;
    final long time;

    History(String text, int icon, int side, int align, int font, int border, long time) {
        this.text=text;
        this.icon=icon;
        this.side=side;
        this.align=align;
        this.font=font;
        this.border=border;
        this.time=time;
    }

    String prepend(String previous) {
        String encoded=Base64.getEncoder().encodeToString(text.getBytes(StandardCharsets.UTF_8));
        String[] rows=previous.split("\n",LIMIT);
        StringBuilder result=new StringBuilder(time+","+icon+","+side+","+align+","+font+","+border+","+encoded);
        for(int i=0;i<rows.length && i<LIMIT-1;i++)
            if(!rows[i].isEmpty()) result.append('\n').append(rows[i]);
        return result.toString();
    }

    static ArrayList<History> read(String data) {
        ArrayList<History> entries=new ArrayList<>();
        for(String row:data.split("\n")) {
            String[] fields=row.split(",",-1);
            if(fields.length!=7) continue;
            try {
                int[] options=new int[5];
                int[] max={60,1,2,10,3};
                for(int i=0;i<5;i++) {
                    options[i]=Integer.parseInt(fields[i+1]);
                    if(options[i]<0 || options[i]>max[i]) throw new IllegalArgumentException();
                }
                String text=new String(Base64.getDecoder().decode(fields[6]),StandardCharsets.UTF_8);
                entries.add(new History(text,options[0],options[1],options[2],options[3],options[4],Long.parseLong(fields[0])));
            } catch(IllegalArgumentException ignored) { /* Skip damaged entries. */ }
        }
        return entries;
    }
}

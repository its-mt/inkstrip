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

    String designKey() {
        return icon+","+side+","+align+","+font+","+border+","+
            Base64.getEncoder().encodeToString(text.getBytes(StandardCharsets.UTF_8));
    }

    static final class Saved {
        private final java.util.LinkedHashMap<String,History> labels=new java.util.LinkedHashMap<>();
        Saved(String data) {
            for(History h:read(data)) add(h);
        }
        void add(History h){ labels.putIfAbsent(h.designKey(),h); }
        void remove(History h){ labels.remove(h.designKey()); }
        boolean contains(History h){ return labels.containsKey(h.designKey()); }
        ArrayList<History> newest(){
            ArrayList<History> result=new ArrayList<>(labels.values());
            java.util.Collections.reverse(result);
            return result;
        }
        String encode(){
            StringBuilder data=new StringBuilder();
            for(History h:labels.values()) data.append(h.time).append(',').append(h.designKey()).append('\n');
            return data.toString();
        }
    }

    static boolean removePrint(ArrayList<History> rows, History target) {
        for(int i=0;i<rows.size();i++){
            History h=rows.get(i);
            if(h.time==target.time && h.designKey().equals(target.designKey())){
                rows.remove(i);
                return true;
            }
        }
        return false;
    }

    static String encodePrints(ArrayList<History> rows) {
        StringBuilder result=new StringBuilder();
        for(History h:rows){
            if(result.length()>0)result.append('\n');
            result.append(h.time).append(',').append(h.designKey());
        }
        return result.toString();
    }

    String prepend(String previous) {
        String[] rows=previous.split("\n",LIMIT);
        StringBuilder result=new StringBuilder(time+","+designKey());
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

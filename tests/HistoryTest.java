package local.inkstrip;
public class HistoryTest {
 public static void main(String[] args){
  String data="";
  for(int i=0;i<70;i++) data=new History("Tea, 茶\n🌿",60,1,2,10,3,i).prepend(data);
  java.util.List<History> rows=History.read(data);
  assert rows.size()==50 && rows.get(49).time==20;
  History h=rows.get(0);
  assert h.time==69 && h.text.equals("Tea, 茶\n🌿") && h.icon==60 && h.side==1 && h.align==2 && h.font==10 && h.border==3;
  assert History.read(new History("",1,0,0,0,0,0).prepend("")).get(0).text.isEmpty();
  assert History.read("bad\n1,999,0,0,0,0,").isEmpty();
  History.Saved saved=new History.Saved("");
  for(int i=0;i<65;i++)saved.add(new History("Tea "+i,0,0,0,0,0,i));
  saved.add(h);
  History duplicate=new History(h.text,60,1,2,10,3,999);
  saved.add(duplicate);
  saved=new History.Saved(saved.encode());
  assert saved.newest().size()==66 && saved.newest().get(0).time==69;
  assert saved.contains(duplicate) && !saved.contains(new History(h.text,60,1,2,10,2,999));
  saved.remove(duplicate);
  assert !new History.Saved(saved.encode()).contains(h) && History.read(data).size()==50;
  History.Saved pair=new History.Saved("");
  History variant=new History(h.text,60,1,2,10,2,999);
  pair.add(h);pair.add(variant);pair.remove(h);
  pair=new History.Saved(pair.encode());
  assert pair.newest().size()==1 && pair.contains(variant);
  pair.remove(variant);
  assert new History.Saved(pair.encode()).newest().isEmpty();
  java.util.ArrayList<History> prints=History.read(duplicate.prepend(h.prepend("")));
  assert History.removePrint(prints,h);
  prints=History.read(History.encodePrints(prints));
  assert prints.size()==1 && prints.get(0).time==999;
  assert !History.removePrint(prints,h);
  assert History.removePrint(prints,duplicate) && History.encodePrints(prints).isEmpty();
  System.out.println("History tests passed");
 }
}

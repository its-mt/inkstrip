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
  System.out.println("History tests passed");
 }
}

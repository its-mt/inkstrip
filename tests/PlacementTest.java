package local.inkstrip;
public class PlacementTest {
 public static void main(String[] args){
  for(boolean right:new boolean[]{false,true})for(int icon=0;icon<=54;icon++){
   Placement p=new Placement(right,icon);
   int left=39+(right||icon==0?0:icon+12);
   int end=367-(right&&icon>0?icon+12:0);
   assert p.iconX==(right?367-icon:39);
   assert p.available==end-left;
   for(int w=0;w<=p.available;w++){
    assert p.lineX(0,w)==left;
    assert p.lineX(1,w)*2+w==left+end;
    assert p.lineX(2,w)+w==end;
   }
  }
  System.out.println("Placement tests passed");
 }
}

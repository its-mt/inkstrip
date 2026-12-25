package local.inkstrip;
public class Test {
 public static void main(String[] args){
  byte[] b=Raster.encode((x,y)->x==399&&y==0||x==0&&y==95);
  assert b.length==4842;
  assert b[40]==(byte)144 && b[41]==1;
  assert b[42]==-128 && b[4841]==1;
  for(int k=43;k<4841;k++)assert b[k]==0;
  System.out.println("Raster test passed");
 }
}

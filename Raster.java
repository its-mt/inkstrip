package local.inkstrip;
// D30 packet format documented by github.com/polskafan/phomemo_d30
class Raster {
 interface Ink {boolean at(int x,int y);}
 static byte[] encode(Ink ink){
  String prefix="1f11381f11121f11131f11091f11111f11191f11071f110a1f1102021f1124001b401d7630000c009001";
  int offset=prefix.length()/2;
  byte[] data=new byte[offset+400*12];
  for(int k=0;k<offset;k++)data[k]=(byte)Integer.parseInt(prefix.substring(k*2,k*2+2),16);
  for(int row=0;row<400;row++)
   for(int bit=0;bit<96;bit++)
    if(ink.at(399-row,bit))data[offset+row*12+bit/8]|=128>>(bit%8);
  return data;
 }
}

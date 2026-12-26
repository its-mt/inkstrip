package local.inkstrip;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

// Illustrative designs. Round-trip the dots through the real D30 packet encoder.
public class Examples {
    static Font font(String asset, int size) throws Exception {
        return Font.createFont(Font.TRUETYPE_FONT,new File("assets/"+asset+".ttf")).deriveFont((float)size);
    }
    static void example(String filename,String icon,String text,String face,int size,boolean right) throws Exception {
        BufferedImage image=new BufferedImage(400,96,BufferedImage.TYPE_INT_RGB);
        Graphics2D g=image.createGraphics();
        g.setColor(Color.WHITE);g.fillRect(0,0,400,96);
        g.setColor(Color.BLACK);g.setStroke(new BasicStroke(3));
        g.drawRoundRect(23,10,359,76,30,30);
        Placement layout=new Placement(right,48);
        g.setFont(font("icons",39));
        Rectangle box=g.getFont().createGlyphVector(g.getFontRenderContext(),icon).getPixelBounds(null,0,0);
        g.drawString(icon,layout.iconX+24-box.x-box.width/2,48-box.y-box.height/2);
        g.setFont(font(face,size));
        String[] lines=text.split("/");
        for(int i=0;i<lines.length;i++){
            box=g.getFont().createGlyphVector(g.getFontRenderContext(),lines[i]).getPixelBounds(null,0,0);
            g.drawString(lines[i],layout.lineX(right?0:1,box.width)-box.x,48-box.y-box.height/2+(2*i+1-lines.length)*13);
        }
        g.dispose();
        byte[] packet=Raster.encode((x,y)->image.getRGB(x,y)==Color.BLACK.getRGB());
        BufferedImage preview=new BufferedImage(400,112,BufferedImage.TYPE_INT_RGB);
        for(int y=0;y<112;y++)for(int x=0;x<400;x++){
            int bit=y-8;
            boolean ink=bit>=0 && bit<96 && (packet[42+(399-x)*12+bit/8]&(128>>(bit%8)))!=0;
            preview.setRGB(x,y,ink?0:right?0xffe464:0xffffff);
        }
        ImageIO.write(preview,"png",new File("docs/"+filename+".png"));
    }
    public static void main(String[] args) throws Exception {
        example("coffee","\uf0f4","Coffee Beans","lobster",44,false);
        example("tools","\uf7d9","WORKSHOP/M4 BOLTS","anton",21,true);
    }
}

import inspector.Detector;import inspector.Detector.Grid;
public class DetectorTest{
 static Grid fill(byte v){Grid g=new Grid(0,0,0,32,16,32);for(int x=0;x<32;x++)for(int y=0;y<16;y++)for(int z=0;z<32;z++)g.set(x,y,z,v);return g;}
 static void carve(Grid g,int x0,int x1,int y0,int y1,int z0,int z1){for(int x=x0;x<=x1;x++)for(int y=y0;y<=y1;y++)for(int z=z0;z<=z1;z++)g.set(x,y,z,Detector.AIR);}
 static void check(boolean ok,String name){if(!ok)throw new AssertionError(name);System.out.println("PASS "+name);}
 static boolean has(Grid g,String type){return Detector.analyze(g,5).stream().anyMatch(h->h.type().equals(type));}
 public static void main(String[] a){check(Detector.analyze(fill(Detector.SOLID),10).isEmpty(),"solid stone: nothing");check(Detector.analyze(fill(Detector.AIR),10).isEmpty(),"fully masked as air: nothing");check(Detector.analyze(fill(Detector.UNKNOWN),10).isEmpty(),"no data: nothing");Grid t=fill(Detector.SOLID);carve(t,4,20,5,6,10,10);check(has(t,"Tunnel"),"straight tunnel");Grid r=fill(Detector.SOLID);carve(r,5,13,4,7,5,13);check(has(r,"Room/base"),"rectangular room");Grid p=fill(Detector.SOLID);for(int x=8;x<12;x++)p.set(x,8,8,Detector.ART_SOLID);check(has(p,"Placed blocks"),"placed block cluster");}
}
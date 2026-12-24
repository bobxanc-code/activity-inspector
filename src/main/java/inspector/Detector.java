package inspector;
import java.util.*;
public final class Detector {
 public static final byte UNKNOWN=0,AIR=1,SOLID=2,ART_OPEN=3,ART_SOLID=4;
 public record Hit(String type,int x,int y,int z,int score){}
 public static final class Grid{
  public final int ox,oy,oz,sx,sy,sz; final byte[] c;
  public Grid(int ox,int oy,int oz,int sx,int sy,int sz){this.ox=ox;this.oy=oy;this.oz=oz;this.sx=sx;this.sy=sy;this.sz=sz;c=new byte[sx*sy*sz];}
  public void set(int x,int y,int z,byte v){c[(y*sz+z)*sx+x]=v;}
  public byte get(int x,int y,int z){if(x<0||y<0||z<0||x>=sx||y>=sy||z>=sz)return UNKNOWN;return c[(y*sz+z)*sx+x];}
  boolean open(int x,int y,int z){byte v=get(x,y,z);return v==AIR||v==ART_OPEN;}
  boolean solid(int x,int y,int z){byte v=get(x,y,z);return v==SOLID||v==ART_SOLID;}
 }
 public static List<Hit> analyze(Grid g,int sensitivity){
  List<Hit> hits=new ArrayList<>();int min=85-sensitivity*6;
  tunnels(g,hits,true);tunnels(g,hits,false);rooms(g,hits);artificial(g,hits);
  hits.removeIf(h->h.score()<min);return hits;
 }
 private static boolean profile(Grid g,int x,int y,int z,boolean ax){
  int dx=ax?0:1,dz=ax?1:0;
  if(!g.open(x,y,z)||!g.open(x,y+1,z)||!g.solid(x,y-1,z)||!g.solid(x,y+2,z))return false;
  for(int h=0;h<2;h++)if(!g.solid(x-dx,y+h,z-dz)||!g.solid(x+dx,y+h,z+dz))return false;
  return true;
 }
 private static void tunnels(Grid g,List<Hit> hits,boolean ax){
  int len=ax?g.sx:g.sz,other=ax?g.sz:g.sx;
  for(int y=1;y<g.sy-2;y++)for(int o=0;o<other;o++){int run=0;
   for(int i=0;i<=len;i++){
    if(i<len&&profile(g,ax?i:o,y,ax?o:i,ax)){run++;continue;}
    if(run>=5){int mid=i-run/2-1;hits.add(new Hit("Tunnel",g.ox+(ax?mid:o),g.oy+y,g.oz+(ax?o:mid),Math.min(100,25+run*4)));}run=0;
   }
  }
 }
 private static boolean roomCell(Grid g,int x,int y,int z){
  if(!g.solid(x,y-1,z)||!g.open(x,y,z)||!g.open(x,y+1,z))return false;
  for(int h=2;h<=6;h++){if(g.solid(x,y+h,z))return true;if(!g.open(x,y+h,z))return false;}return false;
 }
 private static void rooms(Grid g,List<Hit> hits){
  for(int y=1;y<g.sy-2;y++){boolean[] seen=new boolean[g.sx*g.sz];
   for(int z=0;z<g.sz;z++)for(int x=0;x<g.sx;x++){
    if(seen[z*g.sx+x]||!roomCell(g,x,y,z))continue;
    ArrayDeque<int[]> q=new ArrayDeque<>();q.add(new int[]{x,z});seen[z*g.sx+x]=true;
    int n=0,x0=x,x1=x,z0=z,z1=z;
    while(!q.isEmpty()){int[] p=q.poll();n++;x0=Math.min(x0,p[0]);x1=Math.max(x1,p[0]);z0=Math.min(z0,p[1]);z1=Math.max(z1,p[1]);
     for(int[] d:new int[][]{{1,0},{-1,0},{0,1},{0,-1}}){int a=p[0]+d[0],b=p[1]+d[1];if(a<0||b<0||a>=g.sx||b>=g.sz||seen[b*g.sx+a]||!roomCell(g,a,y,b))continue;seen[b*g.sx+a]=true;q.add(new int[]{a,b});}
    }
    int w=x1-x0+1,d=z1-z0+1;if(n<16||w<4||d<4)continue;double fill=n/(double)(w*d);int score=(int)(fill*60)+Math.min(35,n/2);
    hits.add(new Hit(fill>=.85?"Room/base":"Excavation",g.ox+(x0+x1)/2,g.oy+y,g.oz+(z0+z1)/2,Math.min(100,score)));
   }
  }
 }
 private static void artificial(Grid g,List<Hit> hits){
  Map<List<Integer>,int[]> cells=new HashMap<>();
  for(int y=0;y<g.sy;y++)for(int z=0;z<g.sz;z++)for(int x=0;x<g.sx;x++){byte v=g.get(x,y,z);if(v!=ART_OPEN&&v!=ART_SOLID)continue;
   int[] s=cells.computeIfAbsent(List.of((g.ox+x)>>3,(g.oy+y)>>3,(g.oz+z)>>3),k->new int[4]);s[0]++;s[1]+=g.ox+x;s[2]+=g.oy+y;s[3]+=g.oz+z;
  }
  for(int[] s:cells.values())hits.add(new Hit("Placed blocks",s[1]/s[0],s[2]/s[0],s[3]/s[0],Math.min(100,30+s[0]*10)));
 }
}
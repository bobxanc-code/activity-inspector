package inspector;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
public class Scanner{
 final Map<String,Detector.Hit> markers=new LinkedHashMap<>();String status="starting";
 private final ExecutorService worker=Executors.newSingleThreadExecutor(r->{Thread t=new Thread(r,"inspector");t.setDaemon(true);return t;});
 private Detector.Grid grid;private Future<List<Detector.Hit>> pending;private String worldKey;private int cursor,wait,open,known;
 private static final Set<Block> PLACED=Set.of(Blocks.CHEST,Blocks.TRAPPED_CHEST,Blocks.ENDER_CHEST,Blocks.BARREL,Blocks.FURNACE,Blocks.BLAST_FURNACE,Blocks.SMOKER,Blocks.CRAFTING_TABLE,Blocks.HOPPER,Blocks.DISPENSER,Blocks.DROPPER,Blocks.OBSERVER,Blocks.PISTON,Blocks.STICKY_PISTON,Blocks.ENCHANTING_TABLE,Blocks.ANVIL,Blocks.BREWING_STAND,Blocks.BEACON,Blocks.LADDER,Blocks.TORCH,Blocks.WALL_TORCH,Blocks.LANTERN,Blocks.REDSTONE_WIRE,Blocks.REPEATER,Blocks.COMPARATOR,Blocks.GLASS);
 private static byte classify(BlockState s){boolean placed=PLACED.contains(s.getBlock())||s.is(BlockTags.BEDS)||s.is(BlockTags.DOORS)||s.is(BlockTags.WOOL)||s.is(BlockTags.SHULKER_BOXES);if(s.isAir())return Detector.AIR;if(!placed)return Detector.SOLID;return s.canOcclude()?Detector.ART_SOLID:Detector.ART_OPEN;}
 void tick(Minecraft mc,Config cfg){
  if(mc.level==null||mc.player==null)return;String key=key(mc);if(!key.equals(worldKey)){reset();worldKey=key;load();}if(!cfg.enabled){grid=null;return;}
  if(pending!=null){if(!pending.isDone())return;try{merge(pending.get());}catch(Exception e){status="analysis failed: "+e;}pending=null;}
  if(grid==null){if(wait-->0)return;int minY=mc.level.getMinBuildHeight(),maxY=Math.min(cfg.maxY,mc.level.getMaxBuildHeight()-1);if(maxY-minY<4)return;int size=cfg.radius*2+1;BlockPos p=mc.player.blockPosition();grid=new Detector.Grid(p.getX()-cfg.radius,minY,p.getZ()-cfg.radius,size,maxY-minY+1,size);cursor=open=known=0;}
  BlockPos.MutableBlockPos pos=new BlockPos.MutableBlockPos();int columns=grid.sx*grid.sz;
  for(int budget=40000;budget>0&&cursor<columns;cursor++,budget-=grid.sy){int x=cursor%grid.sx,z=cursor/grid.sx;pos.set(grid.ox+x,grid.oy,grid.oz+z);LevelChunk chunk=mc.level.getChunkSource().getChunk(pos.getX()>>4,pos.getZ()>>4,ChunkStatus.FULL,false);if(chunk==null)continue;
   for(int y=0;y<grid.sy;y++){byte v=classify(chunk.getBlockState(pos.setY(grid.oy+y)));grid.set(x,y,z,v);known++;if(v==Detector.AIR)open++;}
  }
  if(cursor>=columns){int pct=known==0?0:(int)(100L*open/known);status=known==0?"no chunk data":pct>90?"underground looks hidden ("+pct+"% air)":"scanned, "+pct+"% air";Detector.Grid done=grid;int sens=cfg.sensitivity;pending=worker.submit(()->Detector.analyze(done,sens));grid=null;wait=40;}
 }
 private void merge(List<Detector.Hit> hits){boolean added=false;for(Detector.Hit h:hits){String id=h.type()+':'+(h.x()>>3)+':'+(h.y()>>2)+':'+(h.z()>>3);added|=!h.equals(markers.put(id,h));}while(markers.size()>200)markers.remove(markers.keySet().iterator().next());if(added)save();}
 void clear(){markers.clear();save();}
 void reset(){markers.clear();grid=null;worldKey=null;wait=0;if(pending!=null)pending.cancel(true);pending=null;}
 private static String key(Minecraft mc){String world=mc.getSingleplayerServer()!=null?mc.getSingleplayerServer().getWorldData().getLevelName():mc.getCurrentServer()!=null?mc.getCurrentServer().ip:"unknown";return(world+"_"+mc.level.dimension().location()).replaceAll("[^A-Za-z0-9._-]","_");}
 private Path file(){return FabricLoader.getInstance().getConfigDir().resolve("activity_inspector_"+worldKey+".json");}
 private void load(){try{if(Files.exists(file())){Map<String,Detector.Hit> m=new Gson().fromJson(Files.readString(file()),new TypeToken<LinkedHashMap<String,Detector.Hit>>(){}.getType());if(m!=null)markers.putAll(m);}}catch(Exception e){System.err.println("[Inspector] marker load failed: "+e);}}
 private void save(){if(worldKey==null)return;try{Files.writeString(file(),new Gson().toJson(markers));}catch(Exception e){System.err.println("[Inspector] marker save failed: "+e);}}
}
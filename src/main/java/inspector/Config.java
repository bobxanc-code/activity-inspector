package inspector;
import com.google.gson.Gson;
import java.nio.file.*;
import net.fabricmc.loader.api.FabricLoader;
public class Config {
 public boolean enabled=true, players=true;
 public int radius=48, sensitivity=5, maxY=-5;
 private static final Path FILE=FabricLoader.getInstance().getConfigDir().resolve("activity_inspector.json");
 static Config load(){try{Config c=new Gson().fromJson(Files.readString(FILE),Config.class);return c==null?new Config():c;}catch(Exception e){return new Config();}}
 void save(){try{Files.writeString(FILE,new Gson().toJson(this));}catch(Exception e){System.err.println("[Inspector] config save failed: "+e);}}
}
package inspector;
import java.util.function.IntConsumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
class SettingsScreen extends Screen{
 private final Config cfg;private final Scanner scanner;
 SettingsScreen(Config cfg,Scanner scanner){super(Component.literal("Activity Inspector"));this.cfg=cfg;this.scanner=scanner;}
 protected void init(){int x=width/2-100,y=height/4;
  addRenderableWidget(Button.builder(label(),b->{cfg.enabled=!cfg.enabled;b.setMessage(label());}).bounds(x,y,200,20).build());
  slider(x,y+24,"Radius",16,96,cfg.radius,v->cfg.radius=v);slider(x,y+48,"Sensitivity",1,10,cfg.sensitivity,v->cfg.sensitivity=v);slider(x,y+72,"Scan below Y",-32,100,cfg.maxY,v->cfg.maxY=v);
  addRenderableWidget(Button.builder(Component.literal("Clear markers"),b->scanner.clear()).bounds(x,y+96,200,20).build());
  addRenderableWidget(Button.builder(playerLabel(),b->{cfg.players=!cfg.players;b.setMessage(playerLabel());}).bounds(x,y+120,200,20).build());
  addRenderableWidget(Button.builder(Component.literal("Done"),b->onClose()).bounds(x,y+144,200,20).build());
 }
 private Component label(){return Component.literal("Inspector: "+(cfg.enabled?"ON":"OFF"));}
 private Component playerLabel(){return Component.literal("Underground players: "+(cfg.players?"ON":"OFF"));}
 private void slider(int x,int y,String name,int min,int max,int now,IntConsumer set){addRenderableWidget(new AbstractSliderButton(x,y,200,20,Component.literal(name+": "+now),(now-min)/(double)(max-min)){
  private int current(){return (int)Math.round(min+value*(max-min));}
  protected void updateMessage(){setMessage(Component.literal(name+": "+current()));}
  protected void applyValue(){set.accept(current());}
 });}
 public void render(GuiGraphics g,int mx,int my,float delta){super.render(g,mx,my,delta);g.drawCenteredString(font,title,width/2,height/4-28,0x00FF55);g.drawCenteredString(font,scanner.status+" | markers: "+scanner.markers.size(),width/2,height/4-14,0xAAAAAA);}
 public void onClose(){cfg.save();super.onClose();}
 public boolean isPauseScreen(){return false;}
}
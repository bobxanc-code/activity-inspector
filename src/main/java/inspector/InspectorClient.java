package inspector;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;
public class InspectorClient implements ClientModInitializer {
 public void onInitializeClient(){
  Config cfg=Config.load(); Scanner scanner=new Scanner();
  KeyMapping toggle=KeyBindingHelper.registerKeyBinding(new KeyMapping("Toggle Activity Inspector",InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_K,"Activity Inspector"));
  KeyMapping settings=KeyBindingHelper.registerKeyBinding(new KeyMapping("Activity Inspector settings",InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_O,"Activity Inspector"));
  ClientTickEvents.END_CLIENT_TICK.register(mc->{while(toggle.consumeClick()){cfg.enabled=!cfg.enabled;cfg.save();}while(settings.consumeClick())mc.setScreen(new SettingsScreen(cfg,scanner));scanner.tick(mc,cfg);});
  WorldRenderEvents.AFTER_TRANSLUCENT.register(ctx->Renderer.render(ctx,scanner,cfg));
  ClientPlayConnectionEvents.DISCONNECT.register((handler,mc)->mc.execute(scanner::reset));
 }
}
package inspector;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import java.util.*;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
final class Renderer{
 private static final int PLAYER=0xFF40E0FF;
 static void render(WorldRenderContext ctx,Scanner scanner,Config cfg){
  Minecraft mc=Minecraft.getInstance();if(!cfg.enabled||mc.player==null||ctx.matrixStack()==null)return;
  Vec3 cam=ctx.camera().getPosition();PoseStack pose=ctx.matrixStack();Matrix4f m=pose.last().pose();
  RenderSystem.setShader(GameRenderer::getPositionColorShader);RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.disableDepthTest();RenderSystem.depthMask(false);
  BufferBuilder b=Tesselator.getInstance().begin(VertexFormat.Mode.DEBUG_LINES,DefaultVertexFormat.POSITION_COLOR);
  Vec3 p=mc.player.getPosition(ctx.tickCounter().getGameTimeDeltaPartialTick(true)).subtract(cam);float y=(float)p.y+.05f,r=cfg.radius;
  for(int i=0;i<180;i++){double a=i*Math.PI/90,n=(i+1)*Math.PI/90;line(b,m,(float)(p.x+Math.cos(a)*r),y,(float)(p.z+Math.sin(a)*r),(float)(p.x+Math.cos(n)*r),y,(float)(p.z+Math.sin(n)*r),0xE000FF55);}
  double sweep=(System.currentTimeMillis()%4000)/4000.0*Math.PI*2;line(b,m,(float)p.x,y,(float)p.z,(float)(p.x+Math.cos(sweep)*r),y,(float)(p.z+Math.sin(sweep)*r),0x9000FF55);
  for(Detector.Hit h:scanner.markers.values()){float x=(float)(h.x()-cam.x),hy=(float)(h.y()-cam.y),z=(float)(h.z()-cam.z);int c=color(h);for(int i=0;i<2;i++)for(int j=0;j<2;j++){line(b,m,x,hy+i,z+j,x+1,hy+i,z+j,c);line(b,m,x+i,hy,z+j,x+i,hy+1,z+j,c);line(b,m,x+i,hy+j,z,x+i,hy+j,z+1,c);}}
  float delta=ctx.tickCounter().getGameTimeDeltaPartialTick(true);List<Player> under=new ArrayList<>();
  if(cfg.players&&mc.level!=null)for(Player other:mc.level.players()){if(other==mc.player||other.isSpectator()||other.getY()>cfg.maxY)continue;double dx=other.getX()-mc.player.getX(),dz=other.getZ()-mc.player.getZ();if(dx*dx+dz*dz>(double)cfg.radius*cfg.radius)continue;under.add(other);Vec3 o=other.getPosition(delta).subtract(cam);float x0=(float)o.x-.3f,y0=(float)o.y,z0=(float)o.z-.3f,x1=x0+.6f,y1=y0+other.getBbHeight(),z1=z0+.6f;for(float[] a:new float[][]{{y0,z0},{y0,z1},{y1,z0},{y1,z1}})line(b,m,x0,a[0],a[1],x1,a[0],a[1],PLAYER);for(float[] a:new float[][]{{x0,z0},{x0,z1},{x1,z0},{x1,z1}})line(b,m,a[0],y0,a[1],a[0],y1,a[1],PLAYER);for(float[] a:new float[][]{{x0,y0},{x0,y1},{x1,y0},{x1,y1}})line(b,m,a[0],a[1],z0,a[0],a[1],z1,PLAYER);}
  MeshData mesh=b.build();if(mesh!=null)BufferUploader.drawWithShader(mesh);MultiBufferSource.BufferSource text=mc.renderBuffers().bufferSource();
  for(Detector.Hit h:scanner.markers.values()){Vec3 rel=new Vec3(h.x()+.5,h.y()+1.6,h.z()+.5).subtract(cam);double dist=rel.length();if(dist>32)rel=rel.scale(32/dist);float s=(float)(.0025*Math.max(8,Math.min(dist,32)));String label=h.type()+" "+h.score()+"% "+Math.round(dist)+"m";pose.pushPose();pose.translate(rel.x,rel.y,rel.z);pose.mulPose(ctx.camera().rotation());pose.scale(s,-s,s);mc.font.drawInBatch(label,-mc.font.width(label)/2f,0,color(h),false,pose.last().pose(),text,Font.DisplayMode.SEE_THROUGH,0x60000000,0xF000F0);pose.popPose();}
  for(Player other:under){Vec3 rel=other.getPosition(delta).add(0,other.getBbHeight()+.5,0).subtract(cam);double dist=rel.length();if(dist>32)rel=rel.scale(32/dist);float s=(float)(.0025*Math.max(8,Math.min(dist,32)));String label=other.getName().getString()+" "+Math.round(dist)+"m, Y "+other.getBlockY();pose.pushPose();pose.translate(rel.x,rel.y,rel.z);pose.mulPose(ctx.camera().rotation());pose.scale(s,-s,s);mc.font.drawInBatch(label,-mc.font.width(label)/2f,0,PLAYER,false,pose.last().pose(),text,Font.DisplayMode.SEE_THROUGH,0x60000000,0xF000F0);pose.popPose();}
  text.endBatch();RenderSystem.depthMask(true);RenderSystem.enableDepthTest();RenderSystem.disableBlend();
 }
 private static int color(Detector.Hit h){return h.score()>=75?0xFFFF4040:h.score()>=50?0xFFFFA020:0xFFFFFF40;}
 private static void line(BufferBuilder b,Matrix4f m,float x1,float y1,float z1,float x2,float y2,float z2,int argb){b.addVertex(m,x1,y1,z1).setColor(argb);b.addVertex(m,x2,y2,z2).setColor(argb);}
}
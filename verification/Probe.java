package check;
import cpw.mods.fml.common.*;
import cpw.mods.fml.common.event.*;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import java.io.*;
import java.util.*;
import java.lang.reflect.*;

@Mod(modid="iischeckprobe",name="Local validation",version="1",acceptableRemoteVersions="*")
public class Probe {
 @Mod.EventHandler public void load(FMLLoadCompleteEvent e){FMLCommonHandler.instance().bus().register(this);}
 static Object call(Object o,String name)throws Exception{
    return (o instanceof Class?(Class<?>)o:o.getClass()).getMethod(name).invoke(o instanceof Class?null:o);
 }
 static Object field(Object o,String name)throws Exception{
    return (o instanceof Class?(Class<?>)o:o.getClass()).getField(name).get(o instanceof Class?null:o);
 }
 int ticks;
 boolean done;
 @SubscribeEvent public void tick(TickEvent.ClientTickEvent e){
  if(e.phase!=TickEvent.Phase.END||done)return;
  try{
   Object mc=call(Class.forName("net.minecraft.client.Minecraft"),"func_71410_x");
   Object player=field(mc,"field_71439_g");
   if (player == null || ++ticks < 240) return;
   Class<?> nei=Class.forName("codechicken.nei.ItemList");
   if(!(Boolean)field(nei,"loadFinished"))return;
   done=true;
   try(PrintWriter out=new PrintWriter(java.nio.file.Files.newBufferedWriter(java.nio.file.Paths.get("snapshot.txt"), java.nio.file.StandardOpenOption.CREATE_NEW))){
    Object registry=field(Class.forName("net.minecraft.item.Item"),"field_150901_e");
    for(Object k:(Set<?>)call(registry,"func_148742_b"))out.println("ID "+k);
    for(Object stack:(List<?>)field(nei,"items"))out.println("NEI "+stack(stack,registry));
    Object cm=call(Class.forName("net.minecraft.item.crafting.CraftingManager"),"func_77594_a");
    for(Object recipe:(List<?>)call(cm,"func_77592_b")){
     try {out.println("CRAFT "+recipe.getClass().getName()+" "+stack(call(recipe,"func_77571_b"),registry));}
     catch(Exception ignored){out.println("UNRESOLVED "+recipe.getClass().getName());}
    }
    Class<?> rm=Class.forName("gregtech.api.recipe.RecipeMap");
    for(Object map:((Map<?,?>)field(rm,"ALL_RECIPE_MAPS")).values()){
     for(Object r:(Iterable<?>)call(map,"getAllRecipes")){
      StringBuilder line=new StringBuilder("GT "+field(map,"unlocalizedName"));
      for(String key:new String[]{"mInputs","mOutputs","mFluidInputs","mFluidOutputs","mDuration","mEUt","mSpecialValue","mInputChances","mOutputChances","mFluidInputChances","mFluidOutputChances"}){
       Object v=field(r,key);
       line.append("|");
       if(v instanceof int[])line.append(Arrays.toString((int[])v));
       else if(v instanceof Object[])for(Object x:(Object[])v){
        if(x==null)line.append("null");
        else if(key.startsWith("mFluid"))line.append(call(call(x,"getFluid"),"getName")+"@"+field(x,"amount")+":"+field(x,"tag"));
        else line.append(stack(x,registry));
        line.append(",");
       }else line.append(v);
      }
      out.println(line);
     }
    }
   }
   System.out.println("IIS_PROBE_OK");
  } catch(Exception x) { done=true; x.printStackTrace(); }
 }
 static String stack(Object s,Object reg)throws Exception{
  if(s==null)return "null";
  return reg.getClass().getMethod("func_148750_c",Object.class).invoke(reg,call(s,"func_77973_b"))+"@"+call(s,"func_77960_j")+"x"+field(s,"field_77994_a")+":"+call(s,"func_77978_p");
 }
}





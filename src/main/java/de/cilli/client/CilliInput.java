package de.cilli.client;

import java.nio.*;
import java.lang.reflect.Method;
import org.slf4j.LoggerFactory;

/** SDL3 scancodes and mouse masks, independent of GLFW. */
final class CilliInput {
    private static Method keyboard, mouse;
    private static boolean keyboardReady, mouseReady;
    private static boolean initialized, warned;
    private static ByteBuffer keys;
    private static int buttons;
    private static final IntBuffer count=ByteBuffer.allocateDirect(4).order(ByteOrder.nativeOrder()).asIntBuffer();
    private static final FloatBuffer x=ByteBuffer.allocateDirect(4).order(ByteOrder.nativeOrder()).asFloatBuffer();
    private static final FloatBuffer y=ByteBuffer.allocateDirect(4).order(ByteOrder.nativeOrder()).asFloatBuffer();
    static void refresh() {
        try {
            if (!initialized) {
                initialized=true;
                keyboard=find("SDL_GetKeyboardState", "SDLKeyboard", "SDL_Keyboard", "SDL");
                mouse=find("SDL_GetMouseState", "SDLMouse", "SDL_Mouse", "SDL");
            }
            if(keyboard!=null) try {
                Object result=keyboard.invoke(null, count);
                if(result instanceof ByteBuffer b){keys=b;keyboardReady=true;}
            } catch(Exception e){keyboardReady=false;}
            if(mouse!=null) try {
                Object result=mouse.invoke(null,x,y);
                if(result instanceof Number n){buttons=n.intValue();mouseReady=true;}
            } catch(Exception e){mouseReady=false;}
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            keys=null;buttons=0;
            if(!warned){warned=true;LoggerFactory.getLogger("CILLI").warn("SDL input unavailable",e);}
        }
    }
    private static Method find(String name,String... classes){
        for(String c:classes)try{
            for(Method m:Class.forName("org.lwjgl.sdl."+c).getMethods())
                if(m.getName().equals(name) && java.util.Arrays.equals(m.getParameterTypes(),
                    name.contains("Keyboard")?new Class<?>[]{IntBuffer.class}:new Class<?>[]{FloatBuffer.class,FloatBuffer.class}))return m;
        }catch(ReflectiveOperationException|LinkageError ignored){}
        return null;
    }
    private static boolean binding(String... names){
        try{
            Object options=net.minecraft.client.Minecraft.getInstance().options;
            for(String name:names)try{
                Object mapping=options.getClass().getField(name).get(options);
                return Boolean.TRUE.equals(mapping.getClass().getMethod("isDown").invoke(mapping));
            }catch(ReflectiveOperationException ignored){}
        }catch(RuntimeException ignored){}
        return false;
    }
    static boolean key(int scan){if(keyboardReady&&keys!=null&&scan>=0&&scan<keys.limit())return keys.get(scan)!=0;
        return switch(scan){case 26->binding("keyUp");case 4->binding("keyLeft");case 22->binding("keyDown");case 7->binding("keyRight");default->false;};}
    static boolean mouse(int mask){return mouseReady?(buttons&mask)!=0:mask==1?binding("keyAttack"):mask==4&&binding("keyUse");}
}

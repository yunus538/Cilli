package de.cilli.client;

import java.nio.*;
import java.lang.reflect.Method;
import org.slf4j.LoggerFactory;

/** SDL3 scancodes and mouse masks, independent of GLFW. */
final class CilliInput {
    private static Method keyboard, mouse;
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
                keyboard=Class.forName("org.lwjgl.sdl.SDLKeyboard").getMethod("SDL_GetKeyboardState",IntBuffer.class);
                mouse=Class.forName("org.lwjgl.sdl.SDLMouse").getMethod("SDL_GetMouseState",FloatBuffer.class,FloatBuffer.class);
            }
            if(keyboard==null||mouse==null)return;
            keys=(ByteBuffer)keyboard.invoke(null,count);
            buttons=((Number)mouse.invoke(null,x,y)).intValue();
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            keys=null;buttons=0;
            if(!warned){warned=true;LoggerFactory.getLogger("CILLI").warn("SDL input unavailable",e);}
        }
    }
    static boolean key(int scan){return keys!=null&&scan>=0&&scan<keys.limit()&&keys.get(scan)!=0;}
    static boolean mouse(int mask){return (buttons&mask)!=0;}
}

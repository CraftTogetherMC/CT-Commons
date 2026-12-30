package de.crafttogether.common.messaging;

import de.crafttogether.CTCommons;

public class CustomClassLoader extends ClassLoader {
    public CustomClassLoader() {  }

    @Override
    protected Class<?> findClass(String name) throws ClassNotFoundException {
        try {
            return Class.forName(name);
        } catch (Exception ignored) { }

        // On a game server the packet class lives in the plugin that registered it.
        Class<?> registered = MessagingService.getRegisteredPacketClass(name);
        if (registered != null)
            return registered;

        // Only the proxy keeps the class bytes sent by the servers.
        if (MessagingServer.instance == null)
            throw new ClassNotFoundException(name);

        CTCommons.getLogger().warn("FIND REGISTERED CLASS: " + name);
        byte[] classData = MessagingServer.instance.getPacketImplementation(name);

        if (classData == null)
            throw new ClassNotFoundException(name);
        CTCommons.getLogger().warn("SUCCESS");
        return defineClass(name, classData, 0, classData.length);
    }
}

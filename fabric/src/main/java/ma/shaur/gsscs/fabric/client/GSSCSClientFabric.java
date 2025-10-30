package ma.shaur.gsscs.fabric.client;

import ma.shaur.gsscs.client.GSSCSClient;
import net.fabricmc.api.ClientModInitializer;

public final class GSSCSClientFabric implements ClientModInitializer 
{
    @Override
    public void onInitializeClient() 
    {
    	GSSCSClient.init();
    }
}

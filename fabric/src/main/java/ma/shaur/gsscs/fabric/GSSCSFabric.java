package ma.shaur.gsscs.fabric;

import ma.shaur.gsscs.GSSCS;
import net.fabricmc.api.ModInitializer;

public final class GSSCSFabric implements ModInitializer 
{
    @Override
    public void onInitialize() 
    {
        GSSCS.init();
    }
}

package ma.shaur.gsscs.neoforge.client;

import ma.shaur.gsscs.GSSCS;
import ma.shaur.gsscs.client.GSSCSClient;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

@Mod(value = GSSCS.MOD_ID, dist = Dist.CLIENT)
public class GSSCSClientNeoForge 
{
	public GSSCSClientNeoForge() 
	{
		GSSCSClient.init();
	}
}

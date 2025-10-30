package ma.shaur.gsscs.spells.symbols;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import ma.shaur.gsscs.spells.symbols.Recognizer.Gesture;
import ma.shaur.gsscs.spells.symbols.Recognizer.Point;
import ma.shaur.gsscs.spells.symbols.Recognizer.QPointCloudRecognizer;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.profiling.ProfilerFiller;

public class Identifier extends SimpleJsonResourceReloadListener<SymbolStorage>
{
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final FileToIdConverter ASSET_LISTER = FileToIdConverter.json("spells");
	public static final Codec<Gesture> GESTURE_CODEC = RecordCodecBuilder.create(instance ->
	{
		return instance.group(Codec.FLOAT.listOf().fieldOf("points").forGetter(gesture -> 
		{
			List<Float> list = new ArrayList<>();
			
			for(Point point : ((Gesture) gesture).getPoints())
			{
				list.add(point.getX());
				list.add(point.getY());
			}
			
			return list;
		})).apply(instance, (floats) -> 
		{
			Point[] points = new Point[floats.size() / 2];
			
			if(points.length < 2)
			{
				LOGGER.error("Gesture float array [" + floats.stream().map(Object::toString).collect(Collectors.joining(",")) + "] is too short!");
				return null;
			}
			
			for(int i = 0; i < floats.size(); i += 2) points[i / 2] = new Point(floats.get(i), floats.get(i + 1), i / 4);
			
			return new Gesture(points);
		});
	});
	public static final Codec<SymbolStorage> SYMBOL_STORAGE = RecordCodecBuilder.create(instance -> instance.group(ExtraCodecs.nonEmptyMap(Codec.unboundedMap(Codec.STRING, GESTURE_CODEC)).fieldOf("byName").forGetter(SymbolStorage::gestures)).apply(instance, SymbolStorage::new));

	private SymbolStorage storage = null;
	
	public Identifier() 
	{
		super(SYMBOL_STORAGE, ASSET_LISTER);
	}
	
	public void setStorage(SymbolStorage storage) 
	{
		this.storage = storage;
	}
	
	public SymbolStorage getStorage() 
	{
		return storage;
	}

	@Override
	protected void apply(Map<ResourceLocation, SymbolStorage> object, ResourceManager resourceManager, ProfilerFiller profiler) 
	{
		storage = null;
		for(SymbolStorage store : object.values()) 
			if(storage == null) storage = store;
			else storage.gestures(store.gestures());
	}
	
	public Map<String, AbstractSymbol> symbols()
	{
		return storage.symbols();
	}

	public FormSymbol identifyForm(Point[] points) 
	{
		TreeMap<String, Float> symbols = QPointCloudRecognizer.classify(new Gesture(points), storage.formSymbols());

		System.out.println(symbols);
		
		String key = symbols.entrySet().iterator().next().getKey();
				
		return (FormSymbol) (symbols.get(key) > 8 ? null : storage.symbol(key));
	}

	public AbstractSymbol identifyAffectOrElement(Point[] points) 
	{
		TreeMap<String, Float> symbols = QPointCloudRecognizer.classify(new Gesture(points), storage.affectAndElementSymbols());

		System.out.println(symbols);
		
		String key = symbols.entrySet().iterator().next().getKey();
				
		return symbols.get(key) > 16 ? null : storage.symbol(key);
	}

	public float distance(Gesture gesture, Gesture symbol) 
	{
		return QPointCloudRecognizer.greedyCloudMatch(gesture, symbol, Float.MAX_VALUE);
	}
}

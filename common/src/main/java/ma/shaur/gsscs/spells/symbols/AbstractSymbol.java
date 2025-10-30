package ma.shaur.gsscs.spells.symbols;

import java.util.function.Function;

import ma.shaur.gsscs.spells.Spell;
import ma.shaur.gsscs.spells.symbols.Recognizer.Gesture;

public abstract class AbstractSymbol implements Function<Spell, Spell>
{
	private Gesture gesture;
	private final Function<Spell, Spell> affect;
	
	protected AbstractSymbol(Gesture gesture, Function<Spell, Spell> affect)
	{
		this.gesture = gesture;
		this.affect = affect;
	}
	
	@Override
	public Spell apply(Spell t) 
	{
		return affect.apply(t);
	}
	
	public Gesture getGesture() 
	{
		return gesture;
	}
	
	public void setGesture(Gesture gesture) 
	{
		this.gesture = gesture;
	}
}

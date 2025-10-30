package ma.shaur.gsscs.spells.symbols;

import java.util.function.Function;

import org.jetbrains.annotations.Nullable;

import ma.shaur.gsscs.spells.Spell;
import ma.shaur.gsscs.spells.symbols.Recognizer.Gesture;

public class ElementSymbol extends AbstractSymbol 
{
	public static final ElementSymbol NONE = new ElementSymbol(null, null);
	
	public ElementSymbol(Gesture gesture, @Nullable Function<Spell, Spell> entityReplacer) 
	{
		super(gesture, spell -> entityReplacer == null ? spell : entityReplacer.apply(spell));
	}
}

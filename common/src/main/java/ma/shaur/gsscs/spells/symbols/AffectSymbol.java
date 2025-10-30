package ma.shaur.gsscs.spells.symbols;

import java.util.function.Function;

import ma.shaur.gsscs.spells.Spell;
import ma.shaur.gsscs.spells.Spell.ObjectType;
import ma.shaur.gsscs.spells.symbols.Recognizer.Gesture;

public class AffectSymbol extends AbstractSymbol 
{
	public AffectSymbol(Gesture gesture, Function<Spell, Spell> caster, Function<Spell, Spell> smallProj, Function<Spell, Spell> largeProj) 
	{
		super(gesture, spell -> 
		{
			switch(spell.objectType())
			{
			case ObjectType.CASTER:
				return caster.apply(spell);
			case ObjectType.SMALL_PROJ:
				return smallProj.apply(spell);
			case ObjectType.LARGE_PROJ:
				return largeProj.apply(spell);
			default:
				return spell;
			}
		});
	}
}

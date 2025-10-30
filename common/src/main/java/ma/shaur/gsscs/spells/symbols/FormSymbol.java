package ma.shaur.gsscs.spells.symbols;

import ma.shaur.gsscs.spells.Spell;
import ma.shaur.gsscs.spells.Spell.ObjectType;
import ma.shaur.gsscs.spells.symbols.Recognizer.Gesture;

public class FormSymbol extends AbstractSymbol
{
	private final ObjectType objectType;
	
	public FormSymbol(Gesture gesture, ObjectType objectType)
	{
		super(gesture, spell -> new Spell(spell.caster(), spell.formSymbol(), spell.affects(), spell.mutations(), spell.objectType().createEntity(spell.caster())));
		this.objectType = objectType;
	}
	
	public ObjectType objectType() 
	{
		return objectType;
	}
}

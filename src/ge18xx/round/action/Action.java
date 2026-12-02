package ge18xx.round.action;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

import org.w3c.dom.NodeList;

import ge18xx.company.Corporation;
import ge18xx.game.GameManager;
import ge18xx.round.RoundManager;
import ge18xx.round.action.effects.CashTransferEffect;
import ge18xx.round.action.effects.Effect;
import ge18xx.round.action.effects.PayCashDividendEffect;
import ge18xx.round.action.effects.RefundEscrowEffect;
import ge18xx.round.action.effects.time.CaptureEndTimeEffect;
import ge18xx.round.action.effects.time.CaptureStartTimeEffect;
import ge18xx.round.action.effects.time.CaptureTimeUsedEffect;
import ge18xx.round.action.effects.time.SetStartTimedEventsEffect;
import geUtilities.GUI;
import geUtilities.xml.AttributeName;
import geUtilities.xml.ElementName;
import geUtilities.xml.XMLDocument;
import geUtilities.xml.XMLElement;
import geUtilities.xml.XMLNode;

public class Action {
	public static final ElementName EN_ACTIONS = new ElementName ("Actions");
	public static final ElementName EN_ACTION = new ElementName ("Action");
	public static final AttributeName AN_NUMBER = new AttributeName ("number");
	public static final AttributeName AN_TOTAL_CASH = new AttributeName ("totalCash");
	public static final AttributeName AN_CLASS = new AttributeName ("class");
	public static final AttributeName AN_NAME = new AttributeName ("name");
	public static final AttributeName AN_ROUND_TYPE = new AttributeName ("roundType");
	public static final AttributeName AN_ROUND_ID = new AttributeName ("roundID");
	public static final AttributeName AN_CHAIN_PREVIOUS = new AttributeName ("chainPrevious");
	public static final AttributeName AN_DATE_TIME = new AttributeName ("dateTime");
	public static final AttributeName AN_LOCAL_DATE_TIME = new AttributeName ("localDateTime");
	public static final AttributeName AN_PSG_CHECKSUM = new AttributeName ("psgChecksum");
	public static final AttributeName AN_STATE_OF_ACTION = new AttributeName ("stateOfAction");
	public static final ActorI.ActionStates NO_ROUND_TYPE = ActorI.ActionStates.NoRound;
	public static final String NO_NAME = ">> NO ACTION NAME <<";
	public static final String NO_ROUND_ID = ">> NO ROUND ID <<";
	public static final String REPORT_PREFIX = "-";
	public static final String ACTION_NAME_SUFFIX = " Action";
	public static final Action NO_ACTION = null;
	public static final int NO_NUMBER = 0;
	int number;
	String name;
	String roundID;
	List<Effect> effects;
	ActorI actor;
	ActorI.ActionStates roundType;
	ActorI.StateOfAction stateOfAction;
	boolean chainToPrevious;	// Chain this Action to Previous Action --
							// If Undo This Action, Undo Previous Action as well - Default is FALSE;
	LocalDateTime dateTime;
	String psgChecksum;		// PSG (Previous Save Game) Checksum
	
	public Action () {
		this (NO_NAME);
	}

	public Action (String aName) {
		setValues (aName, NO_ROUND_TYPE, NO_ROUND_ID, ActorI.NO_ACTOR, NO_NUMBER, 
					ActorI.StateOfAction.NoState);
	}

	public Action (Action aAction) {
		setValues (aAction.getName (), aAction.getRoundState (), aAction.getRoundID (), 
					aAction.getActor (), aAction.getNumber (), aAction.getStateOfAction ());
	}

	public Action (ActorI.ActionStates aRoundType, String aRoundID, ActorI aActor) {
		setValues (NO_NAME, aRoundType, aRoundID, aActor, NO_NUMBER, ActorI.StateOfAction.NoState);
	}

	private void setValues (String aName, ActorI.ActionStates aRoundType, String aRoundID, 
			ActorI aActor, int aNumber, ActorI.StateOfAction aStateOfAction) {
		LocalDateTime tNow;
		
		tNow = LocalDateTime.now ();
		setDateTime (tNow);
		setName (aName);
		setNumber (aNumber);
		setActor (aActor);
		setRoundType (aRoundType);
		setRoundID (aRoundID);
		setChainToPrevious (false);
		setStateOfAction (aStateOfAction);
		effects = new LinkedList<> ();
	}
	
	public Action (XMLNode aActionNode, GameManager aGameManager) {
		String tActionName;
		String tRoundTypeString;
		String tRoundID;
		String tActorName;
		String tPSGChecksum;
		ActorI tActor;
		ActorI.ActionStates tRoundType;
		ActorI.StateOfAction tStateOfAction;
		String tStateOfActionString;
		boolean tChainToPrevious;
		int tNumber;

		String tStringDateTime;
		LocalDateTime tDateTime;
		long tLongDateTime;

		tActionName = aActionNode.getThisAttribute (AN_NAME);
		tNumber = aActionNode.getThisIntAttribute (AN_NUMBER);
		tStringDateTime = aActionNode.getThisAttribute (AN_LOCAL_DATE_TIME);
		tLongDateTime = aActionNode.getThisLongAttribute (AN_DATE_TIME, NO_NUMBER);
		tRoundTypeString = aActionNode.getThisAttribute (AN_ROUND_TYPE);
		tRoundID = aActionNode.getThisAttribute (AN_ROUND_ID);
		tActorName = aActionNode.getThisAttribute (ActorI.AN_ACTOR_NAME);
		tPSGChecksum = aActionNode.getThisAttribute (AN_PSG_CHECKSUM);
		tChainToPrevious = aActionNode.getThisBooleanAttribute (AN_CHAIN_PREVIOUS);
		tStateOfActionString = aActionNode.getThisAttribute (AN_STATE_OF_ACTION);
		tStateOfAction = ActorI.StateOfAction.fromString (tStateOfActionString);
		tActor = aGameManager.getActor (tActorName);
		tRoundType = aGameManager.getRoundType (tRoundTypeString);

		setValues (tActionName, tRoundType, tRoundID, tActor, tNumber, tStateOfAction);

		setChainToPrevious (tChainToPrevious);
		if (tLongDateTime > NO_NUMBER) {
			setDateTime (tLongDateTime);
		} else {
			tDateTime = LocalDateTime.parse (tStringDateTime);
			setDateTime (tDateTime);
		}
		setPSGChecksum (tPSGChecksum);
		parseActionNode (aActionNode, aGameManager, tActionName, tNumber);
	}
	
	public void setStateOfAction (ActorI.StateOfAction aStateOfAction) {
		stateOfAction = aStateOfAction;
	}
	
	public void setPSGChecksum (String aPSGChecksum) {
		psgChecksum = aPSGChecksum;
	}
	
	private void setDateTime (long aDateTime) {
		dateTime = Instant.ofEpochMilli (aDateTime).atZone (ZoneId.systemDefault ()).toLocalDateTime ();
	}

	private void setDateTime (LocalDateTime aDateTime) {
		dateTime = aDateTime;
	}
	
	public ActorI.StateOfAction getStateOfAction () {
		return stateOfAction;
	}
	
	public LocalDateTime getDateTime () {
		return dateTime;
	}
	
	private void parseActionNode (XMLNode aActionNode, GameManager aGameManager, String aActionName, int aNumber) {
		XMLNode tEffectsNode;
		XMLNode tEffectNode;
		NodeList tEffectsChildren;
		NodeList tEffectChildren;
		int tEffectNodeCount;
		int tEffectsNodeCount;
		int tEffectIndex;
		int tEffectsIndex;
		String tEffectsNodeName;
		String tEffectNodeName;
		String tClassName;
		Effect tEffect;
		
		tEffectsChildren = aActionNode.getChildNodes ();
		tEffectsNodeCount = tEffectsChildren.getLength ();
		tClassName = "NO-CLASS";
		try {
			for (tEffectsIndex = 0; tEffectsIndex < tEffectsNodeCount; tEffectsIndex++) {
				tEffectsNode = new XMLNode (tEffectsChildren.item (tEffectsIndex));
				tEffectsNodeName = tEffectsNode.getNodeName ();
				if (Effect.EN_EFFECTS.equals (tEffectsNodeName)) {
					tEffectChildren = tEffectsNode.getChildNodes ();
					tEffectNodeCount = tEffectChildren.getLength ();
					for (tEffectIndex = 0; tEffectIndex < tEffectNodeCount; tEffectIndex++) {
						tEffectNode = new XMLNode (tEffectChildren.item (tEffectIndex));
						tEffectNodeName = tEffectNode.getNodeName ();
						if (Effect.EN_EFFECT.equals (tEffectNodeName)) {
							// Use Reflections to identify the OptionEffect to create, and call the
							// constructor with the XMLNode and Game Manager
							tClassName = tEffectNode.getThisAttribute (Effect.AN_CLASS);
							tEffect = getConstructor (aGameManager, tEffectNode, tClassName, aActionName, aNumber);
							if (tEffect != Effect.NO_EFFECT) {
								addEffect (tEffect);
							}
						}
					}
				}
			}
			postParse ();
		} catch (ClassNotFoundException tException) {
			System.err.println (
					"Could not find Class for Effect " + tClassName + " due to Rename and using old Save Game");
		} catch (Exception tException) {
			System.err.println ("Caught Exception with message ");
			System.err.println ("Class name " + tClassName + " Action Name " + aActionName + 
					" Action Number " + aNumber);
			tException.printStackTrace ();
		}
	}

	private Effect getConstructor (GameManager aGameManager, XMLNode aEffectNode, String aClassName, 
									String aActionName, int aActionNumber)
			throws ClassNotFoundException, InstantiationException, 
					IllegalAccessException, InvocationTargetException {
		Effect tEffect;
		Class<?> tEffectToLoad;
		Constructor<?> tEffectConstructor;
		
		tEffectToLoad = Class.forName (aClassName);
		tEffect = Effect.NO_EFFECT;
		try {
			tEffectConstructor = tEffectToLoad.getConstructor (aEffectNode.getClass (),
					aGameManager.getClass ());
			tEffect = (Effect) tEffectConstructor.newInstance (aEffectNode, aGameManager);
		} catch (NoSuchMethodException tNoSuchMethodException) {
			System.err.println ("Caught Exception with message ");
			System.err.println ("Class name [" + aClassName + "] Action Name [" + aActionName + 
						"[ Action Number [" + aActionNumber + "]");
			tNoSuchMethodException.printStackTrace ();
		}
		
		return tEffect;
	}

	private void postParse () {
		for (Effect tEffect : effects) {
			tEffect.postParse (actor);
		}
	}

	public void setNumber (int aNumber) {
		number = aNumber;
	}

	public int getNumber () {
		return number;
	}
	
	public boolean actorIsSet () {
		boolean tActorSet;

		tActorSet = false;
		if (actor != ActorI.NO_ACTOR) {
			tActorSet = true;
		}

		return tActorSet;
	}

	public void addEffect (Effect aEffect) {
		int tEffectCount;
		
		tEffectCount = effects.size ();
		aEffect.setOrder (tEffectCount);
		effects.add (aEffect);
	}
	
	public void mergeEffects (Action aAction2) {
		int tAction2EffectCount;
		int tAction2EffectIndex;
		Effect tEffect;
		
		tAction2EffectCount = aAction2.getEffectCount ();
		if (tAction2EffectCount > 0) {
			for (tAction2EffectIndex = 0; tAction2EffectIndex < tAction2EffectCount; tAction2EffectIndex++) {
				tEffect = aAction2.getEffect (tAction2EffectIndex);
				addEffect (tEffect);
			}
		}
	}
	
	public Effect getEffectNamed (String aEffectName) {
		Effect tFoundEffect;
		String tThisEffectName;

		tFoundEffect = Effect.NO_EFFECT;
		if (aEffectName != null) {
			for (Effect tEffect : effects) {
				tThisEffectName = tEffect.getName ();
				if (aEffectName.equals (tThisEffectName)) {
					tFoundEffect = tEffect;
				}
			}
		}

		return tFoundEffect;
	}

	public String getXMLFormat (ElementName aElementName) {
		XMLDocument tXMLDocument;
		XMLElement tActionElement;
		XMLElement tGameActivityElement;
		String tXMLFormat;
		String tXMLFormatClean;

		tXMLFormat = GUI.EMPTY_STRING;
		tXMLDocument = new XMLDocument ();
		tActionElement = getActionElement (tXMLDocument);
		tGameActivityElement = tXMLDocument.createElement (aElementName);
		tGameActivityElement.appendChild (tActionElement);
		tXMLDocument.appendChild (tGameActivityElement);
		tXMLFormat = tXMLDocument.toXMLString ();
		tXMLFormatClean = tXMLFormat.replaceAll (">[ \t\n\f\r]+<", "><");

		return tXMLFormatClean;
	}

	/* Build XML Element to save the State */
	public XMLElement getActionElement (XMLDocument aXMLDocument) {
		XMLElement tActionElement;
		XMLElement tEffectsElement;
		XMLElement tEffectElement;
		String tActorName;

		if (actor.isACorporation ()) {
			tActorName = ((Corporation) actor).getAbbrev ();
		} else {
			tActorName = actor.getName ();
		}

		tActionElement = aXMLDocument.createElement (EN_ACTION);
		tActionElement.setAttribute (AN_CLASS, this.getClass ().getName ());
		tActionElement.setAttribute (AN_NAME, getName ());
		tActionElement.setAttribute (AN_NUMBER, getNumber ());
		tActionElement.setAttribute (AN_LOCAL_DATE_TIME, dateTime.toString ());
		tActionElement.setAttribute (AN_ROUND_TYPE, getRoundState ().toString ());
		tActionElement.setAttribute (AN_ROUND_ID, getRoundID ());
		tActionElement.setAttribute (ActorI.AN_ACTOR_NAME, tActorName);
		tActionElement.setAttribute (AN_PSG_CHECKSUM, getPSGChecksum ());
		tActionElement.setAttribute (AN_CHAIN_PREVIOUS, getChainToPrevious ());
		tEffectsElement = aXMLDocument.createElement (Effect.EN_EFFECTS);
		for (Effect tEffect : effects) {
			tEffectElement = tEffect.getEffectElement (aXMLDocument, ActorI.AN_ACTOR_NAME);
			tEffectsElement.appendChild (tEffectElement, ! XMLElement.ADD_CHECKSUM);
		}

		tActionElement.appendChild (tEffectsElement, ! XMLElement.ADD_CHECKSUM);

		return tActionElement;
	}

	public ActorI getActor () {
		return actor;
	}

	public String getActorName () {
		return getFromDisplayName ();
	}
	
	public String getPSGChecksum () {
		return psgChecksum;
	}
	
	public String getFromDisplayName () {
		String tDisplayName;
		
		tDisplayName = GUI.EMPTY_STRING;
		
		if (actor == ActorI.NO_ACTOR) {
			tDisplayName = "NO-ACTOR";
		} else {
			tDisplayName = actor.getName ();
		}

		return tDisplayName;
	}

	public boolean getChainToPrevious () {
		return chainToPrevious;
	}

	public String getName () {
		return name;
	}

	public void setName (String aName) {
		name = createFullName (aName);
	}

	private String createFullName (String aName) {
		String tFullName;
		
		if (aName.endsWith (ACTION_NAME_SUFFIX)) {
			tFullName = aName;
		} else {
			tFullName =  aName + ACTION_NAME_SUFFIX;
		}
		
		return tFullName;
	}

	public String getRoundID () {
		return roundID;
	}

	public List<Effect> getEffects () {
		return effects;
	}

	public ActorI.ActionStates getRoundState () {
		return roundType;
	}

	public void printActionReport (RoundManager aRoundManager) {
		System.out.println (getActionReport (aRoundManager));
	}

	public String getActionReport (RoundManager aRoundManager) {
		String tActionReport;

		tActionReport = getBriefActionReport ();
		for (Effect tEffect : effects) {
			tActionReport += GUI.NEWLINE + tEffect.getEffectReport (aRoundManager);
		}

		return tActionReport;
	}
	
	public String getSimpleActionReport () {
		String tReport;

		tReport = getBriefActionReport ();
		tReport = "Brief [" + tReport + "]";

		return tReport;
	}

	public int getEffectCount () {
		return effects.size ();
	}

	public Effect getEffect (int aEffectIndex) {
		return effects.get (aEffectIndex);
	}
	
	public String getBriefActionReport () {
		String tReport;
		String tActorAbbrev;
		
		tActorAbbrev = getActorAbbrev ();

		tReport =  number + ". " + roundType + " " + roundID + ": " + tActorAbbrev + " performed " + name
				+ " Chain to Previous [" + chainToPrevious + "]";
		
		return tReport;
	}

//	public String buildPSGSuffix (RoundManager aRoundManager) {
//		String tPSGSuffix;
//		UserPreferencesFrame tUserPreferencesFrame;
//		GameManager tGameManager;
//		
//		tPSGSuffix = GUI.EMPTY_STRING;
//		tGameManager = aRoundManager.getGameManager ();
//		if (tGameManager != GameManager.NO_GAME_MANAGER) {
//			tUserPreferencesFrame = tGameManager.getUserPreferencesFrame ();
//			if (tUserPreferencesFrame != XMLFrame.NO_XML_FRAME) {
//				if (tUserPreferencesFrame.showPSGChecksum ()) {
//					tPSGSuffix = " PSG Checksum [" + psgChecksum + "]";
//				}
//			}
//		}
//		
//		return tPSGSuffix;
//	}
	
	public String getActorAbbrev () {
		String tActorAbbrev;
		
		tActorAbbrev = GUI.EMPTY_STRING;
		if (actor == ActorI.NO_ACTOR) {
			tActorAbbrev = "NO-ABBREV";
		} else {
			if (actor.isAMinorCompany ()) {
				tActorAbbrev = "Minor ";
			}
			tActorAbbrev += actor.getAbbrev ();
		}

		return tActorAbbrev;
	}
	
	public void printBriefActionReport (RoundManager aRoundManager) {
		System.out.println (getBriefActionReport ());
	}

	public void printUndoCompletion (boolean aActionUndone) {
		if (!aActionUndone) {
			System.err.println ("***Not all Effects Undone properly***");
		}
	}

	public void setActor (ActorI aActor) {
		actor = aActor;
	}

	public void setChainToPrevious (Boolean aChainToPrevious) {
		chainToPrevious = aChainToPrevious;
	}

	public void setRoundID (String aRoundID) {
		roundID = aRoundID;
	}

	public void setRoundType (ActorI.ActionStates aRoundType) {
		roundType = aRoundType;
	}

	public boolean undoAction (RoundManager aRoundManager) {
		boolean tActionUndone;
		boolean tEffectUndone;
		String tErrorReport;
		String tReport;
		String tUndoFailureReason;
		int tErrorCount;
		int tEffectsUndoneCount;
		int tEffectIndex;
		int tEffectCount;
		Effect tEffect;

		tActionUndone = true;
		tErrorCount = 0;
		tEffectsUndoneCount = 0;
		tEffectCount = effects.size ();
		for (tEffectIndex = tEffectCount - 1; tEffectIndex >= 0; tEffectIndex--) {
			tEffect = effects.get (tEffectIndex);
			tEffectUndone = tEffect.undoEffect (aRoundManager);
			if (tEffectUndone) {
				tEffectsUndoneCount++;
			} else {
				tErrorReport = "Failed trying to undo " + name + ". Effect: " + tEffect.getName () + GUI.NEWLINE;
				tUndoFailureReason = tEffect.getUndoFailureReason ();
				aRoundManager.appendErrorReport (tErrorReport);
				aRoundManager.appendErrorReport (tUndoFailureReason);

				tErrorCount++;
			}
			tActionUndone &= tEffectUndone;
		}

		aRoundManager.updateAllCorporationsBox ();
		if (tActionUndone) {
			if (tEffectsUndoneCount == 1) {
				tReport = "\nThere was 1 Effect that was successfully Undone\n";
			} else {
				tReport = "\nThere were " + tEffectsUndoneCount + " Effects that were successfully Undone\n";
			}
			aRoundManager.appendReport (tReport);
		} else {
			if (tErrorCount == 1) {
				tReport = "\nThere was 1 Effect that Failed the Undo Effect Step\n";
			} else {
				tReport = "\nThere were " + tErrorCount + " Effects that Failed the Undo Effect Steps\n";
			}
			aRoundManager.appendReport (tReport);
		}

		return tActionUndone;
	}

	public boolean wasLastActionStartAuction () {
		return false;
	}

	public boolean applyAction (RoundManager aRoundManager) {
		boolean tActionApplied;
		boolean tEffectApplied;
		String tErrorReport;
		String tApplyFailureReason;
		GameManager tGameManager;

		tActionApplied = true;
		tGameManager = aRoundManager.getGameManager ();
		tGameManager.activateAllBeans (false);
		for (Effect tEffect : effects) {
			tEffectApplied = tEffect.applyEffect (aRoundManager);
			tActionApplied &= tEffectApplied;
			if (! tEffectApplied) {
				tErrorReport = "Failed to Apply a |" + number + ": " + name + "|, Effect # " + 
								tEffect.getOrder () + " " + tEffect.getName ();
				System.err.println (tErrorReport);
				tApplyFailureReason = tEffect.getApplyFailureReason ();
				aRoundManager.appendErrorReport (tErrorReport);
				aRoundManager.appendErrorReport (tApplyFailureReason);
			}
		}
		tGameManager.activateAllBeans (true);
		tGameManager.sendAllBeanMessages ();
		tGameManager.updateRoundFrame ();
		aRoundManager.updateAllCorporationsBox ();
		if (! tActionApplied) {
			System.err.println ("Applied All Effects " + tActionApplied);
		}

		return tActionApplied;
	}

	public int getEffectDebit (String aActorName) {
		int tDebit;
		CashTransferEffect tCashTransferEffect;

		tDebit = 0;
		for (Effect tEffect : effects) {
			if (tDebit == 0) {
				if (tEffect instanceof CashTransferEffect) {
					tCashTransferEffect = (CashTransferEffect) tEffect;
					tDebit = tCashTransferEffect.getEffectDebit (aActorName);
				}
			}
		}

		return tDebit;
	}

	public int getEffectCredit (String aActorName) {
		int tCredit;
		CashTransferEffect tCashTransferEffect;

		tCredit = 0;
		for (Effect tEffect : effects) {
			if (tCredit == 0) {
				if (tEffect instanceof CashTransferEffect) {
					tCashTransferEffect = (CashTransferEffect) tEffect;
					tCredit = tCashTransferEffect.getEffectCredit (aActorName);
				}
			}
		}

		return tCredit;
	}

	public boolean effectsThisActor (String aActorName) {
		boolean tEffectsThisActor;
		String tFoundActorName;

		tFoundActorName = actor.getName ();
		tEffectsThisActor = false;
		if (aActorName.equals (tFoundActorName)) {
			tEffectsThisActor = true;
		} else {
			for (Effect tEffect : effects) {
				if (aActorName.equals (tEffect.getActorName ())) {
					tEffectsThisActor = true;
				} else if (aActorName.equals (tEffect.getToActorName ())) {
					tEffectsThisActor = true;
				}
			}
		}

		return tEffectsThisActor;
	}

	public boolean effectsForActorAreCash (String aActorName) {
		boolean tEffectsThisActorAreCash;
		String tActorName;
		String tToActorName;

		tEffectsThisActorAreCash = false;
		for (Effect tEffect : effects) {
			tActorName = tEffect.getActorName ();
			tToActorName = tEffect.getToActorName ();
			if ((aActorName.equals (tActorName)) || 
				(aActorName.equals (tToActorName))) {
				if ((tEffect instanceof CashTransferEffect) || 
					(tEffect instanceof RefundEscrowEffect) ||
					(tEffect instanceof PayCashDividendEffect)) {
					tEffectsThisActorAreCash = true;
				}
			}
		}

		return tEffectsThisActorAreCash;
	}

	public boolean hasRefundEscrowEffect (String aActorName) {
		boolean tHasRefundEscrowEffect;

		tHasRefundEscrowEffect = false;
		for (Effect tEffect : effects) {
			if (tEffect instanceof RefundEscrowEffect) {
				tHasRefundEscrowEffect = true;
			}
		}

		return tHasRefundEscrowEffect;
	}

	public String getSimpleActionReport (String aActorName) {
		return getSimpleActionReport ();
	}

	public String getAuctionWinner () {
		String aAuctionWinner;

		aAuctionWinner = ActorI.NO_NAME;
		
		return aAuctionWinner;
	}

	public boolean allNullEffects () {
		boolean tAllNullEffects;

		tAllNullEffects = false;
		
		return tAllNullEffects;
	}
	
	public void reverseEffects () {
		Collections.sort (effects, new EffectComparator ());
	}
	
	public class EffectComparator implements java.util.Comparator<Effect> {
	    @Override
		public int compare (Effect aEffectA, Effect aEffectB) {
			return aEffectB.getOrder () - aEffectA.getOrder ();
		}
	}
	
	// Methods to add Game Time Effects
	
	public void addCaptureStartTimeEffect (ActorI aActor, LocalDateTime aPreviousDateTime, LocalDateTime aNewDateTime) {
		CaptureStartTimeEffect tCaptureStartTimeEffect;
		
		if (aActor.isAPlayer ()) {
			tCaptureStartTimeEffect = new CaptureStartTimeEffect (aActor, aPreviousDateTime, aNewDateTime);
			addEffect (tCaptureStartTimeEffect);
		}
	}

	public void addCaptureEndTimeEffect (ActorI aActor, LocalDateTime aPreviousDateTime, LocalDateTime aNewDateTime) {
		CaptureEndTimeEffect tCaptureEndTimeEffect;
		
		if (aActor.isAPlayer ()) {
			tCaptureEndTimeEffect = new CaptureEndTimeEffect (aActor, aPreviousDateTime, aNewDateTime);
			addEffect (tCaptureEndTimeEffect);
		}
	}
	
	public void addCaptureTimeUsedEffect (ActorI aActor, Duration aPreviousDuration, Duration aNewDuration) {
		CaptureTimeUsedEffect tCaptureTimeUsedEffect;
		
		if (aActor.isAPlayer ()) {
			tCaptureTimeUsedEffect = new CaptureTimeUsedEffect (aActor, aPreviousDuration, aNewDuration);
			addEffect (tCaptureTimeUsedEffect);
		}
	}

	public void addSetStartTimedEventsEffect (ActorI aActor, boolean aStartTimedEvents) {
		SetStartTimedEventsEffect tSetStartTimedEventsEffect;
		
		if (aActor.isAPlayer ()) {
			tSetStartTimedEventsEffect = new SetStartTimedEventsEffect (aActor, aStartTimedEvents);
			addEffect (tSetStartTimedEventsEffect);
		}
	}
}
